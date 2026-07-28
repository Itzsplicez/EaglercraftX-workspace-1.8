package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelCaveNull;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class RenderCaveNull extends RenderBiped {
    private static final ResourceLocation caveNullTextures = new ResourceLocation("textures/entity/br/null.png");

    public RenderCaveNull(RenderManager renderManagerIn) {
        super(renderManagerIn, new ModelCaveNull(0.0F), 0.5F);
    }

    protected ResourceLocation getEntityTexture(net.minecraft.entity.monster.EntityCaveNull entity) {
        return caveNullTextures;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return this.getEntityTexture((net.minecraft.entity.monster.EntityCaveNull)entity);
    }
}