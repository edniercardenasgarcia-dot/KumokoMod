package com.ednier.kumokomod;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelSpider;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;

public class ClientProxy extends KumokoMod {

    private static final ResourceLocation TEXTURA_ARANA = new ResourceLocation("textures/entity/spider/spider.png");
    private final ModelSpider modeloArana = new ModelSpider();
    private EntitySpider aranaFalsa;

    public void registrarRender() {
        MinecraftForge.EVENT_BUS.register(this);
    }
    @Override
    public void registerRenderers() {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void alRenderizarJugador(RenderPlayerEvent.Post event) {
        EntityPlayer player = event.entityPlayer;
        if (!KumokoMod.esAracne(player)) return;

        if (aranaFalsa == null && player.worldObj != null) {
            aranaFalsa = new EntitySpider(player.worldObj);
        }
        if (aranaFalsa == null) return;

        double interpX = player.lastTickPosX + (player.posX - player.lastTickPosX) * event.partialRenderTick;
        double interpY = player.lastTickPosY + (player.posY - player.lastTickPosY) * event.partialRenderTick;
        double interpZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * event.partialRenderTick;

        double relX = interpX - RenderManager.renderPosX;
        double relY = interpY - RenderManager.renderPosY;
        double relZ = interpZ - RenderManager.renderPosZ;

        GL11.glPushMatrix();
        GL11.glTranslated(relX, relY + 0.65D, relZ);
        float yaw = player.prevRenderYawOffset + (player.renderYawOffset - player.prevRenderYawOffset) * event.partialRenderTick;
        GL11.glRotatef(180.0F - yaw, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(0.85F, 0.85F, 0.85F);

        Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURA_ARANA);

        float limbSwing = player.limbSwing - player.limbSwingAmount * (1.0F - event.partialRenderTick);
        float limbSwingAmount = player.prevLimbSwingAmount + (player.limbSwingAmount - player.prevLimbSwingAmount) * event.partialRenderTick;
        float ageInTicks = player.ticksExisted + event.partialRenderTick;

        modeloArana.render(aranaFalsa, limbSwing, limbSwingAmount, ageInTicks, 0.0F, 0.0F, 0.0625F);
        GL11.glPopMatrix();
    }
}
