package net.minecraft.client.model;

public class ModelNotexture extends ModelBiped {
    public ModelRenderer[] rootBranches;
    public ModelRenderer bipedDeadmau5Head; 
    public ModelNotexture() {
        this(0.0F);
    }

    public ModelNotexture(float modelSize) {
        super(modelSize, 0.0F, 64, 64);
        
        this.bipedDeadmau5Head = new ModelRenderer(this, 0, 0);
        this.bipedDeadmau5Head.isHidden = true;
        
        this.rootBranches = new ModelRenderer[12];
        

        int[][] texCoords = {
            {0, 0},
            {8, 0},
            {16, 0},
            {24, 0},
            {0, 10},
            {8, 10}, 
            {16, 10},
            {24, 10}, 
            {0, 20},  
            {8, 20},  
            {16, 20}, 
            {24, 20}  
        };

        for (int i = 0; i < this.rootBranches.length; i++) {
            int u = texCoords[i][0];
            int v = texCoords[i][1];
            this.rootBranches[i] = new ModelRenderer(this, u, v);
            this.rootBranches[i].addBox(-1.0F, -6.0F, -1.0F, 2, 6, 2, modelSize);
        }

        this.rootBranches[0].setRotationPoint(0.0F, -8.0F, 0.0F);
        this.bipedHead.addChild(this.rootBranches[0]);

        this.rootBranches[1].setRotationPoint(-2.0F, -12.0F, -1.0F);
        this.rootBranches[1].rotateAngleZ = 0.4F;
        this.rootBranches[1].rotateAngleX = -0.2F;
        this.rootBranches[0].addChild(this.rootBranches[1]);

        this.rootBranches[2].setRotationPoint(2.0F, -12.0F, 1.0F);
        this.rootBranches[2].rotateAngleZ = -0.4F;
        this.rootBranches[2].rotateAngleX = 0.3F;
        this.rootBranches[0].addChild(this.rootBranches[2]);

        this.rootBranches[3].setRotationPoint(-1.0F, -5.0F, 0.0F);
        this.rootBranches[3].rotateAngleZ = 0.6F;
        this.rootBranches[3].rotateAngleY = 0.5F;
        this.rootBranches[1].addChild(this.rootBranches[3]);

        this.rootBranches[4].setRotationPoint(-1.0F, -5.0F, 0.0F);
        this.rootBranches[4].rotateAngleZ = 0.2F;
        this.rootBranches[4].rotateAngleY = -0.6F;
        this.rootBranches[1].addChild(this.rootBranches[4]);

        this.rootBranches[5].setRotationPoint(1.0F, -5.0F, 0.0F);
        this.rootBranches[5].rotateAngleZ = -0.5F;
        this.rootBranches[5].rotateAngleY = -0.4F;
        this.rootBranches[2].addChild(this.rootBranches[5]);

        this.rootBranches[6].setRotationPoint(1.0F, -5.0F, 0.0F);
        this.rootBranches[6].rotateAngleZ = -0.3F;
        this.rootBranches[6].rotateAngleY = 0.7F;
        this.rootBranches[2].addChild(this.rootBranches[6]);

        this.rootBranches[7].setRotationPoint(0.0F, -5.0F, 0.0F);
        this.rootBranches[7].rotateAngleX = 0.5F;
        this.rootBranches[3].addChild(this.rootBranches[7]);

        this.rootBranches[8].setRotationPoint(0.0F, -5.0F, 0.0F);
        this.rootBranches[8].rotateAngleX = -0.4F;
        this.rootBranches[4].addChild(this.rootBranches[8]);

        this.rootBranches[9].setRotationPoint(0.0F, -5.0F, 0.0F);
        this.rootBranches[9].rotateAngleZ = -0.4F;
        this.rootBranches[5].addChild(this.rootBranches[9]);

        this.rootBranches[10].setRotationPoint(0.0F, -5.0F, 0.0F);
        this.rootBranches[10].rotateAngleZ = 0.5F;
        this.rootBranches[6].addChild(this.rootBranches[10]);
        
        this.rootBranches[11].setRotationPoint(0.0F, -6.0F, 0.0F);
        this.rootBranches[11].rotateAngleX = 0.2F;
        this.rootBranches[7].addChild(this.rootBranches[11]);
    }
}