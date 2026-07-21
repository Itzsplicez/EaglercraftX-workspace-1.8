package net.minecraft.server;

import java.util.Random;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class DirtCrosses {

    private static Random random = new Random();

    public static void trySpawn() {
        if (random.nextInt(100) >= 5) {
            return;
        }

        for (Object obj : MinecraftServer.getServer().getConfigurationManager().func_181057_v()) {
            EntityPlayerMP player = (EntityPlayerMP) obj;
            BlockPos pos = getSpawnPos(player);
            if (pos != null) {
                generate(player.worldObj, pos);
            }
        }
    }

    private static BlockPos getSpawnPos(EntityPlayerMP player) {
        World world = player.worldObj;
        int width = 11;
        int length = 5;

        for (int attempt = 0; attempt < 30; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int distance = 30 + random.nextInt(21);
            int x = MathHelper.floor_double(player.posX + Math.cos(angle) * distance);
            int z = MathHelper.floor_double(player.posZ + Math.sin(angle) * distance);
            int startY = 90 + random.nextInt(20);
            boolean isAreaClear = false;
            int finalY = startY;

            while (finalY < 240 && !isAreaClear) {
                isAreaClear = true;
                for (int xOffset = 0; xOffset < width; xOffset++) {
                    for (int zOffset = 0; zOffset < length; zOffset++) {
                        for (int yOffset = 0; yOffset < 6; yOffset++) {
                            BlockPos checkPos = new BlockPos(x + xOffset, finalY + yOffset, z + zOffset);
                            if (!world.isAirBlock(checkPos)) {
                                isAreaClear = false;
                                finalY += 4;
                                break;
                            }
                        }
                        if (!isAreaClear) break;
                    }
                    if (!isAreaClear) break;
                }
            }

            if (isAreaClear) {
                return new BlockPos(x, finalY, z);
            }
        }
        return null;
    }

    public static void generate(World world, BlockPos pos) {
        drawCross(world, pos.add(0, 2, 0));
        drawCross(world, pos.add(4, 0, 2));
        drawCross(world, pos.add(8, 2, 0));
    }

    private static void drawCross(World world, BlockPos origin) {
        world.setBlockState(origin.add(1, 3, 0), Blocks.grass.getDefaultState());
        world.setBlockState(origin.add(1, 2, 0), Blocks.dirt.getDefaultState());
        world.setBlockState(origin.add(1, 1, 0), Blocks.dirt.getDefaultState());
        world.setBlockState(origin.add(1, 0, 0), Blocks.dirt.getDefaultState());
        world.setBlockState(origin.add(0, 2, 0), Blocks.grass.getDefaultState());
        world.setBlockState(origin.add(2, 2, 0), Blocks.grass.getDefaultState());
    }
}