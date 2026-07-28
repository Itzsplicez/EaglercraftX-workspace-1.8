package net.minecraft.entity.monster;

import net.minecraft.block.Block;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class EntityXxram2diexx extends EntityMob {
    private int lifetimeTicks = 0;
    private boolean hasAnnouncedJoin = false;

    public EntityXxram2diexx(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.95F);
        this.isImmuneToFire = true;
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

        if (!this.worldObj.isRemote) {
            if (!this.hasAnnouncedJoin) {
                MinecraftServer.getServer().getConfigurationManager().sendChatMsg(
                    new ChatComponentText(EnumChatFormatting.YELLOW + "xXram2dieXx joined the game")
                );
                this.hasAnnouncedJoin = true;
            }

            this.lifetimeTicks++;

            if (this.lifetimeTicks == 40) {
                broadcastMessage(hexToString("48656c6c6f3f"));
            } else if (this.lifetimeTicks == 80) {
                broadcastMessage(hexToString("486f772064696420796f7520666f756e642074686973207365727665723f"));
            } else if (this.lifetimeTicks == 120) {
                broadcastMessage(hexToString("446f20796f752077616e7420746f20626520667269656e64733f0a"));
            } else if (this.lifetimeTicks == 160) {
                broadcastMessage(hexToString("4c656176652e"));
            } else if (this.lifetimeTicks == 200) {
                MinecraftServer.getServer().getConfigurationManager().sendChatMsg(
                    new ChatComponentText(EnumChatFormatting.YELLOW + "Xxram2dieXx left the game")
                );
                this.setDead();
            }
        }
    }

    private void broadcastMessage(String msg) {
        MinecraftServer.getServer().getConfigurationManager().sendChatMsg(
            new ChatComponentText("<xXram2dieXx> " + msg)
        );
    }

    private String hexToString(String hex) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hex.length(); i += 2) {
            String str = hex.substring(i, i + 2);
            sb.append((char) Integer.parseInt(str, 16));
        }
        return sb.toString().trim();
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