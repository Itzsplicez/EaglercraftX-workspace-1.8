package net.minecraft.server;

import net.minecraft.entity.monster.EntityR2;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class R2Spawner {

    private int timer = 0;

    public void update(World world) {
        if (world.isRemote) {
            return;
        }

        timer++;

        if (timer >= 600) {
            timer = 0;

            if (world.rand.nextInt(100) >= 2) {
                return;
            }

            if (world.playerEntities.isEmpty()) {
                return;
            }

            EntityPlayer player = (EntityPlayer) world.playerEntities.get(
                    world.rand.nextInt(world.playerEntities.size())
            );

            spawnNearPlayer(world, player);
        }
    }

    private void spawnNearPlayer(World world, EntityPlayer player) {
        double angle = world.rand.nextDouble() * Math.PI * 2;
        int distance = 35 + world.rand.nextInt(6);

        int x = MathHelper.floor_double(player.posX + Math.cos(angle) * distance);
        int z = MathHelper.floor_double(player.posZ + Math.sin(angle) * distance);

        int y = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z)).getY();

        if (y <= 60) {
            return;
        }

        BlockPos ground = new BlockPos(x, y - 1, z);

        if (!isValidGround(world, ground)) {
            return;
        }

        BlockPos spawn = new BlockPos(x, y, z);

        if (!world.isAirBlock(spawn) || !world.isAirBlock(spawn.up())) {
            return;
        }

        EntityR2 r2 = new EntityR2(world);

        r2.setPosition(
                x + 0.5D,
                y,
                z + 0.5D
        );

        world.spawnEntityInWorld(r2);
    }

    private boolean isValidGround(World world, BlockPos pos) {
        return world.getBlockState(pos).getBlock() == Blocks.grass
            || world.getBlockState(pos).getBlock() == Blocks.stone
            || world.getBlockState(pos).getBlock() == Blocks.sand;
    }
}