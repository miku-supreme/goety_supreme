package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.entity.SedimentMissileEntity;

public final class SedimentMissileFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.DoubleValue PROJECTILE_SPEED;
    public static ForgeConfigSpec.DoubleValue INACCURACY;

    public static ForgeConfigSpec.IntValue BURST_INTERVAL_TICKS;

    public static ForgeConfigSpec.DoubleValue VELOCITY_BONUS_PER_LEVEL;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Sediment Missile focus.")
                .push("sediment_missile_focus");

        SOUL_COST = builder
                .defineInRange("soul_cost", 16, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 40, 1, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 40, 0, Integer.MAX_VALUE);
        PROJECTILE_SPEED = builder
                .defineInRange("projectile_speed", 1.4D, 0.2D, Double.MAX_VALUE);
        INACCURACY = builder
                .defineInRange("inaccuracy", 1.0D, 0.0D, Double.MAX_VALUE);
        BURST_INTERVAL_TICKS = builder
                .defineInRange("burst_interval_ticks", 5, 1, Integer.MAX_VALUE);
        VELOCITY_BONUS_PER_LEVEL = builder
                .defineInRange("velocity_bonus_per_level", 0.1D, 0.0D, Double.MAX_VALUE);
        builder.pop();
    }

    private SedimentMissileFocusConfig() {
    }
}
