package com.davadelux.arachnophobia;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

public final class QuestManager {
    public enum Stage {
        CRAFT_COMPASS,
        FIND_CRYSTAL,
        ACTIVATE_CRYSTAL,
        COMPLETED
    }

    private static final Map<UUID, Stage> STAGES = new HashMap<>();
    private static final Map<UUID, BlockPos> CRYSTAL_POS = new HashMap<>();

    private QuestManager() {
    }

    public static Stage getStage(UUID uuid) {
        return STAGES.getOrDefault(uuid, Stage.CRAFT_COMPASS);
    }

    public static BlockPos getCrystalPos(ServerPlayer player) {
        return CRYSTAL_POS.get(player.getUUID());
    }

    public static void onCompassCrafted(ServerPlayer player) {
        Stage current = getStage(player.getUUID());
        if (current == Stage.CRAFT_COMPASS) {
            STAGES.put(player.getUUID(), Stage.FIND_CRYSTAL);
        }
        ensureCrystalSpawned(player);
    }

    public static void ensureCrystalSpawned(ServerPlayer player) {
        UUID id = player.getUUID();
        if (CRYSTAL_POS.containsKey(id)) {
            return;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        BlockPos origin = player.blockPosition();
        for (int attempt = 0; attempt < 24; attempt++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0;
            int dist = 200 + level.random.nextInt(101); // 200-300 блоков
            int x = origin.getX() + (int) Math.round(Math.cos(angle) * dist);
            int z = origin.getZ() + (int) Math.round(Math.sin(angle) * dist);

            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos ground = new BlockPos(x, y - 1, z);
            if (level.getBlockState(ground).liquid()) {
                continue;
            }

            BlockPos pedestalPos = new BlockPos(x, y, z);
            buildPedestalBase(level, pedestalPos);
            level.setBlock(pedestalPos, ModBlocks.CRYSTAL_PEDESTAL.get().defaultBlockState(), 3);
            CRYSTAL_POS.put(id, pedestalPos);
            if (getStage(id) == Stage.CRAFT_COMPASS) {
                STAGES.put(id, Stage.FIND_CRYSTAL);
            }
            return;
        }
    }

    private static void buildPedestalBase(ServerLevel level, BlockPos center) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos base = center.offset(dx, -1, dz);
                level.setBlock(base, Blocks.STONE_BRICKS.defaultBlockState(), 3);
                level.setBlock(center.offset(dx, 0, dz), Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(center.offset(dx, 1, dz), Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(center.offset(dx, 2, dz), Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    public static void completeQuest(ServerPlayer player) {
        STAGES.put(player.getUUID(), Stage.COMPLETED);
    }
}
