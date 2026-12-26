package com.ednier.kumokomod;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public class DragonQueenTexture {
    private static ResourceLocation cachedTex;

    public static ResourceLocation get() {
        if (cachedTex != null) return cachedTex;
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        g.setColor(new Color(85, 18, 28));
        g.fillRect(0, 0, 128, 128);

        g.setColor(new Color(246, 224, 214));
        g.fillRect(0, 0, 28, 32);

        g.setColor(new Color(25, 14, 20));
        g.fillRect(7, 7, 7, 2);
        g.fillRect(7, 9, 1, 2);
        g.fillRect(13, 9, 1, 2);

        g.setColor(new Color(245, 185, 30));
        g.fillRect(8, 10, 2, 2);
        g.fillRect(11, 10, 2, 2);

        g.setColor(new Color(255, 250, 220));
        g.fillRect(8, 10, 1, 1);
        g.fillRect(11, 10, 1, 1);

        g.setColor(new Color(235, 135, 145));
        g.fillRect(8, 12, 1, 1);
        g.fillRect(12, 12, 1, 1);

        g.setColor(new Color(185, 45, 65));
        g.fillRect(10, 13, 1, 1);

        g.setColor(new Color(165, 24, 42));
        g.fillRect(20, 16, 14, 14);
        g.fillRect(0, 32, 36, 14);

        g.setColor(new Color(30, 15, 22));
        g.fillRect(28, 0, 22, 16);
        g.setColor(new Color(230, 195, 120));
        g.fillRect(50, 0, 30, 16);

        g.setColor(new Color(115, 22, 34));
        g.fillRect(0, 48, 64, 30);
        g.setColor(new Color(242, 225, 175));
        g.fillRect(0, 78, 64, 18);

        g.setColor(new Color(25, 15, 22));
        g.fillRect(64, 48, 56, 30);

        g.dispose();
        cachedTex = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("dragon_queen_tex", new DynamicTexture(img));
        return cachedTex;
    }
}
