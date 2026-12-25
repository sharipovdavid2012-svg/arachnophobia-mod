package com.davadelux.arachnophobia;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class TarantulaEntity extends HorrorSpiderEntity {
    public TarantulaEntity(EntityType<? extends TarantulaEntity> type, Level level) {
        super(type, level, SpiderKind.TARANTULA);
    }
}
