package com.davadelux.arachnophobia;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig.Type;

public class ModConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.IntValue EVENT_INTERVAL_SECONDS;
    public static final ForgeConfigSpec.IntValue CHANCE_HOUSE;
    public static final ForgeConfigSpec.IntValue CHANCE_WOLF;
    public static final ForgeConfigSpec.IntValue CHANCE_BLACK_WIDOW;
    public static final ForgeConfigSpec.IntValue CHANCE_TARANTULA;
    public static final ForgeConfigSpec.IntValue CHANCE_WEAVER;
    public static final ForgeConfigSpec.IntValue CHANCE_JUMPER;
    public static final ForgeConfigSpec.IntValue CHANCE_TANK;
    public static final ForgeConfigSpec.BooleanValue NIGHT_NATURAL_SPAWN;

    static {
        BUILDER.push("events");
        EVENT_INTERVAL_SECONDS = BUILDER
                .comment("Event interval in seconds (min 5, max 6000 = 100 min)")
                .defineInRange("eventIntervalSeconds", 180, 5, 6000);
        NIGHT_NATURAL_SPAWN = BUILDER
                .comment("Rare natural night spawns across the world")
                .define("nightNaturalSpawn", true);
        BUILDER.pop();

        BUILDER.push("spawn_chances");
        CHANCE_HOUSE = BUILDER.defineInRange("houseSpider", 50, 0, 100);
        CHANCE_WOLF = BUILDER.defineInRange("wolfSpider", 35, 0, 100);
        CHANCE_BLACK_WIDOW = BUILDER.defineInRange("blackWidow", 25, 0, 100);
        CHANCE_TARANTULA = BUILDER.defineInRange("tarantula", 20, 0, 100);
        CHANCE_WEAVER = BUILDER.defineInRange("weaverSpider", 30, 0, 100);
        CHANCE_JUMPER = BUILDER.defineInRange("jumperSpider", 30, 0, 100);
        CHANCE_TANK = BUILDER.defineInRange("tankSpider", 50, 0, 100);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    public static void register() {
        ModLoadingContext.get().registerConfig(Type.COMMON, SPEC);
    }

    /**
     * 0% -> никогда. 100% -> почти всегда (кап 99%, чтобы сохранялся редкий промах).
     */
    public static boolean rollChance(int percent) {
        if (percent <= 0) {
            return false;
        }
        int capped = Math.min(99, percent);
        return Math.random() * 100.0 < capped;
    }
}
