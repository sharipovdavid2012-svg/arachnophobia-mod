package com.davadelux.arachnophobia.client;

import com.davadelux.arachnophobia.ArachnophobiaMod;
import com.davadelux.arachnophobia.SpiderKind;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

public class ProceduralSpiderTexture {
    private static final Map<SpiderKind, ResourceLocation> CACHE = new EnumMap<>(SpiderKind.class);

    public static ResourceLocation get(SpiderKind kind) {
        return CACHE.computeIfAbsent(kind, ProceduralSpiderTexture::generate);
    }

    private static ResourceLocation generate(SpiderKind kind) {
        int size = 64;
        NativeImage img = new NativeImage(NativeImage.Format.RGBA, size, size, false);
        Random rand = new Random(kind.ordinal() * 1337L + 42L);

        int pr = (kind.primaryColor >> 16) & 0xFF;
        int pg = (kind.primaryColor >> 8) & 0xFF;
        int pb = kind.primaryColor & 0xFF;

        int sr = (kind.secondaryColor >> 16) & 0xFF;
        int sg = (kind.secondaryColor >> 8) & 0xFF;
        int sb = kind.secondaryColor & 0xFF;

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float noise = rand.nextFloat();
                boolean stripe = (kind == SpiderKind.WOLF && (x % 6 < 2))
                        || (kind == SpiderKind.WEAVER && ((x + y) % 8 < 2));
                boolean hair = (kind == SpiderKind.TARANTULA || kind == SpiderKind.HOUSE) && noise > 0.72f;

                int r = stripe || hair ? sr : pr;
                int g = stripe || hair ? sg : pg;
                int b = stripe || hair ? sb : pb;

                int jitter = (int) ((noise - 0.5f) * 24);
                r = clamp(r + jitter);
                g = clamp(g + jitter);
                b = clamp(b + jitter);

                if (kind == SpiderKind.WIDOW && x >= 10 && x <= 14 && y >= 14 && y <= 20) {
                    r = 255; g = 20; b = 20;
                }

                if (y >= 4 && y <= 8 && (x == 6 || x == 9 || x == 12 || x == 15)) {
                    r = (kind.eyeColor >> 16) & 0xFF;
                    g = (kind.eyeColor >> 8) & 0xFF;
                    b = kind.eyeColor & 0xFF;
                }

                int abgr = (0xFF << 24) | (b << 16) | (g << 8) | r;
                img.setPixelRGBA(x, y, abgr);
            }
        }

        DynamicTexture dyn = new DynamicTexture(img);
        return Minecraft.getInstance().getTextureManager()
                .register(ArachnophobiaMod.MOD_ID + "_spider_" + kind.name().toLowerCase(), dyn);
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
