package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class netherwell {

    private static Random random = new Random();

    public static void trySpawn() {
        if (random.nextInt(100) >= 3) {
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
        int width = 3;
        int length = 3;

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
            BlockPos corner3 = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z + length - 1));
            BlockPos corner4 = world.getTopSolidOrLiquidBlock(new BlockPos(x + width - 1, 0, z + length - 1));

            int minY = Math.min(Math.min(corner1.getY(), corner2.getY()), Math.min(corner3.getY(), corner4.getY()));
            int maxY = Math.max(Math.max(corner1.getY(), corner2.getY()), Math.max(corner3.getY(), corner4.getY()));
            if ((maxY - minY) > 1) {
                continue;
            }

            BlockPos ground = new BlockPos(x, minY, z);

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
        int width = 3;
        int length = 3;

        for (int y = 0; y <= 2; y++) {
            for (int x = -1; x <= width; x++) {
                for (int z = -1; z <= length; z++) {
                    world.setBlockState(pos.add(x, y, z), Blocks.air.getDefaultState());
                }
            }
        }

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < length; z++) {
                if (x == 1 && z == 1) {
                    world.setBlockState(pos.add(x, 0, z), Blocks.lava.getDefaultState(), 2);
                } else {
                    world.setBlockState(pos.add(x, 0, z), Blocks.nether_brick.getDefaultState());
                }
            }
        }
    }
}