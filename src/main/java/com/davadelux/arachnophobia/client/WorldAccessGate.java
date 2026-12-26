package com.davadelux.arachnophobia.client;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.fml.loading.FMLPaths;

public class WorldAccessGate {
    private static final String ACCESS_CODE = "DavaDeluxKING";
    private static final Set<String> UNLOCKED_WORLDS = new HashSet<>();
    private static boolean loaded = false;

    private static Path storageFile() {
        return FMLPaths.CONFIGDIR.get().resolve("arachnophobia_unlocked_worlds.txt");
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        Path file = storageFile();
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    UNLOCKED_WORLDS.add(trimmed);
                }
            }
        } catch (Exception ignored) {
        }
    }

    public static String currentWorldKey() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getSingleplayerServer() == null) {
            return "unknown_world";
        }
        try {
            Path worldDir = mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(worldDir.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                sb.append(String.format("%02x", digest[i]));
            }
            return sb.toString();
        } catch (Exception e) {
            return mc.getSingleplayerServer().getWorldData().getLevelName();
        }
    }

    public static boolean isUnlockedForCurrentWorld() {
        ensureLoaded();
        return UNLOCKED_WORLDS.contains(currentWorldKey());
    }

    public static boolean tryUnlockCurrentWorld(String input) {
        if (input == null || !ACCESS_CODE.equals(input.trim())) {
            return false;
        }
        ensureLoaded();
        String key = currentWorldKey();
        UNLOCKED_WORLDS.add(key);
        try {
            Path file = storageFile();
            Files.createDirectories(file.getParent());
            Files.write(file, UNLOCKED_WORLDS, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
        return true;
    }
}
