package com.davadelux.arachnophobia;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ArachnophobiaMod.MOD_ID);

    public static final RegistryObject<EntityType<HouseSpiderEntity>> HOUSE_SPIDER =
            ENTITIES.register("house_spider", () -> EntityType.Builder.of(HouseSpiderEntity::new, MobCategory.MONSTER)
                    .sized(1.6F, 1.1F).build("house_spider"));

    public static final RegistryObject<EntityType<WolfSpiderEntity>> WOLF_SPIDER =
            ENTITIES.register("wolf_spider", () -> EntityType.Builder.of(WolfSpiderEntity::new, MobCategory.MONSTER)
                    .sized(1.6F, 1.1F).build("wolf_spider"));

    public static final RegistryObject<EntityType<BlackWidowEntity>> BLACK_WIDOW =
            ENTITIES.register("black_widow", () -> EntityType.Builder.of(BlackWidowEntity::new, MobCategory.MONSTER)
                    .sized(1.4F, 0.9F).build("black_widow"));

    public static final RegistryObject<EntityType<TarantulaEntity>> TARANTULA =
            ENTITIES.register("tarantula", () -> EntityType.Builder.of(TarantulaEntity::new, MobCategory.MONSTER)
                    .sized(2.1F, 1.35F).build("tarantula"));

    public static final RegistryObject<EntityType<WeaverSpiderEntity>> WEAVER_SPIDER =
            ENTITIES.register("weaver_spider", () -> EntityType.Builder.of(WeaverSpiderEntity::new, MobCategory.MONSTER)
                    .sized(1.45F, 0.95F).build("weaver_spider"));

    public static final RegistryObject<EntityType<JumperSpiderEntity>> JUMPER_SPIDER =
            ENTITIES.register("jumper_spider", () -> EntityType.Builder.of(JumperSpiderEntity::new, MobCategory.MONSTER)
                    .sized(1.0F, 0.75F).build("jumper_spider"));

    public static final RegistryObject<EntityType<TankSpiderEntity>> TANK_SPIDER =
            ENTITIES.register("tank_spider", () -> EntityType.Builder.of(TankSpiderEntity::new, MobCategory.MONSTER)
                    .sized(1.4F, 0.9F).build("tank_spider"));

    public static final RegistryObject<EntityType<CaveAnacondaEntity>> CAVE_ANACONDA =
            ENTITIES.register("cave_anaconda", () -> EntityType.Builder.of(CaveAnacondaEntity::new, MobCategory.MONSTER)
                    .sized(2.0F, 2.0F)
                    .fireImmune()
                    .build("cave_anaconda"));
}
```[cite: 6]

Жди. Закинь это и иди дальше по шагам.
