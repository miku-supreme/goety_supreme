package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.entity.SerponFlamesEntity;

public final class SerponBlazingFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.IntValue BASE_LEVEL;
    public static ForgeConfigSpec.IntValue BURST_INTERVAL_TICKS;

    public static ForgeConfigSpec.IntValue BURST_SHOTS;

    public static ForgeConfigSpec.DoubleValue RADIUS_ANGLE_PER_LEVEL;

    public static ForgeConfigSpec.DoubleValue RANGE_DISTANCE_PER_LEVEL;

    public static ForgeConfigSpec.IntValue STAFF_LEVEL_BONUS;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Serpon Blazing focus.")
                .push("serpon_blazing_focus");

        SOUL_COST = builder
                .defineInRange("soul_cost", 16, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 59, 1, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 200, 0, Integer.MAX_VALUE);
        BASE_LEVEL = builder
                .defineInRange("base_level", 4, 1, Integer.MAX_VALUE);
        BURST_INTERVAL_TICKS = builder
                .defineInRange("burst_interval_ticks", 2, 1, Integer.MAX_VALUE);
        BURST_SHOTS = builder
                .defineInRange("burst_shots", 30, 1, Integer.MAX_VALUE);
        RADIUS_ANGLE_PER_LEVEL = builder
                .defineInRange("radius_angle_per_level", 5.0D, 0.0D, 90.0D);
        RANGE_DISTANCE_PER_LEVEL = builder
                .defineInRange("range_distance_per_level", 1.0D, 0.0D, Double.MAX_VALUE);
        STAFF_LEVEL_BONUS = builder
                .defineInRange("staff_level_bonus", 1, 0, Integer.MAX_VALUE);
        builder.pop();
    }

    private SerponBlazingFocusConfig() {
    }
}
