package com.davadelux.arachnophobia;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class BlackWidowEntity extends HorrorSpiderEntity {
    public BlackWidowEntity(EntityType<? extends BlackWidowEntity> type, Level level) {
        super(type, level, SpiderKind.WIDOW);
    }
}
