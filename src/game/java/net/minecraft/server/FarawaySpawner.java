package net.minecraft.server;

import net.minecraft.entity.monster.EntityFaraway;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.WorldServer;

public class FarawaySpawner {
    private int tickCounter = 0;

    public void onServerTick(MinecraftServer server) {
        this.tickCounter++;
        
        if (this.tickCounter >= 1200) {
            this.tickCounter = 0;
            
            for (WorldServer world : server.worldServers) {
                if (world.provider.getDimensionId() == 0) {
                    for (Object obj : world.playerEntities) {
                        if (obj instanceof EntityPlayerMP) {
                            EntityPlayerMP player = (EntityPlayerMP) obj;
                            
                            if (player.posY > 60.0D && world.rand.nextFloat() < 0.2F) {
                                double distance = 40.0D + (world.rand.nextDouble() * 10.0D);
                                double angle = world.rand.nextDouble() * Math.PI * 2.0D;
                                
                                double spawnX = player.posX + Math.cos(angle) * distance;
                                double spawnZ = player.posZ + Math.sin(angle) * distance;
                                
                                int groundY = world.getTopSolidOrLiquidBlock(new BlockPos(spawnX, 0, spawnZ)).getY();
                                
                                if (groundY > 60) {
                                    BlockPos groundPos = new BlockPos(spawnX, groundY - 1, spawnZ);
                                    BlockPos feetPos = new BlockPos(spawnX, groundY, spawnZ);
                                    BlockPos headPos = new BlockPos(spawnX, groundY + 1, spawnZ);
                                    
                                    boolean isValidGround = world.getBlockState(groundPos).getBlock() == Blocks.stone || 
                                                            world.getBlockState(groundPos).getBlock() == Blocks.dirt || 
                                                            world.getBlockState(groundPos).getBlock() == Blocks.grass;
                                                            
                                    boolean hasSpace = world.isAirBlock(feetPos) && world.isAirBlock(headPos);
                                    
                                    if (isValidGround && hasSpace) {
                                        EntityFaraway faraway = new EntityFaraway(world);
                                        faraway.setLocationAndAngles(spawnX, (double)groundY, spawnZ, player.rotationYaw, 0.0F);
                                        world.spawnEntityInWorld(faraway);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}