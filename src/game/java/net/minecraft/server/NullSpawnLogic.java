package net.minecraft.server;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityNull;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class NullSpawnLogic {

    private static int spawnTimer = 0;

    public static void tick() {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) return;
        
        if (FakePlayerEvents.isNullActive()) {
            spawnTimer++;
            
            if (spawnTimer >= 600) {
                spawnTimer = 0;
                attemptSpawn();
            }
        } else {
            spawnTimer = 0;
            despawnAllNulls(server);
        }
    }

    private static void despawnAllNulls(MinecraftServer server) {
        if (server.worldServers == null) return;
        for (World world : server.worldServers) {
            if (world == null) continue;
            for (int i = 0; i < world.loadedEntityList.size(); i++) {
                Entity entity = (Entity) world.loadedEntityList.get(i);
                if (entity instanceof EntityNull) {
                    entity.setDead();
                }
            }
        }
    }

    private static void attemptSpawn() {
        MinecraftServer server = MinecraftServer.getServer();
        List<EntityPlayerMP> players = server.getConfigurationManager().playerEntityList;

        if (players.isEmpty()) return;

        EntityPlayerMP target = players.get(server.getEntityWorld().rand.nextInt(players.size()));
        World world = target.getEntityWorld();

        for (int i = 0; i < 10; i++) {
            double angle = world.rand.nextDouble() * Math.PI * 2.0D;
            double dist = 20.0D + world.rand.nextDouble() * 25.0D;
            double x = target.posX + Math.cos(angle) * dist;
            double z = target.posZ + Math.sin(angle) * dist;
            
            int y = (int) target.posY;
            BlockPos pos = new BlockPos(x, y, z);
            
            while (y > 0 && !world.getBlockState(pos.down()).getBlock().isNormalCube()) {
                y--;
                pos = new BlockPos(x, y, z);
            }

            if (world.isAirBlock(pos) && world.isAirBlock(pos.up())) {
                EntityNull nullEntity = new EntityNull(world);
                nullEntity.setLocationAndAngles(x, (double)y, z, target.rotationYaw, 0.0F);
                world.spawnEntityInWorld(nullEntity);
                return;
            }
        }
    }
}