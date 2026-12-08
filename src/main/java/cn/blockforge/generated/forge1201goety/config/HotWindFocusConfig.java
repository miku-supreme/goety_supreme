package cn.blockforge.generated.goetysupreme.config;

import cn.blockforge.generated.goetysupreme.compat.JerotesFocusBurst;

import net.minecraftforge.common.ForgeConfigSpec;

public final class HotWindFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.IntValue BASE_LEVEL;

    public static ForgeConfigSpec.DoubleValue BASE_DAMAGE;

    public static ForgeConfigSpec.IntValue STAFF_BURST_SHOTS;

    public static ForgeConfigSpec.IntValue STAFF_BURST_INTERVAL_TICKS;
    public static ForgeConfigSpec.IntValue STAFF_LEVEL_BONUS;

    public static ForgeConfigSpec.DoubleValue RADIUS_BONUS_PER_LEVEL;

    public static ForgeConfigSpec.IntValue RANGE_TICKS_PER_LEVEL;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Hot Wind focus.")
                .push("hot_wind_focus");

        SOUL_COST = builder
                .defineInRange("soul_cost", 32, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 100, 1, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 200, 0, Integer.MAX_VALUE);
        BASE_LEVEL = builder
                .defineInRange("base_level", 1, 1, Integer.MAX_VALUE);
        BASE_DAMAGE = builder
                .defineInRange("base_damage", 1.0D, 0.0D, Double.MAX_VALUE);
        STAFF_BURST_SHOTS = builder
                .defineInRange("staff_burst_shots", 3, 1, Integer.MAX_VALUE);
        STAFF_BURST_INTERVAL_TICKS = builder
                .defineInRange("staff_burst_interval_ticks", JerotesFocusBurst.CASTING_INTERVAL_TICKS,
                        1, Integer.MAX_VALUE);
        STAFF_LEVEL_BONUS = builder
                .defineInRange("staff_level_bonus", 1, 0, Integer.MAX_VALUE);
        RADIUS_BONUS_PER_LEVEL = builder
                .defineInRange("radius_bonus_per_level", 1.0D, 0.0D, Double.MAX_VALUE);
        RANGE_TICKS_PER_LEVEL = builder
                .defineInRange("range_ticks_per_level", 2, 0, Integer.MAX_VALUE);
        builder.pop();
    }

    private HotWindFocusConfig() {
    }
}
