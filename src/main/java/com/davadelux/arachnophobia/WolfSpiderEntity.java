package com.davadelux.arachnophobia;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class WolfSpiderEntity extends HorrorSpiderEntity {
    public WolfSpiderEntity(EntityType<? extends WolfSpiderEntity> type, Level level) {
        super(type, level, SpiderKind.WOLF);
    }
}
