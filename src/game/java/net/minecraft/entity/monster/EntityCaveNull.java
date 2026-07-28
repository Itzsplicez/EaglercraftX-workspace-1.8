package net.minecraft.entity.monster;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.Vec3;

public class EntityCaveNull extends EntityMob {
    private EntityPlayerMP targetPlayer;
    private boolean behaviorChosen = false;
    private boolean isTorchBehavior = false;
    private boolean hasTriggeredAction = false;
    private int doomTimer = 0;
    private boolean doomStarted = false;
    private ItemStack pickaxe;

    public EntityCaveNull(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.8F);
        this.isImmuneToFire = true;
        this.noClip = false;
        
        this.pickaxe = new ItemStack(Items.stone_pickaxe);
        if (this.pickaxe.getTagCompound() == null) {
            this.pickaxe.setTagCompound(new NBTTagCompound());
        }
        this.pickaxe.getTagCompound().setBoolean("Unbreakable", true);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(0.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(100.0D);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == DamageSource.outOfWorld) {
            return super.attackEntityFrom(source, amount);
        }
        return false;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    protected void collideWithEntity(net.minecraft.entity.Entity p_82167_1_) {
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (!this.worldObj.isRemote) {
            if (this.ticksExisted >= 1200) {
                this.setDead();
                return;
            }

            if (!this.behaviorChosen && this.ticksExisted > 5) {
                this.isTorchBehavior = this.rand.nextFloat() < 0.5F;
                this.behaviorChosen = true;
            }

            if (this.targetPlayer == null || this.targetPlayer.isDead) {
                this.targetPlayer = (EntityPlayerMP) this.worldObj.getClosestPlayerToEntity(this, 100.0D);
            }

            if (this.targetPlayer != null && !this.targetPlayer.isDead && !this.hasTriggeredAction) {
                double distanceSq = this.getDistanceSqToEntity(this.targetPlayer);

                if (distanceSq <= 400.0D) {
                    if (!this.doomStarted) {
                        if (this.isTorchBehavior) {
                            this.worldObj.playSoundAtEntity(this, "custom.nullflee", 1.0F, 1.0F);
                        } else {
                            this.worldObj.playSoundAtEntity(this.targetPlayer, "custom.nulljumpscare", 1.0F, 1.0F);
                        }
                        this.doomStarted = true;
                        this.doomTimer = 0;

                        Vec3 look = this.targetPlayer.getLookVec();
                        double tpX = this.targetPlayer.posX + look.xCoord * 3.0D;
                        double tpY = this.targetPlayer.posY;
                        double tpZ = this.targetPlayer.posZ + look.zCoord * 3.0D;
                        this.setLocationAndAngles(tpX, tpY, tpZ, this.targetPlayer.rotationYaw + 180.0F, 0.0F);
                        return;
                    }

                    this.motionX = 0.0D;
                    this.motionZ = 0.0D;
                    if (!this.onGround) {
                        this.motionY -= 0.08D;
                    } else {
                        this.motionY = 0.0D;
                    }

                    this.doomTimer++;
                    if (this.doomTimer >= 120) {
                        if (this.isTorchBehavior) {
                            BlockPos forwardPos = new BlockPos(this.posX, this.posY, this.posZ);
                            if (this.worldObj.isAirBlock(forwardPos) && this.worldObj.getBlockState(forwardPos.down()).getBlock() != Blocks.air) {
                                this.worldObj.setBlockState(forwardPos, Blocks.torch.getDefaultState());
                            }
                        } else {
                            this.targetPlayer.attackEntityFrom(DamageSource.outOfWorld, 1000.0F);
                        }

                        this.hasTriggeredAction = true;
                        this.setDead();
                    }
                    return;
                }

                BlockPos playerPos = new BlockPos(this.targetPlayer);
                BlockPos bestSpawnPos = null;
                double bestDistSq = Double.MAX_VALUE;

                for (int dx = -6; dx <= 6; dx++) {
                    for (int dy = -4; dy <= 4; dy++) {
                        for (int dz = -6; dz <= 6; dz++) {
                            BlockPos testPos = playerPos.add(dx, dy, dz);
                            double distSq = playerPos.distanceSq(testPos);
                            
                            if (Math.sqrt(distSq) >= 5.0D && distSq <= 225.0D) {
                                if (this.worldObj.getBlockState(testPos).getBlock().isOpaqueCube() || 
                                    this.worldObj.getBlockState(testPos.down()).getBlock().isOpaqueCube()) {
                                    if (distSq < bestDistSq) {
                                        bestDistSq = distSq;
                                        bestSpawnPos = testPos;
                                    }
                                }
                            }
                        }
                    }
                }

                if (bestSpawnPos != null && this.ticksExisted < 20) {
                    this.setPosition((double)bestSpawnPos.getX() + 0.5D, (double)bestSpawnPos.getY(), (double)bestSpawnPos.getZ() + 0.5D);
                }

                double d0 = this.targetPlayer.posX - this.posX;
                double d1 = this.targetPlayer.posY - this.posY;
                double d2 = this.targetPlayer.posZ - this.posZ;
                double dist = (double)Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);

                if (dist > 0.0D) {
                    this.motionX = (d0 / dist) * 0.3D;
                    this.motionZ = (d2 / dist) * 0.3D;
                    
                    if (this.isCollidedHorizontally || this.posY < this.targetPlayer.posY) {
                        this.motionY = (d1 / dist) * 0.3D;
                    } else if (!this.onGround) {
                        this.motionY -= 0.08D;
                    } else {
                        this.motionY = 0.0D;
                    }
                }

                float yaw = (float)(Math.atan2(d2, d0) * 180.0D / Math.PI) - 90.0F;
                float pitch = (float)(-(Math.atan2(d1, Math.sqrt(d0 * d0 + d2 * d2)) * 180.0D / Math.PI));
                this.rotationYaw = yaw;
                this.rotationPitch = pitch;
                this.rotationYawHead = yaw;
                this.renderYawOffset = yaw;

                if (this.ticksExisted % 5 == 0) {
                    BlockPos blockPos = new BlockPos(this.posX + this.getLookVec().xCoord, this.posY + (double)(this.getEyeHeight() * 0.5F), this.posZ + this.getLookVec().zCoord);
                    Block block = this.worldObj.getBlockState(blockPos).getBlock();
                    if (block != Blocks.air && block != Blocks.bedrock && block != Blocks.lava && block != Blocks.flowing_lava) {
                        this.worldObj.setBlockToAir(blockPos);
                        this.worldObj.playAuxSFX(2001, blockPos, Block.getIdFromBlock(block));
                    }
                    
                    BlockPos abovePos = blockPos.up();
                    Block blockAbove = this.worldObj.getBlockState(abovePos).getBlock();
                    if (blockAbove != Blocks.air && blockAbove != Blocks.bedrock && blockAbove != Blocks.lava && blockAbove != Blocks.flowing_lava) {
                        this.worldObj.setBlockToAir(abovePos);
                        this.worldObj.playAuxSFX(2001, abovePos, Block.getIdFromBlock(blockAbove));
                    }
                }
            }
        }
    }

    public ItemStack getHeldItem() {
        return this.pickaxe;
    }

    public boolean isAIEnabled() {
        return false;
    }

    protected String getLivingSound() { return null; }

    protected String getHurtSound() { return null; }

    protected String getDeathSound() { return null; }

    protected void playStepSound(BlockPos pos, Block blockIn) { }
}