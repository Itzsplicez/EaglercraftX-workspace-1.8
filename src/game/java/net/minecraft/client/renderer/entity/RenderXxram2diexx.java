package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelXxram2diexx;
import net.minecraft.entity.monster.EntityXxram2diexx;
import net.minecraft.util.ResourceLocation;

public class RenderXxram2diexx extends RenderBiped<EntityXxram2diexx> {
    private static final ResourceLocation XXRAM2DIEXX_TEXTURES = new ResourceLocation("textures/entity/br/Xxram2diexxll.png");

    public RenderXxram2diexx(RenderManager renderManagerIn) {
        super(renderManagerIn, new ModelXxram2diexx(), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityXxram2diexx entity) {
        return XXRAM2DIEXX_TEXTURES;
    }
}