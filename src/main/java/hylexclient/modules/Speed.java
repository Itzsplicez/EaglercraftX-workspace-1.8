package hylexclient.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class Speed extends ClientModule {
    private boolean toggled = false;
    private int amplifier = 0;
    private final String[] strengthModes = {"I", "II", "III", "IV", "V"};

    @Override
    public String getName() {
        return "Speed";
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
        if (Minecraft.getMinecraft().thePlayer != null) {
            Minecraft.getMinecraft().thePlayer.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 999999, amplifier, true, false));
        }
    }

    @Override
    public void onDisable() {
        if (Minecraft.getMinecraft().thePlayer != null) {
            Minecraft.getMinecraft().thePlayer.removePotionEffect(Potion.moveSpeed.id);
        }
    }

    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (toggled && mc.thePlayer != null) {
            mc.thePlayer.setSprinting(true);
            if (!mc.thePlayer.isPotionActive(Potion.moveSpeed) || mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier() != amplifier) {
                onEnable();
            }
        }
    }

    @Override
    public boolean hasSubOption() {
        return true;
    }

    @Override
    public String getSubOptionString() {
        return "Strength: " + strengthModes[amplifier];
    }

    @Override
    public void cycleSubOption() {
        amplifier = (amplifier + 1) % strengthModes.length;
        if (toggled) {
            onEnable();
        }
    }
}