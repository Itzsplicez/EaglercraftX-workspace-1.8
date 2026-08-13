package hylexclient.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

public class Autoclicker extends ClientModule {
    
    private boolean toggled = false;
    private long lastClickTime = 0;
    private long nextClickDelay = 50;
    
    private int cpsModeIndex = 0;
    private final int[] cpsValues = {8, 10, 15, 20};

    @Override
    public String getName() {
        return "Autoclicker";
    }

    @Override
    public String getCategory() {
        return "Utility";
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
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null && mc.gameSettings != null) {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindAttack.getKeyCode(), false);
            }
        }
    }

    @Override
    public void onEnable() {}

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.gameSettings != null) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindAttack.getKeyCode(), false);
        }
    }

    @Override
    public boolean hasSubOption() {
        return true;
    }

    @Override
    public String getSubOptionString() {
        return "CPS: " + cpsValues[cpsModeIndex];
    }

    @Override
    public void cycleSubOption() {
        cpsModeIndex = (cpsModeIndex + 1) % cpsValues.length;
    }

    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        
        if (!toggled || mc.thePlayer == null || mc.theWorld == null) return;
        
        if (mc.currentScreen == null) {
            long currentTime = System.currentTimeMillis();
            
            if (currentTime - lastClickTime >= nextClickDelay) {
                lastClickTime = currentTime;
                
                int targetCPS = cpsValues[cpsModeIndex];
                long jitter = (long)(Math.random() * 20);
                nextClickDelay = (1000L / targetCPS) + jitter;
                
                try {
                    mc.leftClickCounter = 0;
                    
                    mc.clickMouse();
                    
                    int attackKey = mc.gameSettings.keyBindAttack.getKeyCode();
                    KeyBinding.setKeyBindState(attackKey, true);
                    KeyBinding.onTick(attackKey);
                    KeyBinding.setKeyBindState(attackKey, false);
                    
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}