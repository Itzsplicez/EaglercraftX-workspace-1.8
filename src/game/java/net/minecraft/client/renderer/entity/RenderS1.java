package net.minecraft.client.renderer.entity;

import java.util.Random;
import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.model.ModelS1;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderS1 extends Render<Entity> {

    private static final ResourceLocation TEXTURE =
        new ResourceLocation("textures/entity/br/s1.png");

    private ModelS1 model;
    private final Random rand = new Random();

    public RenderS1(RenderManager renderManager) {
        super(renderManager);
        this.model = new ModelS1();
        this.shadowSize = 0.0F;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z,
                         float entityYaw, float partialTicks) {

        GlStateManager.pushMatrix();

        double renderX = x;
        double renderY = y;
        double renderZ = z;
        if (rand.nextFloat() < 0.3F) {
            renderX += (rand.nextFloat() - 0.5F) * 0.2D;
            renderY += (rand.nextFloat() - 0.5F) * 0.2D;
            renderZ += (rand.nextFloat() - 0.5F) * 0.2D;
        }

        GlStateManager.translate(renderX, renderY, renderZ);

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