package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SnowballFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.IntValue THROW_INTERVAL;
    public static ForgeConfigSpec.DoubleValue RATE_MULTIPLIER;
    public static ForgeConfigSpec.DoubleValue SNOWBALL_DAMAGE;
    public static ForgeConfigSpec.DoubleValue SNOWBALL_SPEED;
    public static ForgeConfigSpec.DoubleValue SNOWBALL_DAMAGE_BASE;
    public static ForgeConfigSpec.DoubleValue SNOWBALL_SPEED_BASE;
    public static ForgeConfigSpec.DoubleValue VELOCITY_BONUS_PER_LEVEL;
    public static ForgeConfigSpec.DoubleValue INACCURACY;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Snowball focus.").push("snowball_focus");

        SOUL_COST = builder
                .defineInRange("soul_cost", 2, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 300, 20, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 20, 0, Integer.MAX_VALUE);
        THROW_INTERVAL = builder
                .defineInRange("throw_interval", 15, 1, Integer.MAX_VALUE);
        RATE_MULTIPLIER = builder
                .defineInRange("rate_multiplier", 4.0D, 1.0D, Double.MAX_VALUE);
        SNOWBALL_DAMAGE = builder
                .defineInRange("snowball_damage", 1.0D, 0.0D, Double.MAX_VALUE);
        SNOWBALL_SPEED = builder
                .defineInRange("snowball_speed", 1.8D, 0.2D, Double.MAX_VALUE);
        SNOWBALL_DAMAGE_BASE = builder
                .defineInRange("snowball_damage_base", 0.5D, 0.0D, Double.MAX_VALUE);
        SNOWBALL_SPEED_BASE = builder
                .defineInRange("snowball_speed_base", 1.6D, 0.2D, Double.MAX_VALUE);
        VELOCITY_BONUS_PER_LEVEL = builder
                .defineInRange("velocity_bonus_per_level", 0.1D, 0.0D, Double.MAX_VALUE);
        INACCURACY = builder
                .defineInRange("inaccuracy", 0.35D, 0.0D, Double.MAX_VALUE);
        builder.pop();
    }

    private SnowballFocusConfig() {
    }
}
