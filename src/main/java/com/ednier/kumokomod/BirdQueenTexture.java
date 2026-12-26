package com.ednier.kumokomod;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public class BirdQueenTexture {
    private static ResourceLocation cachedTex;

    public static ResourceLocation get() {
        if (cachedTex != null) return cachedTex;
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        g.setColor(new Color(95, 102, 112));
        g.fillRect(0, 0, 128, 128);

        g.setColor(new Color(210, 226, 238));
        g.fillRect(0, 0, 28, 32);

        g.setColor(new Color(18, 20, 26));
        g.fillRect(7, 7, 7, 2);
        g.fillRect(7, 9, 1, 2);
        g.fillRect(13, 9, 1, 2);

        g.setColor(new Color(150, 35, 65));
        g.fillRect(8, 10, 2, 2);
        g.fillRect(11, 10, 2, 2);

        g.setColor(new Color(255, 255, 255));
        g.fillRect(8, 10, 1, 1);
        g.fillRect(11, 10, 1, 1);

        g.setColor(new Color(18, 20, 26));
        g.fillRect(28, 0, 22, 16);

        g.setColor(new Color(135, 155, 175));
        g.fillRect(20, 16, 14, 14);
        g.fillRect(0, 32, 36, 14);

        g.setColor(new Color(235, 238, 242));
        g.fillRect(0, 48, 56, 32);

        g.setColor(new Color(45, 42, 50));
        g.fillRect(14, 62, 5, 4);
        g.fillRect(23, 62, 5, 4);
        g.fillRect(15, 70, 12, 3);

        g.setColor(new Color(145, 148, 155));
        g.fillRect(58, 48, 66, 24);
        g.setColor(new Color(65, 68, 74));
        g.fillRect(58, 72, 66, 16);

        g.setColor(new Color(85, 75, 60));
        g.fillRect(0, 82, 30, 16);

        g.dispose();
        cachedTex = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("bird_queen_tex", new DynamicTexture(img));
        return cachedTex;
    }
}
