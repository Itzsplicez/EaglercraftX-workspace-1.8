package net.minecraft.client.renderer.entity;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.model.ModelR2;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderR2 extends Render<Entity> {

    private static final ResourceLocation TEXTURE =
        new ResourceLocation("textures/entity/br/r2.png");

    private ModelR2 model;

    public RenderR2(RenderManager renderManager) {
        super(renderManager);
        this.model = new ModelR2();
        this.shadowSize = 0.0F;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z,
                         float entityYaw, float partialTicks) {

        GlStateManager.pushMatrix();

        GlStateManager.translate(x, y, z);

        bindEntityTexture(entity);

        GlStateManager.rotate(
            -this.renderManager.playerViewY,
            0.0F,
            1.0F,
            0.0F
        );

        GlStateManager.rotate(
            this.renderManager.playerViewX,
            1.0F,
            0.0F,
            0.0F
        );

        GlStateManager.disableCull();

        model.render(entity, 0, 0, 0, 0, 0, 1.0F);

        GlStateManager.enableCull();

        GlStateManager.popMatrix();

        super.doRender(entity, x, y, z, entityYaw, partialTicks);
    }


    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}