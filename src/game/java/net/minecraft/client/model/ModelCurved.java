package net.minecraft.client.model;

import net.minecraft.entity.Entity;

public class ModelCurved extends ModelBiped {

    public ModelCurved() {
        this(0.0F);
    }

    public ModelCurved(float modelSize) {
        super(modelSize, 0.0F, 64, 64);
        
        this.bipedRightLeg.rotationPointX -= 1.5F;
        this.bipedLeftLeg.rotationPointX -= 1.5F;
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entityIn);

        this.bipedBody.rotateAngleZ = 0.35F;  
        this.bipedHead.rotateAngleZ = -0.45F;  
        this.bipedHead.rotateAngleY = 0.5F;    
        this.bipedRightArm.rotateAngleX = 0.2F;
        this.bipedLeftArm.rotateAngleX = -0.2F;
    }
}