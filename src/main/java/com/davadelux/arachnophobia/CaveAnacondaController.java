package com.davadelux.arachnophobia;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModSounds.MOD_ID)
public class CaveAnacondaController {
    private static final int SEGMENT_COUNT = 15; // Приближение длины ~30 блоков по траектории
    private static final double STEP_SPACING = 2.0;
    private static final String ANACONDA_TAG = "arachnophobia_cave_anaconda";

    private static final Map<UUID, AnacondaTrack> TRACKS = new HashMap<>();

    private static class AnacondaTrack {
        final Deque<Vec3> trail = new ArrayDeque<>();
        int soundCooldown = 0;
        int spawnCooldown = 1200;
    }

    public static void markAsAnaconda(LivingEntity entity) {
        entity.addTag(ANACONDA_TAG);
        entity.setInvulnerable(true);
    }

    public static boolean isAnaconda(Entity entity) {
        return entity != null && entity.getTags().contains(ANACONDA_TAG);
    }

    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        if (isAnaconda(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (isAnaconda(event.getEntity())) {
            event.setCanceled(true);
            event.setAmount(0f);
        }
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }

        // Редкий спавн в больших глубоких пещерах (не выходит наружу)
        for (ServerPlayer player : level.players()) {
            AnacondaTrack track = TRACKS.computeIfAbsent(player.getUUID(), id -> new AnacondaTrack());
            if (track.spawnCooldown > 0) {
                track.spawnCooldown--;
            } else {
                track.spawnCooldown = 2400 + level.random.nextInt(3600);
                if (isDeepLargeCave(level, player.blockPosition()) && level.random.nextFloat() < 0.08f) {
                    spawnAnacondaNear(level, player);
                }
            }
        }

        // Обновление траектории, звуков и ваншота только для игроков
        Iterator<LivingEntity> it = level.getEntitiesOfClass(LivingEntity.class,
                new AABB(-3.0E7, -64, -3.0E7, 3.0E7, 320, 3.0E7),
                CaveAnacondaController::isAnaconda).iterator();

        while (it.hasNext()) {
            LivingEntity head = it.next();
            if (!head.isAlive()) {
                continue;
            }

            BlockPos headPos = head.blockPosition();
            // Если вдруг оказалась на поверхности под небом — не даём выйти наружу
            if (level.canSeeSky(headPos) || headPos.getY() > 40) {
                pushBackIntoCave(level, head);
            }

            AnacondaTrack track = TRACKS.computeIfAbsent(head.getUUID(), id -> new AnacondaTrack());
            Vec3 current = head.position();
            if (track.trail.isEmpty() || track.trail.peekFirst().distanceTo(current) >= STEP_SPACING) {
                track.trail.addFirst(current);
                while (track.trail.size() > SEGMENT_COUNT + 4) {
                    track.trail.removeLast();
                }
            }

            // Громкие звуки шипения и ползания
            if (track.soundCooldown <= 0) {
                track.soundCooldown = 45 + level.random.nextInt(40);
                level.playSound(null, headPos, ModSounds.ANACONDA_CRAWL.get(), SoundSource.HOSTILE, 2.5f, 0.7f);
                if (level.random.nextFloat() < 0.45f) {
                    level.playSound(null, headPos, ModSounds.ANACONDA_HISS.get(), SoundSource.HOSTILE, 2.5f, 0.65f);
                }
            } else {
                track.soundCooldown--;
            }

            // Проверка траектории (2x2 по ширине, до ~30 блоков по следам) — ваншот ТОЛЬКО игроков
            checkPlayerLethalTrajectory(level, head, track.trail);
        }
    }

    private static boolean isDeepLargeCave(ServerLevel level, BlockPos pos) {
        if (pos.getY() > 25 || level.canSeeSky(pos)) {
            return false;
        }
        int airCount = 0;
        for (int dx = -3; dx <= 3; dx += 2) {
            for (int dy = 0; dy <= 3; dy++) {
                for (int dz = -3; dz <= 3; dz += 2) {
                    if (level.getBlockState(pos.offset(dx, dy, dz)).isAir()) {
                        airCount++;
                    }
                }
            }
        }
        return airCount >= 28;
    }

    private static void spawnAnacondaNear(ServerLevel level, ServerPlayer player) {
        BlockPos p = player.blockPosition();
        for (int i = 0; i < 12; i++) {
            int dx = level.random.nextInt(25) - 12;
            int dz = level.random.nextInt(25) - 12;
            BlockPos candidate = p.offset(dx, level.random.nextInt(5) - 2, dz);
            if (!level.canSeeSky(candidate) && candidate.getY() <= 25 && level.getBlockState(candidate).isAir()) {
                net.minecraft.world.entity.monster.Silverfish body =
                        net.minecraft.world.entity.EntityType.SILVERFISH.create(level);
                if (body != null) {
                    body.moveTo(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5);
                    markAsAnaconda(body);
                    level.addFreshEntity(body);
                    level.playSound(null, candidate, ModSounds.ANACONDA_HISS.get(), SoundSource.HOSTILE, 2.5f, 0.55f);
                }
                return;
            }
        }
    }

    private static void pushBackIntoCave(ServerLevel level, LivingEntity head) {
        Vec3 motion = head.getDeltaMovement();
        head.setDeltaMovement(motion.x * 0.2, -0.6, motion.z * 0.2);
        head.hurtMarked = true;
    }

    private static void checkPlayerLethalTrajectory(ServerLevel level, LivingEntity head, Deque<Vec3> trail) {
        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return;
        }

        AABB headBox = new AABB(
                head.getX() - 1.0, head.getY(), head.getZ() - 1.0,
                head.getX() + 1.0, head.getY() + 2.0, head.getZ() + 1.0
        );

        for (ServerPlayer player : players) {
            if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
                continue;
            }
            boolean hit = player.getBoundingBox().intersects(headBox);
            if (!hit) {
                for (Vec3 point : trail) {
                    AABB segBox = new AABB(
                            point.x - 1.0, point.y, point.z - 1.0,
                            point.x + 1.0, point.y + 2.0, point.z + 1.0
                    );
                    if (player.getBoundingBox().intersects(segBox)) {
                        hit = true;
                        break;
                    }
                }
            }
            if (hit) {
                DamageSource lethal = level.damageSources().genericKill();
                player.hurt(lethal, Float.MAX_VALUE);
            }
        }
    }
}
