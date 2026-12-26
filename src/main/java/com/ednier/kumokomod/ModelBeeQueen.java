package com.ednier.kumokomod;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelBeeQueen extends ModelBase {
    public ModelRenderer waist, abdomen1, abdomen2, abdomen3, stinger;
    public ModelRenderer torso, chestL, chestR, head, hairBack, crown, antL, antR;
    public ModelRenderer armL, armR, wingL, wingR;

    public ModelBeeQueen() {
        textureWidth = 128;
        textureHeight = 128;

        waist = new ModelRenderer(this, 0, 32);
        waist.addBox(-3.0F, 0F, -2.5F, 6, 4, 5);
        waist.setRotationPoint(0F, 9.0F, 0F);

        abdomen1 = new ModelRenderer(this, 0, 48);
        abdomen1.addBox(-5.5F, 2.0F, -3.5F, 11, 7, 10);
        abdomen1.rotateAngleX = 0.25F;
        waist.addChild(abdomen1);

        abdomen2 = new ModelRenderer(this, 0, 48);
        abdomen2.addBox(-6.5F, 7.5F, -2.5F, 13, 8, 12);
        abdomen2.rotateAngleX = 0.35F;
        waist.addChild(abdomen2);

        abdomen3 = new ModelRenderer(this, 0, 48);
        abdomen3.addBox(-4.5F, 14.0F, 0.5F, 9, 6, 9);
        abdomen3.rotateAngleX = 0.45F;
        waist.addChild(abdomen3);

        stinger = new ModelRenderer(this, 28, 0);
        stinger.addBox(-1.5F, 18.5F, 5.5F, 3, 5, 3);
        stinger.rotateAngleX = 0.55F;
        waist.addChild(stinger);

        torso = new ModelRenderer(this, 0, 16);
        torso.addBox(-3.5F, -9.0F, -2.0F, 7, 9, 4);
        torso.setRotationPoint(0F, 9.5F, -0.5F);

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
        head.setRotationPoint(0F, 0.5F, -0.5F);

        hairBack = new ModelRenderer(this, 28, 0);
        hairBack.addBox(-4.0F, -6.5F, 1.5F, 8, 11, 3);
        head.addChild(hairBack);

        crown = new ModelRenderer(this, 50, 0);
        crown.addBox(-3.0F, -9.5F, -3.0F, 6, 3, 6);
        head.addChild(crown);

        antL = new ModelRenderer(this, 28, 0);
        antL.addBox(-2.5F, -12.0F, -4.5F, 1, 5, 1);
        antL.rotateAngleX = 0.45F;
        antL.rotateAngleZ = -0.35F;
        head.addChild(antL);

        antR = new ModelRenderer(this, 28, 0);
        antR.addBox(1.5F, -12.0F, -4.5F, 1, 5, 1);
        antR.rotateAngleX = 0.45F;
        antR.rotateAngleZ = 0.35F;
        head.addChild(antR);
        armL = new ModelRenderer(this, 28, 0);
        armL.addBox(-2.5F, -1.0F, -1.5F, 3, 10, 3);
        armL.setRotationPoint(-4.0F, 1.5F, -0.5F);
        armL.rotateAngleZ = 0.20F;

        armR = new ModelRenderer(this, 28, 0);
        armR.addBox(-0.5F, -1.0F, -1.5F, 3, 10, 3);
        armR.setRotationPoint(4.0F, 1.5F, -0.5F);
        armR.rotateAngleZ = -0.20F;

        wingL = new ModelRenderer(this, 62, 48);
        wingL.addBox(-16.0F, -5.0F, 0F, 16, 10, 1);
        wingL.setRotationPoint(-2.0F, 3.0F, 2.0F);
        wingL.rotateAngleY = 0.35F;

        wingR = new ModelRenderer(this, 62, 48);
        wingR.addBox(0F, -5.0F, 0F, 16, 10, 1);
        wingR.setRotationPoint(2.0F, 3.0F, 2.0F);
        wingR.rotateAngleY = -0.35F;
    }

    @Override
    public void render(Entity e, float f, float f1, float f2, float f3, float f4, float scale) {
        setRotationAngles(f, f1, f2, f3, f4, scale, e);
        waist.render(scale);
        torso.render(scale);
        head.render(scale);
        armL.render(scale);
        armR.render(scale);
        wingL.render(scale);
        wingR.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entity) {
        head.rotateAngleY = netHeadYaw * 0.017453292F;
        head.rotateAngleX = headPitch * 0.017453292F;

        float flap = MathHelper.cos(ageInTicks * 1.4F) * 0.45F;
        wingL.rotateAngleY = 0.35F + flap;
        wingR.rotateAngleY = -0.35F - flap;

        waist.rotateAngleX = MathHelper.cos(ageInTicks * 0.12F) * 0.06F;
        armL.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 0.4F * limbSwingAmount;
        if (!(onGround == 0.0F)) {
            armR.rotateAngleX = -MathHelper.sin(onGround * (float)Math.PI) * 1.6F;
        } else {
            armR.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float)Math.PI) * 0.4F * limbSwingAmount;
        }
    }
}
