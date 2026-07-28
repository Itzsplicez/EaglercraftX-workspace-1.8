package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelFaraway;
import net.minecraft.entity.monster.EntityFaraway;
import net.minecraft.util.ResourceLocation;

public class RenderFaraway extends RenderBiped<EntityFaraway> {
    private static final ResourceLocation FARAWAY_TEXTURES = new ResourceLocation("textures/entity/br/faraway.png");

    public RenderFaraway(RenderManager renderManagerIn) {
        super(renderManagerIn, new ModelFaraway(), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityFaraway entity) {
        return FARAWAY_TEXTURES;
    }
}