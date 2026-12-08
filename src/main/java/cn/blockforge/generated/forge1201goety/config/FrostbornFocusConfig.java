package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class FrostbornFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.IntValue SUMMON_LIMIT;
    public static ForgeConfigSpec.IntValue SUMMON_DOWN_TICKS;
    public static ForgeConfigSpec.IntValue LIFESPAN_TICKS;
    public static ForgeConfigSpec.IntValue LIFESPAN_RANDOM_TICKS;
    public static ForgeConfigSpec.IntValue SUMMON_COUNT_MIN;
    public static ForgeConfigSpec.IntValue SUMMON_COUNT_MAX;
    public static ForgeConfigSpec.IntValue STAFF_SUMMON_COUNT_MIN;
    public static ForgeConfigSpec.IntValue STAFF_SUMMON_COUNT_MAX;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Frostborn focus.")
                .push("frostborn_focus");

        SOUL_COST = builder
                .defineInRange("soul_cost", 24, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 20, 1, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 1200, 0, Integer.MAX_VALUE);
        SUMMON_LIMIT = builder
                .defineInRange("summon_limit", 4, 1, Integer.MAX_VALUE);
        SUMMON_DOWN_TICKS = builder
                
                .defineInRange("summon_down_ticks", 300, 0, Integer.MAX_VALUE);
        LIFESPAN_TICKS = builder
                .defineInRange("lifespan_ticks", 30 * 20, 1, Integer.MAX_VALUE);
        LIFESPAN_RANDOM_TICKS = builder
                
                .defineInRange("lifespan_random_ticks", 90 * 20, 0, Integer.MAX_VALUE);
        SUMMON_COUNT_MIN = builder
                .defineInRange("summon_count_min", 1, 1, Integer.MAX_VALUE);
        SUMMON_COUNT_MAX = builder
                .defineInRange("summon_count_max", 1, 1, Integer.MAX_VALUE);
        STAFF_SUMMON_COUNT_MIN = builder
                .defineInRange("staff_summon_count_min", 1, 1, Integer.MAX_VALUE);
        STAFF_SUMMON_COUNT_MAX = builder
                .defineInRange("staff_summon_count_max", 2, 1, Integer.MAX_VALUE);
        builder.pop();
    }

    private FrostbornFocusConfig() {
    }
}
