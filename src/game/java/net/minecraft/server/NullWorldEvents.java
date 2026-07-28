package net.minecraft.server;

import java.util.Random;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;

public class NullWorldEvents {

    private static final Random random = new Random();

    public static void spawnNullObject(EntityPlayerMP player) {


        int chance = FakePlayerEvents.isNullActive() ? 5 : 10;

        if (random.nextInt(chance) != 0) {
            return;
        }

        for (int attempt = 0; attempt < 20; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int distance = 15 + random.nextInt(16);

            int x = MathHelper.floor_double(
                player.posX + Math.cos(angle) * distance
            );

            int z = MathHelper.floor_double(
                player.posZ + Math.sin(angle) * distance
            );

            BlockPos ground =
                player.worldObj.getTopSolidOrLiquidBlock(
                    new BlockPos(x, 0, z)
                );

            if (ground.getY() < 60 ||
                player.worldObj.getBlockState(ground.down()).getBlock() != Blocks.grass) {
                continue;
            }

            BlockPos pos = ground;

            if (!player.worldObj.isAirBlock(pos) ||
                !player.worldObj.isAirBlock(pos.up())) {
                continue;
            }

            int choice = random.nextInt(5);

            switch (choice) {

                case 0:
                    player.worldObj.setBlockState(
                        pos,
                        Blocks.chest.getDefaultState()
                    );

                    TileEntityChest chest =
                        (TileEntityChest) player.worldObj.getTileEntity(pos);

                    if (chest != null) {
                        chest.setCustomName("NULL");
                        chest.markDirty();
                    }
                    break;

                case 1:
                    player.worldObj.setBlockState(
                        pos,
                        Blocks.standing_sign.getDefaultState()
                    );

                    TileEntitySign sign =
                        (TileEntitySign) player.worldObj.getTileEntity(pos);

                    if (sign != null) {
                        String[] messages = {
                            "NULL",
                            "Can you see me?",
                            "Can you help us?",
                            "We can hear you"
                        };

                        String selected =
                            messages[random.nextInt(messages.length)];

                        sign.signText[0] =
                            new ChatComponentText(selected);

                        sign.signText[1] =
                            new ChatComponentText("");

                        sign.signText[2] =
                            new ChatComponentText("");

                        sign.signText[3] =
                            new ChatComponentText("");

                        sign.markDirty();
                    }
                    break;

                case 2:
                    player.worldObj.setBlockState(
                        pos,
                        Blocks.torch.getDefaultState()
                    );
                    break;

                case 3:
                    player.worldObj.setBlockState(
                        pos,
                        Blocks.redstone_torch.getDefaultState()
                    );
                    break;

                case 4:
                    player.worldObj.setBlockState(
                        pos,
                        Blocks.furnace.getDefaultState()
                    );
                    break;
            }

            return;
        }
    }
}