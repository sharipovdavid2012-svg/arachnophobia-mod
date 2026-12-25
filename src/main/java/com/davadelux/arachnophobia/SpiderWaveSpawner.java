package com.davadelux.arachnophobia;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SpiderWaveSpawner {
    private int ticksUntilNextWave = 6000; // старт: 5 минут

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ticksUntilNextWave--;
        if (ticksUntilNextWave > 0) return;

        RandomSource rand = event.getServer().overworld().getRandom();
        // Случайный интервал от 5 до 10 минут (6000–12000 тиков)
        ticksUntilNextWave = 6000 + rand.nextInt(6001);

        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (player.isSpectator() || player.isCreative()) continue;
            spawnWaveNearPlayer(player.serverLevel(), player, rand);
        }
    }

    private void spawnWaveNearPlayer(ServerLevel level, ServerPlayer player, RandomSource rand) {
        int roll = rand.nextInt(7);
        EntityType<? extends Mob> type;
        int count;

        switch (roll) {
            case 0 -> { type = ModEntities.HOUSE_SPIDER.get(); count = 2 + rand.nextInt(3); } // 2–4
            case 1 -> { type = ModEntities.WOLF_SPIDER.get(); count = 1 + rand.nextInt(2); }  // 1–2
            case 2 -> { type = ModEntities.BLACK_WIDOW.get(); count = 1; }
            case 3 -> { type = ModEntities.TARANTULA.get(); count = 1; }
            case 4 -> { type = ModEntities.WEAVER_SPIDER.get(); count = 2; }
            case 5 -> { type = ModEntities.JUMPER_SPIDER.get(); count = 1 + rand.nextInt(2); }
            default -> { type = ModEntities.TANK_SPIDER.get(); count = 1; }
        }

        for (int i = 0; i < count; i++) {
            BlockPos pos = findSafePos(level, player.blockPosition(), rand);
            if (pos == null) continue;
            Mob spider = type.create(level);
            if (spider == null) continue;
            spider.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, rand.nextFloat() * 360.0F, 0.0F);
            if (!(spider instanceof TankSpiderEntity)) {
                spider.setTarget(player);
            }
            level.addFreshEntity(spider);
        }
    }

    private BlockPos findSafePos(ServerLevel level, BlockPos center, RandomSource rand) {
        for (int attempt = 0; attempt < 20; attempt++) {
            double angle = rand.nextDouble() * Math.PI * 2.0D;
            int dist = 12 + rand.nextInt(13); // 12–24 блока от игрока
            int x = center.getX() + (int) Math.round(Math.cos(angle) * dist);
            int z = center.getZ() + (int) Math.round(Math.sin(angle) * dist);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);

            BlockPos ground = new BlockPos(x, y - 1, z);
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos head = new BlockPos(x, y + 1, z);

            if (level.getBlockState(ground).isSolid()
                    && level.getBlockState(feet).isAir()
                    && level.getBlockState(head).isAir()) {
                return feet;
            }
        }
        return null;
    }
}
