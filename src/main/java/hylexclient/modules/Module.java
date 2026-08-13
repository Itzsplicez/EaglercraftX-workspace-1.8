package net.minecraft.client.hylexclient.modules;

public class Module {
    private String name;
    private String category;
    private int keybind;
    private boolean toggled;

    public Module(String name, String category, int keybind) {
        this.name = name;
        this.category = category;
        this.keybind = keybind;
        this.toggled = false;
    }

    public void toggle() {
        this.toggled = !this.toggled;
        if (this.toggled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public void onEnable() {}
    public void onDisable() {}

    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getKeybind() { return keybind; }
    public boolean isToggled() { return toggled; }
}