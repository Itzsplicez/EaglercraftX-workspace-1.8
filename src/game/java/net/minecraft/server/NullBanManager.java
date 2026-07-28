package net.minecraft.server;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.lax1dude.eaglercraft.v1_8.EaglercraftUUID;
import net.minecraft.entity.player.EntityPlayerMP;

public class NullBanManager {

    private static final Map<EaglercraftUUID, Integer> playerPlaytime = new HashMap<EaglercraftUUID, Integer>();

    private static final Set<EaglercraftUUID> bannedPlayers = new HashSet<EaglercraftUUID>();

    private static final int BAN_THRESHOLD_TICKS = 72000;

    private static final File BAN_FILE = new File("nullbans.txt");


    static {
        loadBans();
    }


    public static void onUpdate(EntityPlayerMP player) {
        onPlayerTick(player);
    }


    public static void onPlayerTick(EntityPlayerMP player) {

        if (player == null || player.playerNetServerHandler == null) {
            return;
        }


        EaglercraftUUID id = player.getUniqueID();


        if (isBanned(id)) {

            player.playerNetServerHandler.kickPlayerFromServer(
                "§cYou are permanently banned."
            );

            return;
        }


        int time = 0;

        if (playerPlaytime.containsKey(id)) {
            time = playerPlaytime.get(id);
        }


        time++;

        playerPlaytime.put(id, time);



        if (time >= BAN_THRESHOLD_TICKS) {
            triggerBan(player);
        }
    }



    private static void triggerBan(EntityPlayerMP player) {

        EaglercraftUUID id = player.getUniqueID();


        ban(id);



        player.worldObj.playSoundAtEntity(
            player,
            "custom.nulljumpscare",
            1.0F,
            1.0F
        );



        player.playerNetServerHandler.kickPlayerFromServer(
            "§cYou are permanently banned."
        );
    }




    public static boolean isBanned(EaglercraftUUID id) {

        return bannedPlayers.contains(id);

    }



    public static void ban(EaglercraftUUID id) {

        if (!bannedPlayers.contains(id)) {

            bannedPlayers.add(id);

            saveBans();
        }
    }




    public static void unban(EaglercraftUUID id) {

        bannedPlayers.remove(id);

        saveBans();

    }





    private static void loadBans() {

        if (!BAN_FILE.exists()) {
            return;
        }


        try {

            BufferedReader reader = new BufferedReader(
                new FileReader(BAN_FILE)
            );


            String line;


            while ((line = reader.readLine()) != null) {

                try {

                    bannedPlayers.add(
                        EaglercraftUUID.fromString(line)
                    );

                } catch(Exception ignored) {

                }
            }


            reader.close();


        } catch(Exception e) {

            e.printStackTrace();

        }
    }






    private static void saveBans() {


        try {


            PrintWriter writer = new PrintWriter(
                new FileWriter(BAN_FILE)
            );


            for(EaglercraftUUID id : bannedPlayers) {

                writer.println(id.toString());

            }


            writer.close();


        } catch(Exception e) {

            e.printStackTrace();

        }

    }





    public static void removePlayer(EntityPlayerMP player) {

        if(player != null) {

            playerPlaytime.remove(
                player.getUniqueID()
            );

        }
    }
}