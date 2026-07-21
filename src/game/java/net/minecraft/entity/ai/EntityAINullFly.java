package net.minecraft.entity.ai;

import net.minecraft.entity.monster.EntityNull;
import net.minecraft.entity.player.EntityPlayer;

public class EntityAINullFly extends EntityAIBase {
    private final EntityNull entity;
    private EntityPlayer targetPlayer;
    private int state = 0;
    private int timer = 0;
    private boolean playedSound = false;

    public EntityAINullFly(EntityNull entity) {
        this.entity = entity;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        this.targetPlayer = this.entity.worldObj.getClosestPlayerToEntity(this.entity, 50.0D);
        return this.targetPlayer != null;
    }

    @Override
    public void startExecuting() {
        this.state = 0;
        this.timer = 0;
        this.playedSound = false;
        
        // Disable gravity/no clip during execution so it can move through blocks freely
        this.entity.noClip = true;
        this.entity.isAirBorne = true;

        if (this.targetPlayer != null) {
            double angle = Math.toRadians(this.targetPlayer.rotationYaw);
            double x = this.targetPlayer.posX - Math.sin(angle) * 3.0D;
            double z = this.targetPlayer.posZ + Math.cos(angle) * 3.0D;
            this.entity.setPositionAndUpdate(x, this.targetPlayer.posY, z);
        }
    }

    @Override
    public void updateTask() {
        if (this.targetPlayer == null || !this.targetPlayer.isEntityAlive()) {
            this.entity.noClip = false;
            this.entity.setDead();
            return;
        }

        this.entity.noClip = true;
        this.entity.fallDistance = 0.0F;

        this.entity.getLookHelper().setLookPositionWithEntity(this.targetPlayer, 10.0F, 10.0F);
        this.entity.motionX = 0;
        this.entity.motionZ = 0;

        if (this.state == 0) {
            if (!playedSound) {
                if (this.targetPlayer != null) {
                    this.targetPlayer.worldObj.playSoundEffect(this.targetPlayer.posX, this.targetPlayer.posY, this.targetPlayer.posZ, "custom:nullflee", 1.0F, 1.0F);
                }
                this.playedSound = true;
            }
            this.timer++;
            if (this.timer > 40) {
                this.state = 1;
                this.timer = 0;
            }
        } else if (this.state == 1) {
            this.entity.motionY = 0.1D;
            this.timer++;
            if (this.timer > 60) {
                this.entity.noClip = false;
                this.entity.setDead();
            }
        }
    }

    @Override
    public boolean continueExecuting() {
        return this.state < 2 && this.targetPlayer != null && this.targetPlayer.isEntityAlive();
    }
}