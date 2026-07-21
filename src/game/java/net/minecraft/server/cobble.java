package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class cobble {

    private static Random random = new Random();


    public static void trySpawn() {

        if (random.nextInt(100) >= 2) {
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


            int distance = 50 + random.nextInt(21);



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



            if (world.getBlockState(ground.down())
                    .getBlock() != Blocks.grass) {

                continue;
            }



            if (!hasGroundSupport(world, ground)) {
                continue;
            }


            return ground;
        }


        return null;
    }





    private static boolean hasGroundSupport(World world, BlockPos pos) {


        int touching = 0;
        int total = 0;


        int size = 15;



        for (int x = -size; x <= size; x++) {


            for (int z = 0; z <= 25; z++) {


                total++;


                BlockPos check = pos.add(x, -1, z);



                for (int y = 0; y <= 6; y++) {


                    BlockPos below = check.down(y);



                    if (world.getBlockState(below)
                            .getBlock()
                            .getMaterial()
                            .isSolid()) {


                        touching++;
                        break;
                    }
                }
            }
        }


        return touching >= total * 0.65;
    }





    public static void generate(World world, BlockPos pos) {


        int width = 15;
        int length = 25;
        int height = 7;



        for (int x = -width; x <= width; x++) {


            for (int z = 0; z <= length; z++) {


                for (int y = 0; y <= height; y++) {


                    boolean wall =
                            x == -width ||
                            x == width ||
                            y == height ||
                            z == length;



                    if (wall) {


                        world.setBlockState(
                                pos.add(x, y, z),
                                Blocks.cobblestone.getDefaultState()
                        );
                    }
                }
            }
        }




        for (int x = -width; x <= width; x++) {


            for (int z = 0; z <= length; z++) {


                world.setBlockState(
                        pos.add(x, -1, z),
                        Blocks.cobblestone.getDefaultState()
                );
            }
        }





        for (int x = -width + 1; x < width; x++) {


            for (int z = 0; z <= 5; z++) {


                for (int y = 0; y < height; y++) {


                    world.setBlockState(
                            pos.add(x, y, z),
                            Blocks.air.getDefaultState()
                    );
                }
            }
        }





        for (int z = 6; z < length; z++) {


            for (int y = 0; y < height; y++) {


                world.setBlockState(
                        pos.add(0, y, z),
                        Blocks.cobblestone.getDefaultState()
                );
            }
        }





        for (int z = 6; z < length; z++) {


            for (int x = -width + 1; x < width; x++) {


                for (int y = 0; y < height; y++) {


                    if (x != 0) {


                        world.setBlockState(
                                pos.add(x, y, z),
                                Blocks.air.getDefaultState()
                        );
                    }
                }
            }
        }
    }
}