package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class EndermanServantFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;

    public static ForgeConfigSpec.IntValue SUMMON_DOWN_TICKS;
    public static ForgeConfigSpec.IntValue SUMMON_LIMIT;
    public static ForgeConfigSpec.IntValue LIFESPAN_TICKS;
    public static ForgeConfigSpec.IntValue DURATION_BONUS_TICKS;
    public static ForgeConfigSpec.IntValue SUMMON_COUNT_MIN;
    public static ForgeConfigSpec.IntValue SUMMON_COUNT_MAX;
    public static ForgeConfigSpec.IntValue STAFF_SUMMON_COUNT_MIN;
    public static ForgeConfigSpec.IntValue STAFF_SUMMON_COUNT_MAX;

    public static ForgeConfigSpec.DoubleValue ENDERMAN_MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue ENDERMAN_ATTACK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue ENDERMAN_MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue ENDERMAN_ARMOR;
    public static ForgeConfigSpec.DoubleValue ENDERMAN_ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue ENDERMAN_KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue ENDERMAN_FOLLOW_RANGE;

    public static ForgeConfigSpec.DoubleValue ENDERMAN_CLONE_MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue ENDERMAN_CLONE_ATTACK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue ENDERMAN_CLONE_MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue ENDERMAN_CLONE_ARMOR;
    public static ForgeConfigSpec.DoubleValue ENDERMAN_CLONE_ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue ENDERMAN_CLONE_KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue ENDERMAN_CLONE_FOLLOW_RANGE;
    static ForgeConfigSpec.BooleanValue CLONE_RANGE_MIGRATED;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Enderman Servant focus.")
                .push("enderman_servant_focus");

        SOUL_COST = builder
                .defineInRange("soul_cost", 20, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 40, 1, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 300, 0, Integer.MAX_VALUE);
        SUMMON_DOWN_TICKS = builder
                .defineInRange("summon_down_ticks", 120, 0, Integer.MAX_VALUE);
        SUMMON_LIMIT = builder
                .defineInRange("summon_limit", 12, 1, Integer.MAX_VALUE);
        LIFESPAN_TICKS = builder
                .defineInRange("lifespan_ticks", 100 * 20, 1, Integer.MAX_VALUE);
        DURATION_BONUS_TICKS = builder
                .defineInRange("duration_bonus_ticks", 120 * 20, 0, Integer.MAX_VALUE);
        SUMMON_COUNT_MIN = builder
                .defineInRange("summon_count_min", 1, 1, Integer.MAX_VALUE);
        SUMMON_COUNT_MAX = builder
                .defineInRange("summon_count_max", 1, 1, Integer.MAX_VALUE);
        STAFF_SUMMON_COUNT_MIN = builder
                .defineInRange("staff_summon_count_min", 2, 1, Integer.MAX_VALUE);
        STAFF_SUMMON_COUNT_MAX = builder
                .defineInRange("staff_summon_count_max", 3, 1, Integer.MAX_VALUE);
        ENDERMAN_MAX_HEALTH = builder
                .defineInRange("enderman_max_health", 40.0D, 1.0D, Double.MAX_VALUE);
        ENDERMAN_ATTACK_DAMAGE = builder
                .defineInRange("enderman_attack_damage", 7.0D, 0.0D, Double.MAX_VALUE);
        ENDERMAN_MOVEMENT_SPEED = builder
                .defineInRange("enderman_movement_speed", 0.3D, 0.0D, Double.MAX_VALUE);
        ENDERMAN_ARMOR = builder
                .defineInRange("enderman_armor", 0.0D, 0.0D, Double.MAX_VALUE);
        ENDERMAN_ARMOR_TOUGHNESS = builder
                .defineInRange("enderman_armor_toughness", 0.0D, 0.0D, Double.MAX_VALUE);
        ENDERMAN_KNOCKBACK_RESISTANCE = builder
                .defineInRange("enderman_knockback_resistance", 0.0D, 0.0D, 1.0D);
        ENDERMAN_FOLLOW_RANGE = builder
                .defineInRange("enderman_follow_range", 64.0D, 1.0D, 2048.0D);
        ENDERMAN_CLONE_MAX_HEALTH = builder
                .defineInRange("enderman_clone_max_health", 200.0D, 1.0D, Double.MAX_VALUE);
        ENDERMAN_CLONE_ATTACK_DAMAGE = builder
                .defineInRange("enderman_clone_attack_damage", 1.0D, 0.0D, Double.MAX_VALUE);
        ENDERMAN_CLONE_MOVEMENT_SPEED = builder
                .defineInRange("enderman_clone_movement_speed", 0.3D, 0.0D, Double.MAX_VALUE);
        ENDERMAN_CLONE_ARMOR = builder
                .defineInRange("enderman_clone_armor", 0.0D, 0.0D, Double.MAX_VALUE);
        ENDERMAN_CLONE_ARMOR_TOUGHNESS = builder
                .defineInRange("enderman_clone_armor_toughness", 0.0D, 0.0D, Double.MAX_VALUE);
        ENDERMAN_CLONE_KNOCKBACK_RESISTANCE = builder
                .defineInRange("enderman_clone_knockback_resistance", 0.0D, 0.0D, 1.0D);
        CLONE_RANGE_MIGRATED = builder.define("clone_range_migrated", false);
        ENDERMAN_CLONE_FOLLOW_RANGE = builder
                .defineInRange("enderman_clone_follow_range", 64.0D, 1.0D, 2048.0D);
        builder.pop();
    }

    private EndermanServantFocusConfig() {
    }
}
