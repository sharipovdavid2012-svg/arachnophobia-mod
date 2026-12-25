package com.davadelux.arachnophobia;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ArachnophobiaMod.MOD_ID)
public class ArachnophobiaMod {
    public static final String MOD_ID = "arachnophobia";

    public ArachnophobiaMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITIES.register(modEventBus);
        modEventBus.addListener(this::registerAttributes);
        MinecraftForge.EVENT_BUS.register(new SpiderWaveSpawner());
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.HOUSE_SPIDER.get(), HorrorSpiderEntity.createAttributes(24.0D, 0.30D, 6.0D).build());
        event.put(ModEntities.WOLF_SPIDER.get(), HorrorSpiderEntity.createAttributes(32.0D, 0.30D, 6.0D).build());
        event.put(ModEntities.BLACK_WIDOW.get(), HorrorSpiderEntity.createAttributes(40.0D, 0.45D, 8.0D).build());
        event.put(ModEntities.TARANTULA.get(), HorrorSpiderEntity.createAttributes(48.0D, 0.24D, 9.0D).build());
        event.put(ModEntities.WEAVER_SPIDER.get(), HorrorSpiderEntity.createAttributes(28.0D, 0.30D, 5.0D).build());
        event.put(ModEntities.JUMPER_SPIDER.get(), HorrorSpiderEntity.createAttributes(20.0D, 0.36D, 5.0D).build());
        event.put(ModEntities.TANK_SPIDER.get(), TankSpiderEntity.createTankAttributes().build());
    }
}
