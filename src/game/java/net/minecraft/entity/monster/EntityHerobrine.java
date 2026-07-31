package net.minecraft.entity.monster;

import net.minecraft.block.Block;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityHerobrine extends EntityMob {
    private int lifetimeTicks = 0;

    public EntityHerobrine(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.95F);
        this.isImmuneToFire = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(64.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (!this.worldObj.isRemote) {
            this.lifetimeTicks++;

            if (this.lifetimeTicks >= 1200) {
                this.setDead();
                return;
            }

            EntityPlayer closestPlayer = this.worldObj.getClosestPlayerToEntity(this, 128.0D);

            if (closestPlayer != null) {
                this.getLookHelper().setLookPositionWithEntity(closestPlayer, 30.0F, 30.0F);

                double distanceSq = this.getDistanceSqToEntity(closestPlayer);
                if (distanceSq <= 400.0D) {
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
    protected void playStepSound(BlockPos pos, Block blockIn) {
    }
}