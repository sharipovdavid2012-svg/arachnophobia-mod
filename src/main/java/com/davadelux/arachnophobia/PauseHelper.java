package com.davadelux.arachnophobia;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

public final class PauseHelper {
    private PauseHelper() {
    }

    public static boolean isGamePaused() {
        return DistExecutor.unsafeCallWhenOn(Dist.CLIENT, () -> () -> {
            Minecraft mc = Minecraft.getInstance();
            return mc != null && mc.isPaused();
        });
    }
}
