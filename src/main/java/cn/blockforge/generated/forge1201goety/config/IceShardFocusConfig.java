package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class IceShardFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.DoubleValue ICE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue ICE_DAMAGE_MAX;
    public static ForgeConfigSpec.DoubleValue POTENCY_BONUS;
    public static ForgeConfigSpec.DoubleValue FROST_STAFF_DAMAGE_BONUS;
    public static ForgeConfigSpec.DoubleValue THROW_SPEED;
    public static ForgeConfigSpec.DoubleValue AIM_MAX_SPEED;
    public static ForgeConfigSpec.DoubleValue THROW_SPEED_BASE;
    public static ForgeConfigSpec.DoubleValue AIM_MAX_SPEED_BASE;
    public static ForgeConfigSpec.DoubleValue INACCURACY;
    public static ForgeConfigSpec.IntValue EFFECT_DURATION;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Ice Shard focus.").push("ice_shard_focus");

        SOUL_COST = builder
                .defineInRange("soul_cost", 20, 0, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 20, 0, Integer.MAX_VALUE);
        ICE_DAMAGE = builder
                .defineInRange("ice_damage", 4.0D, 0.0D, Double.MAX_VALUE);
        ICE_DAMAGE_MAX = builder
                .defineInRange("ice_damage_max", 6.0D, 0.0D, Double.MAX_VALUE);
        POTENCY_BONUS = builder
                .defineInRange("potency_bonus", 1.0D, 0.0D, Double.MAX_VALUE);
        FROST_STAFF_DAMAGE_BONUS = builder
                .defineInRange("frost_staff_damage_bonus", 2.0D, 0.0D, Double.MAX_VALUE);
        THROW_SPEED = builder
                .defineInRange("throw_speed", 1.5D, 0.2D, Double.MAX_VALUE);
        AIM_MAX_SPEED = builder
                .defineInRange("aim_max_speed", 2.2D, 0.5D, Double.MAX_VALUE);
        THROW_SPEED_BASE = builder
                .defineInRange("throw_speed_base", 0.9D, 0.2D, Double.MAX_VALUE);
        AIM_MAX_SPEED_BASE = builder
                .defineInRange("aim_max_speed_base", 1.3D, 0.5D, Double.MAX_VALUE);
        INACCURACY = builder
                .defineInRange("inaccuracy", 0.35D, 0.0D, Double.MAX_VALUE);
        EFFECT_DURATION = builder
                .defineInRange("effect_duration", 100, 0, Integer.MAX_VALUE);
        builder.pop();
    }

    private IceShardFocusConfig() {
    }
}
