package net.minecraft.entity.ai;

import net.minecraft.entity.monster.EntityNull;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;

public class EntityAINullChase extends EntityAIBase {

    private final EntityNull entity;
    private EntityPlayer targetPlayer;
    private int chaseTimer;
    private boolean soundPlayed;
    private int messageTicks;
    private int messageCount;
    private boolean isMessaging;

    public EntityAINullChase(EntityNull entity) {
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
        this.chaseTimer = 0;
        this.soundPlayed = false;
        this.messageTicks = 0;
        this.messageCount = 0;
        this.isMessaging = true;
    }

    @Override
    public void updateTask() {
        if (this.targetPlayer == null || !this.targetPlayer.isEntityAlive()) return;

        if (this.isMessaging) {
            this.entity.getNavigator().clearPathEntity();
            this.messageTicks++;
            if (this.messageTicks >= 20) {
                this.messageTicks = 0;
                MinecraftServer server = MinecraftServer.getServer();
                if (server != null && server.getConfigurationManager() != null) {
                    server.getConfigurationManager().sendChatMsg(new ChatComponentText("§cHERE I AM"));
                    server.getConfigurationManager().sendChatMsg(new ChatComponentText("§c§kVOIDNULLSILUETTANOMALY"));
                }
                this.messageCount++;
                if (this.messageCount >= 3) {
                    this.isMessaging = false;
                }
            }
            return;
        }

        if (!this.soundPlayed) {
            this.targetPlayer.worldObj.playSoundEffect(this.targetPlayer.posX, this.targetPlayer.posY, this.targetPlayer.posZ, "custom.nulljumpscare", 10.0F, 1.0F);
            this.soundPlayed = true;
        }

        this.entity.getLookHelper().setLookPositionWithEntity(this.targetPlayer, 30.0F, 30.0F);
        
        if (this.entity.getNavigator().noPath() || this.entity.ticksExisted % 10 == 0) {
            this.entity.getNavigator().tryMoveToEntityLiving(this.targetPlayer, 2.8D);
        }

        this.chaseTimer++;

        double distSq = this.entity.getDistanceSqToEntity(this.targetPlayer);

        if (distSq < 4.0D || this.chaseTimer >= 100) {
            this.targetPlayer.attackEntityFrom(DamageSource.generic, Float.MAX_VALUE);
            this.entity.setDead();
        }
    }

    @Override
    public boolean continueExecuting() {
        return this.targetPlayer != null && this.targetPlayer.isEntityAlive() && (this.isMessaging || this.chaseTimer < 100);
    }
}