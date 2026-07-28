package net.minecraft.entity.ai;

import net.minecraft.entity.monster.EntityNull;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.Vec3;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;

public class EntityAINullFollow extends EntityAIBase {
    private final EntityNull entity;
    private EntityPlayer targetPlayer;
    private int aliveTicks = 0;

    public EntityAINullFollow(EntityNull entity) {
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
        this.aliveTicks = 0;
        if (this.targetPlayer != null) {
            this.targetPlayer.worldObj.playSoundEffect(this.targetPlayer.posX, this.targetPlayer.posY, this.targetPlayer.posZ, "custom.nullsad", 1000.0F, 1.0F);
        }
    }

    @Override
    public void updateTask() {
        if (this.targetPlayer == null || !this.targetPlayer.isEntityAlive()) {
            this.entity.setDead();
            return;
        }

        if (this.entity.isInWater() || this.entity.isInsideOfMaterial(Material.lava)) {
            this.entity.setDead();
            return;
        }

        BlockPos pos = new BlockPos(this.entity);
        if (this.entity.worldObj.getBlockState(pos).getBlock() == Blocks.fire || this.entity.worldObj.getBlockState(pos.down()).getBlock() == Blocks.fire) {
            this.entity.setDead();
            return;
        }

        this.entity.extinguish();

        AxisAlignedBB checkBoundingBox = this.entity.getEntityBoundingBox().expand(1.0D, 1.0D, 1.0D);
        java.util.List<EntityArrow> arrows = this.entity.worldObj.getEntitiesWithinAABB(EntityArrow.class, checkBoundingBox);
        if (!arrows.isEmpty()) {
            for (EntityArrow arrow : arrows) {
                if (arrow.isEntityAlive()) {
                    arrow.setDead();
                    this.entity.setDead();
                    return;
                }
            }
        }

        this.aliveTicks++;

        double distSq = this.entity.getDistanceSqToEntity(this.targetPlayer);

        if (distSq > 2500.0D && this.aliveTicks > 600) {
            this.entity.setDead();
            return;
        }

        if (distSq < 64.0D || isLookingAt(this.targetPlayer)) {
            if (this.targetPlayer != null) {
                this.targetPlayer.worldObj.playSoundEffect(this.targetPlayer.posX, this.targetPlayer.posY, this.targetPlayer.posZ, "custom:nullsad", 1000.0F, 1.0F);
            }
            this.entity.setDead();
            return;
        }

        this.entity.getLookHelper().setLookPositionWithEntity(this.targetPlayer, 30.0F, 30.0F);

        if (distSq > 225.0D) {
            this.entity.getNavigator().tryMoveToEntityLiving(this.targetPlayer, 1.2D);
        } else {
            this.entity.getNavigator().clearPathEntity();
        }
    }

    private boolean isLookingAt(EntityPlayer player) {
        Vec3 look = player.getLook(1.0F).normalize();
        Vec3 vecToEntity = new Vec3(
            this.entity.posX - player.posX, 
            this.entity.getEntityBoundingBox().minY + (double)(this.entity.height / 2.0F) - (player.posY + (double)player.getEyeHeight()), 
            this.entity.posZ - player.posZ
        );
        
        double dist = vecToEntity.lengthVector();
        vecToEntity = vecToEntity.normalize();
        double dot = look.dotProduct(vecToEntity);
        return dot > 1.0D - 0.025D / dist && player.canEntityBeSeen(this.entity);
    }

    @Override
    public boolean continueExecuting() {
        return this.targetPlayer != null && this.targetPlayer.isEntityAlive() && this.entity.isEntityAlive();
    }
}