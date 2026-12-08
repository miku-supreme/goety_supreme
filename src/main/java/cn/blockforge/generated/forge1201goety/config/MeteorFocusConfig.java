package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class MeteorFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.IntValue BASE_LEVEL;

    public static ForgeConfigSpec.DoubleValue BASE_DAMAGE;
    public static ForgeConfigSpec.IntValue STAFF_LEVEL_BONUS;

    public static ForgeConfigSpec.DoubleValue SUMMON_DISTANCE;

    public static ForgeConfigSpec.DoubleValue AIM_RANGE;

    public static ForgeConfigSpec.DoubleValue RADIUS_BONUS_PER_LEVEL;

    public static ForgeConfigSpec.DoubleValue RANGE_BONUS_PER_LEVEL;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Meteor focus.")
                .push("meteor_focus");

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
        SUMMON_DISTANCE = builder
                .defineInRange("summon_distance", 6.0D, 0.0D, Double.MAX_VALUE);
        AIM_RANGE = builder
                .defineInRange("aim_range", 20.0D, 4.0D, Double.MAX_VALUE);
        RADIUS_BONUS_PER_LEVEL = builder
                .defineInRange("radius_bonus_per_level", 0.5D, 0.0D, Double.MAX_VALUE);
        RANGE_BONUS_PER_LEVEL = builder
                .defineInRange("range_bonus_per_level", 1.0D, 0.0D, Double.MAX_VALUE);
        builder.pop();
    }

    private MeteorFocusConfig() {
    }
}
