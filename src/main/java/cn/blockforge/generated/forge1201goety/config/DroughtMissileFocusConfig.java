package cn.blockforge.generated.goetysupreme.config;

import cn.blockforge.generated.goetysupreme.compat.JerotesFocusBurst;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.entity.DroughtFireballServantEntity;

public final class DroughtMissileFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.DoubleValue PROJECTILE_SPEED;
    public static ForgeConfigSpec.DoubleValue INACCURACY;
    public static ForgeConfigSpec.IntValue BURN_SECONDS;
    public static ForgeConfigSpec.IntValue BURST_INTERVAL_TICKS;

    public static ForgeConfigSpec.IntValue STAFF_DAMAGE_BONUS;
    public static ForgeConfigSpec.DoubleValue STAFF_SPEED_MULTIPLIER;

    public static ForgeConfigSpec.DoubleValue VELOCITY_BONUS_PER_LEVEL;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Drought Missile focus.")
                .push("drought_missile_focus");

        SOUL_COST = builder
                .defineInRange("soul_cost", 16, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 40, 1, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 40, 0, Integer.MAX_VALUE);
        PROJECTILE_SPEED = builder
                .defineInRange("projectile_speed", 0.9D, 0.2D, Double.MAX_VALUE);
        INACCURACY = builder
                .defineInRange("inaccuracy", 1.0D, 0.0D, Double.MAX_VALUE);
        BURN_SECONDS = builder
                .defineInRange("burn_seconds", 6, 0, Integer.MAX_VALUE);
        BURST_INTERVAL_TICKS = builder
                .defineInRange("burst_interval_ticks", JerotesFocusBurst.CASTING_INTERVAL_TICKS,
                        1, Integer.MAX_VALUE);
        STAFF_DAMAGE_BONUS = builder
                .defineInRange("staff_damage_bonus", 1, 0, Integer.MAX_VALUE);
        STAFF_SPEED_MULTIPLIER = builder
                .defineInRange("staff_speed_multiplier", 1.1D, 0.1D, Double.MAX_VALUE);
        VELOCITY_BONUS_PER_LEVEL = builder
                .defineInRange("velocity_bonus_per_level", 0.1D, 0.0D, Double.MAX_VALUE);
        builder.pop();
    }

    private DroughtMissileFocusConfig() {
    }
}
