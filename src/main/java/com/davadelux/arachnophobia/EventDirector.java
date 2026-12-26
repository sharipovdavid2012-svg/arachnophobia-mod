package com.davadelux.arachnophobia;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = ArachnophobiaMod.MOD_ID)
public class EventDirector {
    private static int ticksRemaining = -1;
    private static int nightSpawnCooldown = 200;
    private static int anacondaCooldown = 1200;

    private record SpiderEntry(RegistryObject<? extends EntityType<? extends Mob>> type, int chance) {
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.level instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (PauseHelper.isGamePaused()) {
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
        handleCaveAnacondaSpawn(level);
    }

    private static void triggerEvent(ServerLevel level) {
        if (level.players().isEmpty()) {
            return;
        }

        boolean anySpawned = false;
        for (ServerPlayer player : level.players()) {
            if (trySpawnConfiguredWave(level, player.blockPosition())) {
                anySpawned = true;
            }
        }

        if (anySpawned) {
            Component msg = Component.literal("Они здесь").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
            for (ServerPlayer player : level.players()) {
                player.sendSystemMessage(msg);
                level.playSound(null, player.blockPosition(), ModSounds.EVENT_ALERT.get(),
                        SoundSource.HOSTILE, 1.5F, 0.85F);
            }
        }
    }

    private static boolean trySpawnConfiguredWave(ServerLevel level, BlockPos center) {
        List<SpiderEntry> roster = List.of(
                new SpiderEntry(ModEntities.HOUSE_SPIDER, ModConfig.CHANCE_HOUSE.get()),
                new SpiderEntry(ModEntities.WOLF_SPIDER, ModConfig.CHANCE_WOLF.get()),
                new SpiderEntry(ModEntities.BLACK_WIDOW, ModConfig.CHANCE_BLACK_WIDOW.get()),
                new SpiderEntry(ModEntities.TARANTULA, ModConfig.CHANCE_TARANTULA.get()),
                new SpiderEntry(ModEntities.WEAVER_SPIDER, ModConfig.CHANCE_WEAVER.get()),
                new SpiderEntry(ModEntities.JUMPER_SPIDER, ModConfig.CHANCE_JUMPER.get()),
                new SpiderEntry(ModEntities.TANK_SPIDER, ModConfig.CHANCE_TANK.get())
        );

        boolean spawnedAny = false;
        for (SpiderEntry entry : roster) {
            if (!ModConfig.rollChance(entry.chance())) {
                continue;
            }
            Mob mob = entry.type().get().create(level);
            if (mob == null) {
                continue;
            }
            BlockPos pos = findSafeSpawnPos(level, center, mob);
            if (pos == null) {
                continue;
            }
            mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
            if (level.addFreshEntity(mob)) {
                spawnedAny = true;
            }
        }
        return spawnedAny;
    }

    private static BlockPos findSafeSpawnPos(ServerLevel level, BlockPos center, Mob mob) {
        float w = mob.getBbWidth();
        float h = mob.getBbHeight();
        int radius = w >= 1.8F ? 14 : 12;

        for (int attempt = 0; attempt < 18; attempt++) {
            int dx = level.random.nextInt(radius * 2 + 1) - radius;
            int dz = level.random.nextInt(radius * 2 + 1) - radius;
            if (Math.abs(dx) < 5 && Math.abs(dz) < 5) {
                dx += dx >= 0 ? 5 : -5;
            }

            int x = center.getX() + dx;
            int z = center.getZ() + dz;
            int startY = Math.min(level.getMaxBuildHeight() - 3, Math.max(level.getMinBuildHeight() + 2, center.getY() + 6));
            int endY = Math.max(level.getMinBuildHeight() + 1, center.getY() - 8);

            for (int y = startY; y >= endY; y--) {
                BlockPos candidate = new BlockPos(x, y, z);
                BlockState ground = level.getBlockState(candidate.below());
                if (!ground.isSolidRender(level, candidate.below()) || ground.liquid()) {
                    continue;
                }
                if (hasWallOrOverhangNear(level, candidate, w, h)) {
                    continue;
                }
                double sx = x + 0.5;
                double sz = z + 0.5;
                var box = mob.getType().getDimensions().makeBoundingBox(sx, y, sz);
                if (level.noCollision(mob, box)) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private static boolean hasWallOrOverhangNear(ServerLevel level, BlockPos pos, float width, float height) {
        int r = width >= 1.8F ? 2 : 1;
        int topCheck = Math.max(2, (int) Math.ceil(height) + 1);
        int blocked = 0;

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (dx == 0 && dz == 0) continue;
                for (int dy = 0; dy < topCheck; dy++) {
                    if (level.getBlockState(pos.offset(dx, dy, dz)).isSolidRender(level, pos.offset(dx, dy, dz))) {
                        blocked++;
                    }
                }
            }
        }
        return blocked > (width >= 1.8F ? 2 : 4);
    }

    private static void handleRareNightSpawn(ServerLevel level) {
        if (!ModConfig.NIGHT_NATURAL_SPAWN.get() || level.isDay()) {
            return;
        }
        if (nightSpawnCooldown-- > 0) {
            return;
        }
        nightSpawnCooldown = 450 + level.random.nextInt(450);
        if (level.players().isEmpty() || level.random.nextFloat() > 0.25F) {
            return;
        }
        ServerPlayer player = level.players().get(level.random.nextInt(level.players().size()));
        trySpawnConfiguredWave(level, player.blockPosition());
    }

    private static void handleCaveAnacondaSpawn(ServerLevel level) {
        if (anacondaCooldown-- > 0) {
            return;
        }
        anacondaCooldown = 2400 + level.random.nextInt(2400);
        if (level.players().isEmpty()) {
            return;
        }
        ServerPlayer player = level.players().get(level.random.nextInt(level.players().size()));
        BlockPos base = player.blockPosition();
        if (!CaveAnacondaEntity.isLargeDeepCave(level, base)) {
            return;
        }
        for (int i = 0; i < 12; i++) {
            BlockPos cand = base.offset(level.random.nextInt(21) - 10, level.random.nextInt(5) - 2, level.random.nextInt(21) - 10);
            if (CaveAnacondaEntity.isLargeDeepCave(level, cand)) {
                CaveAnacondaEntity anaconda = ModEntities.CAVE_ANACONDA.get().create(level);
                if (anaconda != null) {
                    anaconda.moveTo(cand.getX() + 0.5, cand.getY(), cand.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
                    level.addFreshEntity(anaconda);
                }
                return;
            }
        }
    }
}
