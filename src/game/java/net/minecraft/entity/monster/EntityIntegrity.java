package net.minecraft.entity.monster;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class EntityIntegrity extends EntityMob {
    private int spawnTimer = 40; 
    private int jutsucareTimer = 0;
    private int lifetimeTimer = 0; // Tracks the 1-minute (1200 ticks) lifetime
    
    private static final int DAYA_DIMENSION_ID = 4;

    private static int worldATimer = 0;
    private static boolean isWaitingInWorldA = false;
    private static int originalDim = 0;
    private static double origX = 0;
    private static double origY = 0;
    private static double origZ = 0;

    public EntityIntegrity(World worldIn) {
        super(worldIn);
        this.isImmuneToFire = true;
        this.setSize(0.6F, 1.8F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.18D); // Slower than normal player speed (~0.2D-0.215D)
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100.0D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(2.0D); // 2.0 = 1 heart of raw damage per hit
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(50.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (this.worldObj.isRemote) {
            return;
        }

        // Despawn after 1 minute (1200 ticks) of existing
        lifetimeTimer++;
        if (lifetimeTimer >= 1200) {
            this.setDead();
            return;
        }

        if (spawnTimer > 0) {
            spawnTimer--;
            this.motionX = 0;
            this.motionZ = 0;
            return;
        }

        jutsucareTimer++;
        if (jutsucareTimer >= 100) {
            jutsucareTimer = 0;
            this.worldObj.playSoundAtEntity(this, "custom.nulljumpscare", 1.0F, 1.0F);
        }

        EntityPlayerMP target = (EntityPlayerMP) this.worldObj.getClosestPlayerToEntity(this, 50.0D);
        if (target != null) {
            double distanceSq = this.getDistanceSqToEntity(target);

            if (distanceSq <= 16.0D && target.isEntityAlive()) {
                attackAndCrashIfDead(target);
            } else {
                this.getNavigator().tryMoveToEntityLiving(target, 1.0D);
            }
        } else {
            EntityPlayer globalTarget = this.worldObj.getClosestPlayerToEntity(this, 150.0D);
            if (globalTarget != null) {
                this.setPosition(globalTarget.posX, globalTarget.posY, globalTarget.posZ);
            }
        }

        performEnvironmentActions();
        performWaterBridging();
    }

    private void attackAndCrashIfDead(EntityPlayerMP player) {
        if (this.isDead) return;

        // Deal normal mob attack damage (respects armor reductions, does 1 heart base before armor)
        boolean damaged = player.attackEntityFrom(DamageSource.causeMobDamage(this), (float)this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());

        if (damaged) {
            player.addPotionEffect(new PotionEffect(Potion.blindness.id, 40, 0));
            player.worldObj.playSoundAtEntity(player, "custom.madness", 1.0F, 1.0F);
        }

        // If the player's health drops to 0 or below from the hit, trigger the crash sequence and guarantee entity removal
        if (player.getHealth() <= 0.0F || !player.isEntityAlive()) {
            player.setLastAttacker(null);
            player.setRevengeTarget(null);

            // Forcefully travel to the non-existent dimension to crash the game immediately upon death
            player.travelToDimension(DAYA_DIMENSION_ID);
            
            // Explicitly kill and remove EntityIntegrity right away
            this.setDead();
            this.setHealth(0.0F);
        }
    }

    public static void updateWorldATracker(MinecraftServer server) {
        // Left intact to prevent breaking references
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

                    if (block == Blocks.lava || block == Blocks.flowing_lava) {
                        this.worldObj.setBlockState(pos, Blocks.cobblestone.getDefaultState());
                        continue;
                    }

                    if (block != Blocks.grass && block != Blocks.stone && 
                        block != Blocks.dirt && block != Blocks.sand && 
                        block != Blocks.cobblestone && block.getMaterial() != Material.water) {
                        this.worldObj.setBlockToAir(pos);
                    }
                }
            }
        }
    }

    private void performWaterBridging() {
        int centerX = (int) Math.floor(this.posX);
        int centerY = (int) Math.floor(this.posY);
        int centerZ = (int) Math.floor(this.posZ);

        boolean waterNearby = false;

        for (int x = -3; x <= 3; x++) {
            for (int y = -3; y <= 3; y++) {
                for (int z = -3; z <= 3; z++) {
                    BlockPos checkPos = new BlockPos(centerX + x, centerY + y, centerZ + z);
                    if (this.worldObj.getBlockState(checkPos).getBlock().getMaterial() == Material.water) {
                        waterNearby = true;
                        break;
                    }
                }
                if (waterNearby) break;
            }
            if (waterNearby) break;
        }

        if (waterNearby) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    for (int y = 2; y >= -3; y--) {
                        BlockPos pos = new BlockPos(centerX + x, centerY + y, centerZ + z);
                        Block block = this.worldObj.getBlockState(pos).getBlock();
                        
                        if (block.getMaterial() == Material.water) {
                            this.worldObj.setBlockState(pos, Blocks.cobblestone.getDefaultState(), 2);
                        }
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