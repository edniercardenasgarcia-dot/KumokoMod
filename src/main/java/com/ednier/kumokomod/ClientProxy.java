package com.ednier.kumokomod;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelSpider;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;

public class ClientProxy extends KumokoMod {
    private static final ResourceLocation TEX_SPIDER = new ResourceLocation("textures/entity/spider/spider.png");
    private static final ResourceLocation TEX_STEVE = new ResourceLocation("textures/entity/steve.png");
    private final ModelSpider modelSpider = new ModelSpider();
    private final ModelBiped modelHuman = new ModelBiped(0.0F);

    @Override
    public void registerRenderers() {
        MinecraftForge.EVENT_BUS.register(this);
    }
    @SubscribeEvent
    public void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        EntityPlayer player = event.entityPlayer;
        if (!KumokoMod.esAracne(player)) return;

        event.setCanceled(true);

        GL11.glPushMatrix();
        double x = player.lastTickPosX + (player.posX - player.lastTickPosX) * event.partialRenderTick - RenderManager.renderPosX;
        double y = player.lastTickPosY + (player.posY - player.lastTickPosY) * event.partialRenderTick - RenderManager.renderPosY;
        double z = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * event.partialRenderTick - RenderManager.renderPosZ;

        GL11.glTranslated(x, y, z);
        float yaw = player.prevRenderYawOffset + (player.renderYawOffset - player.prevRenderYawOffset) * event.partialRenderTick;
        GL11.glRotatef(180.0F - yaw, 0.0F, 1.0F, 0.0F);

        float swing = player.limbSwing - player.limbSwingAmount * (1.0F - event.partialRenderTick);
        float swingAmount = player.prevLimbSwingAmount + (player.limbSwingAmount - player.prevLimbSwingAmount) * event.partialRenderTick;
        float age = player.ticksExisted + event.partialRenderTick;
        float headYaw = player.rotationYawHead - yaw;
        float headPitch = player.rotationPitch;

        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 1.35F, 0.0F);
        GL11.glScalef(0.9F, -0.9F, -0.9F);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX_SPIDER);
        modelSpider.render(player, swing, swingAmount, age, headYaw, headPitch, 0.0625F);
        GL11.glPopMatrix();

        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 2.25F, -0.25F);
        GL11.glScalef(0.9F, -0.9F, -0.9F);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX_STEVE);
        modelHuman.bipedRightLeg.showModel = false;
        modelHuman.bipedLeftLeg.showModel = false;
        modelHuman.render(player, 0.0F, 0.0F, age, headYaw, headPitch, 0.0625F);
        GL11.glPopMatrix();

        GL11.glPopMatrix();
    }
}
