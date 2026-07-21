package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class cbroom {

    private static Random random = new Random();

    public static void trySpawn() {
        if (random.nextInt(100) >= 7) {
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
        int width = 5;
        int length = 5;

        for (int attempt = 0; attempt < 30; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int distance = 30 + random.nextInt(21);

            int x = MathHelper.floor_double(player.posX + Math.cos(angle) * distance);
            int z = MathHelper.floor_double(player.posZ + Math.sin(angle) * distance);

            BlockPos ground = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));

            if (ground.getY() < 60) {
                continue;
            }

            boolean hasSolidGround = true;
            for (int xOffset = 0; xOffset < width; xOffset++) {
                for (int zOffset = 0; zOffset < length; zOffset++) {
                    BlockPos checkPos = ground.add(xOffset, -1, zOffset);
                    net.minecraft.block.Block b = world.getBlockState(checkPos).getBlock();
                    if (b != Blocks.grass && b != Blocks.sand && b != Blocks.dirt && b != Blocks.stone) {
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
        int width = 5;
        int length = 5;
        int height = 4;

        for (int y = 0; y <= height + 2; y++) {
            for (int x = -1; x <= width; x++) {
                for (int z = -1; z <= length; z++) {
                    world.setBlockState(pos.add(x, y, z), Blocks.air.getDefaultState());
                }
            }
        }

        for (int y = 0; y < height; y++) {
            for (int z = 0; z < length; z++) {
                world.setBlockState(pos.add(0, y, z), Blocks.cobblestone.getDefaultState());
                world.setBlockState(pos.add(width - 1, y, z), Blocks.cobblestone.getDefaultState());
            }

            for (int x = 0; x < width; x++) {
                world.setBlockState(pos.add(x, y, 0), Blocks.cobblestone.getDefaultState());
                world.setBlockState(pos.add(x, y, length - 1), Blocks.cobblestone.getDefaultState());
            }
        }

        for (int y = 0; y < height; y++) {
            for (int x = 1; x < width - 1; x++) {
                for (int z = 1; z < length - 1; z++) {
                    world.setBlockState(pos.add(x, y, z), Blocks.air.getDefaultState());
                }
            }
        }

        world.setBlockState(pos.add(2, 0, 0), Blocks.air.getDefaultState());
        world.setBlockState(pos.add(2, 1, 0), Blocks.air.getDefaultState());

        world.setBlockState(pos.add(2, 0, length - 1), Blocks.air.getDefaultState());
        world.setBlockState(pos.add(2, 1, length - 1), Blocks.air.getDefaultState());

        world.setBlockState(pos.add(0, 0, 2), Blocks.air.getDefaultState());
        world.setBlockState(pos.add(0, 1, 2), Blocks.air.getDefaultState());

        world.setBlockState(pos.add(width - 1, 0, 2), Blocks.air.getDefaultState());
        world.setBlockState(pos.add(width - 1, 1, 2), Blocks.air.getDefaultState());
    }
}