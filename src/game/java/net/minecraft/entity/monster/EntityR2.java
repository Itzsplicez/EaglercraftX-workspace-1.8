package net.minecraft.entity.monster;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityR2 extends EntityMob {
    private int lifespanTimer = 0;

    public EntityR2(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.95F);
        this.isImmuneToFire = true;

        this.tasks.addTask(1, new EntityAIAttackOnCollide(this, 1.2D, true));
        this.tasks.addTask(2, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 60.0F));
        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(13.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(40.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (!this.worldObj.isRemote) {
            this.lifespanTimer++;

            if (this.lifespanTimer >= 800) {
                this.setDead();
            }

            if (this.lifespanTimer == 1) {
                EntityPlayer closestPlayer = this.worldObj.getClosestPlayerToEntity(this, 40.0D);

                if (closestPlayer != null) {
                    this.worldObj.playSoundEffect(
                        closestPlayer.posX,
                        closestPlayer.posY,
                        closestPlayer.posZ,
                        "custom.nullsad",
                        1.0F,
                        1.0F
                    );
                } else {
                    this.worldObj.playSoundEffect(
                        this.posX,
                        this.posY,
                        this.posZ,
                        "custom.nullsad",
                        1.0F,
                        1.0F
                    );
                }
            }

            if (this.rand.nextInt(1200) == 0) {
                long currentWorldTime = this.worldObj.getWorldTime();
                long timeOfDay = currentWorldTime % 24000L;
                this.worldObj.setWorldTime(currentWorldTime + (18000L - timeOfDay));
            }

            if (this.rand.nextInt(600) == 0) {
                EntityPlayer targetPlayer = this.worldObj.getClosestPlayerToEntity(this, 40.0D);

                if (targetPlayer != null) {
                    net.minecraft.entity.effect.EntityLightningBolt lightning =
                        new net.minecraft.entity.effect.EntityLightningBolt(
                            this.worldObj,
                            targetPlayer.posX,
                            targetPlayer.posY,
                            targetPlayer.posZ
                        );

                    this.worldObj.addWeatherEffect(lightning);
                }
            }

            this.breakBlocksInPath();
        }
    }

    private void breakBlocksInPath() {
        int minX = MathHelper.floor_double(this.getEntityBoundingBox().minX - 0.2D);
        int maxX = MathHelper.floor_double(this.getEntityBoundingBox().maxX + 0.2D);
        int minY = MathHelper.floor_double(this.getEntityBoundingBox().minY);
        int maxY = MathHelper.floor_double(this.getEntityBoundingBox().maxY);
        int minZ = MathHelper.floor_double(this.getEntityBoundingBox().minZ - 0.2D);
        int maxZ = MathHelper.floor_double(this.getEntityBoundingBox().maxZ + 0.2D);

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    Block block = this.worldObj.getBlockState(pos).getBlock();

                    if (block == null || block == Blocks.air) {
                        continue;
                    }

                    if (block == Blocks.water ||
                        block == Blocks.flowing_water ||
                        block == Blocks.lava ||
                        block == Blocks.flowing_lava) {
                        continue;
                    }

                    if (block == Blocks.stone ||
                        block == Blocks.dirt ||
                        block == Blocks.grass ||
                        block == Blocks.sand) {
                        continue;
                    }

                    this.worldObj.destroyBlock(pos, true);
                }
            }
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        return entityIn.attackEntityFrom(DamageSource.generic, 13.0F);
    }

    @Override
    protected String getLivingSound() {
        return null;
    }

    @Override
    protected String getHurtSound() {
        return null;
    }

    @Override
    protected String getDeathSound() {
        return null;
    }

    @Override
    protected void playStepSound(BlockPos pos, Block blockIn) {
    }
}