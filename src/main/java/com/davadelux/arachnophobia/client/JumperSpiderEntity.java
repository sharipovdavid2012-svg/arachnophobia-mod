package com.davadelux.arachnophobia;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class JumperSpiderEntity extends HorrorSpiderEntity {
    public JumperSpiderEntity(EntityType<? extends JumperSpiderEntity> type, Level level) {
        super(type, level, SpiderKind.JUMPER);
    }
}
