package net.minecraft.entity.monster;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityHetzer extends EntityMob {
    private boolean hasTriggeredLookReaction = false;

    public EntityHetzer(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.95F);
        this.isImmuneToFire = true;
        this.noClip = true;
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
    public boolean getCanSpawnHere() {
        return true;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (!this.worldObj.isRemote) {
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
            this.fallDistance = 0.0F;

            if (this.ticksExisted >= 1200 && !this.hasTriggeredLookReaction) {
                this.setDead();
                return;
            }

            if (!this.hasTriggeredLookReaction) {
                for (Object obj : this.worldObj.playerEntities) {
                    EntityPlayer player = (EntityPlayer) obj;
                    if (this.isPlayerLookingAtMe(player)) {
                        this.triggerLookReaction(player);
                        break;
                    }
                }
            }
        }
    }

    private boolean isPlayerLookingAtMe(EntityPlayer player) {
        Vec3 playerLook = player.getLook(1.0F).normalize();
        
        Vec3 playerToEntity = new Vec3(
            this.posX - player.posX,
            (this.posY + (double)(this.height / 2.0F)) - (player.posY + (double)player.getEyeHeight()),
            this.posZ - player.posZ
        ).normalize();

        double dot = playerLook.dotProduct(playerToEntity);

        return dot > 0.65D;
    }

    private void triggerLookReaction(EntityPlayer player) {
        this.hasTriggeredLookReaction = true;

        this.worldObj.playSoundEffect(
            this.posX,
            this.posY,
            this.posZ,
            "custom.sunflower",
            1.0F,
            1.0F
        );

        player.addPotionEffect(new PotionEffect(Potion.blindness.id, 20, 0));

        this.setDead();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    public boolean isAIEnabled() {
        return false;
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
    protected void playStepSound(BlockPos pos, net.minecraft.block.Block blockIn) {
    }
}