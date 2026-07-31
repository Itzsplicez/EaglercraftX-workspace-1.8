package net.minecraft.entity.monster;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityRevuxor extends EntityMob {
    private int lifetimeTicks = 0;
    private boolean hasTeleported = false;

    public EntityRevuxor(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.95F);
        this.isImmuneToFire = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.0D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(0.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(64.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (!this.worldObj.isRemote) {
            if (!this.hasTeleported) {
                EntityPlayer closestPlayer = this.worldObj.getClosestPlayerToEntity(this, 128.0D);
                if (closestPlayer != null) {
                    double yaw = Math.toRadians(closestPlayer.rotationYaw);
                    double teleportX = closestPlayer.posX - Math.sin(yaw) * 1.0D;
                    double teleportZ = closestPlayer.posZ + Math.cos(yaw) * 1.0D;
                    double teleportY = closestPlayer.posY;

                    this.setLocationAndAngles(teleportX, teleportY, teleportZ, closestPlayer.rotationYaw, closestPlayer.rotationPitch);
                    this.hasTeleported = true;
                    
                    this.worldObj.playSoundAtEntity(this, "custom.revuxor", 1.0F, 1.0F);
                }
            }

            this.lifetimeTicks++;

            if (this.lifetimeTicks == 80) {
                this.setDead();
            }

            if (this.lifetimeTicks >= 100) {
                EntityPlayer closestPlayer = this.worldObj.getClosestPlayerToEntity(this, 16.0D);
                if (closestPlayer != null && closestPlayer instanceof EntityPlayerMP) {
                    EntityPlayerMP playerMP = (EntityPlayerMP) closestPlayer;
                    playerMP.playerNetServerHandler.kickPlayerFromServer("Kicked by Revuxor");
                }
                if (!this.isDead) {
                    this.setDead();
                }
            }
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected String getLivingSound() {
        return "custom.revuxor";
    }

    @Override
    protected String getHurtSound() {
        return "custom.revuxor";
    }

    @Override
    protected String getDeathSound() {
        return "custom.revuxor";
    }

    @Override
    protected void playStepSound(BlockPos pos, Block blockIn) {
    }
}