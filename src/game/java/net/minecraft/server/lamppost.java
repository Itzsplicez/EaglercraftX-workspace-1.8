package net.minecraft.server;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockTorch;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class lamppost {

    private static Random random = new Random();

    public static void trySpawn() {
        if (random.nextInt(100) >= 10) {
            return;
        }

        for (Object obj : MinecraftServer.getServer()
                .getConfigurationManager()
                .func_181057_v()) {

            EntityPlayerMP player = (EntityPlayerMP) obj;
            BlockPos pos = getSpawnPos(player);

            if (pos == null) {
                continue;
            }

            if (!hasSpace(player.worldObj, pos)) {
                continue;
            }

            generate(player.worldObj, pos);
        }
    }

    private static BlockPos getSpawnPos(EntityPlayerMP player) {
        World world = player.worldObj;

        for (int attempt = 0; attempt < 30; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int distance = 30 + random.nextInt(21);

            int x = MathHelper.floor_double(
                    player.posX + Math.cos(angle) * distance
            );
            int z = MathHelper.floor_double(
                    player.posZ + Math.sin(angle) * distance
            );

            BlockPos ground = world.getTopSolidOrLiquidBlock(
                    new BlockPos(x, 0, z)
            );

            if (ground.getY() < 60) {
                continue;
            }

            // Logic updated to allow both Grass and Stone
            Block blockBelow = world.getBlockState(ground.down()).getBlock();
            if (blockBelow != Blocks.grass && blockBelow != Blocks.stone) {
                continue;
            }

            return ground;
        }

        return null;
    }

    private static boolean hasSpace(World world, BlockPos pos) {
        for (int y = 0; y <= 5; y++) {
            if (!world.isAirBlock(pos.up(y))) {
                return false;
            }
        }
        return true;
    }

    public static void generate(World world, BlockPos pos) {
        for (int i = 0; i < 4; i++) {
            world.setBlockState(
                    pos.up(i),
                    Blocks.oak_fence.getDefaultState()
            );
        }

        BlockPos top = pos.up(4);

        world.setBlockState(
                top,
                Blocks.cobblestone.getDefaultState()
        );

        world.setBlockState(
                top.north(),
                Blocks.torch.getDefaultState()
                .withProperty(BlockTorch.FACING, EnumFacing.NORTH),
                2
        );

        world.setBlockState(
                top.south(),
                Blocks.torch.getDefaultState()
                .withProperty(BlockTorch.FACING, EnumFacing.SOUTH),
                2
        );

        world.setBlockState(
                top.east(),
                Blocks.torch.getDefaultState()
                .withProperty(BlockTorch.FACING, EnumFacing.EAST),
                2
        );

        world.setBlockState(
                top.west(),
                Blocks.torch.getDefaultState()
                .withProperty(BlockTorch.FACING, EnumFacing.WEST),
                2
        );
    }
}