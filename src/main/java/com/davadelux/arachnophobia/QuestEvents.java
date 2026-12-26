package com.davadelux.arachnophobia;

import java.util.Locale;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = ArachnophobiaMod.MOD_ID)
public class QuestEvents {
    // ID мобов из твоего мода (в нижнем регистре, без префикса arachnophobia:)
    private static final Set<String> TARGET_SPIDERS = Set.of(
            "house_spider",
            "wolf_spider",
            "black_widow",
            "tarantula",
            "weaver_spider",
            "jumper_spider",
            "tank_spider",
            "horror_spider",
            "stalker_spider"
    );

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && ModItems.SPIDER_COMPASS.isPresent()
                && event.getCrafting().is(ModItems.SPIDER_COMPASS.get())) {
            QuestManager.onCompassCrafted(player);
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }
        if (!ModItems.SPIDER_ESSENCE.isPresent()) {
            return;
        }
        if (!isModSpider(entity)) {
            return;
        }
        if (entity.level().random.nextFloat() < 0.50F) {
            ItemStack stack = new ItemStack(ModItems.SPIDER_ESSENCE.get(), 1);
            ItemEntity drop = new ItemEntity(
                    entity.level(),
                    entity.getX(),
                    entity.getY() + 0.35,
                    entity.getZ(),
                    stack
            );
            drop.setDefaultPickUpDelay();
            event.getDrops().add(drop);
        }
    }

    private static boolean isModSpider(LivingEntity entity) {
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (key == null || !ArachnophobiaMod.MOD_ID.equals(key.getNamespace())) {
            return false;
        }
        String path = key.getPath().toLowerCase(Locale.ROOT);
        if (path.contains("anaconda") || path.contains("snake")) {
            return false;
        }
        return TARGET_SPIDERS.contains(path) || path.contains("spider") || path.contains("widow");
    }
}
