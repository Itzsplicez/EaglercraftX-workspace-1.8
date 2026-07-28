package net.minecraft.client.renderer.entity;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.model.ModelCircuit;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderCircuit extends Render<Entity> {

    private static final ResourceLocation STAND_TEXTURE =
        new ResourceLocation("textures/entity/br/circuit.png");

    private final ModelCircuit model;

    public RenderCircuit(RenderManager renderManager) {
        super(renderManager);
        this.model = new ModelCircuit();
        this.shadowSize = 0.0F;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z,
                         float entityYaw, float partialTicks) {

        GlStateManager.pushMatrix();

        GlStateManager.translate(x, y - 1.15D, z);

        bindEntityTexture(entity);

        GlStateManager.rotate(
            -this.renderManager.playerViewY,
            0.0F,
            1.0F,
            0.0F
        );

        GlStateManager.disableCull();

        this.model.render(
            entity,
            0,
            0,
            0,
            0,
            0,
            1.0F
        );

        GlStateManager.enableCull();

        GlStateManager.popMatrix();

        super.doRender(entity, x, y, z, entityYaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return STAND_TEXTURE;
    }
}