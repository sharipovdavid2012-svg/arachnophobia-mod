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
                int argb;
                if (belly) {
                    int shade = 155 + ((x * 13 + y * 7) % 30);
                    argb = 0xFF000000 | (shade << 16) | ((shade - 8) << 8) | (shade - 24);
                } else {
                    boolean diamond = ((x + y) % 16 < 5) || ((x - y + 64) % 16 < 4);
                    boolean scaleEdge = (x % 4 == 0) || (y % 4 == 0);
                    int r = diamond ? 42 : 24;
                    int g = diamond ? 64 : 44;
                    int b = diamond ? 36 : 30;
                    if (scaleEdge) {
                        r = Math.max(8, r - 14);
                        g = Math.max(10, g - 14);
                        b = Math.max(8, b - 10);
                    }
                    argb = 0xFF000000 | (r << 16) | (g << 8) | b;
                }
                image.setPixelRGBA(x, y, argb);
            }
        }

        // Горящие ядовито-красные глаза у головы (левая часть атласа)
        int eyeColor = 0xFFFF1A1A;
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
