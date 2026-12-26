package com.davadelux.arachnophobia.client;

import com.davadelux.arachnophobia.ArachnophobiaMod;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

public final class PixelEyeTexture {
    public static final ResourceLocation LOCATION =
            new ResourceLocation(ArachnophobiaMod.MOD_ID, "textures/item/spider_essence_runtime.png");

    private static boolean registered = false;

    private static final String[] GRID = {
            "................",
            "................",
            "....KKKKKK......",
            "..KKDDDDDDKK....",
            ".KDDDRRRRRDDK...",
            "KDRRRBBBBBRRRDK.",
            "KDRRBBKKKKBBRRDK",
            "KDRRBKWKKKBBRRDK",
            "KDRRBBKKKKBBRRDK",
            "KDRRRBBBBBRRRDK.",
            ".KDDDRRRRRDDK...",
            "..KKDDDDDDKK....",
            "....KKKKKK......",
            "................",
            "................",
            "................"
    };

    private PixelEyeTexture() {}

    public static void ensureRegistered() {
        if (registered) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return;
        }

        NativeImage image = new NativeImage(NativeImage.Format.RGBA, 16, 16, false);
        for (int y = 0; y < 16; y++) {
            String row = GRID[y];
            for (int x = 0; x < 16; x++) {
                int abgr = colorToAbgr(row.charAt(x));
                image.setPixelRGBA(x, y, abgr);
            }
        }

        mc.getTextureManager().register(LOCATION, new DynamicTexture(image));
        registered = true;
    }

    // NativeImage.setPixelRGBA в 1.20.1 ждёт порядок байт ABGR
    private static int colorToAbgr(char code) {
        return switch (code) {
            case 'K' -> 0xFF0C0A0C; // чёрный контур/зрачок
            case 'D' -> 0xFF10085A; // тёмно-бордовый
            case 'R' -> 0xFF1C10B9; // красный
            case 'B' -> 0xFF3026FF; // яркий красный
            case 'W' -> 0xFFD7D2FF; // пиксельный блик
            default -> 0x00000000;  // прозрачно
        };
    }
}
