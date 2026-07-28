package net.minecraft.entity.monster;

import net.minecraft.block.*;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityCircuit extends EntityMob {
    private int spawnTimer = 100; 
    private int jutsucareTimer = 0;

    public EntityCircuit(World worldIn) {
        super(worldIn);
        this.isImmuneToFire = true;
        this.setSize(0.6F, 1.8F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (this.worldObj.isRemote) {
            return;
        }

        if (spawnTimer > 0) {
            spawnTimer--;
            this.motionX = 0;
            this.motionZ = 0;
            return;
        }

        jutsucareTimer++;
        if (jutsucareTimer >= 60) {
            jutsucareTimer = 0;
            this.worldObj.playSoundAtEntity(this, "custom.nulljumpscare", 1.0F, 1.0F);
        }

        // Look for player within 25x25 area, otherwise TP to closest one
        EntityPlayer target = this.worldObj.getClosestPlayerToEntity(this, 25.0D);
        if (target != null) {
            this.getNavigator().tryMoveToEntityLiving(target, 1.15D); // Slightly faster than player
            
            // Check if close enough to attack/kill the player
            if (this.getDistanceSqToEntity(target) <= 2.0D && target.isEntityAlive()) {
                target.attackEntityFrom(net.minecraft.util.DamageSource.causeMobDamage(this), (float)this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
                if (target.getHealth() <= 0.0F) {
                    this.setDead();
                }
            }
        } else {
            EntityPlayer globalTarget = this.worldObj.getClosestPlayerToEntity(this, 150.0D);
            if (globalTarget != null) {
                this.setPosition(globalTarget.posX, globalTarget.posY, globalTarget.posZ);
            }
        }

        performEnvironmentActions();
    }

    private void performEnvironmentActions() {
        int minX = (int)Math.floor(this.posX - 0.5D);
        int minY = (int)Math.floor(this.posY);
        int minZ = (int)Math.floor(this.posZ - 0.5D);

        for (int x = minX; x <= minX; x++) {
            for (int y = minY; y <= minY + 1; y++) {
                for (int z = minZ; z <= minZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    Block block = this.worldObj.getBlockState(pos).getBlock();

                    if (block == Blocks.air) continue;

                    if (block == Blocks.water || block == Blocks.flowing_water) {
                        this.worldObj.setBlockState(pos, Blocks.cobblestone.getDefaultState());
                        continue;
                    }

                    if (block == Blocks.lava || block == Blocks.flowing_lava) {
                        this.worldObj.setBlockState(pos, Blocks.cobblestone.getDefaultState());
                        continue;
                    }

                    if (block != Blocks.grass && block != Blocks.stone && 
                        block != Blocks.dirt && block != Blocks.sand && 
                        block != Blocks.cobblestone) {
                        this.worldObj.setBlockToAir(pos);
                    }
                }
            }
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.ticksExisted == 1 && !this.worldObj.isRemote) {
            this.worldObj.playSoundAtEntity(this, "mob.circuit.spawn", 1.0F, 1.0F);
        }
    }
}