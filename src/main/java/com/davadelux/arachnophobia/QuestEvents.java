package com.davadelux.arachnophobia;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArachnophobiaMod.MOD_ID)
public class QuestEvents {
    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getCrafting().is(ModItems.SPIDER_COMPASS.get())) {
            QuestManager.onCompassCrafted(player);
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }
        if (entity instanceof HouseSpiderEntity
                || entity instanceof WolfSpiderEntity
                || entity instanceof BlackWidowEntity
                || entity instanceof TarantulaEntity
                || entity instanceof WeaverSpiderEntity
                || entity instanceof JumperSpiderEntity
                || entity instanceof TankSpiderEntity) {
            if (entity.level().random.nextFloat() < 0.40F) {
                entity.spawnAtLocation(ModItems.SPIDER_ESSENCE.get());
            }
        }
    }
}
