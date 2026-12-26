package com.davadelux.arachnophobia.client;

import com.davadelux.arachnophobia.ModItems;
import com.davadelux.arachnophobia.QuestManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class QuestScreen extends Screen {
    public QuestScreen() {
        super(Component.literal("Квесты Arachnophobia"));
    }

    @Override
    protected void init() {
        int w = 130;
        this.addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> this.onClose())
                .bounds(this.width / 2 - w / 2, this.height - 32, w, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        int cx = this.width / 2;

        g.drawCenteredString(this.font, "Квест-помощник Arachnophobia", cx, 16, 0xFFFFFF);

        QuestManager.Stage stage = this.minecraft != null && this.minecraft.player != null
                ? QuestManager.getStage(this.minecraft.player.getUUID())
                : QuestManager.Stage.CRAFT_COMPASS;

        int listLeft = Math.max(16, cx - 210);
        g.drawString(this.font, (stage.ordinal() > 0 ? "[OK] " : "1. ") + "Скрафтить паучий компас (плюсиком)", listLeft, 36, 0xE0E0E0, false);
        g.drawString(this.font, (stage.ordinal() > 1 ? "[OK] " : "2. ") + "Найти кристалл (200-300 блоков, красная стрелка)", listLeft, 50, 0xE0E0E0, false);
        g.drawString(this.font, (stage.ordinal() > 2 ? "[OK] " : "3. ") + "ПКМ по кристаллу: 2 эссенции + самородок + глаз", listLeft, 64, 0xE0E0E0, false);

        if (stage == QuestManager.Stage.COMPLETED) {
            g.drawCenteredString(this.font, "На этом пока всё, спасибо за игру", cx, 80, 0xFFD700);
        }

        int cellW = 86;
        int cellH = 34;
        int gap = 6;
        int gridW = cellW * 3 + gap * 2;
        int gx = cx - gridW / 2;
        int gy = 108;

        g.drawCenteredString(this.font, "Крафт паучьего компаса:", cx, gy - 14, 0xFF5555);

        PixelEyeTexture.ensureRegistered();

        ItemStack[][] icons = {
                {ItemStack.EMPTY, new ItemStack(Items.NETHERRACK), ItemStack.EMPTY},
                {new ItemStack(Items.SPIDER_EYE), new ItemStack(Items.IRON_INGOT), ItemStack.EMPTY},
                {ItemStack.EMPTY, new ItemStack(Items.FLINT_AND_STEEL), ItemStack.EMPTY}
        };
        String[][] labels = {
                {"", "Незерак", ""},
                {"Глаз", "Слиток", "Эссенция"},
                {"", "Огниво", ""}
        };

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                int x0 = gx + c * (cellW + gap);
                int y0 = gy + r * (cellH + gap);
                g.fill(x0, y0, x0 + cellW, y0 + cellH, 0xCC1E1E1E);
                g.renderOutline(x0, y0, cellW, cellH, 0xFF777777);

                if (r == 1 && c == 2) {
                    if (ModItems.SPIDER_ESSENCE.isPresent()) {
                        g.renderItem(new ItemStack(ModItems.SPIDER_ESSENCE.get()), x0 + 6, y0 + 9);
                    } else {
                        g.blit(PixelEyeTexture.LOCATION, x0 + 6, y0 + 9, 0, 0, 16, 16, 16, 16);
                    }
                    g.drawString(this.font, labels[r][c], x0 + 28, y0 + 13, 0xFFFFFF, false);
                    continue;
                }

                ItemStack stack = icons[r][c];
                if (!stack.isEmpty()) {
                    g.renderItem(stack, x0 + 6, y0 + 9);
                    g.drawString(this.font, labels[r][c], x0 + 28, y0 + 13, 0xFFFFFF, false);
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
