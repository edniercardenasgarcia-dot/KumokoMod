package com.ednier.kumokomod;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelSpider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;

public class ClientProxy extends KumokoMod {

    private static final ResourceLocation SPIDER_TEX = new ResourceLocation("textures/entity/spider/spider.png");
    private final ModelSpider spiderModel = new ModelSpider();
    private final ModelBiped humanTop = new ModelBiped(0.0F);

    @Override
    public void registerRenderers() {
        humanTop.bipedLeftLeg.showModel = false;
        humanTop.bipedRightLeg.showModel = false;
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        EntityPlayer player = event.entityPlayer;
        if (player == null || !esAracne(player)) return;

        event.setCanceled(true);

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

        Minecraft.getMinecraft().getTextureManager().bindTexture(SPIDER_TEX);
        spiderModel.render(player, limbSwing, limbAmount, age, headYaw, pitch, 0.0625F);

        GL11.glTranslatef(0.0F, -0.55F, -0.35F);
        ResourceLocation skin = (player instanceof AbstractClientPlayer)
                ? ((AbstractClientPlayer) player).getLocationSkin()
                : AbstractClientPlayer.locationStevePng;
        Minecraft.getMinecraft().getTextureManager().bindTexture(skin);
        humanTop.isSneak = player.isSneaking();
        humanTop.render(player, limbSwing, limbAmount, age, headYaw, pitch, 0.0625F);

        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }
}

