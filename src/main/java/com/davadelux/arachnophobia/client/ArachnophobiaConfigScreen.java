package com.davadelux.arachnophobia.client;

import com.davadelux.arachnophobia.ModConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.widget.ForgeSlider;

public class ArachnophobiaConfigScreen extends Screen {
    private boolean useMinutes = true;
    private ForgeSlider intervalSlider;

    public ArachnophobiaConfigScreen() {
        super(Component.literal("Arachnophobia — Настройки"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = 26;

        this.addRenderableWidget(Button.builder(
                Component.literal(useMinutes ? "Ед.: Минуты" : "Ед.: Секунды"),
                btn -> {
                    saveCurrentInterval();
                    useMinutes = !useMinutes;
                    rebuildWidgets();
                }).bounds(cx - 155, y, 115, 20).build());

        int currentSec = ModConfig.EVENT_INTERVAL_SECONDS.get();
        double minVal = useMinutes ? (5.0 / 60.0) : 5.0;
        double maxVal = useMinutes ? 100.0 : 6000.0;
        double initVal = useMinutes ? (currentSec / 60.0) : currentSec;

        this.intervalSlider = new ForgeSlider(
                cx - 35, y, 190, 20,
                Component.literal("Интервал: "),
                Component.literal(useMinutes ? " мин" : " сек"),
                minVal, maxVal, initVal, useMinutes ? 0.05 : 1.0, 2, true
        );
        this.addRenderableWidget(this.intervalSlider);

        y += 24;
        boolean night = ModConfig.NIGHT_NATURAL_SPAWN.get();
        this.addRenderableWidget(Button.builder(
                Component.literal("Ночной спавн в мире: " + (night ? "ВКЛ" : "ВЫКЛ")),
                btn -> {
                    ModConfig.NIGHT_NATURAL_SPAWN.set(!ModConfig.NIGHT_NATURAL_SPAWN.get());
                    rebuildWidgets();
                }).bounds(cx - 155, y, 310, 20).build());

        y += 26;
        y = addChanceSlider(cx, y, "Домовой", ModConfig.CHANCE_HOUSE);
        y = addChanceSlider(cx, y, "Волк", ModConfig.CHANCE_WOLF);
        y = addChanceSlider(cx, y, "Чёрная вдова", ModConfig.CHANCE_BLACK_WIDOW);
        y = addChanceSlider(cx, y, "Тарантул", ModConfig.CHANCE_TARANTULA);
        y = addChanceSlider(cx, y, "Ткач", ModConfig.CHANCE_WEAVER);
        y = addChanceSlider(cx, y, "Прыгун", ModConfig.CHANCE_JUMPER);
        y = addChanceSlider(cx, y, "Танк", ModConfig.CHANCE_TANK);

        this.addRenderableWidget(Button.builder(Component.literal("Сохранить и закрыть"), btn -> {
            saveCurrentInterval();
            try {
                ModConfig.SPEC.save();
            } catch (Exception ignored) {
            }
            this.onClose();
        }).bounds(cx - 90, this.height - 28, 180, 20).build());
    }

    private void saveCurrentInterval() {
        if (this.intervalSlider == null) {
            return;
        }
        double raw = this.intervalSlider.getValue();
        int sec = useMinutes ? (int) Math.round(raw * 60.0) : (int) Math.round(raw);
        sec = Math.max(5, Math.min(6000, sec));
        ModConfig.EVENT_INTERVAL_SECONDS.set(sec);
    }

    private int addChanceSlider(int cx, int y, String label, net.minecraftforge.common.ForgeConfigSpec.IntValue cfg) {
        ForgeSlider slider = new ForgeSlider(
                cx - 155, y, 310, 20,
                Component.literal(label + ": "),
                Component.literal("%"),
                0, 100, cfg.get(), 1.0, 0, true
        ) {
            @Override
            protected void applyValue() {
                super.applyValue();
                cfg.set((int) Math.round(this.getValue()));
            }
        };
        this.addRenderableWidget(slider);
        return y + 22;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
