package com.davadelux.arachnophobia;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CaveAnacondaEntity extends Monster {
    public static final int SEGMENT_COUNT = 15;
    private static final double SEGMENT_SPACING = 1.8;
    private static final double SIGHT_RANGE = 10.0; // 10 блоков вперёд, влево и вправо
    private static final String TRAIL_TAG = "AnacondaTrail";

    private static final EntityDataAccessor<String> SERIALIZED_TRAIL =
            SynchedEntityData.defineId(CaveAnacondaEntity.class, EntityDataSerializers.STRING);

    private final Deque<Vec3> trail = new ArrayDeque<>();
    private final List<Vec3> clientSegments = new ArrayList<>();
    private int soundCooldown = 20;
    private int syncCooldown = 0;
    private boolean initializedTrail = false;

    public CaveAnacondaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = false;
        this.setInvulnerable(true);
        this.setPersistenceRequired();
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SERIALIZED_TRAIL, "");
    }

    @Override
    public boolean isInvulnerable() {
        return true;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void tick() {
        this.setNoGravity(true);
        this.setInvulnerable(true);
        super.tick();

        if (this.level().isClientSide()) {
            rebuildClientSegments();
            return;
        }

        ServerLevel level = (ServerLevel) this.level();
        BlockPos pos = this.blockPosition();

        if (!initializedTrail) {
            seedInitialTrail();
            initializedTrail = true;
        }

        ServerPlayer target = findTargetInFrontCone(level);
        Vec3 desired;

        if (target != null) {
            Vec3 toTarget = target.position().subtract(this.position());
            Vec3 dir = new Vec3(toTarget.x, 0, toTarget.z);
            dir = dir.lengthSqr() > 0.001 ? dir.normalize() : Vec3.ZERO;

            double speed = 0.24;
            double wave = Math.sin(this.tickCount * 0.25) * 0.09;
            Vec3 side = new Vec3(-dir.z, 0, dir.x).scale(wave);

            double dy = computeGroundHugDeltaY(level, target.getY());
            desired = new Vec3(dir.x * speed + side.x, dy, dir.z * speed + side.z);

            if (!canMoveTo(level, this.position().add(desired))) {
                desired = trySlideAroundWall(level, dir, speed, dy);
            }
        } else {
            double angle = this.tickCount * 0.04;
            double dy = computeGroundHugDeltaY(level, this.getY());
            desired = new Vec3(Math.cos(angle) * 0.08, dy, Math.sin(angle) * 0.08);
            if (!canMoveTo(level, this.position().add(desired))) {
                desired = new Vec3(0, 0.12, 0);
            }
        }

        this.setDeltaMovement(desired);
        this.move(MoverType.SELF, desired);

        if (desired.horizontalDistanceSqr() > 0.0004) {
            float yaw = (float) (Math.atan2(desired.z, desired.x) * (180.0 / Math.PI)) - 90.0F;
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
        }

        recordTrailPoint(this.position());
        playAnacondaSounds(level, pos);
        checkPlayerOneShot(level);

        if (syncCooldown-- <= 0) {
            syncCooldown = 2;
            this.entityData.set(SERIALIZED_TRAIL, packTrail());
        }
    }

    private ServerPlayer findTargetInFrontCone(ServerLevel level) {
        ServerPlayer best = null;
        double bestDist = SIGHT_RANGE * SIGHT_RANGE;

        double rad = Math.toRadians(this.getYRot() + 90.0);
        Vec3 forward = new Vec3(Math.cos(rad), 0, Math.sin(rad)).normalize();

        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }
            if (Math.abs(player.getY() - this.getY()) > 6.0) {
                continue;
            }
            Vec3 toPlayer = new Vec3(player.getX() - this.getX(), 0, player.getZ() - this.getZ());
            double distSq = toPlayer.lengthSqr();
            if (distSq > bestDist) {
                continue;
            }
            if (distSq > 0.0001) {
                Vec3 dir = toPlayer.normalize();
                // Вперёд, влево и вправо (~±90°): dot >= 0
                if (forward.dot(dir) < -0.05) {
                    continue;
                }
            }
            bestDist = distSq;
            best = player;
        }
        return best;
    }

    private double computeGroundHugDeltaY(ServerLevel level, double targetY) {
        BlockPos cur = this.blockPosition();
        double desiredY = targetY;

        for (int i = 1; i <= 4; i++) {
            BlockPos below = cur.below(i);
            if (level.getBlockState(below).isSolidRender(level, below)) {
                desiredY = below.getY() + 1.0;
                break;
            }
        }

        double diff = desiredY - this.getY();
        return Math.max(-0.18, Math.min(0.14, diff * 0.35));
    }

    private void seedInitialTrail() {
        trail.clear();
        Vec3 base = this.position();
        double rad = Math.toRadians(this.getYRot() + 90.0);
        Vec3 back = new Vec3(-Math.cos(rad), 0, -Math.sin(rad));
        for (int i = 1; i <= SEGMENT_COUNT; i++) {
            trail.addLast(base.add(back.scale(i * SEGMENT_SPACING)));
        }
        this.entityData.set(SERIALIZED_TRAIL, packTrail());
    }

    private boolean canMoveTo(ServerLevel level, Vec3 nextPos) {
        AABB box = new AABB(
                nextPos.x - 0.65, nextPos.y + 0.15, nextPos.z - 0.65,
                nextPos.x + 0.65, nextPos.y + 1.45, nextPos.z + 0.65
        );
        return level.noCollision(this, box);
    }

    private Vec3 trySlideAroundWall(ServerLevel level, Vec3 dir, double speed, double dy) {
        Vec3[] candidates = {
                new Vec3(dir.x * speed, 0.16, 0),
                new Vec3(0, 0.16, dir.z * speed),
                new Vec3(0, 0.20, 0),
                new Vec3(-dir.z * speed, dy, dir.x * speed),
                new Vec3(dir.z * speed, dy, -dir.x * speed),
                new Vec3(0, -0.16, 0)
        };
        for (Vec3 c : candidates) {
            if (canMoveTo(level, this.position().add(c))) {
                return c;
            }
        }
        return Vec3.ZERO;
    }

    private void recordTrailPoint(Vec3 current) {
        if (trail.isEmpty()) {
            seedInitialTrail();
            return;
        }
        Vec3 head = trail.peekFirst();
        if (head.distanceTo(current) >= SEGMENT_SPACING * 0.55) {
            trail.addFirst(current);
            while (trail.size() > SEGMENT_COUNT) {
                trail.removeLast();
            }
        }
    }

    private void playAnacondaSounds(ServerLevel level, BlockPos pos) {
        if (soundCooldown-- > 0) {
            return;
        }
        soundCooldown = 40 + level.random.nextInt(36);
        level.playSound(null, pos, ModSounds.ANACONDA_CRAWL.get(), SoundSource.HOSTILE, 3.0F, 0.68F);
        if (level.random.nextFloat() < 0.6F) {
            level.playSound(null, pos, ModSounds.ANACONDA_HISS.get(), SoundSource.HOSTILE, 3.0F, 0.60F);
        }
    }

    private void checkPlayerOneShot(ServerLevel level) {
        List<Vec3> points = new ArrayList<>();
        points.add(this.position());
        points.addAll(trail);

        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
                continue;
            }
            AABB pBox = player.getBoundingBox();
            for (Vec3 pt : points) {
                AABB segBox = new AABB(pt.x - 1.0, pt.y, pt.z - 1.0, pt.x + 1.0, pt.y + 2.0, pt.z + 1.0);
                if (pBox.intersects(segBox)) {
                    player.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
                    break;
                }
            }
        }
    }

    private String packTrail() {
        StringBuilder sb = new StringBuilder();
        for (Vec3 p : trail) {
            if (sb.length() > 0) sb.append(';');
            sb.append(Math.round(p.x * 10) / 10.0).append(',')
              .append(Math.round(p.y * 10) / 10.0).append(',')
              .append(Math.round(p.z * 10) / 10.0);
        }
        return sb.toString();
    }

    private void rebuildClientSegments() {
        clientSegments.clear();
        String raw = this.entityData.get(SERIALIZED_TRAIL);
        if (raw == null || raw.isEmpty()) {
            return;
        }
        String[] parts = raw.split(";");
        for (int i = 0; i < Math.min(parts.length, SEGMENT_COUNT); i++) {
            String[] xyz = parts[i].split(",");
            if (xyz.length == 3) {
                try {
                    clientSegments.add(new Vec3(
                            Double.parseDouble(xyz[0]),
                            Double.parseDouble(xyz[1]),
                            Double.parseDouble(xyz[2])
                    ));
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }

    public List<Vec3> getClientSegments() {
        return clientSegments;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString(TRAIL_TAG, packTrail());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        String raw = tag.getString(TRAIL_TAG);
        if (!raw.isEmpty()) {
            this.entityData.set(SERIALIZED_TRAIL, raw);
            rebuildClientSegments();
        }
    }

    public static boolean isLargeDeepCave(ServerLevel level, BlockPos pos) {
        if (pos.getY() > 32 || level.canSeeSky(pos)) {
            return false;
        }
        int air = 0;
        for (int dx = -3; dx <= 3; dx += 2) {
            for (int dy = 0; dy <= 3; dy++) {
                for (int dz = -3; dz <= 3; dz += 2) {
                    if (level.getBlockState(pos.offset(dx, dy, dz)).isAir()) {
                        air++;
                    }
                }
            }
        }
        return air >= 24;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity entity) {
        if (entity instanceof LivingEntity) {
            super.doPush(entity);
        }
    }
}
