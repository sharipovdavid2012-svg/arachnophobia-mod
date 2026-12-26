package com.davadelux.arachnophobia;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = ArachnophobiaMod.MOD_ID)
public class QuestEvents {
    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getCrafting().is(ModItems.SPIDER_COMPASS.get())) {
            QuestManager.onCompassCrafted(player);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }
        if (!isModSpider(entity)) {
            return;
        }
        if (entity.level().random.nextFloat() < 0.40F) {
            entity.spawnAtLocation(ModItems.SPIDER_ESSENCE.get());
        }
    }

    private static boolean isModSpider(LivingEntity entity) {
        if (entity instanceof CaveAnacondaEntity) {
            return false;
        }
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (key == null || !ArachnophobiaMod.MOD_ID.equals(key.getNamespace())) {
            return false;
        }
        return key.getPath().contains("spider") || key.getPath().contains("widow");
    }
}
