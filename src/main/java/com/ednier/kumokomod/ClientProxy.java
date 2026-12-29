package com.ednier.kumokomod;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;

public class ClientProxy extends KumokoMod.CommonProxy {
    private ModelSpiderQueen queenModel;
    private ModelBeeQueen beeModel;
    private ModelDragonQueen dragonModel;
    private ModelBirdQueen birdModel;
    private ModelTempestGoddess goddessModel;

    @Override
    public void registerRenderers() {
        queenModel = new ModelSpiderQueen();
        beeModel = new ModelBeeQueen();
        dragonModel = new ModelDragonQueen();
        birdModel = new ModelBirdQueen();
        goddessModel = new ModelTempestGoddess();
        MinecraftForge.EVENT_BUS.register(this);

        RenderingRegistry.registerEntityRenderingHandler(EntityAracneMate.class, new RenderLiving(new ModelAracneMale(), 0.7F) {
            @Override
            protected ResourceLocation getEntityTexture(Entity entity) {
                return SpiderQueenTexture.get();
            }
            @Override
            protected void preRenderCallback(net.minecraft.entity.EntityLivingBase e, float f) {
                GL11.glTranslatef(0.0F, 0.25F, 0.0F);
                GL11.glScalef(0.95F, 1.05F, 0.95F);
            }
        });

        RenderingRegistry.registerEntityRenderingHandler(EntitySpiderMinion.class, new RenderLiving(new ModelSpiderQueen(), 0.35F) {
            @Override
            protected ResourceLocation getEntityTexture(Entity entity) {
                return SpiderQueenTexture.get();
            }
            @Override
            protected void preRenderCallback(net.minecraft.entity.EntityLivingBase e, float f) {
                float s = ((EntitySpiderMinion)e).getScaleSize();
                GL11.glScalef(s, s, s);
            }
        });

        RenderingRegistry.registerEntityRenderingHandler(EntitySpeciesBaby.class, new RenderLiving(new ModelBeeQueen(), 0.35F) {
            @Override
            protected ResourceLocation getEntityTexture(Entity entity) {
                int tipo = ((EntitySpeciesBaby) entity).getBabyType();
                if (tipo == 1) return DragonQueenTexture.get();
                if (tipo == 2) return BirdQueenTexture.get();
                return BeeQueenTexture.get();
            }
            @Override
            protected void preRenderCallback(net.minecraft.entity.EntityLivingBase e, float f) {
                int tipo = ((EntitySpeciesBaby) e).getBabyType();
                if (tipo == 1) {
                    this.mainModel = dragonModel;
                } else if (tipo == 2) {
                    this.mainModel = birdModel;
                } else {
                    this.mainModel = beeModel;
                }
                GL11.glScalef(0.42F, 0.42F, 0.42F);
            }
        });
    }

    @SubscribeEvent
    public void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        EntityPlayer player = event.entityPlayer;
        if (player == null) return;
        int forma = KumokoMod.getForma(player);
        if (forma == 0) return;

        event.setCanceled(true);
        float partial = event.partialRenderTick;
        float yaw = player.prevRenderYawOffset + (player.renderYawOffset - player.prevRenderYawOffset) * partial;
        float headYaw = player.prevRotationYawHead + (player.rotationYawHead - player.prevRotationYawHead) * partial;
        float pitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partial;
        float limbSwing = player.limbSwing - player.limbSwingAmount * (1.0F - partial);
        float limbAmount = player.prevLimbSwingAmount + (player.limbSwingAmount - player.prevLimbSwingAmount) * partial;
        float age = player.ticksExisted + partial;

        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glRotatef(180.0F - yaw, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(-1.0F, -1.0F, 1.0F);

        ModelBase activeModel = queenModel;
        ResourceLocation activeTex = SpiderQueenTexture.get();
        float yOffset = -1.78F;

        if (forma == 2) {
            activeModel = beeModel;
            activeTex = BeeQueenTexture.get();
            yOffset = -1.65F;
        } else if (forma == 3) {
            activeModel = dragonModel;
            activeTex = DragonQueenTexture.get();
            yOffset = -1.55F;
        } else if (forma == 4) {
            activeModel = birdModel;
            activeTex = BirdQueenTexture.get();
            yOffset = -1.65F;
        } else if (forma == 5) {
            activeModel = goddessModel;
            activeTex = TempestGoddessTexture.get();
            yOffset = -1.75F;
        }

        GL11.glTranslatef(0.0F, yOffset, 0.0F);
        activeModel.onGround = player.getSwingProgress(partial);

        Minecraft.getMinecraft().getTextureManager().bindTexture(activeTex);
        activeModel.render(player, limbSwing, limbAmount, age, headYaw - yaw, pitch, 0.0625F);

        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }

    @SubscribeEvent
    public void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        if (event.entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.entity;
            if (KumokoMod.tieneOjoNether(player)) {
                event.density = 0.0F;
                event.setCanceled(true);
            }
        }
    }
}
