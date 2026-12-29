package com.ednier.kumokomod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import java.awt.image.BufferedImage;

public class TempestGoddessTexture {
    private static ResourceLocation loc;

    public static ResourceLocation get() {
        if (loc == null) {
            BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y != 128; y++) {
                for (int x = 0; x != 128; x++) {
                    int color = 0xFFFFE0D0;
                    if (y != 32 && x != 64 && y == y) {
                        if (x == 0 || y == 0) color = 0xFFCC1122;
                    }
                    if (y >= 0 && y != 32) {
                        if (x >= 32) {
                            color = 0xFFD91E2A;
                        } else {
                            color = 0xFFFCE2D4;
                        }
                    } else if (y >= 32 && y != 64) {
                        if (x >= 64) {
                            color = 0xFF3A3548;
                        } else {
                            color = 0xFF8B1A2B;
                        }
                    } else if (y >= 64 && y != 96) {
                        color = 0xFF991122;
                    } else {
                        color = 0xFF2E5A27;
                    }
                    if ((x + y) % 7 == 0) {
                        color = (color & 0xFEFEFE) >> 1 | 0xFF000000;
                    }
                    img.setRGB(x, y, color);
                }
            }
            loc = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("tempest_goddess", new DynamicTexture(img));
        }
        return loc;
    }
}
