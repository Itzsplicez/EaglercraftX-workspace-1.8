package net.minecraft.entity.monster;

import net.minecraft.block.Block;
import net.minecraft.server.MinecraftServer;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class EntityNotexture extends EntityMob {
    
    private static int worldATimer = 0;
    private static boolean isWaitingInWorldA = false;
    private static int originalDim = 0;
    private static double origX = 0;
    private static double origY = 0;
    private static double origZ = 0;

    public EntityNotexture(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.95F);
        this.isImmuneToFire = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.15D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(0.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(50.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (!this.worldObj.isRemote) {
            EntityPlayerMP closestPlayer = (EntityPlayerMP) this.worldObj.getClosestPlayerToEntity(this, 50.0D);

            if (closestPlayer != null) {
                double distance = this.getDistanceSqToEntity(closestPlayer);

                if (distance <= 100.0D) {
                    triggerDespawnAndTeleport(closestPlayer);
                } else {
                    this.getNavigator().tryMoveToEntityLiving(closestPlayer, 1.0D);
                }
            }
        }
    }

    private void triggerDespawnAndTeleport(EntityPlayerMP player) {
        if (this.isDead) return;

        MinecraftServer server = MinecraftServer.getServer();
        if (server != null) {
            WorldServer targetWorld = server.worldServerForDimension(5);
            if (targetWorld == null) {
                return; // Prevents crash if dimension 5 isn't initialized yet
            }
        }

        player.addPotionEffect(new PotionEffect(Potion.blindness.id, 60, 0));
        player.worldObj.playSoundAtEntity(player, "custom.madness", 1.0F, 1.0F);

        originalDim = player.dimension;
        origX = player.posX;
        origY = player.posY;
        origZ = player.posZ;

        player.travelToDimension(5);
        isWaitingInWorldA = true;
        worldATimer = 0;

        this.setDead();
    }

    public static void updateWorldATracker(MinecraftServer server) {
        if (isWaitingInWorldA && server != null) {
            worldATimer++;
            if (worldATimer >= 2400) {
                isWaitingInWorldA = false;
                worldATimer = 0;

                for (Object obj : server.getConfigurationManager().func_181057_v()) {
                    EntityPlayerMP player = (EntityPlayerMP) obj;
                    if (player.dimension == 5) {
                        player.travelToDimension(originalDim);
                        player.setPositionAndUpdate(origX, origY, origZ);
                    }
                }
            }
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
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
    protected void playStepSound(BlockPos pos, Block blockIn) {
    }
}