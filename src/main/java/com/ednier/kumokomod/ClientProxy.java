package com.ednier.kumokomod;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;
public class ClientProxy extends KumokoMod {

    private ResourceLocation aracneTex;
    private ModelAracne modelAracne;

    @Override
    public void registerRenderers() {
        modelAracne = new ModelAracne();
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void initTexture() {
        if (aracneTex != null) return;
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        g.setColor(new Color(246, 246, 252));
        g.fillRect(0, 0, 128, 128);

        g.setColor(new Color(218, 218, 232));
        g.fillRect(0, 56, 128, 16);
        g.setColor(new Color(38, 38, 46));
        g.fillRect(0, 52, 128, 4);
        g.fillRect(0, 96, 128, 32);

        g.setColor(new Color(255, 226, 208));
        g.fillRect(0, 0, 64, 32);
        g.setColor(new Color(244, 204, 184));
        g.fillRect(8, 14, 8, 2);
        g.fillRect(19, 25, 2, 2);
        g.setColor(new Color(236, 218, 245));
        g.fillRect(0, 0, 32, 10);
        g.fillRect(0, 8, 8, 8);
        g.fillRect(16, 8, 16, 8);
        g.fillRect(8, 8, 2, 6);
        g.fillRect(14, 8, 2, 6);
        g.fillRect(10, 8, 4, 3);
        g.fillRect(64, 0, 64, 48);
        g.setColor(new Color(214, 192, 228));
        for (int x = 64; x < 128; x += 4) {
            g.fillRect(x, 0, 1, 48);
        }

        g.setColor(new Color(255, 255, 255));
        g.fillRect(9, 11, 2, 2);
        g.fillRect(13, 11, 2, 2);
        g.setColor(new Color(215, 20, 65));
        g.fillRect(10, 11, 1, 2);
        g.fillRect(13, 11, 1, 2);
        g.setColor(new Color(140, 10, 40));
        g.fillRect(10, 11, 1, 1);
        g.fillRect(13, 11, 1, 1);

        g.setColor(new Color(32, 32, 40));
        g.fillRect(16, 16, 24, 1);
        g.setColor(new Color(252, 252, 255));
        g.fillRect(16, 17, 24, 5);
        g.setColor(new Color(205, 205, 224));
        g.fillRect(16, 21, 24, 1);

        g.setColor(new Color(235, 25, 110));
        g.fillRect(48, 32, 32, 16);
        g.setColor(new Color(255, 130, 180));
        g.fillRect(50, 34, 4, 4);

        g.dispose();
        aracneTex = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("kumoko_aracne_hd", new DynamicTexture(img));
    }
    @SubscribeEvent
    public void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        EntityPlayer player = event.entityPlayer;
        if (player == null || !esAracne(player)) return;

        event.setCanceled(true);
        initTexture();

        float partial = event.partialRenderTick;
        float yaw = player.prevRenderYawOffset + (player.renderYawOffset - player.prevRenderYawOffset) * partial;
        float headYaw = player.prevRotationYawHead + (player.rotationYawHead - player.prevRotationYawHead) * partial - yaw;
        float pitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partial;
        float limbSwing = player.limbSwing - player.limbSwingAmount * (1.0F - partial);
        float limbAmount = player.prevLimbSwingAmount + (player.limbSwingAmount - player.prevLimbSwingAmount) * partial;
        float age = player.ticksExisted + partial;

        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glRotatef(180.0F - yaw, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        GL11.glTranslatef(0.0F, -1.501F, 0.0F);

        Minecraft.getMinecraft().getTextureManager().bindTexture(aracneTex);
        modelAracne.render(player, limbSwing, limbAmount, age, headYaw, pitch, 0.0625F);

        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }
    public static class ModelAracne extends ModelBase {
        ModelRenderer head, backHair, leftBraid, rightLock;
        ModelRenderer torso, armR, armL;
        ModelRenderer spiderFace, eyeMainR, eyeMainL, eyeSideR, eyeSideL;
        ModelRenderer carapace, abdomen, spikeR, spikeL;
        ModelRenderer petalBack, petalL, petalR;
        ModelRenderer leg1, leg2, leg3, leg4, leg5, leg6, leg7, leg8;

        public ModelAracne() {
            textureWidth = 128;
            textureHeight = 128;

            head = new ModelRenderer(this, 0, 0);
            head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8);
            head.setRotationPoint(0.0F, -2.0F, -6.0F);

            backHair = new ModelRenderer(this, 64, 0);
            backHair.addBox(-4.5F, -8.0F, 3.2F, 9, 17, 2);
            head.addChild(backHair);

            leftBraid = new ModelRenderer(this, 88, 0);
            leftBraid.addBox(2.8F, -2.0F, -4.4F, 2, 14, 2);
            head.addChild(leftBraid);

            rightLock = new ModelRenderer(this, 96, 0);
            rightLock.addBox(-4.5F, -2.0F, -4.3F, 2, 11, 2);
            head.addChild(rightLock);

            torso = new ModelRenderer(this, 16, 16);
            torso.addBox(-3.5F, 0.0F, -2.0F, 7, 10, 4);
            torso.setRotationPoint(0.0F, -2.0F, -6.0F);

            armR = new ModelRenderer(this, 40, 16);
            armR.addBox(-2.0F, -1.0F, -1.5F, 3, 11, 3);
            armR.setRotationPoint(-4.5F, -1.0F, -6.0F);
            armR.rotateAngleZ = 0.14F;

            armL = new ModelRenderer(this, 40, 16);
            armL.mirror = true;
            armL.addBox(-1.0F, -1.0F, -1.5F, 3, 11, 3);
            armL.setRotationPoint(4.5F, -1.0F, -6.0F);
            armL.rotateAngleZ = -0.14F;
            spiderFace = new ModelRenderer(this, 0, 48);
            spiderFace.addBox(-5.0F, 7.0F, -10.5F, 10, 6, 8);
            spiderFace.setRotationPoint(0.0F, 0.0F, 0.0F);

            eyeMainR = new ModelRenderer(this, 48, 32);
            eyeMainR.addBox(-3.2F, 9.2F, -11.0F, 2, 2, 1);
            eyeMainL = new ModelRenderer(this, 48, 32);
            eyeMainL.addBox(1.2F, 9.2F, -11.0F, 2, 2, 1);
            eyeSideR = new ModelRenderer(this, 48, 32);
            eyeSideR.addBox(-4.5F, 8.2F, -10.8F, 1, 1, 1);
            eyeSideL = new ModelRenderer(this, 48, 32);
            eyeSideL.addBox(3.5F, 8.2F, -10.8F, 1, 1, 1);

            petalBack = new ModelRenderer(this, 0, 52);
            petalBack.addBox(-5.5F, 4.0F, -2.5F, 11, 5, 2);
            petalL = new ModelRenderer(this, 0, 52);
            petalL.addBox(3.8F, 5.0F, -8.5F, 2, 4, 6);
            petalR = new ModelRenderer(this, 0, 52);
            petalR.addBox(-5.8F, 5.0F, -8.5F, 2, 4, 6);

            carapace = new ModelRenderer(this, 0, 64);
            carapace.addBox(-6.0F, 8.0F, -5.0F, 12, 7, 10);
            abdomen = new ModelRenderer(this, 0, 64);
            abdomen.addBox(-8.5F, 5.0F, 4.0F, 17, 12, 16);

            spikeR = new ModelRenderer(this, 0, 64);
            spikeR.addBox(-10.5F, 3.0F, 6.0F, 3, 5, 4);
            spikeL = new ModelRenderer(this, 0, 64);
            spikeL.addBox(7.5F, 3.0F, 6.0F, 3, 5, 4);

            leg1 = makeLeg(-5.0F, -3.0F);
            leg2 = makeLeg(5.0F, -3.0F);
            leg3 = makeLeg(-5.0F, -1.0F);
            leg4 = makeLeg(5.0F, -1.0F);
            leg5 = makeLeg(-5.0F, 1.0F);
            leg6 = makeLeg(5.0F, 1.0F);
            leg7 = makeLeg(-5.0F, 3.0F);
            leg8 = makeLeg(5.0F, 3.0F);
        }

        private ModelRenderer makeLeg(float x, float z) {
            ModelRenderer leg = new ModelRenderer(this, 0, 96);
            if (x < 0) {
                leg.addBox(-15.0F, -1.0F, -1.0F, 16, 2, 2);
            } else {
                leg.addBox(-1.0F, -1.0F, -1.0F, 16, 2, 2);
            }
            leg.setRotationPoint(x, 12.0F, z);
            return leg;
        }
        @Override
        public void render(Entity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch, float scale) {
            head.rotateAngleY = headYaw / 57.295776F;
            head.rotateAngleX = headPitch / 57.295776F;

            armR.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + 3.1415927F) * 0.6F * limbAmount;
            armL.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 0.6F * limbAmount;

            float s1 = MathHelper.cos(limbSwing * 0.6662F) * 0.4F * limbAmount;
            float s2 = MathHelper.cos(limbSwing * 0.6662F + 3.1415927F) * 0.4F * limbAmount;

            leg1.rotateAngleZ = -0.65F; leg2.rotateAngleZ = 0.65F;
            leg3.rotateAngleZ = -0.55F; leg4.rotateAngleZ = 0.55F;
            leg5.rotateAngleZ = -0.55F; leg6.rotateAngleZ = 0.55F;
            leg7.rotateAngleZ = -0.65F; leg8.rotateAngleZ = 0.65F;

            leg1.rotateAngleY = 0.65F + s1; leg2.rotateAngleY = -0.65F - s1;
            leg3.rotateAngleY = 0.25F + s2; leg4.rotateAngleY = -0.25F - s2;
            leg5.rotateAngleY = -0.25F + s1; leg6.rotateAngleY = 0.25F - s1;
            leg7.rotateAngleY = -0.65F + s2; leg8.rotateAngleY = 0.65F - s2;

            head.render(scale);
            torso.render(scale);
            armR.render(scale);
            armL.render(scale);
            petalBack.render(scale);
            petalL.render(scale);
            petalR.render(scale);
            spiderFace.render(scale);
            eyeMainR.render(scale);
            eyeMainL.render(scale);
            eyeSideR.render(scale);
            eyeSideL.render(scale);
            carapace.render(scale);
            abdomen.render(scale);
            spikeR.render(scale);
            spikeL.render(scale);
            leg1.render(scale); leg2.render(scale);
            leg3.render(scale); leg4.render(scale);
            leg5.render(scale); leg6.render(scale);
            leg7.render(scale); leg8.render(scale);
        }
    }
}
