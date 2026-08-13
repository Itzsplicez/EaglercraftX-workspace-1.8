package hylexclient.modules;

import net.minecraft.client.Minecraft;

public class NoHurtCam extends ClientModule {
    private boolean toggled = false;

    @Override
    public String getName() {
        return "NoHurtCam";
    }

    @Override
    public String getCategory() {
        return "Render";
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

    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (toggled && mc.thePlayer != null) {
            mc.thePlayer.hurtTime = 0;
            mc.thePlayer.maxHurtTime = 0;
            mc.thePlayer.attackedAtYaw = 0.0F;
            mc.thePlayer.hurtResistantTime = 0;
        }
    }
}