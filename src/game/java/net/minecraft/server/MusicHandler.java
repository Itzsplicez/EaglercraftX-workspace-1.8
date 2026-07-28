package net.minecraft.server;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.lax1dude.eaglercraft.v1_8.EaglercraftUUID;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S29PacketSoundEffect;

public class MusicHandler {

    private static final Map<EaglercraftUUID, Integer> songTickCounters = new HashMap<>();
    private static final Map<EaglercraftUUID, Integer> nextSongThreshold = new HashMap<>();
    private static final Map<EaglercraftUUID, Integer> songCooldown = new HashMap<>();
    private static final Map<EaglercraftUUID, Integer> songPart = new HashMap<>();

    private static final Random random = new Random();

    public static void onPlayerTick(EntityPlayerMP player) {

        EaglercraftUUID id = player.getUniqueID();

        if (!songCooldown.containsKey(id)) {
            songPart.put(id, 0);
            playSongPart(player);
            songCooldown.put(id, 60);
            return;
        }

        int cooldown = songCooldown.get(id);

        if (cooldown > 0) {
            songCooldown.put(id, cooldown - 1);
            return;
        }

        int part = songPart.getOrDefault(id, 0);

        if (part < 15) {
            songPart.put(id, part + 1);
            playSongPart(player);
            songCooldown.put(id, 60);
            return;
        }

        int current = songTickCounters.getOrDefault(id, 0) + 1;

        int threshold = nextSongThreshold.computeIfAbsent(
            id,
            k -> 1200 + random.nextInt(1201)
        );

        if (current >= threshold) {

            songPart.put(id, 0);
            playSongPart(player);

            songTickCounters.put(id, 0);
            songCooldown.put(id, 60);

            nextSongThreshold.put(
                id,
                1200 + random.nextInt(1201)
            );

        } else {
            songTickCounters.put(id, current);
        }
    }

    private static void playSongPart(EntityPlayerMP player) {

        EaglercraftUUID id = player.getUniqueID();

        int part = songPart.getOrDefault(id, 0);

        String sound = "custom.song";

        if (part > 0) {
            sound = "custom.song" + part;
        }

        player.playerNetServerHandler.sendPacket(
            new S29PacketSoundEffect(
                sound,
                player.posX,
                player.posY,
                player.posZ,
                100000.0F,
                1.0F
            )
        );
    }

    public static void removePlayer(EntityPlayerMP player) {

        EaglercraftUUID id = player.getUniqueID();

        songTickCounters.remove(id);
        nextSongThreshold.remove(id);
        songCooldown.remove(id);
        songPart.remove(id);
    }
}