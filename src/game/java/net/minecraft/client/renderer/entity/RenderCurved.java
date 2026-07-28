package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelCurved;
import net.minecraft.entity.monster.EntityCurved;
import net.minecraft.util.ResourceLocation;

public class RenderCurved extends RenderBiped<EntityCurved> {
    private static final ResourceLocation CURVED_TEXTURES = new ResourceLocation("textures/entity/br/curved.png");

    public RenderCurved(RenderManager renderManagerIn) {
        super(renderManagerIn, new ModelCurved(), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityCurved entity) {
        return CURVED_TEXTURES;
    }
}