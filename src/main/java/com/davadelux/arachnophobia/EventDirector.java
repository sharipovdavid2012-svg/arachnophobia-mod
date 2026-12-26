package com.davadelux.arachnophobia;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModSounds.MOD_ID)
public class EventDirector {
    private static int ticksRemaining = -1;
    private static int nightSpawnCooldown = 200;

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.level instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) {
            return;
        }

        // На паузе (одиночный мир с открытым экраном паузы/меню) таймер НЕ тикает и НЕ сбрасывается
        if (isPausedSingleplayer()) {
            return;
        }

        int intervalTicks = ModConfig.EVENT_INTERVAL_SECONDS.get() * 20;
        if (ticksRemaining < 0 || ticksRemaining > intervalTicks) {
            ticksRemaining = intervalTicks;
        }

        if (ticksRemaining > 0) {
            ticksRemaining--;
        } else {
            triggerEvent(level);
            ticksRemaining = ModConfig.EVENT_INTERVAL_SECONDS.get() * 20;
        }

        handleRareNightSpawn(level);
    }

    private static boolean isPausedSingleplayer() {
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.isPaused();
    }

    private static void triggerEvent(ServerLevel level) {
        if (level.players().isEmpty()) {
            return;
        }

        boolean anySpawned = false;
        for (ServerPlayer player : level.players()) {
            BlockPos base = player.blockPosition();
            if (trySpawnConfiguredWave(level, base)) {
                anySpawned = true;
            }
        }

        if (anySpawned) {
            Component msg = Component.literal("Они здесь").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
            for (ServerPlayer player : level.players()) {
                player.sendSystemMessage(msg);
                level.playSound(null, player.blockPosition(), ModSounds.EVENT_ALERT.get(),
                        SoundSource.HOSTILE, 1.5f, 0.85f);
            }
        }
    }

    private static boolean trySpawnConfiguredWave(ServerLevel level, BlockPos center) {
        boolean spawned = false;
        spawned |= trySpawnSpiderByChance(level, center, EntityType.SPIDER, ModConfig.CHANCE_HOUSE.get());
        spawned |= trySpawnSpiderByChance(level, center, EntityType.CAVE_SPIDER, ModConfig.CHANCE_WOLF.get());
        spawned |= trySpawnSpiderByChance(level, center, EntityType.SPIDER, ModConfig.CHANCE_BLACK_WIDOW.get());
        spawned |= trySpawnSpiderByChance(level, center, EntityType.SPIDER, ModConfig.CHANCE_TARANTULA.get());
        spawned |= trySpawnSpiderByChance(level, center, EntityType.CAVE_SPIDER, ModConfig.CHANCE_WEAVER.get());
        spawned |= trySpawnSpiderByChance(level, center, EntityType.SPIDER, ModConfig.CHANCE_JUMPER.get());
        spawned |= trySpawnSpiderByChance(level, center, EntityType.SPIDER, ModConfig.CHANCE_TANK.get());
        return spawned;
    }

    private static boolean trySpawnSpiderByChance(ServerLevel level, BlockPos center, EntityType<? extends Mob> type, int percent) {
        if (!ModConfig.rollChance(percent)) {
            return false;
        }
        int dx = level.random.nextInt(25) - 12;
        int dz = level.random.nextInt(25) - 12;
        if (Math.abs(dx) < 5 && Math.abs(dz) < 5) {
            dx += 6;
        }
        int x = center.getX() + dx;
        int z = center.getZ() + dz;
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos pos = new BlockPos(x, y, z);

        Mob mob = type.create(level);
        if (mob == null) {
            return false;
        }
        mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360f, 0f);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        return level.addFreshEntity(mob);
    }

    private static void handleRareNightSpawn(ServerLevel level) {
        if (!ModConfig.NIGHT_NATURAL_SPAWN.get() || level.isDay()) {
            return;
        }
        if (nightSpawnCooldown > 0) {
            nightSpawnCooldown--;
            return;
        }
        nightSpawnCooldown = 400 + level.random.nextInt(400);

        if (level.players().isEmpty() || level.random.nextFloat() > 0.25f) {
            return;
        }
        ServerPlayer player = level.players().get(level.random.nextInt(level.players().size()));
        trySpawnConfiguredWave(level, player.blockPosition());
    }
}
