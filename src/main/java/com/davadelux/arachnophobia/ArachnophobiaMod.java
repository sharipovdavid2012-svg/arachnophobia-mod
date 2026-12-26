package com.davadelux.arachnophobia;

import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ArachnophobiaMod.MOD_ID)
public class ArachnophobiaMod {
    public static final String MOD_ID = "arachnophobia";

    public ArachnophobiaMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModConfig.register();
        ModSounds.register(modBus);
        ModEntities.ENTITIES.register(modBus);
    }

    @Mod.EventBusSubscriber(modid = ArachnophobiaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBusEvents {
        @SubscribeEvent
        public static void onAttributes(EntityAttributeCreationEvent event) {
            event.put(ModEntities.CAVE_ANACONDA.get(), CaveAnacondaEntity.createAttributes().build());
        }
    }
}
