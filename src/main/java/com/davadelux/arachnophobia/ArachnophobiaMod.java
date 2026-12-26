package com.davadelux.arachnophobia;

import net.minecraftforge.eventbus.api.IEventBus;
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
}
