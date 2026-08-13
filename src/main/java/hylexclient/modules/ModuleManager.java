package hylexclient.modules;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private static final List<ClientModule> modules = new ArrayList<>();

    static {
        modules.add(new Fullbright());
        modules.add(new Aimbot());
        modules.add(new Swiftmine());
        modules.add(new Waypoints());
        modules.add(new Markers());
        modules.add(new Speed());
        modules.add(new JumpPower());
        modules.add(new HideRain());
        modules.add(new Hitboxes());
        modules.add(new Esp());
        modules.add(new Autoclicker());
        modules.add(new NoHurtCam());
        modules.add(new Freecam());
    }

    public static List<ClientModule> getModulesByCategory(String category) {
        List<ClientModule> matches = new ArrayList<>();
        for (ClientModule m : modules) {
            if (m.getCategory().equalsIgnoreCase(category)) {
                matches.add(m);
            }
        }
        return matches;
    }

    public static List<ClientModule> getAllModules() {
        return modules;
    }

    public static void onClientTick() {
        for (ClientModule m : modules) {
            if (m.isToggled()) {
                if (m instanceof Fullbright) {
                    ((Fullbright) m).onUpdate();
                } else if (m instanceof Aimbot) {
                    ((Aimbot) m).onUpdate();
                } else if (m instanceof Markers) {
                    ((Markers) m).onUpdate();
                } else if (m instanceof Swiftmine) {
                    ((Swiftmine) m).onUpdate();
                } else if (m instanceof Waypoints) {
                    ((Waypoints) m).onUpdate();
                } else if (m instanceof JumpPower) {
                    ((JumpPower) m).onUpdate();
                } else if (m instanceof Speed) {
                    ((Speed) m).onUpdate();
                } else if (m instanceof Autoclicker) {
                    ((Autoclicker) m).onUpdate();
                } else if (m instanceof HideRain) {
                    ((HideRain) m).onUpdate();
                } else if (m instanceof NoHurtCam) {
                    ((NoHurtCam) m).onUpdate();
                } else if (m instanceof Hitboxes) {
                    ((Hitboxes) m).onUpdate();
                } else if (m instanceof Esp) {
                    ((Esp) m).onUpdate();
                } else if (m instanceof Freecam) {
                    ((Freecam) m).onUpdate();
                }
            }
        }
    }

    public static void onRenderWorld(float partialTicks) {
        for (ClientModule m : modules) {
            if (m.isToggled()) {
                if (m instanceof Hitboxes) {
                    ((Hitboxes) m).onRenderWorld(partialTicks);
                } else if (m instanceof Esp) {
                    ((Esp) m).onRenderWorld(partialTicks);
                } else if (m instanceof Markers) {
                    ((Markers) m).onRenderWorld(partialTicks);
                }
            }
        }
    }
}