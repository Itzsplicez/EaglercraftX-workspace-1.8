package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelRevuxor;
import net.minecraft.entity.monster.EntityRevuxor;
import net.minecraft.util.ResourceLocation;

public class RenderRevuxor extends RenderBiped<EntityRevuxor> {
    private static final ResourceLocation REVUXOR_TEXTURES = new ResourceLocation("textures/entity/br/revuxor.png");

    public RenderRevuxor(RenderManager renderManagerIn) {
        super(renderManagerIn, new ModelRevuxor(), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityRevuxor entity) {
        return REVUXOR_TEXTURES;
    }
}