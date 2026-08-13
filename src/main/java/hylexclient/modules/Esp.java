package hylexclient.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.lax1dude.eaglercraft.v1_8.opengl.WorldRenderer;

public class Esp extends ClientModule {
    private final Minecraft mc = Minecraft.getMinecraft();
    private boolean toggled;
    private String name;
    private String category;
    private int keybind;

    private int targetModeIndex = 0;
    private final String[] targetModes = {
        "Players", "Animals", "Monsters", "Animals + Monsters", "Chests", "All"
    };

    public Esp() {
        this.name = "Esp";
        this.category = "Exp";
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

    private boolean wantsEntities() {
        return targetModeIndex != 4;
    }

    private boolean wantsChests() {
        return targetModeIndex == 4 || targetModeIndex == 5;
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
            case 4: return false;
            case 5: return isPlayer || isAnimal || isMonster;
            default: return false;
        }
    }

    public void onRenderWorld(float partialTicks) {
        if (!isToggled() || mc.theWorld == null || mc.thePlayer == null) return;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.blendFunc(770, 771);

        if (wantsEntities()) {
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

                drawBoxOutlineFilled(bb, r, g, b, 0.4f);
            }
        }

        if (wantsChests()) {
            for (Object obj : mc.theWorld.loadedTileEntityList) {
                if (!(obj instanceof TileEntityChest)) continue;
                TileEntity te = (TileEntity) obj;
                BlockPos pos = te.getPos();

                double x = pos.getX() - mc.getRenderManager().viewerPosX;
                double y = pos.getY() - mc.getRenderManager().viewerPosY;
                double z = pos.getZ() - mc.getRenderManager().viewerPosZ;

                AxisAlignedBB bb = new AxisAlignedBB(x, y, z, x + 1.0D, y + 1.0D, z + 1.0D);

                drawBoxOutlineFilled(bb, 1.0f, 0.85f, 0.0f, 0.4f); 
            }
        }

        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private void drawBoxOutlineFilled(AxisAlignedBB bb, float r, float g, float b, float a) {
        GlStateManager.color(r, g, b, a);

        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        worldrenderer.begin(7, DefaultVertexFormats.POSITION);

        
        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.maxZ).endVertex();

       
        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();

        
        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.minZ).endVertex();

        
        worldrenderer.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();

        
        worldrenderer.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();

       
        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();

        tessellator.draw();
    }
}