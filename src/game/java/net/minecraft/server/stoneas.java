package net.minecraft.server;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class stoneas {

    private static Random random = new Random();


    public static void trySpawn() {

        if (random.nextInt(100) >= 3) {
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



            BlockPos ground =
                    world.getTopSolidOrLiquidBlock(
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


        int size = 5;

        int touching = 0;
        int total = 0;



        for (int x = -size; x <= size; x++) {


            for (int z = -size; z <= size; z++) {


                boolean edge =
                        Math.abs(x) == size ||
                        Math.abs(z) == size;



                if (!edge) {
                    continue;
                }



                total++;


                BlockPos below = pos.add(x, -1, z);



                if (world.getBlockState(below)
                        .getBlock()
                        .getMaterial()
                        .isSolid()) {


                    touching++;
                }
            }
        }



        return touching >= total * 0.75;
    }





    public static void generate(World world, BlockPos pos) {


        int size = 5;



        for (int y = 0; y <= 9; y++) {


            for (int x = -size + 1; x < size; x++) {


                for (int z = -size + 1; z < size; z++) {


                    world.setBlockState(
                            pos.add(x, y, z),
                            Blocks.air.getDefaultState()
                    );
                }
            }
        }





        for (int y = 0; y <= 8; y += 2) {


            for (int x = -size; x <= size; x++) {


                for (int z = -size; z <= size; z++) {


                    boolean edge =
                            Math.abs(x) == size ||
                            Math.abs(z) == size;



                    if (edge) {


                        world.setBlockState(
                                pos.add(x, y, z),
                                Blocks.cobblestone.getDefaultState()
                        );


                    } else {


                        world.setBlockState(
                                pos.add(x, y, z),
                                Blocks.air.getDefaultState()
                        );
                    }
                }
            }
        }





        world.setBlockState(
                pos,
                Blocks.gold_block.getDefaultState()
        );


        world.setBlockState(
                pos.up(),
                Blocks.redstone_torch.getDefaultState()
        );





        world.setBlockState(
                pos.up(8),
                Blocks.gold_block.getDefaultState()
        );


        world.setBlockState(
                pos.up(9),
                Blocks.redstone_torch.getDefaultState()
        );





        int[][] miniRing = {

                {0,1},
                {0,-1},
                {1,0},
                {-1,0},
                {1,1},
                {1,-1},
                {-1,1},
                {-1,-1}

        };





        for (int[] block : miniRing) {


            world.setBlockState(
                    pos.add(block[0],0,block[1]),
                    Blocks.cobblestone.getDefaultState()
            );
        }





        for (int[] block : miniRing) {


            world.setBlockState(
                    pos.add(block[0],8,block[1]),
                    Blocks.cobblestone.getDefaultState()
            );
        }
    }
}