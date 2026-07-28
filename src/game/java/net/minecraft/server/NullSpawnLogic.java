package net.minecraft.server;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityNull;
import net.minecraft.entity.monster.EntityCaveNull;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.init.Blocks;

public class NullSpawnLogic {
    private static final int ONE_MINUTE = 1200;
    private static final float SPAWN_CHANCE = 0.05F;
    private static final float CAVE_NULL_CHANCE = 0.3F;
    private static int spawnTimer = 0;

    public static void tick() {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) return;

        if (FakePlayerEvents.isNullActive()) {
            spawnTimer++;

            if (spawnTimer >= ONE_MINUTE) {
                spawnTimer = 0;

                if (server.getEntityWorld().rand.nextFloat() < SPAWN_CHANCE) {
                    attemptSpawn();
                }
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

                if (entity instanceof EntityNull || entity instanceof EntityCaveNull) {
                    entity.setDead();
                }
            }
        }
    }

    private static void attemptSpawn() {
        MinecraftServer server = MinecraftServer.getServer();
        List<EntityPlayerMP> players = server.getConfigurationManager().playerEntityList;

        if (players.isEmpty()) return;

        EntityPlayerMP target = players.get(
            server.getEntityWorld().rand.nextInt(players.size())
        );

        World world = target.getEntityWorld();
        boolean isCaveSpawn = target.posY < 40.0D && world.rand.nextFloat() < CAVE_NULL_CHANCE;

        for (int i = 0; i < 10; i++) {
            double angle = world.rand.nextDouble() * Math.PI * 2.0D;
            double dist = isCaveSpawn ? (30.0D + world.rand.nextDouble() * 5.0D) : (20.0D + world.rand.nextDouble() * 25.0D);
            double x = target.posX + Math.cos(angle) * dist;
            double z = target.posZ + Math.sin(angle) * dist;
            int y = (int) target.posY;
            BlockPos pos = new BlockPos(x, y, z);

            while (y > 0 && !world.getBlockState(pos.down()).getBlock().isNormalCube()) {
                y--;
                pos = new BlockPos(x, y, z);
            }

            if (world.isAirBlock(pos) && world.isAirBlock(pos.up())) {
                Entity entityToSpawn;
                if (isCaveSpawn) {
                    BlockPos centerCavePos = new BlockPos(x, y, z);
                    for (int dx = -2; dx <= 2; dx++) {
                        for (int dy = 0; dy <= 3; dy++) {
                            for (int dz = -2; dz <= 2; dz++) {
                                BlockPos clearPos = centerCavePos.add(dx, dy, dz);
                                if (world.getBlockState(clearPos).getBlock() != Blocks.bedrock) {
                                    world.setBlockToAir(clearPos);
                                }
                            }
                        }
                    }
                    entityToSpawn = new EntityCaveNull(world);
                } else {
                    entityToSpawn = new EntityNull(world);
                }

                entityToSpawn.setLocationAndAngles(
                    x,
                    (double) y,
                    z,
                    target.rotationYaw,
                    0.0F
                );
                world.spawnEntityInWorld(entityToSpawn);
                return;
            }
        }
    }
}