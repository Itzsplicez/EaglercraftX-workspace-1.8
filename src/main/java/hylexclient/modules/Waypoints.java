package hylexclient.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.BlockPos;

import java.util.LinkedHashMap;
import java.util.Map;

public class Waypoints extends ClientModule {
    public static Waypoints INSTANCE;

    private boolean toggled = false;
    private int modeIndex = 0;
    private final String[] targetModes = {"/waypoints"};

    private final Map<String, BlockPos> waypointMap = new LinkedHashMap<>();

    public Waypoints() {
        INSTANCE = this;
    }

    @Override
    public String getName() {
        return "Waypoints";
    }

    @Override
    public String getCategory() {
        return "Plugins";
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
    public void onEnable() {}

    @Override
    public void onDisable() {}

    public void onUpdate() {}

    @Override
    public boolean hasSubOption() {
        return true;
    }

    @Override
    public String getSubOptionString() {
        return targetModes[modeIndex];
    }

    @Override
    public void cycleSubOption() {
        modeIndex = (modeIndex + 1) % targetModes.length;
    }

    private static String colorize(String text) {
        return text.replace('&', '\u00a7');
    }

    private static void send(Minecraft mc, String text) {
        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText(colorize(text)));
        }
    }

    // TeaVM's String.format doesn't support %f — round manually instead
    private static String formatDistance(double distance) {
        long rounded = Math.round(distance * 10.0);
        long whole = rounded / 10;
        long tenth = Math.abs(rounded % 10);
        return whole + "." + tenth;
    }

    public boolean onChatMessage(String message) {
        if (!toggled) return false;
        Minecraft mc = Minecraft.getMinecraft();

        if (message.equalsIgnoreCase("/waypoints")) {
            send(mc, "&e[Waypoints] Commands:");
            send(mc, "&7- /waypoint set <name>");
            send(mc, "&7- /waypoint delete <name>");
            send(mc, "&7- /waypoint list");
            send(mc, "&7- /waypoint <name>");
            return true;
        } else if (message.startsWith("/waypoint")) {
            String[] args = message.split(" ");

            if (args.length >= 3 && args[1].equalsIgnoreCase("set")) {
                String name = args[2];
                if (mc.thePlayer != null) {
                    BlockPos pos = mc.thePlayer.getPosition();
                    waypointMap.put(name, pos);
                    send(mc, "&a[Waypoints] Saved waypoint: " + name
                            + " (" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")");
                }
            } else if (args.length >= 3 && args[1].equalsIgnoreCase("delete")) {
                String name = args[2];
                if (waypointMap.remove(name) != null) {
                    send(mc, "&c[Waypoints] Deleted waypoint: " + name);
                } else {
                    send(mc, "&c[Waypoints] No waypoint named: " + name);
                }
            } else if (args.length >= 2 && args[1].equalsIgnoreCase("list")) {
                if (waypointMap.isEmpty()) {
                    send(mc, "&7[Waypoints] No waypoints saved.");
                } else {
                    send(mc, "&e[Waypoints] Saved waypoints:");
                    for (Map.Entry<String, BlockPos> entry : waypointMap.entrySet()) {
                        BlockPos pos = entry.getValue();
                        send(mc, "&7- " + entry.getKey()
                                + " (" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")");
                    }
                }
            } else if (args.length >= 2) {
                String name = args[1];
                BlockPos pos = waypointMap.get(name);
                if (pos == null) {
                    send(mc, "&c[Waypoints] No waypoint named: " + name);
                } else if (mc.thePlayer != null) {
                    double dx = pos.getX() - mc.thePlayer.posX;
                    double dy = pos.getY() - mc.thePlayer.posY;
                    double dz = pos.getZ() - mc.thePlayer.posZ;
                    double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    send(mc, "&e[Waypoints] " + name + " is "
                            + formatDistance(distance) + " blocks away at ("
                            + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")");
                }
            }
            return true;
        }
        return false;
    }

    public Map<String, BlockPos> getWaypointMap() {
        return waypointMap;
    }
}