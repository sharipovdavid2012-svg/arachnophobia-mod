package com.davadelux.arachnophobia.client;

import com.davadelux.arachnophobia.ArachnophobiaMod;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

public final class AnacondaTextureProvider {
    private static ResourceLocation textureLocation;

    private AnacondaTextureProvider() {
    }

    private static int abgr(int r, int g, int b, int a) {
        return ((a & 0xFF) << 24) | ((b & 0xFF) << 16) | ((g & 0xFF) << 8) | (r & 0xFF);
    }

    public static ResourceLocation getOrCreate() {
        if (textureLocation != null) {
            return textureLocation;
        }

        final int w = 64;
        final int h = 32;
        NativeImage image = new NativeImage(w, h, true);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                boolean belly = y >= 20;
                int color;
                if (belly) {
                    int shade = 145 + ((x * 13 + y * 7) % 28);
                    color = abgr(shade, shade - 10, shade - 28, 255);
                } else {
                    boolean diamond = ((x + y) % 16 < 5) || ((x - y + 64) % 16 < 4);
                    boolean scaleEdge = (x % 4 == 0) || (y % 4 == 0);
                    int r = diamond ? 48 : 24;
                    int g = diamond ? 74 : 46;
                    int b = diamond ? 38 : 30;
                    if (scaleEdge) {
                        r = Math.max(8, r - 14);
                        g = Math.max(10, g - 14);
                        b = Math.max(8, b - 10);
                    }
                    color = abgr(r, g, b, 255);
                }
                image.setPixelRGBA(x, y, color);
            }
        }

        int eyeColor = abgr(255, 20, 20, 255);
        for (int dx = 0; dx < 3; dx++) {
            for (int dy = 0; dy < 2; dy++) {
                image.setPixelRGBA(3 + dx, 11 + dy, eyeColor);
                image.setPixelRGBA(3 + dx, 17 + dy, eyeColor);
            }
        }

        DynamicTexture dynamic = new DynamicTexture(image);
        ResourceLocation loc = new ResourceLocation(ArachnophobiaMod.MOD_ID, "dynamic/cave_anaconda");
        Minecraft.getInstance().getTextureManager().register(loc, dynamic);
        textureLocation = loc;
        return textureLocation;
    }
}
