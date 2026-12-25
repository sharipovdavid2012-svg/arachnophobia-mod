package com.davadelux.arachnophobia;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class HouseSpiderEntity extends HorrorSpiderEntity {
    public HouseSpiderEntity(EntityType<? extends HouseSpiderEntity> type, Level level) {
        super(type, level, SpiderKind.HOUSE);
    }
}
