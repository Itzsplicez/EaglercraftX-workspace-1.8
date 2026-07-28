package net.minecraft.entity.monster;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityHetzer extends EntityMob {
    private int lifespanTimer = 0;
    private boolean hasTriggeredLookReaction = false;
    private int lookReactionTimer = 0;
    private boolean lookTriggeredState = false;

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
    public void onLivingUpdate() {
        super.onLivingUpdate();

        this.motionX = 0.0D;
        this.motionY = 0.0D;
        this.motionZ = 0.0D;
        this.fallDistance = 0.0F;

        if (!this.worldObj.isRemote) {
            this.lifespanTimer++;

            if (this.lifespanTimer >= 1200 && !this.hasTriggeredLookReaction) {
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
        Vec3 vector3d = player.getLook(1.0F).normalize();
        Vec3 vector3d1 = new Vec3(
            this.posX - player.posX,
            this.getEntityBoundingBox().minY + (double)(this.height / 2.0F) - (player.posY + (double)player.getEyeHeight()),
            this.posZ - player.posZ
        );
        double d0 = vector3d1.lengthVector();
        vector3d1 = vector3d1.normalize();
        double d1 = vector3d.dotProduct(vector3d1);
        return d1 > 0.85D && player.canEntityBeSeen(this);
    }

    private void triggerLookReaction(EntityPlayer player) {
        this.hasTriggeredLookReaction = true;
        this.lookTriggeredState = true;

        this.worldObj.playSoundEffect(
            this.posX,
            this.posY,
            this.posZ,
            "custom.sunflower",
            1.0F,
            1.0F
        );

        player.addPotionEffect(new PotionEffect(Potion.blindness.id, 20, 0));
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (!this.worldObj.isRemote) {
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;

            if (!this.hasTriggeredLookReaction) {
                this.lifespanTimer++;
                if (this.lifespanTimer >= 1200) {
                    this.setDead();
                    return;
                }

                for (Object obj : this.worldObj.playerEntities) {
                    EntityPlayer player = (EntityPlayer) obj;
                    if (this.isPlayerLookingAtMe(player)) {
                        this.triggerLookReaction(player);
                        break;
                    }
                }
            } else if (this.lookTriggeredState) {
                this.lookReactionTimer++;

                if (this.lookReactionTimer >= 1000) {
                    long currentWorldTime = this.worldObj.getWorldTime();
                    long timeOfDay = currentWorldTime % 24000L;
                    this.worldObj.setWorldTime(currentWorldTime + (18000L - timeOfDay));

                    EntityPlayer closestPlayer = this.worldObj.getClosestPlayerToEntity(this, 64.0D);
                    if (closestPlayer != null) {
                        this.summonCircuitNear(closestPlayer);
                    }

                    this.setDead();
                }
            }
        }
    }

    private void summonCircuitNear(EntityPlayer player) {
        boolean spawned = false;
        int attempts = 0;

        while (!spawned && attempts < 50) {
            attempts++;
            double angle = this.rand.nextDouble() * Math.PI * 2.0D;
            double distance = 25.0D + this.rand.nextDouble() * 10.0D;

            int targetX = MathHelper.floor_double(player.posX + Math.cos(angle) * distance);
            int targetZ = MathHelper.floor_double(player.posZ + Math.sin(angle) * distance);
            int targetY = MathHelper.floor_double(player.posY);

            for (int yOffset = -5; yOffset <= 5; yOffset++) {
                BlockPos checkPos = new BlockPos(targetX, targetY + yOffset, targetZ);
                IBlockState state = this.worldObj.getBlockState(checkPos);
                Block block = state.getBlock();

                if (block != null && block != Blocks.air && 
                    block != Blocks.water && block != Blocks.flowing_water &&
                    block != Blocks.lava && block != Blocks.flowing_lava &&
                    block != Blocks.fire && block != Blocks.tallgrass && block != Blocks.double_plant) {
                    
                    BlockPos above1 = checkPos.up();
                    BlockPos above2 = checkPos.up(2);
                    if (this.worldObj.getBlockState(above1).getBlock() == Blocks.air && 
                        this.worldObj.getBlockState(above2).getBlock() == Blocks.air) {

                        EntityCircuit circuit = new EntityCircuit(this.worldObj);
                        circuit.setLocationAndAngles(targetX + 0.5D, checkPos.getY() + 1.0D, targetZ + 0.5D, this.rand.nextFloat() * 360.0F, 0.0F);
                        this.worldObj.spawnEntityInWorld(circuit);
                        spawned = true;
                        break;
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