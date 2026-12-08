package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class WitherServantConfig {

    public static ForgeConfigSpec.BooleanValue BLOCK_DESTRUCTION_ENABLED;

    public static ForgeConfigSpec.DoubleValue RAGING_ARMOR;
    public static ForgeConfigSpec.DoubleValue RAGING_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue RAGING_KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue RAGING_REGEN_PER_SECOND;
    public static ForgeConfigSpec.DoubleValue RAGING_MAX_DAMAGE_PER_HIT;

    public static ForgeConfigSpec.DoubleValue ENHANCED_SKULL_CHANCE;
    public static ForgeConfigSpec.DoubleValue ENHANCED_SKULL_CHANCE_RAGING;
    public static ForgeConfigSpec.DoubleValue SKULL_EXPLOSION_POWER_RAGING;

    public static ForgeConfigSpec.BooleanValue MINIONS_ENABLED;
    public static ForgeConfigSpec.IntValue MINION_COUNT;

    public static ForgeConfigSpec.BooleanValue EXTINCTION_ENABLED;
    public static ForgeConfigSpec.IntValue EXTINCTION_CHARGE_SECONDS;
    public static ForgeConfigSpec.IntValue EXTINCTION_COOLDOWN_SECONDS;
    public static ForgeConfigSpec.IntValue EXTINCTION_RADIUS;
    public static ForgeConfigSpec.IntValue EXTINCTION_BOSS_TIER_MIN_HEALTH;
    public static ForgeConfigSpec.IntValue EXTINCTION_BOSS_DAMAGE;
    public static ForgeConfigSpec.IntValue EXTINCTION_BOSS_WITHER_SECONDS;
    public static ForgeConfigSpec.IntValue EXTINCTION_FALLBACK_DAMAGE;
    public static ForgeConfigSpec.IntValue EXTINCTION_PLAYER_DAMAGE;

    public static ForgeConfigSpec.BooleanValue RIDING_ENABLED;
    public static ForgeConfigSpec.DoubleValue RIDING_SPEED;

    public static ForgeConfigSpec.DoubleValue SKELETON_HORSE_MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue SKELETON_HORSE_ATTACK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue SKELETON_HORSE_MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue SKELETON_HORSE_ARMOR;
    public static ForgeConfigSpec.DoubleValue SKELETON_HORSE_ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue SKELETON_HORSE_KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue SKELETON_HORSE_FOLLOW_RANGE;

    public static ForgeConfigSpec.DoubleValue WITHER_SKELETON_HORSE_MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue WITHER_SKELETON_HORSE_ATTACK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue WITHER_SKELETON_HORSE_MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue WITHER_SKELETON_HORSE_ARMOR;
    public static ForgeConfigSpec.DoubleValue WITHER_SKELETON_HORSE_ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue WITHER_SKELETON_HORSE_KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue WITHER_SKELETON_HORSE_FOLLOW_RANGE;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Wither Servant config.").push("wither_servant");

        BLOCK_DESTRUCTION_ENABLED = builder
                .define("block_destruction_enabled", false);

        RAGING_ARMOR = builder
                .defineInRange("raging_armor", 16.0D, 0.0D, Double.MAX_VALUE);
        RAGING_TOUGHNESS = builder
                .defineInRange("raging_toughness", 8.0D, 0.0D, Double.MAX_VALUE);
        RAGING_KNOCKBACK_RESISTANCE = builder
                .defineInRange("raging_knockback_resistance", 0.6D, 0.0D, Double.MAX_VALUE);
        RAGING_REGEN_PER_SECOND = builder
                .defineInRange("raging_regen_per_second", 2.0D, 0.0D, Double.MAX_VALUE);
        RAGING_MAX_DAMAGE_PER_HIT = builder
                .defineInRange("raging_max_damage_per_hit", 50.0D, 0.0D, Double.MAX_VALUE);

        ENHANCED_SKULL_CHANCE = builder
                .defineInRange("enhanced_skull_chance", 0.1D, 0.0D, Double.MAX_VALUE);
        ENHANCED_SKULL_CHANCE_RAGING = builder
                .defineInRange("enhanced_skull_chance_raging", 0.35D, 0.0D, Double.MAX_VALUE);
        SKULL_EXPLOSION_POWER_RAGING = builder
                .defineInRange("skull_explosion_power_raging", 1.5D, 1.0D, Double.MAX_VALUE);

        MINIONS_ENABLED = builder.define("minions_enabled", true);
        MINION_COUNT = builder
                .defineInRange("minion_count", 4, 0, Integer.MAX_VALUE);

        EXTINCTION_ENABLED = builder.define("extinction_enabled", true);
        EXTINCTION_CHARGE_SECONDS = builder
                .defineInRange("extinction_charge_seconds", 10, 1, Integer.MAX_VALUE);
        EXTINCTION_COOLDOWN_SECONDS = builder
                .defineInRange("extinction_cooldown_seconds", 60, 5, Integer.MAX_VALUE);
        EXTINCTION_RADIUS = builder
                .defineInRange("extinction_radius", 64, 8, Integer.MAX_VALUE);
        EXTINCTION_BOSS_TIER_MIN_HEALTH = builder
                .defineInRange("extinction_boss_tier_min_health", 200, 20, Integer.MAX_VALUE);
        EXTINCTION_BOSS_DAMAGE = builder
                .defineInRange("extinction_boss_damage", 50, 0, Integer.MAX_VALUE);
        EXTINCTION_BOSS_WITHER_SECONDS = builder
                .defineInRange("extinction_boss_wither_seconds", 15, 0, Integer.MAX_VALUE);
        EXTINCTION_FALLBACK_DAMAGE = builder
                .defineInRange("extinction_fallback_damage", 30, 0, Integer.MAX_VALUE);
        EXTINCTION_PLAYER_DAMAGE = builder
                .defineInRange("extinction_player_damage", 20, 0, Integer.MAX_VALUE);

        RIDING_ENABLED = builder
                .define("riding_enabled", true);
        RIDING_SPEED = builder.defineInRange("riding_speed", 0.55D, 0.1D, Double.MAX_VALUE);

        SKELETON_HORSE_MAX_HEALTH = builder
                .defineInRange("skeleton_horse_max_health", 20.0D, 1.0D, Double.MAX_VALUE);
        SKELETON_HORSE_ATTACK_DAMAGE = builder
                .defineInRange("skeleton_horse_attack_damage", 2.0D, 0.0D, Double.MAX_VALUE);
        SKELETON_HORSE_MOVEMENT_SPEED = builder
                .defineInRange("skeleton_horse_movement_speed", 0.3D, 0.0D, Double.MAX_VALUE);
        SKELETON_HORSE_ARMOR = builder
                .defineInRange("skeleton_horse_armor", 0.0D, 0.0D, Double.MAX_VALUE);
        SKELETON_HORSE_ARMOR_TOUGHNESS = builder
                .defineInRange("skeleton_horse_armor_toughness", 0.0D, 0.0D, Double.MAX_VALUE);
        SKELETON_HORSE_KNOCKBACK_RESISTANCE = builder
                .defineInRange("skeleton_horse_knockback_resistance", 0.0D, 0.0D, 1.0D);
        SKELETON_HORSE_FOLLOW_RANGE = builder
                .defineInRange("skeleton_horse_follow_range", 24.0D, 1.0D, 2048.0D);
        WITHER_SKELETON_HORSE_MAX_HEALTH = builder
                .defineInRange("wither_skeleton_horse_max_health", 30.0D, 1.0D, Double.MAX_VALUE);
        WITHER_SKELETON_HORSE_ATTACK_DAMAGE = builder
                .defineInRange("wither_skeleton_horse_attack_damage", 3.0D, 0.0D, Double.MAX_VALUE);
        WITHER_SKELETON_HORSE_MOVEMENT_SPEED = builder
                .defineInRange("wither_skeleton_horse_movement_speed", 0.3D, 0.0D, Double.MAX_VALUE);
        WITHER_SKELETON_HORSE_ARMOR = builder
                .defineInRange("wither_skeleton_horse_armor", 2.0D, 0.0D, Double.MAX_VALUE);
        WITHER_SKELETON_HORSE_ARMOR_TOUGHNESS = builder
                .defineInRange("wither_skeleton_horse_armor_toughness", 0.0D, 0.0D, Double.MAX_VALUE);
        WITHER_SKELETON_HORSE_KNOCKBACK_RESISTANCE = builder
                .defineInRange("wither_skeleton_horse_knockback_resistance", 0.0D, 0.0D, 1.0D);
        WITHER_SKELETON_HORSE_FOLLOW_RANGE = builder
                .defineInRange("wither_skeleton_horse_follow_range", 24.0D, 1.0D, 2048.0D);
        builder.pop();
    }

    public static boolean blockDestructionAllowed() {
        return Boolean.TRUE.equals(BLOCK_DESTRUCTION_ENABLED.get());
    }

    private WitherServantConfig() {
    }
}
