package com.davadelux.arachnophobia.client;

import com.davadelux.arachnophobia.ArachnophobiaMod;
import com.davadelux.arachnophobia.ModItems;
import com.davadelux.arachnophobia.QuestManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArachnophobiaMod.MOD_ID, value = Dist.CLIENT)
public class QuestHudOverlay {
    @SubscribeEvent
    public static void onRenderHud(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui) {
            return;
        }

        GuiGraphics g = event.getGuiGraphics();
        int cx = mc.getWindow().getGuiScaledWidth() / 2;
        int x0 = cx - 125;
        int y0 = 6;
        int w = 250;
        int h = 24;

        g.fill(x0, y0, x0 + w, y0 + h, 0xB8141414);
        g.renderOutline(x0, y0, w, h, 0xFFAA2222);

        QuestManager.Stage stage = QuestManager.getStage(player.getUUID());
        String text = switch (stage) {
            case CRAFT_COMPASS -> "Квест: Скрафти паучий компас";
            case FIND_CRYSTAL -> "Квест: Найди кристалл (200-300 м)";
            case ACTIVATE_CRYSTAL -> "Квест: ПКМ по кристаллу (2 эсс., самородок, глаз)";
            case COMPLETED -> "На этом пока всё, спасибо за игру";
        };
        g.drawString(mc.font, text, x0 + 8, y0 + 8, 0xFFFFFF, false);

        // Кнопка развернуть справа
        int bx = x0 + w - 68;
        int by = y0 + 4;
        g.fill(bx, by, bx + 62, by + 16, 0xFF7A1C1C);
        g.drawCenteredString(mc.font, "Развернуть", bx + 31, by + 4, 0xFFFFFF);

        // Красная стрелка компаса, если компас в руке/инвентаре
        ItemStack compass = findCompass(player);
        if (!compass.isEmpty() && compass.hasTag() && compass.getTag().getBoolean("HasTarget")) {
            int tx = compass.getTag().getInt("TargetX");
            int tz = compass.getTag().getInt("TargetZ");
            double dx = tx - player.getX();
            double dz = tz - player.getZ();
            double angleToTarget = Math.atan2(dz, dx);
            double playerYaw = Math.toRadians(player.getYRot() + 90.0);
            double rel = angleToTarget - playerYaw;

            int ax = cx;
            int ay = y0 + h + 14;
            int tipX = ax + (int) Math.round(Math.cos(rel) * 10);
            int tipY = ay + (int) Math.round(Math.sin(rel) * 10);
            g.fill(ax - 2, ay - 2, ax + 2, ay + 2, 0xFFFFFFFF);
            g.fill(tipX - 2, tipY - 2, tipX + 2, tipY + 2, 0xFFFF2222);
        }
    }

    private static ItemStack findCompass(Player player) {
        if (player.getMainHandItem().is(ModItems.SPIDER_COMPASS.get())) return player.getMainHandItem();
        if (player.getOffhandItem().is(ModItems.SPIDER_COMPASS.get())) return player.getOffhandItem();
        for (ItemStack s : player.getInventory().items) {
            if (s.is(ModItems.SPIDER_COMPASS.get())) return s;
        }
        return ItemStack.EMPTY;
    }

    @SubscribeEvent
    public static void onMouseClick(CustomizeGuiOverlayEvent event) {
        // Открытие экрана по клавише G проще и надёжнее через ModKeybinds (см. шаг 5)
    }
}
