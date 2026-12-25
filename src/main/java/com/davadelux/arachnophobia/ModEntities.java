package com.davadelux.arachnophobia;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ArachnophobiaMod.MOD_ID);

    public static final RegistryObject<EntityType<HorrorSpiderEntity>> HOUSE_SPIDER =
            ENTITIES.register("house_spider", () -> EntityType.Builder.<HorrorSpiderEntity>of(
                    (type, level) -> new HorrorSpiderEntity(type, level, SpiderKind.HOUSE), MobCategory.MONSTER)
                    .sized(1.6F, 1.1F).build("house_spider"));

    public static final RegistryObject<EntityType<HorrorSpiderEntity>> WOLF_SPIDER =
            ENTITIES.register("wolf_spider", () -> EntityType.Builder.<HorrorSpiderEntity>of(
                    (type, level) -> new HorrorSpiderEntity(type, level, SpiderKind.WOLF), MobCategory.MONSTER)
                    .sized(1.6F, 1.1F).build("wolf_spider"));

    public static final RegistryObject<EntityType<HorrorSpiderEntity>> BLACK_WIDOW =
            ENTITIES.register("black_widow", () -> EntityType.Builder.<HorrorSpiderEntity>of(
                    (type, level) -> new HorrorSpiderEntity(type, level, SpiderKind.WIDOW), MobCategory.MONSTER)
                    .sized(1.4F, 0.9F).build("black_widow"));

    public static final RegistryObject<EntityType<HorrorSpiderEntity>> TARANTULA =
            ENTITIES.register("tarantula", () -> EntityType.Builder.<HorrorSpiderEntity>of(
                    (type, level) -> new HorrorSpiderEntity(type, level, SpiderKind.TARANTULA), MobCategory.MONSTER)
                    .sized(2.1F, 1.35F).build("tarantula"));

    public static final RegistryObject<EntityType<HorrorSpiderEntity>> WEAVER_SPIDER =
            ENTITIES.register("weaver_spider", () -> EntityType.Builder.<HorrorSpiderEntity>of(
                    (type, level) -> new HorrorSpiderEntity(type, level, SpiderKind.WEAVER), MobCategory.MONSTER)
                    .sized(1.45F, 0.95F).build("weaver_spider"));

    public static final RegistryObject<EntityType<HorrorSpiderEntity>> JUMPER_SPIDER =
            ENTITIES.register("jumper_spider", () -> EntityType.Builder.<HorrorSpiderEntity>of(
                    (type, level) -> new HorrorSpiderEntity(type, level, SpiderKind.JUMPER), MobCategory.MONSTER)
                    .sized(1.0F, 0.75F).build("jumper_spider"));

    public static final RegistryObject<EntityType<TankSpiderEntity>> TANK_SPIDER =
            ENTITIES.register("tank_spider", () -> EntityType.Builder.<TankSpiderEntity>of(
                    TankSpiderEntity::new, MobCategory.MONSTER)
                    .sized(1.4F, 0.9F).build("tank_spider"));
}
