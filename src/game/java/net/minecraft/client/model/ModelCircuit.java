package net.minecraft.client.model;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;

public class ModelCircuit extends ModelBase {

    private TexturedQuad quad;

    public ModelCircuit() {

        PositionTextureVertex[] vertices = new PositionTextureVertex[] {
            new PositionTextureVertex(-0.5F, 0.0F, -1.0F, 0, 1),
            new PositionTextureVertex( 0.5F, 0.0F, -1.0F, 1, 1),
            new PositionTextureVertex( 0.5F, 7F, -1.0F, 1, 0),
            new PositionTextureVertex(-0.5F, 7F, -1.0F, 0, 0)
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