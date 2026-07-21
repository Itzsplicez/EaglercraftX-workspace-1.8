package net.minecraft.entity.monster;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAINullChase;
import net.minecraft.entity.ai.EntityAINullFly;
import net.minecraft.entity.ai.EntityAINullFollow;
import net.minecraft.world.World;
import net.minecraft.util.BlockPos;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;

public class EntityNull extends EntityMob {

    public EntityNull(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.8F);
        this.experienceValue = 5;

        int randomChance = this.rand.nextInt(3);

        if (randomChance == 0) {
            this.tasks.addTask(0, new EntityAINullFollow(this));
        } else if (randomChance == 1) {
            this.tasks.addTask(0, new EntityAINullFly(this));
        } else {
            this.tasks.addTask(0, new EntityAINullChase(this));
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.worldObj.isRemote) {
            if (this.isInWater() || this.isInsideOfMaterial(Material.lava)) {
                this.setDead();
                return;
            }
            BlockPos pos = new BlockPos(this);
            if (this.worldObj.getBlockState(pos).getBlock() == Blocks.fire || this.worldObj.getBlockState(pos.down()).getBlock() == Blocks.fire) {
                this.setDead();
                return;
            }
        }
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(200.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.23D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(50.0D);
    }

    @Override
    protected String getLivingSound() { return null; }

    @Override
    protected String getHurtSound() { return null; }

    @Override
    protected String getDeathSound() { return null; }

    @Override
    protected void playStepSound(net.minecraft.util.BlockPos pos, net.minecraft.block.Block blockIn) { }
}