package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class BitterColdWindFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;

    public static ForgeConfigSpec.IntValue SUMMON_DOWN_TICKS;
    public static ForgeConfigSpec.IntValue SUMMON_LIMIT;
    public static ForgeConfigSpec.IntValue LIFESPAN_TICKS;
    public static ForgeConfigSpec.IntValue DURATION_BONUS_TICKS;

    public static ForgeConfigSpec.IntValue STAFF_SUMMON_COUNT_MIN;

    public static ForgeConfigSpec.IntValue STAFF_SUMMON_COUNT_MAX;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Bitter Cold Wind focus.")
                .push("bitter_cold_wind_focus");

        SOUL_COST = builder
                .defineInRange("soul_cost", 24, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 60, 1, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 100, 0, Integer.MAX_VALUE);
        SUMMON_DOWN_TICKS = builder
                .defineInRange("summon_down_ticks", 300, 0, Integer.MAX_VALUE);
        SUMMON_LIMIT = builder
                .defineInRange("summon_limit", 8, 1, Integer.MAX_VALUE);
        LIFESPAN_TICKS = builder
                .defineInRange("lifespan_ticks", 100 * 20, 1, Integer.MAX_VALUE);
        DURATION_BONUS_TICKS = builder
                .defineInRange("duration_bonus_ticks", 120 * 20, 0, Integer.MAX_VALUE);
        STAFF_SUMMON_COUNT_MIN = builder
                .defineInRange("staff_summon_count_min", 2, 1, Integer.MAX_VALUE);
        STAFF_SUMMON_COUNT_MAX = builder
                .defineInRange("staff_summon_count_max", 4, 1, Integer.MAX_VALUE);
        builder.pop();
    }

    private BitterColdWindFocusConfig() {
    }
}
