package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.block.BlockStandingSign; 

public class brickroom {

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
        int width = 5;
        int length = 5;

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
        int width = 5;
        int length = 5;
        int height = 6;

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

        for (int y = 1; y <= height; y++) {
            for (int z = 0; z < length; z++) {
                world.setBlockState(pos.add(0, y, z), Blocks.brick_block.getDefaultState());
                world.setBlockState(pos.add(width - 1, y, z), Blocks.brick_block.getDefaultState());
            }

            for (int x = 0; x < width; x++) {
                world.setBlockState(pos.add(x, y, 0), Blocks.brick_block.getDefaultState());
                world.setBlockState(pos.add(x, y, length - 1), Blocks.brick_block.getDefaultState());
            }
        }

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < length; z++) {
                world.setBlockState(pos.add(x, height, z), Blocks.brick_block.getDefaultState());
            }
        }

        world.setBlockState(pos.add(2, 1, 0), Blocks.air.getDefaultState());
        world.setBlockState(pos.add(2, 2, 0), Blocks.air.getDefaultState());

        BlockPos signPos = pos.add(1, 1, 3);
        world.setBlockState(signPos, Blocks.standing_sign.getDefaultState().withProperty(BlockStandingSign.ROTATION, 8), 2);
        
        TileEntity tile = world.getTileEntity(signPos);
        if (tile instanceof TileEntitySign) {
            TileEntitySign sign = (TileEntitySign) tile;
            sign.signText[0] = new ChatComponentText("Obstruction");
        }
    }
}