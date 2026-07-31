package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelNotexture;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.util.ResourceLocation;

public class RenderNotexture extends RenderBiped {
    private static final ResourceLocation texture = new ResourceLocation("textures/entity/br/notexture.png");

    public RenderNotexture(RenderManager renderManagerIn) {
        super(renderManagerIn, new ModelNotexture(), 0.5F);
    }

    public RenderNotexture(RenderManager renderManagerIn, net.minecraft.client.model.ModelBiped modelBipedIn, float shadowSize) {
        super(renderManagerIn, modelBipedIn, shadowSize);
    }

    protected ResourceLocation getEntityTexture(EntityMob entity) {
        return texture;
    }

    @Override
    protected ResourceLocation getEntityTexture(net.minecraft.entity.Entity entity) {
        return this.getEntityTexture((EntityMob) entity);
    }
}