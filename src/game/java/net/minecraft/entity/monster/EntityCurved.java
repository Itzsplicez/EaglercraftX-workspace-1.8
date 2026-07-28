package net.minecraft.entity.monster;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAICurved;
import net.minecraft.world.World;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;

public class EntityCurved extends EntityMob {
    private boolean hasLeftMessage = false;

    public EntityCurved(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.8F);
        this.experienceValue = 5;

        this.tasks.addTask(0, new EntityAICurved(this));

        if (!worldIn.isRemote) {
            worldIn.playSoundAtEntity(this, "custom.curved", 1.0F, 1.0F);
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.worldObj.isRemote) {
            boolean touchingHazard = false;

            if (this.isInWater() || this.isInsideOfMaterial(Material.lava)) {
                touchingHazard = true;
            } else {
                BlockPos pos = new BlockPos(this);
                if (this.worldObj.getBlockState(pos).getBlock() == Blocks.fire || this.worldObj.getBlockState(pos.down()).getBlock() == Blocks.fire) {
                    touchingHazard = true;
                }
            }

            if (touchingHazard) {
                if (!hasLeftMessage) {
                    MinecraftServer.getServer().getConfigurationManager().sendChatMsg(
                        new ChatComponentText("\u00A7eDyeXD412 left the game")
                    );
                    hasLeftMessage = true;
                }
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