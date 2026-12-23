package com.ednier.kumokomod;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelSpider;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;
public class ClientProxy extends KumokoMod {

    private RenderAracne renderAracne;

    @Override
    public void registerRenderers() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        if (event.entityPlayer != null && esAracne(event.entityPlayer)) {
            event.setCanceled(true);
            if (renderAracne == null) {
                renderAracne = new RenderAracne();
            }
            renderAracne.doRender(event.entityPlayer, 0.0D, 0.0D, 0.0D, event.entityPlayer.rotationYaw, event.partialRenderTick);
        }
    }
    public static class RenderAracne extends RenderLiving {
        private static final ResourceLocation SPIDER_TEX = new ResourceLocation("textures/entity/spider/spider.png");
        private final ModelSpider spiderModel = new ModelSpider();
        private final ModelBiped humanTop = new ModelBiped(0.0F);

        public RenderAracne() {
            super(new ModelSpider(), 0.8F);
            humanTop.bipedLeftLeg.showModel = false;
            humanTop.bipedRightLeg.showModel = false;
        }

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            if (entity instanceof AbstractClientPlayer) {
                return ((AbstractClientPlayer) entity).getLocationSkin();
            }
            return AbstractClientPlayer.locationStevePng;
        }
        @Override
        protected void renderModel(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.15F, 0.0F);
            Minecraft.getMinecraft().getTextureManager().bindTexture(SPIDER_TEX);
            spiderModel.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            GL11.glPopMatrix();

            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, -0.55F, -0.35F);
            this.bindEntityTexture(entity);
            humanTop.isSneak = entity.isSneaking();
            humanTop.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            GL11.glPopMatrix();
        }
    }
}
