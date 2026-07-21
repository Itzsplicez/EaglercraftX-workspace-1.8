package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class bedrock {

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


            if (pos == null) {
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



            BlockPos second = ground.add(1, 0, 1);



            if (world.getBlockState(ground.down())
                    .getBlock() != Blocks.grass) {

                continue;
            }



            if (world.getBlockState(second.down())
                    .getBlock() != Blocks.grass) {

                continue;
            }



            if (!world.isAirBlock(ground)
                    || !world.isAirBlock(second)) {

                continue;
            }



            return ground;
        }


        return null;
    }





    public static void generate(World world, BlockPos pos) {


        world.setBlockState(
                pos,
                Blocks.bedrock.getDefaultState()
        );



        world.setBlockState(
                pos.add(1, 0, 1),
                Blocks.bedrock.getDefaultState()
        );
    }
}