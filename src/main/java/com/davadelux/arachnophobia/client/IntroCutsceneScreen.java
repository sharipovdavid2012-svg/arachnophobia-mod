package com.davadelux.arachnophobia.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class IntroCutsceneScreen extends Screen {
    private final Screen nextScreen;
    private int ticks = 0;

    // Тайминги в тиках (20 тиков = 1 сек):
    // 0..10   : чёрный экран
    // 10..35  : плавное появление "DavaDelux Presents"
    // 35..65  : удержание текста
    // 65..90  : плавное исчезновение текста
    // 90..118 : резкий значок красной молнии
    // 118..140: затемнение до чёрного и переход в меню
    private static final int TOTAL_TICKS = 140;

    public IntroCutsceneScreen(Screen nextScreen) {
        super(Component.literal("Intro"));
        this.nextScreen = nextScreen;
    }

    @Override
    public void tick() {
        ticks++;
        if (ticks >= TOTAL_TICKS && this.minecraft != null) {
            this.minecraft.setScreen(this.nextScreen);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256 && this.minecraft != null) { // ESC — пропустить
            this.minecraft.setScreen(this.nextScreen);
            return true;
        }
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float t = ticks + partialTick;
        int w = this.width;
        int h = this.height;
        int cx = w / 2;
        int cy = h / 2;

        // Базовый чёрный фон
        graphics.fill(0, 0, w, h, 0xFF000000);

        RenderSystem.enableBlend();

        // Фаза текста "DavaDelux Presents"
        if (t >= 10 && t < 90) {
            float alpha;
            if (t < 35) {
                alpha = (t - 10f) / 25f;
            } else if (t <= 65) {
                alpha = 1f;
            } else {
                alpha = 1f - ((t - 65f) / 25f);
            }
            alpha = clamp01(alpha);
            int a = (int) (alpha * 255f);
            int color = (a << 24) | 0xFFFFFF;
            graphics.drawCenteredString(this.font, "DavaDelux Presents", cx, cy - 4, color);
        }

        // Резкий значок красной молнии
        if (t >= 90 && t < 126) {
            drawRedLightning(graphics, cx, cy);
        }

        // Финальное затемнение
        if (t >= 118) {
            float fade = clamp01((t - 118f) / 22f);
            int a = (int) (fade * 255f);
            graphics.fill(0, 0, w, h, (a << 24));
        }

        RenderSystem.disableBlend();
    }

    private void drawRedLightning(GuiGraphics g, int cx, int cy) {
        // Простой резкий зигзаг молнии из прямоугольников (без внешних картинок)
        g.fill(cx + 4, cy - 28, cx + 18, cy - 22, 0xFFFF1E1E);
        g.fill(cx - 2, cy - 22, cx + 14, cy - 12, 0xFFFF2B2B);
        g.fill(cx - 10, cy - 12, cx + 8, cy - 2, 0xFFFF1414);
        g.fill(cx - 4, cy - 2, cx + 12, cy + 8, 0xFFFF3838);
        g.fill(cx - 16, cy + 8, cx + 2, cy + 18, 0xFFFF1414);
        g.fill(cx - 12, cy + 18, cx - 4, cy + 28, 0xFFFF0000);
    }

    private float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}
