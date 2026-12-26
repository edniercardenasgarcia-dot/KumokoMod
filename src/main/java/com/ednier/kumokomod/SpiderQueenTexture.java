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

        g.setColor(new Color(28, 22, 32));
        g.fillRect(0, 0, 128, 128);

        g.setColor(new Color(245, 228, 224));
        g.fillRect(0, 0, 28, 32);

        g.setColor(new Color(20, 16, 26));
        g.fillRect(7, 7, 7, 2);
        g.fillRect(7, 9, 1, 2);
        g.fillRect(13, 9, 1, 2);

        g.setColor(new Color(195, 18, 42));
        g.fillRect(8, 10, 2, 2);
        g.fillRect(11, 10, 2, 2);

        g.setColor(new Color(255, 240, 245));
        g.fillRect(8, 10, 1, 1);
        g.fillRect(11, 10, 1, 1);

        g.setColor(new Color(235, 150, 160));
        g.fillRect(8, 12, 1, 1);
        g.fillRect(12, 12, 1, 1);

        g.setColor(new Color(165, 45, 65));
        g.fillRect(10, 13, 1, 1);

        g.setColor(new Color(175, 22, 38));
        g.fillRect(20, 16, 14, 14);
        g.fillRect(0, 32, 36, 14);

        g.setColor(new Color(18, 16, 22));
        g.fillRect(28, 0, 22, 16);
        g.setColor(new Color(140, 20, 35));
        g.fillRect(50, 0, 30, 16);

        g.setColor(new Color(165, 20, 35));
        g.fillRect(34, 16, 26, 16);
        g.setColor(new Color(245, 240, 240));
        g.fillRect(52, 16, 10, 8);

        g.setColor(new Color(32, 24, 38));
        g.fillRect(0, 48, 56, 26);
        g.setColor(new Color(150, 25, 40));
        g.fillRect(56, 48, 44, 16);

        g.setColor(new Color(225, 35, 55));
        g.fillRect(0, 74, 70, 18);

        g.setColor(new Color(120, 18, 45));
        g.fillRect(72, 74, 24, 18);
        g.setColor(new Color(245, 70, 110));
        g.fillRect(96, 74, 20, 18);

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
