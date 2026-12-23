package com.ednier.kumokomod;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelSpider;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;
public class ClientProxy extends KumokoMod {

    private ResourceLocation kumokoSpiderTex;
    private ResourceLocation kumokoHumanTex;
    private final ModelSpider spiderModel = new ModelSpider();
    private final ModelBiped humanTop = new ModelBiped(0.0F);

    @Override
    public void registerRenderers() {
        spiderModel.spiderHead.showModel = false;
        humanTop.bipedLeftLeg.showModel = false;
        humanTop.bipedRightLeg.showModel = false;
        MinecraftForge.EVENT_BUS.register(this);
    }
    private void initTextures() {
        if (kumokoSpiderTex != null && kumokoHumanTex != null) return;

        BufferedImage spiderImg = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gs = spiderImg.createGraphics();
        gs.setColor(new Color(245, 245, 250));
        gs.fillRect(0, 0, 64, 32);
        gs.setColor(new Color(45, 45, 55));
        gs.fillRect(0, 12, 48, 4);
        gs.fillRect(20, 0, 8, 6);
        gs.setColor(new Color(230, 30, 110));
        gs.fillRect(36, 6, 3, 3);
        gs.fillRect(42, 6, 3, 3);
        gs.fillRect(34, 4, 2, 2);
        gs.fillRect(46, 4, 2, 2);
        gs.dispose();
        kumokoSpiderTex = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("kumoko_spider", new DynamicTexture(spiderImg));
        BufferedImage humanImg = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gh = humanImg.createGraphics();
        gh.setColor(new Color(252, 240, 238));
        gh.fillRect(0, 0, 64, 32);
        gh.setColor(new Color(242, 232, 250));
        gh.fillRect(0, 0, 32, 8);
        gh.fillRect(0, 8, 8, 8);
        gh.fillRect(16, 8, 16, 8);
        gh.fillRect(32, 0, 32, 16);
        gh.setColor(new Color(220, 20, 60));
        gh.fillRect(9, 11, 2, 2);
        gh.fillRect(13, 11, 2, 2);
        gh.setColor(new Color(30, 30, 35));
        gh.fillRect(16, 16, 24, 2);
        gh.setColor(new Color(250, 250, 255));
        gh.fillRect(16, 18, 24, 7);
        gh.setColor(new Color(210, 210, 225));
        gh.fillRect(16, 24, 24, 1);
        gh.dispose();
        kumokoHumanTex = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("kumoko_human", new DynamicTexture(humanImg));
    }
    @SubscribeEvent
    public void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        EntityPlayer player = event.entityPlayer;
        if (player == null || !esAracne(player)) return;

        event.setCanceled(true);
        initTextures();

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

        Minecraft.getMinecraft().getTextureManager().bindTexture(kumokoSpiderTex);
        spiderModel.render(player, limbSwing, limbAmount, age, headYaw, pitch, 0.0625F);

        GL11.glTranslatef(0.0F, -0.78F, -0.25F);
        Minecraft.getMinecraft().getTextureManager().bindTexture(kumokoHumanTex);
        humanTop.isSneak = player.isSneaking();
        humanTop.render(player, limbSwing, limbAmount, age, headYaw, pitch, 0.0625F);

        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }
}
