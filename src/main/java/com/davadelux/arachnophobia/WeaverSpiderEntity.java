package com.davadelux.arachnophobia;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class WeaverSpiderEntity extends HorrorSpiderEntity {
    public WeaverSpiderEntity(EntityType<? extends WeaverSpiderEntity> type, Level level) {
        super(type, level, SpiderKind.WEAVER);
    }
}
