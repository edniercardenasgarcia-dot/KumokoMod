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

        if (aranaFalsa == null || aranaFalsa.worldObj != player.worldObj) {
            aranaFalsa = new EntitySpider(player.worldObj);
        }

        aranaFalsa.posX = player.posX;
        aranaFalsa.posY = player.posY - 0.5D;
        aranaFalsa.posZ = player.posZ;
        aranaFalsa.lastTickPosX = player.lastTickPosX;
        aranaFalsa.lastTickPosY = player.lastTickPosY - 0.5D;
        aranaFalsa.lastTickPosZ = player.lastTickPosZ;
        aranaFalsa.prevPosX = player.prevPosX;
        aranaFalsa.prevPosY = player.prevPosY - 0.5D;
        aranaFalsa.prevPosZ = player.prevPosZ;

        aranaFalsa.rotationYaw = player.rotationYaw;
        aranaFalsa.prevRotationYaw = player.prevRotationYaw;
        aranaFalsa.renderYawOffset = player.renderYawOffset;
        aranaFalsa.prevRenderYawOffset = player.prevRenderYawOffset;
        aranaFalsa.limbSwing = player.limbSwing;
        aranaFalsa.limbSwingAmount = player.limbSwingAmount;
        aranaFalsa.prevLimbSwingAmount = player.prevLimbSwingAmount;
        aranaFalsa.ticksExisted = player.ticksExisted;

        GL11.glPushMatrix();
        GL11.glScalef(0.85F, 0.85F, 0.85F);
        RenderManager.instance.renderEntityWithPosYaw(aranaFalsa, 0.0D, -1.62D, 0.0D, player.rotationYaw, event.partialRenderTick);
        GL11.glPopMatrix();
    }
}
