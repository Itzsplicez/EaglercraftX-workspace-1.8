package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFurnace;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class house {

    private static Random random = new Random();

    public static void trySpawn() {
        if (random.nextInt(100) >= 8) {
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

            boolean hasSolidGround = true;
            for (int xOffset = 0; xOffset < 6; xOffset++) {
                for (int zOffset = 0; zOffset < 7; zOffset++) {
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
        int width = 6;
        int length = 7;
        int height = 5;

        for (int y = 0; y <= height + 2; y++) {
            for (int x = -1; x <= width; x++) {
                for (int z = -1; z <= length; z++) {
                    world.setBlockState(
                            pos.add(x,y,z),
                            Blocks.air.getDefaultState()
                    );
                }
            }
        }

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < length; z++) {
                world.setBlockState(
                        pos.add(x,0,z),
                        Blocks.planks.getDefaultState()
                );
            }
        }

        for (int y = 1; y <= height; y++) {
            for (int z = 0; z < length; z++) {
                world.setBlockState(
                        pos.add(0,y,z),
                        Blocks.planks.getDefaultState()
                );

                world.setBlockState(
                        pos.add(width - 1,y,z),
                        Blocks.planks.getDefaultState()
                );
            }

            for (int x = 0; x < width; x++) {
                world.setBlockState(
                        pos.add(x,y,0),
                        Blocks.planks.getDefaultState()
                );

                world.setBlockState(
                        pos.add(x,y,length-1),
                        Blocks.planks.getDefaultState()
                );
            }
        }

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < length; z++) {
                world.setBlockState(
                        pos.add(x,height,z),
                        Blocks.planks.getDefaultState()
                );
            }
        }

        world.setBlockState(
                pos.add(1,1,0),
                Blocks.air.getDefaultState()
        );

        world.setBlockState(
                pos.add(1,2,0),
                Blocks.air.getDefaultState()
        );

        world.setBlockState(
                pos.add(1,1,0),
                Blocks.oak_door.getDefaultState()
                .withProperty(BlockDoor.FACING, EnumFacing.SOUTH)
                .withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.LOWER)
        );

        world.setBlockState(
                pos.add(1,2,0),
                Blocks.oak_door.getDefaultState()
                .withProperty(BlockDoor.FACING, EnumFacing.SOUTH)
                .withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.UPPER)
        );

        world.setBlockState(
                pos.add(2,2,0),
                Blocks.glass.getDefaultState()
        );

        world.setBlockState(
                pos.add(3,2,0),
                Blocks.glass.getDefaultState()
        );

        world.setBlockState(
                pos.add(2,2,length-1),
                Blocks.glass.getDefaultState()
        );

        world.setBlockState(
                pos.add(3,2,length-1),
                Blocks.glass.getDefaultState()
        );

        for (int x = 2; x <= 3; x++) {
            for (int z = 2; z <= 4; z++) {
                world.setBlockState(
                        pos.add(x,1,z),
                        Blocks.carpet.getDefaultState()
                );
            }
        }

        world.setBlockState(
                pos.add(1,1,2),
                Blocks.crafting_table.getDefaultState()
        );

        world.setBlockState(
                pos.add(4,1,2),
                Blocks.furnace.getDefaultState()
                .withProperty(BlockFurnace.FACING, EnumFacing.WEST)
        );

        world.setBlockState(
                pos.add(4,1,3),
                Blocks.furnace.getDefaultState()
                .withProperty(BlockFurnace.FACING, EnumFacing.WEST)
        );

        world.setBlockState(
                pos.add(1,1,5),
                Blocks.chest.getDefaultState()
                .withProperty(BlockChest.FACING, EnumFacing.SOUTH)
        );

        world.setBlockState(
                pos.add(2,1,5),
                Blocks.chest.getDefaultState()
                .withProperty(BlockChest.FACING, EnumFacing.SOUTH)
        );

        world.setBlockState(
                pos.add(4,1,5),
                Blocks.bed.getDefaultState()
                .withProperty(BlockBed.FACING, EnumFacing.WEST)
                .withProperty(BlockBed.PART, BlockBed.EnumPartType.FOOT)
        );

        world.setBlockState(
                pos.add(3,1,5),
                Blocks.bed.getDefaultState()
                .withProperty(BlockBed.FACING, EnumFacing.WEST)
                .withProperty(BlockBed.PART, BlockBed.EnumPartType.HEAD)
        );
    }
}