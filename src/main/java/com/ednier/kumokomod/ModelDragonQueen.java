package com.ednier.kumokomod;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelDragonQueen extends ModelBase {
    public ModelRenderer dragonHead, dragonSnout, dragonJaw, dHornL, dHornR, dCrest;
    public ModelRenderer body1, belly1, body2, belly2, body3, belly3, tail1, tail2, tailFin, clawL, clawR;
    public ModelRenderer torso, chestL, chestR, head, hairBack, armL, armR;

    public ModelDragonQueen() {
        textureWidth = 128;
        textureHeight = 128;

        dragonHead = new ModelRenderer(this, 0, 48);
        dragonHead.addBox(-5.0F, -4.0F, -7.0F, 10, 7, 10);
        dragonHead.setRotationPoint(0F, 11.0F, -3.0F);

        dragonSnout = new ModelRenderer(this, 0, 48);
        dragonSnout.addBox(-3.5F, -2.5F, -13.0F, 7, 4, 6);
        dragonHead.addChild(dragonSnout);

        dragonJaw = new ModelRenderer(this, 0, 78);
        dragonJaw.addBox(-3.0F, 1.5F, -12.0F, 6, 2, 7);
        dragonJaw.rotateAngleX = 0.18F;
        dragonHead.addChild(dragonJaw);

        dHornL = new ModelRenderer(this, 50, 0);
        dHornL.addBox(-4.5F, -9.0F, -1.0F, 2, 6, 2);
        dHornL.rotateAngleX = -0.55F;
        dHornL.rotateAngleZ = -0.25F;
        dragonHead.addChild(dHornL);

        dHornR = new ModelRenderer(this, 50, 0);
        dHornR.addBox(2.5F, -9.0F, -1.0F, 2, 6, 2);
        dHornR.rotateAngleX = -0.55F;
        dHornR.rotateAngleZ = 0.25F;
        dragonHead.addChild(dHornR);

        dCrest = new ModelRenderer(this, 64, 48);
        dCrest.addBox(-1.0F, -6.5F, -3.0F, 2, 3, 7);
        dragonHead.addChild(dCrest);

        body1 = new ModelRenderer(this, 0, 48);
        body1.addBox(-4.5F, -3.5F, 0F, 9, 6, 12);
        body1.setRotationPoint(0F, 12.0F, 2.0F);
        belly1 = new ModelRenderer(this, 0, 78);
        belly1.addBox(-4.0F, 2.0F, 0F, 8, 2, 12);
        body1.addChild(belly1);

        clawL = new ModelRenderer(this, 50, 0);
        clawL.addBox(-6.5F, 1.5F, 2.0F, 2, 5, 2);
        clawL.rotateAngleZ = 0.35F;
        body1.addChild(clawL);

        clawR = new ModelRenderer(this, 50, 0);
        clawR.addBox(4.5F, 1.5F, 2.0F, 2, 5, 2);
        clawR.rotateAngleZ = -0.35F;
        body1.addChild(clawR);

        body2 = new ModelRenderer(this, 0, 48);
        body2.addBox(-4.0F, -3.0F, 0F, 8, 5, 13);
        body2.setRotationPoint(0F, 0F, 11.5F);
        belly2 = new ModelRenderer(this, 0, 78);
        belly2.addBox(-3.5F, 1.8F, 0F, 7, 2, 13);
        body2.addChild(belly2);
        body1.addChild(body2);

        body3 = new ModelRenderer(this, 0, 48);
        body3.addBox(-3.5F, -2.5F, 0F, 7, 5, 13);
        body3.setRotationPoint(0F, 0F, 12.5F);
        belly3 = new ModelRenderer(this, 0, 78);
        belly3.addBox(-3.0F, 1.5F, 0F, 6, 2, 13);
        body3.addChild(belly3);
        body2.addChild(body3);

        tail1 = new ModelRenderer(this, 0, 48);
        tail1.addBox(-2.5F, -2.0F, 0F, 5, 4, 12);
        tail1.setRotationPoint(0F, 0F, 12.5F);
        body3.addChild(tail1);

        tail2 = new ModelRenderer(this, 0, 48);
        tail2.addBox(-1.5F, -1.5F, 0F, 3, 3, 11);
        tail2.setRotationPoint(0F, 0F, 11.5F);
        tail1.addChild(tail2);

        tailFin = new ModelRenderer(this, 64, 48);
        tailFin.addBox(-3.5F, -1.0F, 0F, 7, 2, 10);
        tailFin.setRotationPoint(0F, 0F, 10.5F);
        tail2.addChild(tailFin);
        torso = new ModelRenderer(this, 0, 16);
        torso.addBox(-3.5F, -9.0F, -2.0F, 7, 9, 4);
        torso.setRotationPoint(0F, 7.5F, -5.0F);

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
        head.setRotationPoint(0F, -1.5F, -5.0F);

        hairBack = new ModelRenderer(this, 28, 0);
        hairBack.addBox(-4.0F, -6.5F, 1.5F, 8, 12, 3);
        head.addChild(hairBack);

        armL = new ModelRenderer(this, 0, 0);
        armL.addBox(-2.5F, -1.0F, -1.5F, 3, 9, 3);
        armL.setRotationPoint(-4.0F, -0.5F, -5.0F);
        armL.rotateAngleZ = 0.18F;

        armR = new ModelRenderer(this, 0, 0);
        armR.addBox(-0.5F, -1.0F, -1.5F, 3, 9, 3);
        armR.setRotationPoint(4.0F, -0.5F, -5.0F);
        armR.rotateAngleZ = -0.18F;
    }

    @Override
    public void render(Entity e, float f, float f1, float f2, float f3, float f4, float scale) {
        setRotationAngles(f, f1, f2, f3, f4, scale, e);
        dragonHead.render(scale);
        body1.render(scale);
        torso.render(scale);
        head.render(scale);
        armL.render(scale);
        armR.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entity) {
        head.rotateAngleY = netHeadYaw * 0.017453292F;
        head.rotateAngleX = headPitch * 0.017453292F;
        dragonHead.rotateAngleY = (netHeadYaw * 0.017453292F) * 0.4F;

        float wave = MathHelper.cos(ageInTicks * 0.16F) * 0.25F;
        body1.rotateAngleY = wave;
        body2.rotateAngleY = -wave * 1.2F;
        body3.rotateAngleY = wave * 1.3F;
        tail1.rotateAngleY = -wave * 1.4F;
        tail2.rotateAngleY = wave * 1.5F;

        armL.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 0.4F * limbSwingAmount;
        if (!(onGround == 0.0F)) {
            armR.rotateAngleX = -MathHelper.sin(onGround * (float)Math.PI) * 1.6F;
        } else {
            armR.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float)Math.PI) * 0.4F * limbSwingAmount;
        }
    }
}
