package net.minecraft.entity.monster;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class EntityFaraway extends EntityMob {
    private boolean hasBroadcastedSpawn = false;
    private EntityPlayer targetPlayer;
    private boolean isFloating = false;

    public EntityFaraway(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.8F);
        this.noClip = false;
        this.isImmuneToFire = false;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.maxHealth).setBaseValue(20.0D);
        this.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.movementSpeed).setBaseValue(0.0D);
        this.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.attackDamage).setBaseValue(0.0D);
    }

    @Override
    public boolean getCanSpawnHere() {
        return true;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        
        if (!this.worldObj.isRemote) {
            if (this.ticksExisted == 1) {
                this.isFloating = this.rand.nextFloat() < 0.3F;
            }

            if (this.ticksExisted >= 1200) {
                ChatComponentText chatmessage = new ChatComponentText("Faraway left the game");
                chatmessage.getChatStyle().setColor(EnumChatFormatting.YELLOW);
                MinecraftServer.getServer().getConfigurationManager().sendChatMsg(chatmessage);
                this.setDead();
                return;
            }

            if (this.isInWater() || this.isBurning()) {
                ChatComponentText chatmessage = new ChatComponentText("Faraway left the game");
                chatmessage.getChatStyle().setColor(EnumChatFormatting.YELLOW);
                MinecraftServer.getServer().getConfigurationManager().sendChatMsg(chatmessage);
                this.setDead();
                return;
            }

            if (!this.hasBroadcastedSpawn && this.ticksExisted >= 1) {
                ChatComponentText chatmessage = new ChatComponentText("Faraway joined the game");
                chatmessage.getChatStyle().setColor(EnumChatFormatting.YELLOW);
                MinecraftServer.getServer().getConfigurationManager().sendChatMsg(chatmessage);
                this.hasBroadcastedSpawn = true;
            }

            if (this.targetPlayer == null || this.targetPlayer.isDead) {
                this.targetPlayer = this.worldObj.getClosestPlayerToEntity(this, 100.0D);
            }

            if (this.targetPlayer != null && !this.targetPlayer.isDead) {
                double distanceSq = this.getDistanceSqToEntity(this.targetPlayer);
                
                if (distanceSq <= 400.0D) {
                    ChatComponentText chatmessage = new ChatComponentText("Faraway left the game");
                    chatmessage.getChatStyle().setColor(EnumChatFormatting.YELLOW);
                    MinecraftServer.getServer().getConfigurationManager().sendChatMsg(chatmessage);
                    this.setDead();
                    return;
                }

                if (this.isFloating) {
                    double targetYPos = this.targetPlayer.posY + 10.0D;
                    this.motionX = 0.0D;
                    this.motionY = (targetYPos - this.posY) * 0.1D;
                    this.motionZ = 0.0D;
                } else {
                    this.motionX = 0.0D;
                    this.motionZ = 0.0D;
                }

                double dEntityToPlayerX = this.targetPlayer.posX - this.posX;
                double dEntityToPlayerY = (this.targetPlayer.posY + (double)this.targetPlayer.getEyeHeight()) - (this.posY + (double)this.getEyeHeight());
                double dEntityToPlayerZ = this.targetPlayer.posZ - this.posZ;
                double dEntityToPlayerDist = (double)Math.sqrt(dEntityToPlayerX * dEntityToPlayerX + dEntityToPlayerZ * dEntityToPlayerZ);
                
                float farawayYaw = (float)(Math.atan2(dEntityToPlayerZ, dEntityToPlayerX) * 180.0D / Math.PI) - 90.0F;
                float farawayPitch = (float)(-(Math.atan2(dEntityToPlayerY, dEntityToPlayerDist) * 180.0D / Math.PI));
                this.rotationYaw = farawayYaw;
                this.rotationPitch = farawayPitch;
                this.rotationYawHead = farawayYaw;
                this.renderYawOffset = farawayYaw;

                double d0 = this.posX - this.targetPlayer.posX;
                double d1 = (this.posY + (double)this.getEyeHeight()) - (this.targetPlayer.posY + (double)this.targetPlayer.getEyeHeight());
                double d2 = this.posZ - this.targetPlayer.posZ;
                double d3 = (double)Math.sqrt(d0 * d0 + d2 * d2);
                
                float playerYaw = (float)(Math.atan2(d2, d0) * 180.0D / Math.PI) + 90.0F;
                float playerPitch = (float)(-(Math.atan2(d1, d3) * 180.0D / Math.PI));

                this.targetPlayer.rotationYaw = playerYaw;
                this.targetPlayer.rotationPitch = playerPitch;
                this.targetPlayer.prevRotationYaw = playerYaw;
                this.targetPlayer.prevRotationPitch = playerPitch;
            } else {
                this.motionX = 0.0D;
                this.motionZ = 0.0D;
            }
        }
    }

    public boolean isAIEnabled() {
        return false;
    }

    @Override
    public void fall(float distance, float damageMultiplier) {
    }

    @Override
    protected Item getDropItem() {
        return null;
    }

    @Override
    protected void dropFewItems(boolean p_70628_1_, int p_70628_2_) {
    }
}