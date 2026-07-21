package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class cobblepillar {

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
        for (int y = 0; y < 8; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    world.setBlockState(pos.add(x, y, z), Blocks.air.getDefaultState());
                }
            }
        }

        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                world.setBlockState(pos.add(x, 0, z), Blocks.cobblestone.getDefaultState());
            }
        }

        world.setBlockState(pos.add(-1, 1, 0), Blocks.cobblestone.getDefaultState());
        world.setBlockState(pos.add(1, 1, 0), Blocks.cobblestone.getDefaultState());
        world.setBlockState(pos.add(0, 1, -1), Blocks.cobblestone.getDefaultState());
        world.setBlockState(pos.add(0, 1, 1), Blocks.cobblestone.getDefaultState());
        world.setBlockState(pos.add(0, 1, 0), Blocks.cobblestone.getDefaultState());

        for (int y = 2; y <= 6; y++) {
            world.setBlockState(pos.add(0, y, 0), Blocks.cobblestone.getDefaultState());
        }

        world.setBlockState(pos.add(0, 7, 0), Blocks.redstone_torch.getDefaultState());
    }
}