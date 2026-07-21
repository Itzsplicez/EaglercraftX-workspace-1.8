package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class CobblestoneDoubleCross {

    private static Random random = new Random();

    public static void trySpawn() {
        if (random.nextInt(100) >= 99) {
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

        for (int attempt = 0; attempt < 30; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int distance = 30 + random.nextInt(21);

            int x = MathHelper.floor_double(player.posX + Math.cos(angle) * distance);
            int z = MathHelper.floor_double(player.posZ + Math.sin(angle) * distance);

            BlockPos ground = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));

            if (ground.getY() <= 60) {
                continue;
            }

            if (world.getBlockState(ground.down()).getBlock() != Blocks.stone) {
                continue;
            }

            return ground;
        }

        return null;
    }

    public static void generate(World world, BlockPos pos) {
        for (int y = 0; y < 6; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -1; z <= 1; z++) {
                    world.setBlockState(pos.add(x, y, z), Blocks.air.getDefaultState());
                }
            }
        }

        for (int y = 0; y < 5; y++) {
            world.setBlockState(pos.add(0, y, 0), Blocks.cobblestone.getDefaultState());
        }

        world.setBlockState(pos.add(-2, 1, 0), Blocks.cobblestone.getDefaultState());
        world.setBlockState(pos.add(-1, 1, 0), Blocks.cobblestone.getDefaultState());
        world.setBlockState(pos.add(1, 1, 0), Blocks.cobblestone.getDefaultState());
        world.setBlockState(pos.add(2, 1, 0), Blocks.cobblestone.getDefaultState());

        world.setBlockState(pos.add(-2, 3, 0), Blocks.cobblestone.getDefaultState());
        world.setBlockState(pos.add(-1, 3, 0), Blocks.cobblestone.getDefaultState());
        world.setBlockState(pos.add(1, 3, 0), Blocks.cobblestone.getDefaultState());
        world.setBlockState(pos.add(2, 3, 0), Blocks.cobblestone.getDefaultState());
    }
}