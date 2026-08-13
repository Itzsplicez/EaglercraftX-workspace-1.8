package hylexclient.modules;

import net.minecraft.client.Minecraft;

public class HideRain extends ClientModule {
    private boolean toggled = false;

    @Override
    public String getName() {
        return "HideRain";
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
    }

    @Override
    public void onEnable() {}

    @Override
    public void onDisable() {}

    public void onUpdate() {
        if (!toggled) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld != null) {
            mc.theWorld.setRainStrength(0.0F);
        }
    }
}