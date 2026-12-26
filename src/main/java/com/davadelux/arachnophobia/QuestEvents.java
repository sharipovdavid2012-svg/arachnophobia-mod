package com.davadelux.arachnophobia;

import com.mojang.logging.LogUtils;
import java.util.Locale;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

@Mod.EventBusSubscriber(modid = ArachnophobiaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class QuestEvents {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final Set<String> TARGET_SPIDERS = Set.of(
            "house_spider",
            "wolf_spider",
            "black_widow",
            "tarantula",
            "weaver_spider",
            "jumper_spider",
            "tank_spider"
    );

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && ModItems.SPIDER_COMPASS.isPresent()
                && event.getCrafting().is(ModItems.SPIDER_COMPASS.get())) {
            QuestManager.onCompassCrafted(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }

        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (key == null) {
            return;
        }

        if (!isTargetSpider(entity, key)) {
            return;
        }

        if (!ModItems.SPIDER_ESSENCE.isPresent()) {
            LOGGER.warn("[Arachnophobia] SPIDER_ESSENCE is not present on death of {}", key);
            return;
        }

        if (entity.level().random.nextFloat() < 0.80F) {
            ItemStack stack = new ItemStack(ModItems.SPIDER_ESSENCE.get(), 1);
            ItemEntity drop = new ItemEntity(
                    entity.level(),
                    entity.getX(),
                    entity.getY() + 0.35,
                    entity.getZ(),
                    stack
            );
            drop.setDefaultPickUpDelay();
            entity.level().addFreshEntity(drop);
            LOGGER.info("[Arachnophobia] Dropped spider_essence (80%) from {}", key);
        }
    }

    private static boolean isTargetSpider(LivingEntity entity, ResourceLocation key) {
        if (entity instanceof CaveAnacondaEntity) {
            return false;
        }
        String path = key.getPath().toLowerCase(Locale.ROOT);
        if (path.contains("anaconda") || path.contains("snake")) {
            return false;
        }
        if (ArachnophobiaMod.MOD_ID.equals(key.getNamespace())) {
            return TARGET_SPIDERS.contains(path)
                    || path.contains("spider")
                    || path.contains("widow")
                    || path.contains("tarantula")
                    || path.contains("weaver")
                    || path.contains("jumper")
                    || path.contains("tank");
        }
        return false;
    }
}
