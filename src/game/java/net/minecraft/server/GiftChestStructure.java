package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.block.BlockWallSign;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumFacing;

public class GiftChestStructure {

    private static Random random = new Random();

    public static void trySpawn() {
        if (random.nextInt(100) >= 1) {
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

            net.minecraft.block.Block b = world.getBlockState(ground.down()).getBlock();
            if (b != Blocks.grass && b != Blocks.stone) {
                continue;
            }

            return ground;
        }

        return null;
    }

    public static void generate(World world, BlockPos pos) {
        for (int y = 0; y < 2; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    world.setBlockState(pos.add(x, y, z), Blocks.air.getDefaultState());
                }
            }
        }

        world.setBlockState(pos, Blocks.chest.getDefaultState());

        TileEntityChest chest = (TileEntityChest) world.getTileEntity(pos);
        if (chest != null) {
            chest.setInventorySlotContents(13, new ItemStack(Items.diamond, 5));
            chest.setInventorySlotContents(4, new ItemStack(Blocks.redstone_torch, 1));
            chest.setInventorySlotContents(12, new ItemStack(Blocks.redstone_torch, 1));
            chest.setInventorySlotContents(14, new ItemStack(Blocks.redstone_torch, 1));
            chest.setInventorySlotContents(22, new ItemStack(Blocks.redstone_torch, 1));
        }

        BlockPos signPos = pos.add(0, 0, -1);

        world.setBlockState(signPos, Blocks.wall_sign.getDefaultState()
                .withProperty(BlockWallSign.FACING, EnumFacing.NORTH));

        TileEntitySign sign = (TileEntitySign) world.getTileEntity(signPos);
        if (sign != null) {
            sign.signText[0] = new ChatComponentText("");
            sign.signText[1] = new ChatComponentText("Gift");
            sign.signText[2] = new ChatComponentText("");
            sign.signText[3] = new ChatComponentText("");
        }
    }
}