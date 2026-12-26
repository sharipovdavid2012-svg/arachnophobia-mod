package com.davadelux.arachnophobia.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class ModKeybinds {
    public static final String CATEGORY = "key.categories.arachnophobia";

    public static final KeyMapping OPEN_SETTINGS = new KeyMapping(
            "key.arachnophobia.settings",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_M,
            CATEGORY
    );

    private ModKeybinds() {
    }
}
