package hylexclient.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.util.AxisAlignedBB;
import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.lax1dude.eaglercraft.v1_8.opengl.WorldRenderer;

public class Hitboxes extends ClientModule {
    private final Minecraft mc = Minecraft.getMinecraft();
    private boolean toggled;
    private String name;
    private String category;
    private int keybind;

    private int targetModeIndex = 0;
    private final String[] targetModes = {
        "Players", "Animals", "Monsters", "Animals + Monsters", "All"
    };

    public Hitboxes() {
        this.name = "Hitboxes";
        this.category = "Render";
        this.keybind = 0;
        this.toggled = false;
    }

    public String getName() {
        return this.name;
    }

    public String getCategory() {
        return this.category;
    }

    public int getKeybind() {
        return this.keybind;
    }

    public boolean isToggled() {
        return this.toggled;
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

    public void onUpdate() {}

    @Override
    public boolean hasSubOption() {
        return true;
    }

    @Override
    public String getSubOptionString() {
        return "Target: " + targetModes[targetModeIndex];
    }

    @Override
    public void cycleSubOption() {
        targetModeIndex = (targetModeIndex + 1) % targetModes.length;
    }

    public void cycleTargetMode() {
        targetModeIndex = (targetModeIndex + 1) % targetModes.length;
    }

    public String getTargetModeString() {
        return targetModes[targetModeIndex];
    }

    private boolean isValidEntityTarget(EntityLivingBase entity) {
        boolean isPlayer = entity instanceof EntityPlayer;
        boolean isMonster = entity instanceof IMob;
        boolean isAnimal = (entity instanceof IAnimals && !isMonster);

        switch (targetModeIndex) {
            case 0: return isPlayer;
            case 1: return isAnimal;
            case 2: return isMonster;
            case 3: return isAnimal || isMonster;
            case 4: return isPlayer || isAnimal || isMonster;
            default: return false;
        }
    }

    public void onRenderWorld(float partialTicks) {
        if (!isToggled() || mc.theWorld == null || mc.thePlayer == null) return;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.enableDepth();
        GlStateManager.depthMask(true);
        GlStateManager.blendFunc(770, 771);

        for (Object obj : mc.theWorld.loadedEntityList) {
            if (!(obj instanceof EntityLivingBase)) continue;
            EntityLivingBase entity = (EntityLivingBase) obj;

            if (entity == mc.thePlayer) continue;
            if (!isValidEntityTarget(entity)) continue;

            double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks - mc.getRenderManager().viewerPosX;
            double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks - mc.getRenderManager().viewerPosY;
            double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks - mc.getRenderManager().viewerPosZ;

            AxisAlignedBB bb = entity.getEntityBoundingBox()
                    .offset(-entity.posX, -entity.posY, -entity.posZ)
                    .offset(x, y, z);

            float r, g, b;
            if (entity instanceof EntityPlayer) {
                r = 1.0f; g = 1.0f; b = 1.0f; 
            } else if (entity instanceof IMob) {
                r = 0.6f; g = 0.0f; b = 0.8f; 
            } else {
                r = 0.0f; g = 1.0f; b = 0.2f; 
            }

            drawBoxLines(bb, r, g, b, 1.0f);
        }

        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private void drawBoxLines(AxisAlignedBB bb, float r, float g, float b, float a) {
        GlStateManager.color(r, g, b, a);

        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        worldrenderer.begin(3, DefaultVertexFormats.POSITION);

        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();

        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();

        tessellator.draw();

        worldrenderer.begin(1, DefaultVertexFormats.POSITION);

        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();

        worldrenderer.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();

        worldrenderer.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();

        worldrenderer.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();

        tessellator.draw();
    }
}