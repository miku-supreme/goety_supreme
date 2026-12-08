package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class MutantSnowGolemServantConfig {

    public static ForgeConfigSpec.DoubleValue MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue ARMOR;
    public static ForgeConfigSpec.DoubleValue ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue FOLLOW_RANGE;
    public static ForgeConfigSpec.DoubleValue SNOW_BLOCK_HEAL;

    public static ForgeConfigSpec.DoubleValue FULL_UPGRADE_ARMOR;

    public static ForgeConfigSpec.IntValue ICE_DAMAGE_DIRECT_MIN;
    public static ForgeConfigSpec.IntValue ICE_DAMAGE_DIRECT_MAX;
    public static ForgeConfigSpec.IntValue ICE_DAMAGE_AOE_MIN;
    public static ForgeConfigSpec.IntValue ICE_DAMAGE_AOE_MAX;
    public static ForgeConfigSpec.IntValue THROW_INTERVAL_TICKS;
    public static ForgeConfigSpec.IntValue THROW_RANGE;
    public static ForgeConfigSpec.BooleanValue ACTIVE_TARGETING;
    public static ForgeConfigSpec.BooleanValue AIM_CORRECTION;
    public static ForgeConfigSpec.DoubleValue THROW_INACCURACY;
    public static ForgeConfigSpec.DoubleValue DIRECT_THROW_RANGE;
    public static ForgeConfigSpec.DoubleValue DIRECT_THROW_SPEED;

    public static ForgeConfigSpec.BooleanValue SNOW_TRAIL;
    public static ForgeConfigSpec.BooleanValue FROST_NOVA_ENABLED;
    public static ForgeConfigSpec.DoubleValue FROST_NOVA_CHANCE;
    public static ForgeConfigSpec.BooleanValue SOUL_JAR_ENABLED;
    public static ForgeConfigSpec.DoubleValue SOUL_JAR_HEALTH;
    public static ForgeConfigSpec.DoubleValue SUMMON_CHANCE;
    public static ForgeConfigSpec.IntValue SUMMON_COOLDOWN_TICKS;
    public static ForgeConfigSpec.IntValue SUMMON_COUNT_MIN;
    public static ForgeConfigSpec.IntValue SUMMON_COUNT_MAX;
    public static ForgeConfigSpec.IntValue SUMMON_CAP;
    public static ForgeConfigSpec.IntValue FROSTY_AURA_LEVEL;
    public static ForgeConfigSpec.BooleanValue CHILLING_ENABLED;
    public static ForgeConfigSpec.IntValue CHILL_HIDE_LEVEL;
    public static ForgeConfigSpec.IntValue ALLY_CHILL_HIDE_LEVEL;
    public static ForgeConfigSpec.IntValue ALLY_CHILL_HIDE_TICKS;
    public static ForgeConfigSpec.DoubleValue ALLY_CHILL_HIDE_RADIUS;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Mutant Snow Golem servant.").push("mutant_snow_golem_servant");

        MAX_HEALTH = builder
                .defineInRange("max_health", 80.0D, 1.0D, Double.MAX_VALUE);
        MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.26D, 0.0D, Double.MAX_VALUE);
        KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 0.6D, 0.0D, Double.MAX_VALUE);
        ARMOR = builder
                .defineInRange("armor", 0.0D, 0.0D, Double.MAX_VALUE);
        ARMOR_TOUGHNESS = builder
                .defineInRange("armor_toughness", 0.0D, 0.0D, Double.MAX_VALUE);
        FOLLOW_RANGE = builder
                .defineInRange("follow_range", 35.0D, 1.0D, 2048.0D);
        SNOW_BLOCK_HEAL = builder
                .defineInRange("snow_block_heal", 5.0D, 0.0D, Double.MAX_VALUE);
        FULL_UPGRADE_ARMOR = builder
                .defineInRange("full_upgrade_armor", 5.0D, 0.0D, Double.MAX_VALUE);

        ICE_DAMAGE_DIRECT_MIN = builder
                .defineInRange("ice_damage_direct_min", 4, 0, Integer.MAX_VALUE);
        ICE_DAMAGE_DIRECT_MAX = builder
                .defineInRange("ice_damage_direct_max", 6, 0, Integer.MAX_VALUE);
        ICE_DAMAGE_AOE_MIN = builder
                .defineInRange("ice_damage_aoe_min", 4, 0, Integer.MAX_VALUE);
        ICE_DAMAGE_AOE_MAX = builder
                .defineInRange("ice_damage_aoe_max", 6, 0, Integer.MAX_VALUE);
        THROW_INTERVAL_TICKS = builder
                .defineInRange("throw_interval_ticks", 30, 5, Integer.MAX_VALUE);
        THROW_RANGE = builder
                .defineInRange("throw_range", 30, 4, Integer.MAX_VALUE);
        ACTIVE_TARGETING = builder
                .define("active_targeting", true);
        AIM_CORRECTION = builder
                .define("aim_correction", true);
        THROW_INACCURACY = builder
                .defineInRange("throw_inaccuracy", 0.35D, 0.0D, Double.MAX_VALUE);
        DIRECT_THROW_RANGE = builder
                .defineInRange("direct_throw_range", 5.0D, 1.0D, Double.MAX_VALUE);
        DIRECT_THROW_SPEED = builder
                .defineInRange("direct_throw_speed", 1.8D, 0.5D, Double.MAX_VALUE);

        SNOW_TRAIL = builder
                .define("snow_trail", true);

        builder.comment("Enhancement config.").push("upgrades");
        FROST_NOVA_ENABLED = builder.define("frost_nova_enabled", true);
        FROST_NOVA_CHANCE = builder.defineInRange("frost_nova_chance", 0.75D, 0.0D, Double.MAX_VALUE);
        SOUL_JAR_ENABLED = builder.define("soul_jar_enabled", true);
        SOUL_JAR_HEALTH = builder.defineInRange("soul_jar_health", 40.0D, 0.0D, Double.MAX_VALUE);
        SUMMON_CHANCE = builder.defineInRange("summon_chance", 0.1D, 0.0D, Double.MAX_VALUE);
        SUMMON_COOLDOWN_TICKS = builder.defineInRange("summon_cooldown_ticks", 160, 0, Integer.MAX_VALUE);
        SUMMON_COUNT_MIN = builder.defineInRange("summon_count_min", 3, 1, Integer.MAX_VALUE);
        SUMMON_COUNT_MAX = builder.defineInRange("summon_count_max", 5, 1, Integer.MAX_VALUE);
        SUMMON_CAP = builder.defineInRange("summon_cap", 6, 0, Integer.MAX_VALUE);
        FROSTY_AURA_LEVEL = builder
                .defineInRange("frosty_aura_level", 2, 1, Integer.MAX_VALUE);
        CHILLING_ENABLED = builder.define("chilling_enabled", true);
        CHILL_HIDE_LEVEL = builder.defineInRange("chill_hide_level", 3, 1, Integer.MAX_VALUE);
        ALLY_CHILL_HIDE_LEVEL = builder.defineInRange("ally_chill_hide_level", 1, 1, Integer.MAX_VALUE);
        ALLY_CHILL_HIDE_TICKS = builder.defineInRange("ally_chill_hide_ticks", 900, 1, Integer.MAX_VALUE);
        ALLY_CHILL_HIDE_RADIUS = builder.defineInRange("ally_chill_hide_radius", 10.0D, 0.0D, Double.MAX_VALUE);
        builder.pop();
        builder.pop();
    }

    private MutantSnowGolemServantConfig() {
    }

    public static double randomBetween(ForgeConfigSpec.IntValue minimum, ForgeConfigSpec.IntValue maximum,
            net.minecraft.util.RandomSource random) {
        int min = minimum.get();
        int max = Math.max(min, maximum.get());
        return ConfigMath.randomBetween(random, min, max);
    }
}
