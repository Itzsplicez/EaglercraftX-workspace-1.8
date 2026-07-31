package net.minecraft.client.model;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;

public class ModelHetzer extends ModelBase {

    private TexturedQuad quad;

    public ModelHetzer() {

        PositionTextureVertex[] vertices = new PositionTextureVertex[] {
    new PositionTextureVertex(-1.5F, 0.0F, 0.0F, 0, 1), 
    new PositionTextureVertex( 1.5F, 0.0F, 0.0F, 1, 1), 
    new PositionTextureVertex( 1.5F, 2.0F, 0.0F, 1, 0),
    new PositionTextureVertex(-1.5F, 2.0F, 0.0F, 0, 0)  
};
        this.quad = new TexturedQuad(vertices);
    }

    @Override
    public void render(Entity entity,
                       float limbSwing,
                       float limbSwingAmount,
                       float ageInTicks,
                       float netHeadYaw,
                       float headPitch,
                       float scale) {

        quad.draw(
            Tessellator.getInstance().getWorldRenderer(),
            scale
        );
    }
}