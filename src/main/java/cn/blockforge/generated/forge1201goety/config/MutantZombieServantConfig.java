package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class MutantZombieServantConfig {

    public static ForgeConfigSpec.DoubleValue MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue ATTACK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue ROTTEN_FLESH_HEAL;
    public static ForgeConfigSpec.IntValue SLAM_GROUND_DAMAGE_FIRST_MIN;
    public static ForgeConfigSpec.IntValue SLAM_GROUND_DAMAGE_FIRST_MAX;
    public static ForgeConfigSpec.IntValue SLAM_GROUND_DAMAGE_WAVE_MIN;
    public static ForgeConfigSpec.IntValue SLAM_GROUND_DAMAGE_WAVE_MAX;

    public static ForgeConfigSpec.BooleanValue MAINHAND_WEAPON_DAMAGE_ENABLED;

    public static ForgeConfigSpec.BooleanValue OFFHAND_WEAPON_SHOCKWAVE_ENABLED;

    public static ForgeConfigSpec.BooleanValue MAINHAND_WEAPON_ENCHANTMENT_ENABLED;

    public static ForgeConfigSpec.BooleanValue OFFHAND_WEAPON_ENCHANTMENT_ENABLED;
    public static ForgeConfigSpec.DoubleValue MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue ARMOR;
    public static ForgeConfigSpec.DoubleValue ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue FOLLOW_RANGE;

    public static ForgeConfigSpec.BooleanValue SUMMON_ZOMBIE_SERVANTS;
    public static ForgeConfigSpec.IntValue SUMMON_SERVANT_COOLDOWN_SECONDS;
    public static ForgeConfigSpec.IntValue SUMMON_SERVANT_COUNT;
    public static ForgeConfigSpec.IntValue SUMMON_SERVANT_CAP;

    public static ForgeConfigSpec.DoubleValue SUMMON_SERVANT_KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.BooleanValue WILD_ROAR_SUMMON_SERVANTS;

    public static ForgeConfigSpec.BooleanValue FIRST_ROAR_GUARANTEE;
    public static ForgeConfigSpec.IntValue FIRST_ROAR_MIN_SECONDS;
    public static ForgeConfigSpec.IntValue FIRST_ROAR_MAX_SECONDS;

    public static ForgeConfigSpec.IntValue RESURRECTION_LIVES;
    public static ForgeConfigSpec.IntValue HOWLING_SOUL_EFFECT_SECONDS;
    public static ForgeConfigSpec.DoubleValue SOUL_JAR_ROAR_CHANCE_PERCENT;
    public static ForgeConfigSpec.BooleanValue HOWLING_SOUL_ENABLED;
    public static ForgeConfigSpec.DoubleValue HOWLING_SOUL_HEALTH;
    public static ForgeConfigSpec.DoubleValue HOWLING_SOUL_ROAR_DAMAGE;
    public static ForgeConfigSpec.IntValue HOWLING_SOUL_STUN_TICKS;
    public static ForgeConfigSpec.IntValue HOWLING_SOUL_WANE_TICKS;
    public static ForgeConfigSpec.BooleanValue SOUL_JAR_ENABLED;
    public static ForgeConfigSpec.DoubleValue SOUL_JAR_HEALTH;
    public static ForgeConfigSpec.DoubleValue SOUL_JAR_DAMAGE_MULTIPLIER;
    public static ForgeConfigSpec.IntValue SOUL_JAR_BUFF_SECONDS;
    public static ForgeConfigSpec.BooleanValue BERSERK_ENABLED;
    public static ForgeConfigSpec.IntValue BERSERK_DURATION_SECONDS;
    public static ForgeConfigSpec.DoubleValue BERSERK_HEALTH;
    public static ForgeConfigSpec.DoubleValue BERSERK_ARMOR;
    public static ForgeConfigSpec.DoubleValue BERSERK_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue BERSERK_ATTACK_BONUS;

    public static ForgeConfigSpec.DoubleValue BERSERK_SPEED_BONUS;
    public static ForgeConfigSpec.DoubleValue BERSERK_DAMAGE_MULTIPLIER;
    public static ForgeConfigSpec.DoubleValue BERSERK_SLAM_MULTIPLIER;
    public static ForgeConfigSpec.DoubleValue BERSERK_SLAM_RANGE;
    public static ForgeConfigSpec.IntValue BERSERK_EXTRA_LIVES;
    public static ForgeConfigSpec.BooleanValue BERSERK_IMMEDIATE_ROAR;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Mutant Zombie servant.").push("mutant_zombie_servant");

        MAX_HEALTH = builder
                .defineInRange("max_health", 150.0D, 1.0D, Double.MAX_VALUE);
        ATTACK_DAMAGE = builder
                .defineInRange("attack_damage", 12.0D, 0.0D, Double.MAX_VALUE);
        ROTTEN_FLESH_HEAL = builder
                .defineInRange("rotten_flesh_heal", 2.0D, 0.0D, Double.MAX_VALUE);
        SLAM_GROUND_DAMAGE_FIRST_MIN = builder
                .defineInRange("slam_ground_damage_first_min", 9, 0, Integer.MAX_VALUE);
        SLAM_GROUND_DAMAGE_FIRST_MAX = builder
                .defineInRange("slam_ground_damage_first_max", 12, 0, Integer.MAX_VALUE);
        SLAM_GROUND_DAMAGE_WAVE_MIN = builder
                .defineInRange("slam_ground_damage_wave_min", 6, 0, Integer.MAX_VALUE);
        SLAM_GROUND_DAMAGE_WAVE_MAX = builder
                .defineInRange("slam_ground_damage_wave_max", 8, 0, Integer.MAX_VALUE);
        MAINHAND_WEAPON_DAMAGE_ENABLED = builder
                .define("mainhand_weapon_damage_enabled", true);
        OFFHAND_WEAPON_SHOCKWAVE_ENABLED = builder
                .define("offhand_weapon_shockwave_enabled", true);
        MAINHAND_WEAPON_ENCHANTMENT_ENABLED = builder
                .define("mainhand_weapon_enchantment_enabled", true);
        OFFHAND_WEAPON_ENCHANTMENT_ENABLED = builder
                .define("offhand_weapon_enchantment_enabled", true);
        MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.26D, 0.0D, Double.MAX_VALUE);
        KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 1.0D, 0.0D, Double.MAX_VALUE);
        ARMOR = builder
                .defineInRange("armor", 3.0D, 0.0D, Double.MAX_VALUE);
        ARMOR_TOUGHNESS = builder
                .defineInRange("armor_toughness", 0.0D, 0.0D, Double.MAX_VALUE);
        FOLLOW_RANGE = builder
                .defineInRange("follow_range", 35.0D, 1.0D, 2048.0D);

        SUMMON_ZOMBIE_SERVANTS = builder
                .define("summon_zombie_servants", true);
        SUMMON_SERVANT_COOLDOWN_SECONDS = builder
                .defineInRange("summon_servant_cooldown_seconds", 20, 0, Integer.MAX_VALUE);
        SUMMON_SERVANT_COUNT = builder
                .defineInRange("summon_servant_count", 6, 1, Integer.MAX_VALUE);
        SUMMON_SERVANT_CAP = builder
                .defineInRange("summon_servant_cap", 12, 0, Integer.MAX_VALUE);
        SUMMON_SERVANT_KNOCKBACK_RESISTANCE = builder
                .defineInRange("summon_servant_knockback_resistance", 0.4D, 0.0D, Double.MAX_VALUE);
        WILD_ROAR_SUMMON_SERVANTS = builder
                .define("wild_roar_summon_servants", true);

        FIRST_ROAR_GUARANTEE = builder
                .define("first_roar_guarantee", true);
        FIRST_ROAR_MIN_SECONDS = builder
                .defineInRange("first_roar_min_seconds", 5, 0, Integer.MAX_VALUE);
        FIRST_ROAR_MAX_SECONDS = builder
                .defineInRange("first_roar_max_seconds", 10, 0, Integer.MAX_VALUE);

        RESURRECTION_LIVES = builder
                .defineInRange("resurrection_lives", 3, 0, Integer.MAX_VALUE);

        HOWLING_SOUL_EFFECT_SECONDS = builder
                .defineInRange("howling_soul_effect_seconds", 15, 1, Integer.MAX_VALUE);
        SOUL_JAR_ROAR_CHANCE_PERCENT = builder
                .defineInRange("soul_jar_roar_chance_percent", 8.8D, 0.0D, Double.MAX_VALUE);

        builder.comment("Enhancement config.").push("upgrades");
        HOWLING_SOUL_ENABLED = builder.define("howling_soul_enabled", true);
        HOWLING_SOUL_HEALTH = builder.defineInRange("howling_soul_health", 25.0D, 0.0D, Double.MAX_VALUE);
        HOWLING_SOUL_ROAR_DAMAGE = builder.defineInRange("howling_soul_roar_damage", 2.0D, 0.0D, Double.MAX_VALUE);
        HOWLING_SOUL_STUN_TICKS = builder.defineInRange("howling_soul_stun_ticks", 30, 0, Integer.MAX_VALUE);
        HOWLING_SOUL_WANE_TICKS = builder.defineInRange("howling_soul_wane_ticks", 100, 0, Integer.MAX_VALUE);
        SOUL_JAR_ENABLED = builder.define("soul_jar_enabled", true);
        SOUL_JAR_HEALTH = builder.defineInRange("soul_jar_health", 25.0D, 0.0D, Double.MAX_VALUE);
        SOUL_JAR_DAMAGE_MULTIPLIER = builder.defineInRange("soul_jar_damage_multiplier", 0.5D, 0.0D, Double.MAX_VALUE);
        SOUL_JAR_BUFF_SECONDS = builder.defineInRange("soul_jar_buff_seconds", 30, 1, Integer.MAX_VALUE);
        BERSERK_ENABLED = builder.define("berserk_enabled", true);
        BERSERK_DURATION_SECONDS = builder.defineInRange("berserk_duration_seconds", 120, 1, Integer.MAX_VALUE);
        BERSERK_HEALTH = builder.defineInRange("berserk_health", 100.0D, 0.0D, Double.MAX_VALUE);
        BERSERK_ARMOR = builder.defineInRange("berserk_armor", 12.0D, 0.0D, Double.MAX_VALUE);
        BERSERK_TOUGHNESS = builder.defineInRange("berserk_toughness", 6.0D, 0.0D, Double.MAX_VALUE);
        BERSERK_ATTACK_BONUS = builder.defineInRange("berserk_attack_bonus", 0.30D, 0.0D, Double.MAX_VALUE);
        BERSERK_SPEED_BONUS = builder.defineInRange("berserk_speed_bonus", 0.10D, 0.0D, Double.MAX_VALUE);
        BERSERK_DAMAGE_MULTIPLIER = builder.defineInRange("berserk_damage_multiplier", 0.9D, 0.0D, Double.MAX_VALUE);
        BERSERK_SLAM_MULTIPLIER = builder.defineInRange("berserk_slam_multiplier", 1.5D, 0.0D, Double.MAX_VALUE);
        BERSERK_SLAM_RANGE = builder.defineInRange("berserk_slam_range", 10.0D, 1.0D, Double.MAX_VALUE);
        BERSERK_EXTRA_LIVES = builder.defineInRange("berserk_extra_lives", 1, 0, Integer.MAX_VALUE);
        BERSERK_IMMEDIATE_ROAR = builder.define("berserk_immediate_roar", true);
        builder.pop();
        builder.pop();
    }

    private MutantZombieServantConfig() {
    }

    public static double randomBetween(ForgeConfigSpec.IntValue minimum, ForgeConfigSpec.IntValue maximum,
            net.minecraft.util.RandomSource random) {
        int min = minimum.get();
        int max = Math.max(min, maximum.get());
        return ConfigMath.randomBetween(random, min, max);
    }

    public static int firstRoarDelayTicks(net.minecraft.util.RandomSource random) {
        int min = Math.max(0, FIRST_ROAR_MIN_SECONDS.get()) * 20;
        int max = Math.max(0, FIRST_ROAR_MAX_SECONDS.get()) * 20;
        int hi = Math.max(min, max);
        return min + (hi > min ? random.nextInt(hi - min + 1) : 0);
    }
}
