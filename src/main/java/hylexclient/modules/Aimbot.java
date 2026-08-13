package hylexclient.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

public class Aimbot extends ClientModule {
    private boolean toggled = false;
    private int targetModeIndex = 0;
    private final String[] targetModes = {"Players", "Animals", "Monsters", "Animals + Monsters", "All"};

    @Override
    public String getName() {
        return "Aimbot";
    }

    @Override
    public String getCategory() {
        return "Exp";
    }

    @Override
    public boolean isToggled() {
        return toggled;
    }

    @Override
    public void toggle() {
        toggled = !toggled;
        if (toggled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    @Override
    public void onEnable() {
    }

    @Override
    public void onDisable() {
    }

    @Override
    public boolean hasSubOption() {
        return true;
    }

    @Override
    public String getSubOptionString() {
        return "Target: " + targetModes[targetModeIndex];
    }

    @Override
    public void cycleSubOption() {
        targetModeIndex = (targetModeIndex + 1) % targetModes.length;
    }

    public void cycleTargetMode() {
        targetModeIndex = (targetModeIndex + 1) % targetModes.length;
    }

    public String getTargetModeString() {
        return targetModes[targetModeIndex];
    }

    public void onUpdate() {
        if (!toggled) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;

        EntityLivingBase target = getBestTarget(mc);
        if (target != null) {
            aimAtEntity(mc, target);
        }
    }

    private EntityLivingBase getBestTarget(Minecraft mc) {
        EntityLivingBase bestTarget = null;
        double shortestDistance = Double.MAX_VALUE;

        for (Entity e : mc.theWorld.loadedEntityList) {
            if (e instanceof EntityLivingBase) {
                EntityLivingBase entityLiving = (EntityLivingBase) e;

                if (entityLiving == mc.thePlayer) continue;
                if (entityLiving.isDead || entityLiving.getHealth() <= 0) continue;

                if (!isValidTargetType(entityLiving)) continue;

                double distance = mc.thePlayer.getDistanceToEntity(entityLiving);
                if (distance < shortestDistance && distance <= 6.0D) {
                    shortestDistance = distance;
                    bestTarget = entityLiving;
                }
            }
        }
        return bestTarget;
    }

    private boolean isValidTargetType(EntityLivingBase entity) {
        boolean isPlayer = entity instanceof EntityPlayer;
        boolean isMonster = entity instanceof IMob;
        boolean isAnimal = (entity instanceof IAnimals && !isMonster);

        switch (targetModeIndex) {
            case 0:
                return isPlayer;
            case 1:
                return isAnimal;
            case 2:
                return isMonster;
            case 3:
                return isAnimal || isMonster;
            case 4:
                return isPlayer || isAnimal || isMonster;
            default:
                return false;
        }
    }

    private void aimAtEntity(Minecraft mc, EntityLivingBase target) {
        double diffX = target.posX - mc.thePlayer.posX;
        double diffY = (target.posY + target.getEyeHeight() - 0.15D) - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
        double diffZ = target.posZ - mc.thePlayer.posZ;

        double distanceXZ = (double) MathHelper.sqrt_double(diffX * diffX + diffZ * diffZ);

        float targetYaw = (float)(Math.atan2(diffZ, diffX) * 180.0D / Math.PI) - 90.0F;
        float targetPitch = (float)-(Math.atan2(diffY, distanceXZ) * 180.0D / Math.PI);

        mc.thePlayer.rotationYaw = smoothAngle(mc.thePlayer.rotationYaw, targetYaw, 25.0F);
        mc.thePlayer.rotationPitch = smoothAngle(mc.thePlayer.rotationPitch, targetPitch, 25.0F);
    }

    private float smoothAngle(float current, float target, float maxDelta) {
        float offset = MathHelper.wrapAngleTo180_float(target - current);
        if (offset > maxDelta) {
            offset = maxDelta;
        } else if (offset < -maxDelta) {
            offset = -maxDelta;
        }
        return current + offset * 0.45F;
    }
}