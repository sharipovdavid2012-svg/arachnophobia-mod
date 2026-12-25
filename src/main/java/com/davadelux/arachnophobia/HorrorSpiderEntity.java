package com.davadelux.arachnophobia;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class HorrorSpiderEntity extends Spider {
    private final SpiderKind kind;

    public HorrorSpiderEntity(EntityType<? extends Spider> type, Level level, SpiderKind kind) {
        super(type, level);
        this.kind = kind;
    }

    public SpiderKind getKind() {
        return kind;
    }

    public static AttributeSupplier.Builder createAttributes(double hp, double speed, double damage) {
        return Spider.createAttributes()
                .add(Attributes.MAX_HEALTH, hp)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.ATTACK_DAMAGE, damage)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        if (this.kind == SpiderKind.JUMPER) {
            this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.58F));
        } else if (this.kind.canLeap) {
            this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.42F));
        }
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            if (this.kind == SpiderKind.WOLF) {
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0)); // 2 сек отравления
            } else if (this.kind == SpiderKind.WEAVER) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1)); // замедление 3 сек
            } else if (this.kind == SpiderKind.TARANTULA) {
                Vec3 push = living.position().subtract(this.position()).normalize().scale(0.85D);
                living.setDeltaMovement(push.x, 0.35D, push.z);
                living.hurtMarked = true;
            }
        }
        return hit;
    }
}
