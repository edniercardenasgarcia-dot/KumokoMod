package com.ednier.kumokomod;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public class BeeQueenTexture {
    private static ResourceLocation cachedTex;

    public static ResourceLocation get() {
        if (cachedTex != null) return cachedTex;
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        g.setColor(new Color(22, 18, 24));
        g.fillRect(0, 0, 128, 128);

        g.setColor(new Color(252, 224, 155));
        g.fillRect(0, 0, 28, 32);

        g.setColor(new Color(25, 20, 28));
        g.fillRect(7, 7, 7, 2);
        g.fillRect(7, 9, 1, 2);
        g.fillRect(13, 9, 1, 2);

        g.setColor(new Color(45, 145, 235));
        g.fillRect(8, 10, 2, 2);
        g.fillRect(11, 10, 2, 2);

        g.setColor(new Color(255, 255, 255));
        g.fillRect(8, 10, 1, 1);
        g.fillRect(11, 10, 1, 1);

        g.setColor(new Color(240, 130, 145));
        g.fillRect(8, 12, 1, 1);
        g.fillRect(12, 12, 1, 1);

        g.setColor(new Color(180, 40, 65));
        g.fillRect(10, 13, 1, 1);

        g.setColor(new Color(245, 195, 30));
        g.fillRect(20, 16, 14, 14);
        g.fillRect(0, 32, 36, 14);

        g.setColor(new Color(24, 20, 26));
        g.fillRect(28, 0, 22, 16);
        g.setColor(new Color(255, 215, 40));
        g.fillRect(50, 0, 30, 16);

        g.setColor(new Color(245, 195, 30));
        g.fillRect(0, 48, 60, 34);
        g.setColor(new Color(22, 18, 24));
        g.fillRect(0, 54, 60, 5);
        g.fillRect(0, 65, 60, 5);
        g.fillRect(0, 76, 60, 5);

        g.setColor(new Color(235, 248, 255, 180));
        g.fillRect(62, 48, 50, 30);

        g.dispose();
        cachedTex = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("bee_queen_tex", new DynamicTexture(img));
        return cachedTex;
    }
}
