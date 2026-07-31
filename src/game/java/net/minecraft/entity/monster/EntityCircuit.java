package net.minecraft.entity.monster;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityCircuit extends EntityMob {
    private int spawnTimer = 40; 
    private int jutsucareTimer = 0;

    public EntityCircuit(World worldIn) {
        super(worldIn);
        this.isImmuneToFire = true;
        this.setSize(0.6F, 1.8F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.65D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100.0D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(6.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (this.worldObj.isRemote) {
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

        EntityPlayer target = this.worldObj.getClosestPlayerToEntity(this, 25.0D);
        if (target != null) {
            this.getNavigator().tryMoveToEntityLiving(target, 1.3D);
            
            if (this.getDistanceSqToEntity(target) <= 3.0D && target.isEntityAlive()) {
                
                target.setLastAttacker(null);
                target.setRevengeTarget(null);
                
                target.attackEntityFrom(DamageSource.generic, (float)this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
                
                if (target.getHealth() <= 0.0F) {
                    if (target instanceof EntityPlayerMP) {
                        EntityPlayerMP playerMP = (EntityPlayerMP) target;
                        if (playerMP.playerNetServerHandler != null) {
                            playerMP.playerNetServerHandler.kickPlayerFromServer("no more running");
                        } else {
                            playerMP.banAndKickPlayer("You died");
                        }
                    }
                    this.setDead();
                }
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