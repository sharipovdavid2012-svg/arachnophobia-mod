package com.davadelux.arachnophobia;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final String MOD_ID = "arachnophobia";

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MOD_ID);

    public static final RegistryObject<SoundEvent> SPIDER_STEP = register("spider_step");
    public static final RegistryObject<SoundEvent> SPIDER_HISS = register("spider_hiss");
    public static final RegistryObject<SoundEvent> SPIDER_ATTACK = register("spider_attack");
    public static final RegistryObject<SoundEvent> ANACONDA_HISS = register("anaconda_hiss");
    public static final RegistryObject<SoundEvent> ANACONDA_CRAWL = register("anaconda_crawl");
    public static final RegistryObject<SoundEvent> EVENT_ALERT = register("event_alert");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () ->
                SoundEvent.createVariableRangeEvent(new ResourceLocation(MOD_ID, name)));
    }

    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }
}
