package com.davadelux.arachnophobia.client;

import com.davadelux.arachnophobia.QuestManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class QuestScreen extends Screen {
    public QuestScreen() {
        super(Component.literal("Квесты Arachnophobia"));
    }

    @Override
    protected void init() {
        int w = 120;
        this.addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> this.onClose())
                .bounds(this.width / 2 - w / 2, this.height - 36, w, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        int cx = this.width / 2;

        g.drawCenteredString(this.font, "Квест-помощник Arachnophobia", cx, 24, 0xFFFFFF);

        QuestManager.Stage stage = this.minecraft != null && this.minecraft.player != null
                ? QuestManager.getStage(this.minecraft.player.getUUID())
                : QuestManager.Stage.CRAFT_COMPASS;

        String s1 = (stage.ordinal() > 0 ? "[OK] " : "1. ") + "Скрафтить паучий компас (плюсиком на верстаке)";
        String s2 = (stage.ordinal() > 1 ? "[OK] " : "2. ") + "Найти кристалл (200-300 блоков, красная стрелка компаса)";
        String s3 = (stage.ordinal() > 2 ? "[OK] " : "3. ") + "ПКМ по кристаллу: 2 эссенции + 1 золотой самородок + 1 глаз";

        g.drawString(this.font, s1, cx - 180, 56, 0xE0E0E0, false);
        g.drawString(this.font, s2, cx - 180, 74, 0xE0E0E0, false);
        g.drawString(this.font, s3, cx - 180, 92, 0xE0E0E0, false);

        if (stage == QuestManager.Stage.COMPLETED) {
            g.drawCenteredString(this.font, "На этом пока всё, спасибо за игру", cx, 118, 0xFFD700);
        }

        // Схема крафта 3x3
        int gx = cx - 48;
        int gy = 136;
        g.drawString(this.font, "Крафт паучьего компаса:", gx - 10, gy - 14, 0xFF5555, false);
        String[][] grid = {
                {"", "Незерак", ""},
                {"Пауч.глаз", "Жел.слиток", "Эссенция"},
                {"", "Огниво", ""}
        };
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                int x0 = gx + c * 36;
                int y0 = gy + r * 28;
                g.fill(x0, y0, x0 + 34, y0 + 26, 0xAA222222);
                g.renderOutline(x0, y0, 34, 26, 0xFF777777);
                if (!grid[r][c].isEmpty()) {
                    g.drawCenteredString(this.font, grid[r][c], x0 + 17, y0 + 9, 0xFFFFFF);
                }
            }
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
