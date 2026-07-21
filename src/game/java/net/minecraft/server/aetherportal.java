package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class aetherportal {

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
        int width = 4;
        int length = 1;

        for (int attempt = 0; attempt < 30; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int distance = 30 + random.nextInt(21);

            int x = MathHelper.floor_double(player.posX + Math.cos(angle) * distance);
            int z = MathHelper.floor_double(player.posZ + Math.sin(angle) * distance);

            BlockPos corner1 = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));

            if (corner1.getY() < 60) {
                continue;
            }

            BlockPos corner2 = world.getTopSolidOrLiquidBlock(new BlockPos(x + width - 1, 0, z));

            int minY = Math.min(corner1.getY(), corner2.getY());
            int maxY = Math.max(corner1.getY(), corner2.getY());
            if ((maxY - minY) > 1) {
                continue;
            }

            BlockPos ground = new BlockPos(x, minY, z);

            boolean hasSolidGround = true;
            for (int xOffset = 0; xOffset < width; xOffset++) {
                for (int zOffset = 0; zOffset < length; zOffset++) {
                    BlockPos checkPos = ground.add(xOffset, -1, zOffset);
                    if (world.getBlockState(checkPos).getBlock() != Blocks.grass) {
                        hasSolidGround = false;
                        break;
                    }
                }
                if (!hasSolidGround) {
                    break;
                }
            }

            if (!hasSolidGround) {
                continue;
            }

            return ground;
        }

        return null;
    }

    public static void generate(World world, BlockPos pos) {
        for (int y = 0; y < 5; y++) {
            world.setBlockState(pos.add(0, y, 0), Blocks.glowstone.getDefaultState());
            world.setBlockState(pos.add(3, y, 0), Blocks.glowstone.getDefaultState());
        }

        for (int x = 1; x <= 2; x++) {
            world.setBlockState(pos.add(x, 0, 0), Blocks.glowstone.getDefaultState());
            world.setBlockState(pos.add(x, 4, 0), Blocks.glowstone.getDefaultState());
        }

        for (int y = 1; y <= 3; y++) {
            for (int x = 1; x <= 2; x++) {
                world.setBlockState(pos.add(x, y, 0), Blocks.air.getDefaultState());
            }
        }

        world.setBlockState(pos.add(1, 1, 0), Blocks.flowing_water.getDefaultState(), 2);
    }
}