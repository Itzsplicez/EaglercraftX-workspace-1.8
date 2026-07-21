package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.state.IBlockState;

public class woodwall {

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
        int width = 3;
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
                    net.minecraft.block.Block b = world.getBlockState(checkPos).getBlock();
                    if (b != Blocks.stone && b != Blocks.grass) {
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
        int height = 3;

        for (int y = 0; y <= height + 2; y++) {
            for (int x = -1; x <= width; x++) {
                for (int z = -1; z <= 1; z++) {
                    world.setBlockState(pos.add(x, y, z), Blocks.air.getDefaultState());
                }
            }
        }

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (x == 1 && (y == 0 || y == 1)) {
                    continue;
                }
                world.setBlockState(pos.add(x, y, 0), Blocks.planks.getDefaultState());
            }
        }

        BlockPos lowerPos = pos.add(1, 0, 0);
        BlockPos upperPos = pos.add(1, 1, 0);
        
        IBlockState doorLower = Blocks.oak_door.getDefaultState()
                .withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.LOWER)
                .withProperty(BlockDoor.FACING, net.minecraft.util.EnumFacing.NORTH)
                .withProperty(BlockDoor.OPEN, Boolean.valueOf(false));
                
        IBlockState doorUpper = Blocks.oak_door.getDefaultState()
                .withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.UPPER)
                .withProperty(BlockDoor.HINGE, BlockDoor.EnumHingePosition.LEFT);

        world.setBlockState(lowerPos, doorLower, 2);
        world.setBlockState(upperPos, doorUpper, 2);
    }
}