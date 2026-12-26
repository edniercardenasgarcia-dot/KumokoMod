package com.ednier.kumokomod;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelBirdQueen extends ModelBase {
    public ModelRenderer birdHead, birdBeak, talonL, talonR;
    public ModelRenderer wingBaseL, wingTipL, wingBaseR, wingTipR;
    public ModelRenderer torso, chestL, chestR, head, hairBack, armL, armR;

    public ModelBirdQueen() {
        textureWidth = 128;
        textureHeight = 128;

        birdHead = new ModelRenderer(this, 0, 48);
        birdHead.addBox(-7.0F, -6.0F, -7.0F, 14, 12, 14);
        birdHead.setRotationPoint(0F, 13.0F, 0F);

        birdBeak = new ModelRenderer(this, 0, 82);
        birdBeak.addBox(-2.5F, 1.0F, -9.0F, 5, 3, 3);
        birdHead.addChild(birdBeak);

        talonL = new ModelRenderer(this, 0, 82);
        talonL.addBox(-5.0F, 6.0F, -2.0F, 3, 5, 4);
        birdHead.addChild(talonL);

        talonR = new ModelRenderer(this, 0, 82);
        talonR.addBox(2.0F, 6.0F, -2.0F, 3, 5, 4);
        birdHead.addChild(talonR);

        wingBaseL = new ModelRenderer(this, 58, 48);
        wingBaseL.addBox(-16.0F, -2.0F, -4.0F, 16, 4, 10);
        wingBaseL.setRotationPoint(-6.5F, 11.0F, 0F);

        wingTipL = new ModelRenderer(this, 58, 72);
        wingTipL.addBox(-16.0F, -1.5F, -3.5F, 16, 3, 9);
        wingTipL.setRotationPoint(-15.5F, 0F, 0F);
        wingBaseL.addChild(wingTipL);

        wingBaseR = new ModelRenderer(this, 58, 48);
        wingBaseR.addBox(0F, -2.0F, -4.0F, 16, 4, 10);
        wingBaseR.setRotationPoint(6.5F, 11.0F, 0F);

        wingTipR = new ModelRenderer(this, 58, 72);
        wingTipR.addBox(0F, -1.5F, -3.5F, 16, 3, 9);
        wingTipR.setRotationPoint(15.5F, 0F, 0F);
        wingBaseR.addChild(wingTipR);
        torso = new ModelRenderer(this, 0, 16);
        torso.addBox(-3.5F, -9.0F, -2.0F, 7, 9, 4);
        torso.setRotationPoint(0F, 7.5F, -1.0F);

        chestL = new ModelRenderer(this, 22, 16);
        chestL.addBox(-3.2F, -7.2F, -3.8F, 3, 3, 2);
        chestL.rotateAngleX = 0.15F;
        torso.addChild(chestL);

        chestR = new ModelRenderer(this, 22, 21);
        chestR.addBox(0.2F, -7.2F, -3.8F, 3, 3, 2);
        chestR.rotateAngleX = 0.15F;
        torso.addChild(chestR);

        head = new ModelRenderer(this, 0, 0);
        head.addBox(-3.5F, -7.0F, -3.5F, 7, 7, 7);
        head.setRotationPoint(0F, -1.5F, -1.0F);

        hairBack = new ModelRenderer(this, 28, 0);
        hairBack.addBox(-4.0F, -6.5F, 1.5F, 8, 12, 3);
        head.addChild(hairBack);

        armL = new ModelRenderer(this, 0, 0);
        armL.addBox(-2.5F, -1.0F, -1.5F, 3, 9, 3);
        armL.setRotationPoint(-4.0F, -0.5F, -1.0F);
        armL.rotateAngleZ = 0.25F;

        armR = new ModelRenderer(this, 0, 0);
        armR.addBox(-0.5F, -1.0F, -1.5F, 3, 9, 3);
        armR.setRotationPoint(4.0F, -0.5F, -1.0F);
        armR.rotateAngleZ = -0.25F;
    }

    @Override
    public void render(Entity e, float f, float f1, float f2, float f3, float f4, float scale) {
        setRotationAngles(f, f1, f2, f3, f4, scale, e);
        birdHead.render(scale);
        wingBaseL.render(scale);
        wingBaseR.render(scale);
        torso.render(scale);
        head.render(scale);
        armL.render(scale);
        armR.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entity) {
        head.rotateAngleY = netHeadYaw * 0.017453292F;
        head.rotateAngleX = headPitch * 0.017453292F;

        float flap = MathHelper.cos(ageInTicks * 0.35F) * 0.55F;
        wingBaseL.rotateAngleZ = flap;
        wingTipL.rotateAngleZ = flap * 0.6F;
        wingBaseR.rotateAngleZ = -flap;
        wingTipR.rotateAngleZ = -flap * 0.6F;

        armL.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 0.4F * limbSwingAmount;
        if (!(onGround == 0.0F)) {
            armR.rotateAngleX = -MathHelper.sin(onGround * (float)Math.PI) * 1.6F;
        } else {
            armR.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float)Math.PI) * 0.4F * limbSwingAmount;
        }
    }
}
