package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ChatComponentText;

public class NetherrackSignCross {

    private static Random random = new Random();

    public static void trySpawn() {
        if (random.nextInt(100) >= 4) {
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
        for (int y = 0; y < 6; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    world.setBlockState(pos.add(x, y, z), Blocks.air.getDefaultState());
                }
            }
        }

        for (int y = 0; y < 5; y++) {
            world.setBlockState(pos.add(0, y, 0), Blocks.netherrack.getDefaultState());
        }

        world.setBlockState(pos.add(-1, 3, 0), Blocks.netherrack.getDefaultState());
        world.setBlockState(pos.add(1, 3, 0), Blocks.netherrack.getDefaultState());

        world.setBlockState(pos.add(0, 2, -1), Blocks.netherrack.getDefaultState());

        world.setBlockState(pos.add(0, 3, -1), Blocks.standing_sign.getDefaultState().withProperty(BlockStandingSign.ROTATION, 8));

        TileEntitySign tile = (TileEntitySign) world.getTileEntity(pos.add(0, 3, -1));
        if (tile != null) {
            tile.signText[0] = new ChatComponentText("[O] [O] [O]");
            tile.signText[1] = new ChatComponentText("[-] [-] [-]");
            tile.signText[2] = new ChatComponentText("[-] [-] [-]");
            tile.signText[3] = new ChatComponentText("[-] [-] [-]");
        }
    }
}