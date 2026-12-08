package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SnowGolemServantConfig {

    public static ForgeConfigSpec.DoubleValue MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue ATTACK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue ARMOR;
    public static ForgeConfigSpec.DoubleValue ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue FOLLOW_RANGE;

    public static ForgeConfigSpec.DoubleValue SNOWBALL_BASE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue SNOWBALL_POTENCY_BONUS;
    public static ForgeConfigSpec.DoubleValue SNOWBALL_SPREAD;
    public static ForgeConfigSpec.DoubleValue SNOWBALL_SPREAD_FROST_SET;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Snow golem servant.").push("snow_golem_servant");

        MAX_HEALTH = builder
                .defineInRange("max_health", 4.0D, 1.0D, Double.MAX_VALUE);
        ATTACK_DAMAGE = builder
                .defineInRange("attack_damage", 0.0D, 0.0D, Double.MAX_VALUE);
        MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.2D, 0.0D, Double.MAX_VALUE);
        ARMOR = builder
                .defineInRange("armor", 0.0D, 0.0D, Double.MAX_VALUE);
        ARMOR_TOUGHNESS = builder
                .defineInRange("armor_toughness", 0.0D, 0.0D, Double.MAX_VALUE);
        KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 0.0D, 0.0D, 1.0D);
        FOLLOW_RANGE = builder
                .defineInRange("follow_range", 32.0D, 1.0D, 2048.0D);

        SNOWBALL_BASE_DAMAGE = builder
                .defineInRange("snowball_base_damage", 0.5D, 0.0D, Double.MAX_VALUE);
        SNOWBALL_POTENCY_BONUS = builder
                .defineInRange("snowball_potency_bonus", 0.25D, 0.0D, Double.MAX_VALUE);
        SNOWBALL_SPREAD = builder
                .defineInRange("snowball_spread", 12.0D, 0.0D, Double.MAX_VALUE);
        SNOWBALL_SPREAD_FROST_SET = builder
                .defineInRange("snowball_spread_frost_set", 4.0D, 0.0D, Double.MAX_VALUE);

        builder.pop();
    }

    private SnowGolemServantConfig() {
    }
}
