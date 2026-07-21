package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class NetherrackCross {

    private static Random random = new Random();

    public static void trySpawn() {
        if (random.nextInt(100) >= 4) {
            return;
        }

        for (Object obj : MinecraftServer.getServer()
                .getConfigurationManager()
                .func_181057_v()) {

            EntityPlayerMP player = (EntityPlayerMP) obj;
            BlockPos pos = getSpawnPos(player);

            if (pos != null) {
                generate(player.worldObj, pos);
            }
        }
    }

    private static BlockPos getSpawnPos(EntityPlayerMP player) {
        World world = player.worldObj;
        int width = 7;
        int length = 1;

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
                        for (int yOffset = 0; yOffset < 12; yOffset++) {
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
        for (int y = 0; y < 12; y++) {
            world.setBlockState(pos.add(3, y, 0), Blocks.netherrack.getDefaultState());
        }

        for (int x = 0; x < 7; x++) {
            if (x != 3) {
                world.setBlockState(pos.add(x, 8, 0), Blocks.netherrack.getDefaultState());
            }
        }
    }
}