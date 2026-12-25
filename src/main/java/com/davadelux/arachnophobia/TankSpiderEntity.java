package com.davadelux.arachnophobia;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TankSpiderEntity extends Spider {
    private static final EntityDataAccessor<Boolean> ENRAGED =
            SynchedEntityData.defineId(TankSpiderEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> INFLATE_TICKS =
            SynchedEntityData.defineId(TankSpiderEntity.class, EntityDataSerializers.INT);

    private int calmLifetimeTicks;
    private boolean fleeing = false;

    public TankSpiderEntity(EntityType<? extends Spider> type, Level level) {
        super(type, level);
        this.calmLifetimeTicks = 1200 + level.random.nextInt(1200); // 1–2 минуты
    }

    public static AttributeSupplier.Builder createTankAttributes() {
        return Spider.createAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D) // 40 полных сердец
                .add(Attributes.MOVEMENT_SPEED, 0.25D) // скорость игрока
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ENRAGED, false);
        this.entityData.define(INFLATE_TICKS, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true) {
            @Override
            public boolean canUse() {
                return isEnraged() && super.canUse();
            }
        });
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    public boolean isEnraged() {
        return this.entityData.get(ENRAGED);
    }

    public float getInflationProgress() {
        return Math.min(1.0F, this.entityData.get(INFLATE_TICKS) / 20.0F); // 20 тиков = 1 сек
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide && !isEnraged()) {
            this.entityData.set(ENRAGED, true);
            this.fleeing = false;
            if (source.getEntity() instanceof Player player) {
                this.setTarget(player);
            }
        }
        return result;
    }

    @Override
    public void tick() {
        super.tick();
        if (isEnraged()) {
            int ticks = this.entityData.get(INFLATE_TICKS);
            if (ticks < 20) {
                this.entityData.set(INFLATE_TICKS, ticks + 1);
                this.refreshDimensions();
            }
        } else if (!this.level().isClientSide) {
            calmLifetimeTicks--;
            if (calmLifetimeTicks <= 0) {
                fleeing = true;
                Player nearest = this.level().getNearestPlayer(this, 32.0D);
                if (nearest != null) {
                    Vec3 away = this.position().subtract(nearest.position()).normalize().scale(12.0D);
                    this.getNavigation().moveTo(this.getX() + away.x, this.getY(), this.getZ() + away.z, 1.35D);
                }
                if (calmLifetimeTicks < -120) {
                    this.discard(); // убегает и исчезает
                }
            }
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        float p = getInflationProgress();
        float width = 1.4F + (5.0F - 1.4F) * p;  // раздувается до 5 блоков ширины и длины
        float height = 0.9F + (4.0F - 0.9F) * p; // раздувается до 4 блоков высоты
        return EntityDimensions.scalable(width, height);
    }
}
