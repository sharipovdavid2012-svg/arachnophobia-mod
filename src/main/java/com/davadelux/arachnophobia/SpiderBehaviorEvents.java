package com.davadelux.arachnophobia;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModSounds.MOD_ID)
public class SpiderBehaviorEvents {
    private static final String MINI_TANK_TAG = "arachnophobia_mini_tank";

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Spider spider) || spider.level().isClientSide()) {
            return;
        }

        // Маленький танк НЕ атакует, пока не раздулся (не стал большим)
        boolean isMiniTank = spider.getTags().contains(MINI_TANK_TAG);
        if (isMiniTank) {
            spider.setTarget(null);
            return;
        }

        // Все остальные пауки при виде игрока сразу нападают
        if (spider.getTarget() == null) {
            Player nearest = spider.level().getNearestPlayer(spider, 20.0);
            if (nearest != null && nearest.isAlive() && !nearest.isCreative() && !nearest.isSpectator()
                    && spider.hasLineOfSight(nearest)) {
                spider.setTarget(nearest);
                if (spider.tickCount % 40 == 0) {
                    spider.level().playSound(null, spider.blockPosition(),
                            ModSounds.SPIDER_HISS.get(), SoundSource.HOSTILE, 1.6f, 0.7f);
                }
            }
        }

        // Громкие шаги при движении
        if (spider.onGround() && spider.getDeltaMovement().horizontalDistanceSqr() > 0.002 && spider.tickCount % 12 == 0) {
            spider.level().playSound(null, spider.blockPosition(),
                    ModSounds.SPIDER_STEP.get(), SoundSource.HOSTILE, 1.4f, 0.75f);
        }
    }

    @SubscribeEvent
    public static void onSpiderAttack(LivingAttackEvent event) {
        if (event.getSource().getEntity() instanceof Mob mob && mob instanceof Spider) {
            if (mob.getTags().contains(MINI_TANK_TAG)) {
                event.setCanceled(true);
                return;
            }
            mob.level().playSound(null, mob.blockPosition(),
                    ModSounds.SPIDER_ATTACK.get(), SoundSource.HOSTILE, 1.7f, 0.9f);
        }
    }
}
