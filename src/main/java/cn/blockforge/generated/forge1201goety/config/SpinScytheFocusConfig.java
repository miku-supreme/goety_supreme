package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.entity.ReaperSpinEntity;

public final class SpinScytheFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.DoubleValue BASE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue BASE_SPEED;
    public static ForgeConfigSpec.IntValue OUTBOUND_TICKS;
    public static ForgeConfigSpec.IntValue PLAIN_STAFF_COUNT;
    public static ForgeConfigSpec.IntValue NECRO_STAFF_COUNT;
    public static ForgeConfigSpec.IntValue NAMELESS_STAFF_COUNT;
    public static ForgeConfigSpec.DoubleValue VELOCITY_PER_LEVEL;
    public static ForgeConfigSpec.IntValue RANGE_TICKS_PER_LEVEL;
    public static ForgeConfigSpec.DoubleValue RADIUS_PER_LEVEL;

    public static ForgeConfigSpec.DoubleValue SPREAD_ANGLE;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Spin Scythe focus.")
                .push("spin_scythe_focus");

        SOUL_COST = builder
                .defineInRange("soul_cost", 16, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 30, 1, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 100, 0, Integer.MAX_VALUE);
        BASE_DAMAGE = builder
                .defineInRange("base_damage", 4.0D, 0.0D, Double.MAX_VALUE);
        BASE_SPEED = builder
                .defineInRange("base_speed", 0.15D, 0.01D, Double.MAX_VALUE);
        OUTBOUND_TICKS = builder
                .defineInRange("outbound_ticks", 60, 1, Integer.MAX_VALUE);
        PLAIN_STAFF_COUNT = builder
                .defineInRange("plain_staff_count", 1, 1, Integer.MAX_VALUE);
        NECRO_STAFF_COUNT = builder
                .defineInRange("necro_staff_count", 2, 1, Integer.MAX_VALUE);
        NAMELESS_STAFF_COUNT = builder
                .defineInRange("nameless_staff_count", 3, 1, Integer.MAX_VALUE);
        VELOCITY_PER_LEVEL = builder
                .defineInRange("velocity_per_level", 0.1D, 0.0D, Double.MAX_VALUE);
        RANGE_TICKS_PER_LEVEL = builder
                .defineInRange("range_ticks_per_level", 40, 0, Integer.MAX_VALUE);
        RADIUS_PER_LEVEL = builder
                .defineInRange("radius_per_level", 0.05D, 0.0D, Double.MAX_VALUE);
        SPREAD_ANGLE = builder
                .defineInRange("spread_angle", 0.22D, 0.0D, Double.MAX_VALUE);
        builder.pop();
    }

    private SpinScytheFocusConfig() {
    }
}