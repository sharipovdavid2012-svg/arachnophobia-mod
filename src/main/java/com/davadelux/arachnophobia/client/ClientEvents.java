package com.davadelux.arachnophobia.client;

import com.davadelux.arachnophobia.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModSounds.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {
    private static boolean introShownThisLaunch = false;

    @Mod.EventBusSubscriber(modid = ModSounds.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBusClient {
        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            event.register(ModKeybinds.OPEN_SETTINGS);
        }
    }

    @SubscribeEvent
    public static void onScreenOpen(ScreenEvent.Opening event) {
        if (!introShownThisLaunch && event.getNewScreen() instanceof TitleScreen title) {
            introShownThisLaunch = true;
            event.setNewScreen(new IntroCutsceneScreen(title));
        }
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.screen != null) {
            return;
        }
        if (ModKeybinds.OPEN_SETTINGS.consumeClick()) {
            if (WorldAccessGate.isUnlockedForCurrentWorld()) {
                mc.setScreen(new ArachnophobiaConfigScreen());
            } else {
                mc.setScreen(new AccessCodeScreen());
            }
        }
    }
}
