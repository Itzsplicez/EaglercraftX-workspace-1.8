package net.minecraft.server;

import java.util.Random;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.block.BlockChest;

public class crypt {

    private static Random random = new Random();

    public static void trySpawn() {
        if (random.nextInt(100) >= 99) {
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
        int width = 12;
        int length = 16;

        for (int attempt = 0; attempt < 30; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int distance = 30 + random.nextInt(21);

            int x = MathHelper.floor_double(player.posX + Math.cos(angle) * distance);
            int z = MathHelper.floor_double(player.posZ + Math.sin(angle) * distance);

            BlockPos corner1 = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));

            if (corner1.getY() < 60) continue;

            BlockPos corner2 = world.getTopSolidOrLiquidBlock(new BlockPos(x + width - 1, 0, z));
            BlockPos corner3 = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z + length - 1));
            BlockPos corner4 = world.getTopSolidOrLiquidBlock(new BlockPos(x + width - 1, 0, z + length - 1));

            int minY = Math.min(Math.min(corner1.getY(), corner2.getY()), Math.min(corner3.getY(), corner4.getY()));
            int maxY = Math.max(Math.max(corner1.getY(), corner2.getY()), Math.max(corner3.getY(), corner4.getY()));
            if ((maxY - minY) > 1) continue;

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
                if (!hasSolidGround) break;
            }

            if (!hasSolidGround) continue;
            return ground;
        }
        return null;
    }

    public static void generate(World world, BlockPos pos) {
        int width = 12;
        int length = 16;
        int height = 5;

        for (int y = 0; y <= height + 2; y++) {
            for (int x = -1; x <= width; x++) {
                for (int z = -1; z <= length; z++) {
                    world.setBlockState(pos.add(x, y, z), Blocks.air.getDefaultState());
                }
            }
        }

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < length; z++) {
                world.setBlockState(pos.add(x, 0, z), Blocks.planks.getDefaultState());
            }
        }

        for (int y = 1; y < height; y++) {
            for (int z = 0; z < length; z++) {
                for (int x = 0; x < width; x++) {
                    boolean isEdgeX = (x == 0 || x == width - 1);
                    boolean isEdgeZ = (z == 0 || z == length - 1);
                    if (isEdgeX || isEdgeZ) world.setBlockState(pos.add(x, y, z), Blocks.planks.getDefaultState());
                }
            }
        }

        for (int y = 0; y < height; y++) {
            for (int z = 0; z < length; z++) {
                for (int x = 0; x < width; x++) {
                    boolean isCornerX = (x == 0 || x == width - 1);
                    boolean isCornerZ = (z == 0 || z == length - 1);
                    boolean isEdgeY = (y == 0 || y == height - 1);
                    if ((isCornerX && isCornerZ) || (isCornerX && isEdgeY) || (isCornerZ && isEdgeY)) {
                        world.setBlockState(pos.add(x, y, z), Blocks.mossy_cobblestone.getDefaultState());
                    }
                }
            }
        }

        for (int y = 1; y < height; y++) {
            for (int x = 1; x < width - 1; x++) {
                world.setBlockState(pos.add(x, y, 8), Blocks.planks.getDefaultState());
            }
        }

        IBlockState doorL1 = Blocks.oak_door.getDefaultState().withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.LOWER).withProperty(BlockDoor.FACING, EnumFacing.NORTH);
        IBlockState doorU1 = Blocks.oak_door.getDefaultState().withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.UPPER).withProperty(BlockDoor.HINGE, BlockDoor.EnumHingePosition.LEFT);
        IBlockState doorL2 = Blocks.oak_door.getDefaultState().withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.LOWER).withProperty(BlockDoor.FACING, EnumFacing.NORTH);
        IBlockState doorU2 = Blocks.oak_door.getDefaultState().withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.UPPER).withProperty(BlockDoor.HINGE, BlockDoor.EnumHingePosition.RIGHT);

        world.setBlockState(pos.add(5, 1, 0), doorL1, 2);
        world.setBlockState(pos.add(5, 2, 0), doorU1, 2);
        world.setBlockState(pos.add(6, 1, 0), doorL2, 2);
        world.setBlockState(pos.add(6, 2, 0), doorU2, 2);

        world.setBlockState(pos.add(5, 1, 8), doorL1, 2);
        world.setBlockState(pos.add(5, 2, 8), doorU1, 2);
        world.setBlockState(pos.add(6, 1, 8), doorL2, 2);
        world.setBlockState(pos.add(6, 2, 8), doorU2, 2);

        world.setBlockState(pos.add(5, 0, 13), Blocks.tnt.getDefaultState());
        world.setBlockState(pos.add(6, 0, 13), Blocks.tnt.getDefaultState());

        IBlockState chestBase = Blocks.trapped_chest.getDefaultState().withProperty(BlockChest.FACING, EnumFacing.NORTH);
        world.setBlockState(pos.add(5, 1, 13), chestBase, 2);
        world.setBlockState(pos.add(6, 1, 13), chestBase, 2);

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < length; z++) {
                world.setBlockState(pos.add(x, height, z), Blocks.planks.getDefaultState());
            }
        }
    }
}