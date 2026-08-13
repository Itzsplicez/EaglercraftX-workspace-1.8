package hylexclient.modules;

public abstract class ClientModule {
    public abstract String getName();
    public abstract String getCategory();
    public abstract boolean isToggled();
    public abstract void toggle();
    public abstract void onEnable();
    public abstract void onDisable();

    public boolean hasSubOption() {
        return false;
    }

    public String getSubOptionString() {
        return "";
    }

    public void cycleSubOption() {
    }
}