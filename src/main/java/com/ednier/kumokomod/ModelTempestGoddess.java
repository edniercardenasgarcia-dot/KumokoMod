package com.ednier.kumokomod;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelTempestGoddess extends ModelBase {
    public ModelRenderer head;
    public ModelRenderer hairBack;
    public ModelRenderer hairLeft;
    public ModelRenderer hairRight;
    public ModelRenderer torso;
    public ModelRenderer armLeft;
    public ModelRenderer armRight;
    public ModelRenderer cloudCore;
    public ModelRenderer cloudLeft;
    public ModelRenderer cloudRight;
    public ModelRenderer wingLeft;
    public ModelRenderer wingRight;
    public ModelRenderer vine1;
    public ModelRenderer vine2;
    public ModelRenderer vine3;
    public ModelRenderer vine4;

    public ModelTempestGoddess() {
        textureWidth = 128;
        textureHeight = 128;

        head = new ModelRenderer(this, 0, 0);
        head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8);
        head.setRotationPoint(0.0F, 0.0F, 0.0F);

        hairBack = new ModelRenderer(this, 32, 0);
        hairBack.addBox(-4.5F, -8.0F, 3.5F, 9, 18, 2);
        hairBack.setRotationPoint(0.0F, 0.0F, 0.0F);

        hairLeft = new ModelRenderer(this, 32, 0);
        hairLeft.addBox(3.8F, -7.0F, -3.5F, 2, 15, 7);
        hairLeft.setRotationPoint(0.0F, 0.0F, 0.0F);

        hairRight = new ModelRenderer(this, 32, 0);
        hairRight.addBox(-5.8F, -7.0F, -3.5F, 2, 15, 7);
        hairRight.setRotationPoint(0.0F, 0.0F, 0.0F);

        torso = new ModelRenderer(this, 0, 32);
        torso.addBox(-4.0F, 0.0F, -2.5F, 8, 10, 5);
        torso.setRotationPoint(0.0F, 0.0F, 0.0F);

        armRight = new ModelRenderer(this, 0, 0);
        armRight.addBox(-3.0F, -2.0F, -2.0F, 3, 11, 4);
        armRight.setRotationPoint(-4.0F, 2.0F, 0.0F);

        armLeft = new ModelRenderer(this, 0, 0);
        armLeft.addBox(0.0F, -2.0F, -2.0F, 3, 11, 4);
        armLeft.setRotationPoint(4.0F, 2.0F, 0.0F);

        cloudCore = new ModelRenderer(this, 64, 32);
        cloudCore.addBox(-9.0F, 9.0F, -8.0F, 18, 7, 16);
        cloudCore.setRotationPoint(0.0F, 0.0F, 0.0F);

        cloudLeft = new ModelRenderer(this, 64, 32);
        cloudLeft.addBox(7.0F, 10.0F, -6.0F, 8, 5, 12);
        cloudLeft.setRotationPoint(0.0F, 0.0F, 0.0F);

        cloudRight = new ModelRenderer(this, 64, 32);
        cloudRight.addBox(-15.0F, 10.0F, -6.0F, 8, 5, 12);
        cloudRight.setRotationPoint(0.0F, 0.0F, 0.0F);

        wingLeft = new ModelRenderer(this, 0, 64);
        wingLeft.addBox(0.0F, -10.0F, 0.0F, 18, 12, 2);
        wingLeft.setRotationPoint(13.0F, 10.0F, 3.0F);

        wingRight = new ModelRenderer(this, 0, 64);
        wingRight.addBox(-18.0F, -10.0F, 0.0F, 18, 12, 2);
        wingRight.setRotationPoint(-13.0F, 10.0F, 3.0F);

        vine1 = new ModelRenderer(this, 0, 96);
        vine1.addBox(-1.0F, 0.0F, -1.0F, 2, 11, 2);
        vine1.setRotationPoint(-6.0F, 16.0F, -4.0F);

        vine2 = new ModelRenderer(this, 0, 96);
        vine2.addBox(-1.0F, 0.0F, -1.0F, 2, 11, 2);
        vine2.setRotationPoint(6.0F, 16.0F, -4.0F);

        vine3 = new ModelRenderer(this, 0, 96);
        vine3.addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2);
        vine3.setRotationPoint(-7.0F, 16.0F, 4.0F);

        vine4 = new ModelRenderer(this, 0, 96);
        vine4.addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2);
        vine4.setRotationPoint(7.0F, 16.0F, 4.0F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        head.render(f5);
        hairBack.render(f5);
        hairLeft.render(f5);
        hairRight.render(f5);
        torso.render(f5);
        armRight.render(f5);
        armLeft.render(f5);
        cloudCore.render(f5);
        cloudLeft.render(f5);
        cloudRight.render(f5);
        wingLeft.render(f5);
        wingRight.render(f5);
        vine1.render(f5);
        vine2.render(f5);
        vine3.render(f5);
        vine4.render(f5);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbAmount, float age, float headYaw, float pitch, float scale, Entity entity) {
        head.rotateAngleY = headYaw / 57.295776F;
        head.rotateAngleX = pitch / 57.295776F;
        hairBack.rotateAngleY = head.rotateAngleY;
        hairLeft.rotateAngleY = head.rotateAngleY;
        hairRight.rotateAngleY = head.rotateAngleY;

        float flap = MathHelper.cos(age * 0.28F) * 0.45F;
        wingLeft.rotateAngleY = -0.35F + flap;
        wingRight.rotateAngleY = 0.35F - flap;

        float sway = MathHelper.sin(age * 0.14F) * 0.22F;
        vine1.rotateAngleX = sway;
        vine2.rotateAngleX = -sway;
        vine3.rotateAngleZ = sway;
        vine4.rotateAngleZ = -sway;

        armRight.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + 3.1415927F) * 1.2F * limbAmount * 0.5F;
        armLeft.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 1.2F * limbAmount * 0.5F;
    }
}
