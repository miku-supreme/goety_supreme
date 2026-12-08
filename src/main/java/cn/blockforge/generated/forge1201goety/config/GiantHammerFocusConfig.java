package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class GiantHammerFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.DoubleValue RANGE;
    public static ForgeConfigSpec.IntValue SPLIT_ANGLE;
    public static ForgeConfigSpec.DoubleValue WAVE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue WAVE_DAMAGE_VARIANCE;
    public static ForgeConfigSpec.DoubleValue POTENCY_DAMAGE_BONUS;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Giant Hammer focus.").push("giant_hammer_focus");

        SOUL_COST = builder
                .defineInRange("soul_cost", 20, 0, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 25, 0, Integer.MAX_VALUE);
        RANGE = builder
                .defineInRange("range", 8.0D, 1.0D, Double.MAX_VALUE);
        SPLIT_ANGLE = builder
                .defineInRange("split_angle", 22, 0, Integer.MAX_VALUE);
        WAVE_DAMAGE = builder
                .defineInRange("wave_damage", 6.0D, 0.0D, Double.MAX_VALUE);
        WAVE_DAMAGE_VARIANCE = builder
                .defineInRange("wave_damage_variance", 2.0D, 0.0D, Double.MAX_VALUE);
        POTENCY_DAMAGE_BONUS = builder
                .defineInRange("potency_damage_bonus", 1.0D, 0.0D, Double.MAX_VALUE);
        builder.pop();
    }

    private GiantHammerFocusConfig() {
    }
}
