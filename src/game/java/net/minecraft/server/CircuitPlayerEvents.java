package net.minecraft.event;

import java.util.Random;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;

public class CircuitPlayerEvents {
    private static boolean circuitActive = false;
    private static boolean circuitOnline = false;
    private static int circuitActionTimer = 0;
    private static final Random random = new Random();
    
    public static int spawnRatePercent = 5;

    public static void onJoin(String name) {
        if (name.equals("Circuit")) {
            System.out.println("Circuit joined!");
            circuitActive = true;
            circuitOnline = true;
            circuitActionTimer = 0;
        }
    }

    public static void onLeave(String name) {
        if (name.equals("Circuit")) {
            System.out.println("Circuit left!");
            circuitActive = false;
            circuitOnline = false;
            circuitActionTimer = 0;
        }
    }

    public static void tick() {
        if (!isCircuitActive()) {
            return;
        }

        circuitActionTimer++;

        if (circuitActionTimer >= 1200) {
            circuitActionTimer = 0;

            if (random.nextInt(100) < spawnRatePercent) {
                ServerConfigurationManager scm = MinecraftServer.getServer().getConfigurationManager();

                for (Object obj : scm.func_181057_v()) {
                    EntityPlayerMP player = (EntityPlayerMP) obj;

                    if (player != null && player.worldObj != null) {
                        spawnCurvedEntity(player);
                    }
                }
            }
        }
    }

    private static void spawnCurvedEntity(EntityPlayerMP player) {
        try {
            WorldServer world = (WorldServer) player.worldObj;
            double angle = random.nextDouble() * 2 * Math.PI;
            double spawnX = player.posX + (Math.cos(angle) * 40.0D);
            double spawnZ = player.posZ + (Math.sin(angle) * 40.0D);
            double spawnY = player.posY;

            MinecraftServer server = MinecraftServer.getServer();
            String command = "summon Curved " + spawnX + " " + spawnY + " " + spawnZ;

            server.getCommandManager().executeCommand(
                new SilentCommandSender(server),
                command
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean isCircuitActive() {
        return circuitActive && circuitOnline;
    }

    public static void reset() {
        circuitActive = false;
        circuitOnline = false;
        circuitActionTimer = 0;
    }

    private static class SilentCommandSender implements ICommandSender {
        private final MinecraftServer mcServer;

        public SilentCommandSender(MinecraftServer server) {
            this.mcServer = server;
        }

        @Override
        public String getName() {
            return "Rcon";
        }

        @Override
        public net.minecraft.util.IChatComponent getDisplayName() {
            return new ChatComponentText(this.getName());
        }

        @Override
        public void addChatMessage(net.minecraft.util.IChatComponent component) {
        }

        @Override
        public boolean canCommandSenderUseCommand(int permLevel, String commandName) {
            return true;
        }

        @Override
        public BlockPos getPosition() {
            return BlockPos.ORIGIN;
        }

        @Override
        public Vec3 getPositionVector() {
            return new Vec3(0, 0, 0);
        }

        @Override
        public net.minecraft.world.World getEntityWorld() {
            return this.mcServer.worldServers[0];
        }

        @Override
        public net.minecraft.entity.Entity getCommandSenderEntity() {
            return null;
        }

        @Override
        public boolean sendCommandFeedback() {
            return false;
        }

        @Override
        public void setCommandStat(net.minecraft.command.CommandResultStats.Type type, int amount) {
        }
    }
}