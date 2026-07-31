package net.minecraft.client.renderer.entity;

import java.util.Random;
import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.model.ModelIntegrity;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderIntegrity extends Render<Entity> {

    private static final ResourceLocation STAND_TEXTURE =
        new ResourceLocation("textures/entity/br/integrity.png");

    private final ModelIntegrity model;
    private final Random rand = new Random();

    public RenderIntegrity(RenderManager renderManager) {
        super(renderManager);
        this.model = new ModelIntegrity();
        this.shadowSize = 0.0F;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z,
                         float entityYaw, float partialTicks) {

        GlStateManager.pushMatrix();

        double renderX = x;
        double renderY = y - 1.15D;
        double renderZ = z;
        if (rand.nextFloat() < 0.5F) {
            renderX += (rand.nextFloat() - 0.5F) * 0.4D;
            renderY += (rand.nextFloat() - 0.5F) * 0.4D;
            renderZ += (rand.nextFloat() - 0.5F) * 0.4D;
        }

        GlStateManager.translate(renderX, renderY, renderZ);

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