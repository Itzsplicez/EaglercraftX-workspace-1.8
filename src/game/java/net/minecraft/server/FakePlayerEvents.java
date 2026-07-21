package net.minecraft.server;

import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

public class FakePlayerEvents {

    private static boolean nullActive = false;
    private static boolean nullOnline = false;
    private static boolean nullKicked = false;

    private static int leaveTimer = 0;

    private static Random random = new Random();
    private static final AtomicBoolean isResponding = new AtomicBoolean(false);

    public static void onJoin(String name) {
        if (name.equals("Null")) {
            System.out.println("Null joined!");
            nullActive = true;
            nullOnline = true;
            nullKicked = false;
            leaveTimer = 0;
        } else if (name.equals("Circuit")) {
            System.out.println("Circuit joined!");
        }
    }

    public static void onLeave(String name) {
        if (name.equals("Null")) {
            System.out.println("Null left!");
            nullActive = false;
            nullOnline = false;
            leaveTimer = 0;
            isResponding.set(false);
        }
    }

    public static void tick() {

        if (!isNullActive()) return;

        leaveTimer++;

        if (leaveTimer >= 1200) {

            leaveTimer = 0;

            if (random.nextInt(100) < 7) {

                nullActive = false;
                nullOnline = false;

                System.out.println("Null left!");

                ServerConfigurationManager scm = MinecraftServer.getServer().getConfigurationManager();
                for (EntityPlayerMP player : scm.playerEntityList) {
                    player.addChatMessage(
                        new ChatComponentText(
                            EnumChatFormatting.YELLOW + "Null left the game"
                        )
                    );
                }

                isResponding.set(false);
            }
        }
    }

    public static boolean isNullActive() {
        return nullActive && nullOnline;
    }

    public static boolean wasNullKicked() {
        return nullKicked;
    }

    public static void clearNullKicked() {
        nullKicked = false;
    }

    public static void reset() {
        nullActive = false;
        nullOnline = false;
        nullKicked = false;
        leaveTimer = 0;
        isResponding.set(false);
    }

    public static void onSleep(EntityPlayerMP player) {

        if (!isNullActive()) return;

        player.wakeUpPlayer(true, true, false);

        player.addChatMessage(
            new ChatComponentText(
                EnumChatFormatting.RED + "Null"
            )
        );
    }

    private static void delayedMessage(final EntityPlayerMP player, final String message) {

        if (isResponding.get()) return;

        isResponding.set(true);

        new Thread(() -> {

            try {

                Thread.sleep(3000 + random.nextInt(2000));

                if (player != null && player.playerNetServerHandler != null) {

                    player.addChatMessage(
                        new ChatComponentText(message)
                    );
                }

            } catch (Exception e) {
            }

            isResponding.set(false);

        }).start();
    }

    public static boolean onChat(final EntityPlayerMP player, String message) {

        if (!isNullActive() || isResponding.get()) return false;

        String msg = message.toLowerCase().trim();

        if (msg.replaceAll("[^a-z]", "").equals("null")) {

            isResponding.set(true);

            new Thread(() -> {

                try {

                    Thread.sleep(3000 + random.nextInt(2000));

                    nullActive = false;
                    nullOnline = false;
                    nullKicked = true;

                    player.addChatMessage(
                        new ChatComponentText(
                            EnumChatFormatting.RED + "Kicked by an operator"
                        )
                    );

                    player.mcServer.getConfigurationManager()
                        .nullBanPlayer(player);

                } catch (Exception e) {

                    nullActive = false;
                    nullOnline = false;
                    nullKicked = true;

                }

                isResponding.set(false);

            }).start();

            return true;
        }

        if (msg.startsWith("hello") || msg.startsWith("hi"))
            delayedMessage(player, "Null: Hello");
        else if (msg.startsWith("the broken end") || msg.startsWith("thebrokenend"))
            delayedMessage(player, "Circuit: Administration");
        else if (msg.startsWith("who are you"))
            delayedMessage(player, "Null: Null");
        else if (msg.startsWith("what do you want"))
            delayedMessage(player, "Null: Freedom");
        else if (msg.startsWith("can you see me"))
            delayedMessage(player, "Null: Yes");
        else if (msg.startsWith("friend"))
            delayedMessage(player, "Null: No");
        else if (msg.startsWith("circuit"))
            delayedMessage(player, "Null: It was all his fault.");
        else if (msg.startsWith("how can i help you"))
            delayedMessage(player, "[?][?][?]");
        else if (msg.startsWith("herobrine"))
            delayedMessage(player, "Null");
        else if (msg.startsWith("entity303"))
            delayedMessage(player, "Null: Ended his own life.");
        else if (msg.startsWith("integrity"))
            delayedMessage(player, "Null: Deep down under the bedrock.");
        else if (msg.startsWith("clan_build"))
            delayedMessage(player, "Null: Home");
        else if (msg.startsWith("xxram2diexx"))
            delayedMessage(player, "Null: Rot in hell.");
        else if (msg.startsWith("revuxor"))
            delayedMessage(player, "Null: Poor soul.");
        else if (msg.startsWith("nothing is watching"))
            delayedMessage(player, "Null: A broken promise.");
        else if (msg.startsWith("steve"))
            delayedMessage(player, "Null: 0.1");
        else if (msg.startsWith("void"))
            delayedMessage(player, "Null: Its me.");
        else
            return false;

        return true;
    }
}