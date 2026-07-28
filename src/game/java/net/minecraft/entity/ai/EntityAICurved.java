package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCurved;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;

public class EntityAICurved extends EntityAIBase {
    private final EntityCurved curved;
    private int standStillTicks = 0;
    private boolean hasSpawnedMessage = false;

    public EntityAICurved(EntityCurved curvedIn) {
        this.curved = curvedIn;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        return this.curved.posY > 60.0D;
    }

    @Override
    public void startExecuting() {
        if (!this.curved.worldObj.isRemote && !hasSpawnedMessage) {
            MinecraftServer.getServer().getConfigurationManager().sendChatMsg(
                new ChatComponentText("\u00A7eDyeXD412 joined the game")
            );
            hasSpawnedMessage = true;

            EntityPlayer closestPlayer = this.curved.worldObj.getClosestPlayerToEntity(this.curved, 70.0D);
            if (closestPlayer != null) {
                double dx = this.curved.posX - closestPlayer.posX;
                double dz = this.curved.posZ - closestPlayer.posZ;
                double angle = Math.atan2(dz, dx);

                double targetX = closestPlayer.posX + Math.cos(angle) * 40.0D;
                double targetZ = closestPlayer.posZ + Math.sin(angle) * 40.0D;
                double targetY = closestPlayer.posY;

                this.curved.setLocationAndAngles(targetX, targetY, targetZ, this.curved.rotationYaw, this.curved.rotationPitch);
            }
        }
    }

    @Override
    public void updateTask() {
        if (this.curved.worldObj.isRemote) {
            return;
        }

        EntityPlayer player = this.curved.worldObj.getClosestPlayerToEntity(this.curved, 70.0D);

        if (player == null || this.curved.getNavigator().noPath()) {
            this.standStillTicks++;
            if (this.standStillTicks > 1200) { 
                MinecraftServer.getServer().getConfigurationManager().sendChatMsg(
                    new ChatComponentText("\u00A7eDyeXD412 left the game")
                );
                this.curved.setDead();
                return;
            }
        } else {
            this.standStillTicks = 0;
        }

        if (player != null) {
            double distance = this.curved.getDistanceSqToEntity(player);

            if (distance <= 225.0D) {
                this.curved.getLookHelper().setLookPositionWithEntity(player, 30.0F, 30.0F);

                this.curved.getNavigator().tryMoveToEntityLiving(player, 2.5D); 
                
                if (this.curved.getNavigator().noPath() || this.isBlockedInActualWay(player)) {
                    this.destroyBlocksInPath();
                }

                if (distance <= 4.0D) {
                    player.attackEntityFrom(DamageSource.generic, Float.MAX_VALUE);
                    MinecraftServer.getServer().getConfigurationManager().sendChatMsg(
                        new ChatComponentText("\u00A7eDyeXD412 left the game")
                    );
                    this.curved.setDead();
                    return;
                }
            } else {
                this.curved.getNavigator().clearPathEntity();
            }
        }
    }

    private boolean isBlockedInActualWay(EntityPlayer player) {
        Vec3 entityPos = new Vec3(this.curved.posX, this.curved.posY + (double)this.curved.getEyeHeight(), this.curved.posZ);
        Vec3 playerPos = new Vec3(player.posX, player.posY + (double)player.getEyeHeight(), player.posZ);
        
        BlockPos forwardPos = new BlockPos(
            this.curved.posX + (this.curved.getLook(1.0F).xCoord * 1.1D),
            this.curved.posY,
            this.curved.posZ + (this.curved.getLook(1.0F).zCoord * 1.1D)
        );
        
        BlockPos blockAboveForward = forwardPos.up();
        
        boolean isSolidAhead = this.curved.worldObj.getBlockState(forwardPos).getBlock() != net.minecraft.init.Blocks.air;
        boolean isSolidAbove = this.curved.worldObj.getBlockState(blockAboveForward).getBlock() != net.minecraft.init.Blocks.air;
        
        return isSolidAhead && isSolidAbove;
    }

    private void destroyBlocksInPath() {
        double minX = this.curved.posX - 0.8D;
        double minY = this.curved.posY;
        double minZ = this.curved.posZ - 0.8D;
        double maxX = this.curved.posX + 0.8D;
        double maxY = this.curved.posY + 1.8D;
        double maxZ = this.curved.posZ + 0.8D;

        for (int x = (int)Math.floor(minX); x <= (int)Math.ceil(maxX); x++) {
            for (int y = (int)Math.floor(minY); y <= (int)Math.ceil(maxY); y++) {
                for (int z = (int)Math.floor(minZ); z <= (int)Math.ceil(maxZ); z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (this.curved.worldObj.getBlockState(pos).getBlock() != net.minecraft.init.Blocks.air) {
                        this.curved.worldObj.destroyBlock(pos, true);
                    }
                }
            }
        }
    }
}