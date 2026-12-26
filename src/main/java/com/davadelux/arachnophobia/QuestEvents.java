package com.davadelux.arachnophobia;

import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = ArachnophobiaMod.MOD_ID)
public class QuestEvents {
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
        if (!isOneOfSevenSpiders(entity)) {
            return;
        }
        if (!ModItems.SPIDER_ESSENCE.isPresent()) {
            return;
        }
        if (entity.level().random.nextFloat() < 0.50F) {
            ItemEntity drop = new ItemEntity(
                    entity.level(),
                    entity.getX(),
                    entity.getY() + 0.25,
                    entity.getZ(),
                    ModItems.SPIDER_ESSENCE.get().getDefaultInstance()
            );
            event.getDrops().add(drop);
        }
    }

    private static boolean isOneOfSevenSpiders(LivingEntity entity) {
        if (entity instanceof CaveAnacondaEntity) {
            return false;
        }
        if (entity instanceof HouseSpiderEntity
                || entity instanceof WolfSpiderEntity
                || entity instanceof BlackWidowEntity
                || entity instanceof TarantulaEntity
                || entity instanceof WeaverSpiderEntity
                || entity instanceof JumperSpiderEntity
                || entity instanceof TankSpiderEntity) {
            return true;
        }
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return key != null
                && ArachnophobiaMod.MOD_ID.equals(key.getNamespace())
                && TARGET_SPIDERS.contains(key.getPath());
    }
}
