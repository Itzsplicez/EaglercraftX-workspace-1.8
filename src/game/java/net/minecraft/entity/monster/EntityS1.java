package net.minecraft.entity.monster;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

public class EntityS1 extends EntityMob {

    public EntityS1(World worldIn) {
        super(worldIn);
        this.noClip = true; 
        this.isImmuneToFire = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.05D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100.0D);
    }

    @Override
    public void onLivingUpdate() {
        this.noClip = true;
        
        if (this.ticksExisted >= 1200) {
            this.setDead();
            return;
        }

        if (!this.worldObj.isRemote) {
            EntityPlayer target = this.worldObj.getClosestPlayerToEntity(this, 100.0D);
            if (target != null) {
                double dx = target.posX - this.posX;
                double dy = target.posY - this.posY;
                double dz = target.posZ - this.posZ;
                double distance = (double)MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);

                if (distance > 0.5D) {
                    double speed = 0.27D; 
                    this.motionX = (dx / distance) * speed;
                    this.motionY = (dy / distance) * speed;
                    this.motionZ = (dz / distance) * speed;
                    
                    this.rotationYaw = (float)(Math.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
                } else {
                    this.motionX = 0.0D;
                    this.motionY = 0.0D;
                    this.motionZ = 0.0D;
                }
            } else {
                this.motionX = 0.0D;
                this.motionY = 0.0D;
                this.motionZ = 0.0D;
            }
        }

        AxisAlignedBB killBox = this.getEntityBoundingBox().expand(5.0D, 5.0D, 5.0D);
        List<Entity> nearbyEntities = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, killBox);
        
        for (Entity entity : nearbyEntities) {
            double distance = this.getDistanceToEntity(entity);
            
            if (distance <= 5.0D) {
                if (entity instanceof EntityLivingBase) {
                    float damage = 2.0F + this.rand.nextFloat() * 2.0F;
                    entity.attackEntityFrom(DamageSource.generic, damage);
                } else if (entity instanceof EntityItem) {
                    entity.setDead();
                }
            }
        }

        int blockX = MathHelper.floor_double(this.posX);
        int blockY = MathHelper.floor_double(this.posY) - 1;
        int blockZ = MathHelper.floor_double(this.posZ);

        for (int x = blockX - 3; x <= blockX + 2; x++) {
            for (int z = blockZ - 3; z <= blockZ + 2; z++) {
                BlockPos pos = new BlockPos(x, blockY, z);
                Block block = this.worldObj.getBlockState(pos).getBlock();
                
                if (block == Blocks.water || block == Blocks.flowing_water) {
                    this.worldObj.setBlockState(pos, Blocks.cobblestone.getDefaultState());
                }
            }
        }

        super.onLivingUpdate();
    }
    
    @Override
    public void moveEntity(double x, double y, double z) {
        this.noClip = true;
        super.moveEntity(x, y, z);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }
}