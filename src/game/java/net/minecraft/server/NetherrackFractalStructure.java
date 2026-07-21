package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.block.BlockRedstoneTorch;
import net.minecraft.util.EnumFacing;

public class NetherrackFractalStructure {

    private static Random random = new Random();

    public static void trySpawn() {
        if (random.nextInt(100) >= 5) {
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

            if (world.getBlockState(ground.down()).getBlock() != Blocks.grass) {
                continue;
            }

            return ground;
        }

        return null;
    }

    public static void generate(World world, BlockPos pos) {
        for (int y = 0; y < 7; y++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    world.setBlockState(pos.add(x, y, z), Blocks.air.getDefaultState());
                }
            }
        }

        BlockPos center = pos.add(0, 2, 0);

        world.setBlockState(center, Blocks.netherrack.getDefaultState());

        world.setBlockState(center.west(), Blocks.redstone_torch.getDefaultState().withProperty(BlockRedstoneTorch.FACING, EnumFacing.WEST));
        world.setBlockState(center.east(), Blocks.redstone_torch.getDefaultState().withProperty(BlockRedstoneTorch.FACING, EnumFacing.EAST));
        world.setBlockState(center.north(), Blocks.redstone_torch.getDefaultState().withProperty(BlockRedstoneTorch.FACING, EnumFacing.NORTH));
        world.setBlockState(center.south(), Blocks.redstone_torch.getDefaultState().withProperty(BlockRedstoneTorch.FACING, EnumFacing.SOUTH));

        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) == 2 || Math.abs(z) == 2) {
                    world.setBlockState(center.add(x, 0, z), Blocks.netherrack.getDefaultState());
                }
            }
        }

        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 2; y++) {
                if (Math.abs(x) == 2 || Math.abs(y) == 2) {
                    world.setBlockState(center.add(x, y, 0), Blocks.netherrack.getDefaultState());
                }
            }
        }

        for (int z = -2; z <= 2; z++) {
            for (int y = -2; y <= 2; y++) {
                if (Math.abs(z) == 2 || Math.abs(y) == 2) {
                    world.setBlockState(center.add(0, y, z), Blocks.netherrack.getDefaultState());
                }
            }
        }
    }
}