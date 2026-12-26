package com.ednier.kumokomod;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelSpiderQueen extends ModelBase {
    public ModelRenderer pelvis, abdomen, eggSac, eggSacTip, abdomenArmor, mandibles;
    public ModelRenderer stingerBase, stingerTip;
    public ModelRenderer torso, chestL, chestR, head, hairBack, crownBase, hornL, hornR, hornCenter;
    public ModelRenderer shoulderL, shoulderR, spikeL, spikeR, armL, armR, clawL, clawR;
    public ModelRenderer[] legUpper = new ModelRenderer[8];
    public ModelRenderer[] legLower = new ModelRenderer[8];
    public ModelRenderer[] legTip = new ModelRenderer[8];

    public ModelSpiderQueen() {
        textureWidth = 128;
        textureHeight = 128;

        pelvis = new ModelRenderer(this, 0, 32);
        pelvis.addBox(-4.5F, 0F, -4.5F, 9, 5, 9);
        pelvis.setRotationPoint(0F, 11.5F, 0F);

        mandibles = new ModelRenderer(this, 36, 32);
        mandibles.addBox(-3.5F, 1.0F, -6.2F, 7, 4, 3);
        pelvis.addChild(mandibles);

        abdomen = new ModelRenderer(this, 0, 48);
        abdomen.addBox(-6.5F, -3.5F, 0F, 13, 10, 15);
        abdomen.setRotationPoint(0F, 13.0F, 3.5F);
        abdomen.rotateAngleX = -0.10F;

        abdomenArmor = new ModelRenderer(this, 56, 48);
        abdomenArmor.addBox(-5.0F, -5.0F, 1.5F, 10, 2, 12);
        abdomen.addChild(abdomenArmor);

        eggSac = new ModelRenderer(this, 0, 74);
        eggSac.addBox(-5.5F, 5.5F, 2.0F, 11, 5, 11);
        abdomen.addChild(eggSac);

        eggSacTip = new ModelRenderer(this, 44, 74);
        eggSacTip.addBox(-3.0F, 10.0F, 4.5F, 6, 3, 6);
        abdomen.addChild(eggSacTip);

        stingerBase = new ModelRenderer(this, 72, 74);
        stingerBase.addBox(-2.0F, -2.5F, 14.0F, 4, 4, 7);
        stingerBase.rotateAngleX = 0.25F;
        abdomen.addChild(stingerBase);

        stingerTip = new ModelRenderer(this, 96, 74);
        stingerTip.addBox(-1.0F, -1.5F, 20.5F, 2, 2, 7);
        stingerTip.rotateAngleX = 0.35F;
        abdomen.addChild(stingerTip);

        torso = new ModelRenderer(this, 0, 16);
        torso.addBox(-3.5F, -9.0F, -2.0F, 7, 9, 4);
        torso.setRotationPoint(0F, 12.0F, -1.0F);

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
        head.setRotationPoint(0F, 3.0F, -1.0F);

        hairBack = new ModelRenderer(this, 28, 0);
        hairBack.addBox(-4.0F, -6.0F, 1.5F, 8, 12, 3);
        head.addChild(hairBack);

        crownBase = new ModelRenderer(this, 50, 0);
        crownBase.addBox(-4.0F, -8.5F, -4.0F, 8, 2, 8);
        head.addChild(crownBase);

        hornCenter = new ModelRenderer(this, 50, 10);
        hornCenter.addBox(-1.0F, -12.5F, -4.2F, 2, 5, 2);
        hornCenter.rotateAngleX = 0.25F;
        head.addChild(hornCenter);

        hornL = new ModelRenderer(this, 58, 10);
        hornL.addBox(-4.5F, -11.5F, -2.0F, 2, 4, 2);
        hornL.rotateAngleZ = -0.35F;
        head.addChild(hornL);

        hornR = new ModelRenderer(this, 58, 10);
        hornR.addBox(2.5F, -11.5F, -2.0F, 2, 4, 2);
        hornR.rotateAngleZ = 0.35F;
        head.addChild(hornR);
        shoulderL = new ModelRenderer(this, 34, 16);
        shoulderL.addBox(-3.5F, -1.5F, -2.5F, 4, 3, 5);
        shoulderL.setRotationPoint(-3.8F, 4.0F, -1.0F);
        spikeL = new ModelRenderer(this, 52, 16);
        spikeL.addBox(-4.5F, -4.5F, -1.0F, 2, 4, 2);
        spikeL.rotateAngleZ = -0.4F;
        shoulderL.addChild(spikeL);

        armL = new ModelRenderer(this, 34, 24);
        armL.addBox(-2.0F, 1.0F, -1.5F, 3, 8, 3);
        shoulderL.addChild(armL);
        clawL = new ModelRenderer(this, 46, 24);
        clawL.addBox(-2.2F, 8.5F, -2.0F, 3, 3, 4);
        armL.addChild(clawL);

        shoulderR = new ModelRenderer(this, 34, 16);
        shoulderR.addBox(-0.5F, -1.5F, -2.5F, 4, 3, 5);
        shoulderR.setRotationPoint(3.8F, 4.0F, -1.0F);
        spikeR = new ModelRenderer(this, 52, 16);
                float[] zOffsets = {-3.5F, -0.8F, 2.0F, 4.8F};
        for (int i = 0; i != 8; i++) {
            float side = (i % 2 == 0) ? -1.0F : 1.0F;
            int pair = i / 2;
            boolean derecha = (i % 2 == 1);

            legUpper[i] = new ModelRenderer(this, 0, 92);
            legUpper[i].addBox(derecha ? 0F : -12.0F, -1.5F, -1.5F, 12, 3, 3);
            legUpper[i].setRotationPoint(side * 4.0F, 13.0F, zOffsets[pair]);
            legUpper[i].rotateAngleZ = side * -0.45F;

            legLower[i] = new ModelRenderer(this, 28, 92);
            legLower[i].addBox(-1.0F, 0F, -1.0F, 2, 12, 2);
            legLower[i].setRotationPoint(side * 11.2F, 0F, 0F);
            legLower[i].rotateAngleZ = side * 0.65F;
            legUpper[i].addChild(legLower[i]);

            legTip[i] = new ModelRenderer(this, 38, 92);
            legTip[i].addBox(-0.5F, 0F, -0.5F, 1, 6, 1);
            legTip[i].setRotationPoint(0F, 11.5F, 0F);
            legTip[i].rotateAngleZ = side * -0.10F;
            legLower[i].addChild(legTip[i]);
        }

            legLower[i].addBox(derecha ? -1.0F : -1.0F, 0F, -1.0F, 2, 11, 2);
            legLower[i].setRotationPoint(side * 10.2F, 0F, 0F);
            legLower[i].rotateAngleZ = side * 0.25F;
            legUpper[i].addChild(legLower[i]);

            legTip[i] = new ModelRenderer(this, 38, 92);
            legTip[i].addBox(-0.5F, 0F, -0.5F, 1, 6, 1);
            legTip[i].setRotationPoint(0F, 10.5F, 0F);
            legTip[i].rotateAngleZ = side * 0.15F;
            legLower[i].addChild(legTip[i]);
        }
    }

    @Override
    public void render(Entity e, float f, float f1, float f2, float f3, float f4, float scale) {
        setRotationAngles(f, f1, f2, f3, f4, scale, e);
        pelvis.render(scale);
        abdomen.render(scale);
        torso.render(scale);
        head.render(scale);
        shoulderL.render(scale);
        shoulderR.render(scale);
        for (int i = 0; i != 8; i++) {
            legUpper[i].render(scale);
        }
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entity) {
        head.rotateAngleY = netHeadYaw * 0.017453292F;
        head.rotateAngleX = headPitch * 0.017453292F;

        shoulderL.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 0.6F * limbSwingAmount;
        if (!(onGround == 0.0F)) {
            shoulderR.rotateAngleX = -MathHelper.sin(onGround * (float)Math.PI) * 1.8F;
        }

        float[] baseY = {0.55F, -0.55F, 0.22F, -0.22F, -0.22F, 0.22F, -0.55F, 0.55F};
        for (int i = 0; i != 8; i++) {
            float dir = (i % 2 == 0) ? 1.0F : -1.0F;
            float phase = (i / 2) * 1.1F;
            legUpper[i].rotateAngleY = baseY[i] + MathHelper.cos(limbSwing * 0.8F + phase) * 0.35F * limbSwingAmount * dir;
        }
    }
}
