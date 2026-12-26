package com.davadelux.arachnophobia.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AccessCodeScreen extends Screen {
    private EditBox codeBox;
    private String errorMessage = "";

    public AccessCodeScreen() {
        super(Component.literal("Доступ к настройкам"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        this.codeBox = new EditBox(this.font, cx - 110, cy - 12, 220, 20, Component.literal("Код доступа"));
        this.codeBox.setMaxLength(64);
        this.codeBox.setFocused(true);
        this.addRenderableWidget(this.codeBox);

        this.addRenderableWidget(Button.builder(Component.literal("Разблокировать"), btn -> trySubmit())
                .bounds(cx - 110, cy + 18, 105, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Отмена"), btn -> this.onClose())
                .bounds(cx + 5, cy + 18, 105, 20).build());
    }

    private void trySubmit() {
        String value = this.codeBox == null ? "" : this.codeBox.getValue();
        if (WorldAccessGate.tryUnlockCurrentWorld(value)) {
            Minecraft.getInstance().setScreen(new ArachnophobiaConfigScreen());
        } else {
            this.errorMessage = "Неверный код доступа";
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 257 || keyCode == 335) { // Enter / Numpad Enter
            trySubmit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        int cx = this.width / 2;
        int cy = this.height / 2;

        graphics.drawCenteredString(this.font, this.title, cx, cy - 52, 0xFFFFFF);
        graphics.drawCenteredString(this.font, "Введите код для этого мира:", cx, cy - 32, 0xCCCCCC);

        if (!this.errorMessage.isEmpty()) {
            graphics.drawCenteredString(this.font, this.errorMessage, cx, cy + 48, 0xFF4444);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
