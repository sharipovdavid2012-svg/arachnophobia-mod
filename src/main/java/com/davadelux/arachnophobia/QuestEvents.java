package com.davadelux.arachnophobia;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArachnophobiaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class QuestEvents {
    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && ModItems.SPIDER_COMPASS.isPresent()
                && event.getCrafting().is(ModItems.SPIDER_COMPASS.get())) {
            QuestManager.onCompassCrafted(player);
        }
    }
}
