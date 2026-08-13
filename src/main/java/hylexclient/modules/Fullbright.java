package hylexclient.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class Fullbright extends ClientModule {
    private boolean toggled = false;

    @Override
    public String getName() {
        return "Fullbright";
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
        if (Minecraft.getMinecraft().thePlayer != null) {
            Minecraft.getMinecraft().thePlayer.addPotionEffect(new PotionEffect(Potion.nightVision.id, 999999, 0, true, false));
        }
    }

    @Override
    public void onDisable() {
        if (Minecraft.getMinecraft().thePlayer != null) {
            Minecraft.getMinecraft().thePlayer.removePotionEffect(Potion.nightVision.id);
        }
    }

    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (toggled && mc.thePlayer != null) {
            if (!mc.thePlayer.isPotionActive(Potion.nightVision)) {
                onEnable();
            }
        }
    }
}