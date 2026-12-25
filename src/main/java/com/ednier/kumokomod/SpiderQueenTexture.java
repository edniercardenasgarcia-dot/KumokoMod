package com.ednier.kumokomod;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public class SpiderQueenTexture {
    private static ResourceLocation cachedTex;

    public static ResourceLocation get() {
        if (cachedTex != null) return cachedTex;
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        // Fondo oscuro de quitina
        g.setColor(new Color(28, 22, 32));
        g.fillRect(0, 0, 128, 128);

        // Cabeza, torso y busto piel palida
        g.setColor(new Color(242, 226, 222));
        g.fillRect(0, 0, 28, 32);

        // Coraza roja en busto y cintura
        g.setColor(new Color(175, 22, 38));
        g.fillRect(20, 16, 14, 14);
        g.fillRect(0, 32, 36, 14);

        // Pelo negro, corona y cuernos
        g.setColor(new Color(18, 16, 22));
        g.fillRect(28, 0, 22, 16);
        g.setColor(new Color(140, 20, 35));
        g.fillRect(50, 0, 30, 16);

        // Hombreras rojas con puas blancas y garras
        g.setColor(new Color(165, 20, 35));
        g.fillRect(34, 16, 26, 16);
        g.setColor(new Color(245, 240, 240));
        g.fillRect(52, 16, 10, 8);

        // Abdomen negro con placas rojizas
        g.setColor(new Color(32, 24, 38));
        g.fillRect(0, 48, 56, 26);
        g.setColor(new Color(150, 25, 40));
        g.fillRect(56, 48, 44, 16);

        // Saco de huevos rojo brillante luminoso
        g.setColor(new Color(225, 35, 55));
        g.fillRect(0, 74, 70, 18);

        // 8 patas articuladas oscuras con detalles rojos y puntas claras
        g.setColor(new Color(35, 25, 40));
        g.fillRect(0, 92, 38, 24);
        g.setColor(new Color(210, 40, 55));
        g.fillRect(28, 92, 12, 24);
        g.setColor(new Color(240, 230, 235));
        g.fillRect(38, 92, 14, 24);

        g.dispose();
        cachedTex = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("spider_queen_tex", new DynamicTexture(img));
        return cachedTex;
    }
}
