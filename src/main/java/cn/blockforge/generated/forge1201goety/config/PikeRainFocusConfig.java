package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class PikeRainFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.IntValue BASE_LEVEL;

    public static ForgeConfigSpec.DoubleValue BASE_DAMAGE;
    public static ForgeConfigSpec.IntValue STAFF_LEVEL_BONUS;

    public static ForgeConfigSpec.IntValue PIKES_PER_LEVEL;

    public static ForgeConfigSpec.DoubleValue SPREAD;

    public static ForgeConfigSpec.DoubleValue AIM_RANGE;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Pike Rain focus.")
                .push("pike_rain_focus");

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
        STAFF_LEVEL_BONUS = builder
                .defineInRange("staff_level_bonus", 1, 0, Integer.MAX_VALUE);
        PIKES_PER_LEVEL = builder
                .defineInRange("pikes_per_level", 4, 1, Integer.MAX_VALUE);
        SPREAD = builder
                .defineInRange("spread", 4.0D, 0.0D, Double.MAX_VALUE);
        AIM_RANGE = builder
                .defineInRange("aim_range", 16.0D, 4.0D, Double.MAX_VALUE);
        builder.pop();
    }

    private PikeRainFocusConfig() {
    }
}
