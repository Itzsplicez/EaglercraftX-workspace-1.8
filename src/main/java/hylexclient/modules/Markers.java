package hylexclient.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.BlockPos;
import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.lax1dude.eaglercraft.v1_8.opengl.WorldRenderer;

import java.util.Map;

public class Markers extends ClientModule {
    private boolean toggled = false;
    private int modeIndex = 0;
    private final String[] targetModes = {"Requires Waypoints On"};

    private final float[][] colors = {
            {1.0f, 0.3f, 0.3f}, // red
            {0.3f, 1.0f, 0.3f}, // green
            {0.3f, 0.5f, 1.0f}, // blue
            {1.0f, 1.0f, 0.3f}, // yellow
            {1.0f, 0.3f, 1.0f}, // magenta
            {0.3f, 1.0f, 1.0f}, // cyan
            {1.0f, 0.65f, 0.0f} // orange
    };

    @Override
    public String getName() {
        return "Markers";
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

    public void onRenderWorld(float partialTicks) {
        if (!toggled) return;
        Waypoints waypoints = Waypoints.INSTANCE;
        if (waypoints == null || !waypoints.isToggled()) return;
        Map<String, BlockPos> waypointMap = waypoints.getWaypointMap();
        if (waypointMap.isEmpty()) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.thePlayer;
        if (player == null || mc.theWorld == null) return;
        double viewerX = mc.getRenderManager().viewerPosX;
        double viewerY = mc.getRenderManager().viewerPosY;
        double viewerZ = mc.getRenderManager().viewerPosZ;
        // stay a bit inside the actual far clip plane so beams don't get cut off right at the edge
        double maxDist = (mc.gameSettings.renderDistanceChunks * 16) - 24;
        if (maxDist < 32) maxDist = 32;
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.blendFunc(770, 771);
        int i = 0;
        for (Map.Entry<String, BlockPos> entry : waypointMap.entrySet()) {
            BlockPos pos = entry.getValue();
            float[] color = colors[i % colors.length];
            double dx = (pos.getX() + 0.5) - player.posX;
            double dz = (pos.getZ() + 0.5) - player.posZ;
            double horizDist = Math.sqrt(dx * dx + dz * dz);
            double worldX = pos.getX() + 0.5;
            double worldZ = pos.getZ() + 0.5;
            if (horizDist > maxDist) {
                double scale = maxDist / horizDist;
                worldX = player.posX + dx * scale;
                worldZ = player.posZ + dz * scale;
            }
            double x = worldX - viewerX;
            double z = worldZ - viewerZ;
            double yBase = pos.getY() - viewerY;
            double yTop = yBase + 256.0;
            GlStateManager.color(color[0], color[1], color[2], 0.85f);
            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer worldrenderer = tessellator.getWorldRenderer();
            worldrenderer.begin(1, DefaultVertexFormats.POSITION); // 1 = GL_LINES
            worldrenderer.pos(x, yBase, z).endVertex();
            worldrenderer.pos(x, yTop, z).endVertex();
            tessellator.draw();
            renderName(entry.getKey(), x, yBase + 1.2, z, color);
            i++;
        }
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private void renderName(String name, double x, double y, double z, float[] color) {
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer fontRenderer = mc.fontRendererObj;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(mc.getRenderManager().playerViewX, 1.0f, 0.0f, 0.0f);
        GlStateManager.scale(-0.025f, -0.025f, 0.025f);
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        GlStateManager.enableTexture2D();

        int strWidth = fontRenderer.getStringWidth(name) / 2;
        int argbColor = (255 << 24) | ((int) (color[0] * 255) << 16)
                | ((int) (color[1] * 255) << 8) | (int) (color[2] * 255);
        fontRenderer.drawString(name, -strWidth, 0, argbColor);

        GlStateManager.depthMask(true);
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }
}