package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class MutantSkeletonServantConfig {

    public static ForgeConfigSpec.DoubleValue MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue ATTACK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue ARMOR;
    public static ForgeConfigSpec.DoubleValue ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue FOLLOW_RANGE;

    public static ForgeConfigSpec.IntValue SHOOT_INTERVAL_TICKS;
    public static ForgeConfigSpec.IntValue SHOOT_RANGE;
    public static ForgeConfigSpec.IntValue MULTI_SHOT_CHANCE_PERCENT;
    public static ForgeConfigSpec.IntValue MALEFIC_TRIPLE_SHOT_CHANCE_PERCENT;
    public static ForgeConfigSpec.BooleanValue ARROW_EFFECTS;
    public static ForgeConfigSpec.BooleanValue BONE_SWEEP;
    public static ForgeConfigSpec.BooleanValue CONSTRICT_RIBS;
    public static ForgeConfigSpec.BooleanValue SOUL_JAR_ENABLED;
    public static ForgeConfigSpec.DoubleValue SOUL_JAR_HEALTH;
    public static ForgeConfigSpec.DoubleValue SOUL_JAR_ARROW_DAMAGE;
    public static ForgeConfigSpec.DoubleValue SOUL_JAR_MELEE_DAMAGE;
    public static ForgeConfigSpec.BooleanValue MALEFIC_HELM_ENABLED;
    public static ForgeConfigSpec.DoubleValue MALEFIC_INTERVAL_MULTIPLIER;
    public static ForgeConfigSpec.IntValue MALEFIC_VOLLEY_MULTIPLIER;
    public static ForgeConfigSpec.BooleanValue MALEFIC_IGNORE_INVULNERABILITY;
    public static ForgeConfigSpec.IntValue BONE_MAX_UPGRADES;
    public static ForgeConfigSpec.DoubleValue BONE_HEALTH;
    public static ForgeConfigSpec.DoubleValue BONE_MELEE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue BONE_ARROW_DAMAGE;
    public static ForgeConfigSpec.DoubleValue BONE_ARMOR;
    public static ForgeConfigSpec.DoubleValue BONE_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue FEED_BONE_HEAL;
    public static ForgeConfigSpec.DoubleValue FEED_BONE_BLOCK_MULTIPLIER;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Mutant Skeleton servant.").push("mutant_skeleton_servant");

        MAX_HEALTH = builder
                .defineInRange("max_health", 150.0D, 1.0D, Double.MAX_VALUE);
        ATTACK_DAMAGE = builder
                .defineInRange("attack_damage", 3.0D, 0.0D, Double.MAX_VALUE);
        FEED_BONE_HEAL = builder
                .defineInRange("feed_bone_heal", 2.0D, 0.0D, Double.MAX_VALUE);
        FEED_BONE_BLOCK_MULTIPLIER = builder
                .defineInRange("feed_bone_block_multiplier", 4.0D, 0.0D, Double.MAX_VALUE);
        MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.27D, 0.0D, Double.MAX_VALUE);
        KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 0.75D, 0.0D, Double.MAX_VALUE);
        ARMOR = builder
                .defineInRange("armor", 0.0D, 0.0D, Double.MAX_VALUE);
        ARMOR_TOUGHNESS = builder
                .defineInRange("armor_toughness", 0.0D, 0.0D, Double.MAX_VALUE);
        FOLLOW_RANGE = builder
                .defineInRange("follow_range", 48.0D, 1.0D, 2048.0D);

        SHOOT_INTERVAL_TICKS = builder
                .defineInRange("shoot_interval_ticks", 30, 1, Integer.MAX_VALUE);
        SHOOT_RANGE = builder
                .defineInRange("shoot_range", 16, 1, Integer.MAX_VALUE);
        MULTI_SHOT_CHANCE_PERCENT = builder
                .defineInRange("multi_shot_chance_percent", 20, 0, Integer.MAX_VALUE);
        MALEFIC_TRIPLE_SHOT_CHANCE_PERCENT = builder
                .defineInRange("malefic_triple_shot_chance_percent", 35, 0, Integer.MAX_VALUE);
        ARROW_EFFECTS = builder
                .define("arrow_effects", true);
        BONE_SWEEP = builder
                .define("bone_sweep", true);
        CONSTRICT_RIBS = builder
                .define("constrict_ribs", true);

        builder.comment("Enhancement config.").push("upgrades");
        SOUL_JAR_ENABLED = builder.define("soul_jar_enabled", true);
        SOUL_JAR_HEALTH = builder.defineInRange("soul_jar_health", 25.0D, 0.0D, Double.MAX_VALUE);
        SOUL_JAR_ARROW_DAMAGE = builder.defineInRange("soul_jar_arrow_damage", 2.0D, 0.0D, Double.MAX_VALUE);
        SOUL_JAR_MELEE_DAMAGE = builder.defineInRange("soul_jar_melee_damage", 2.0D, 0.0D, Double.MAX_VALUE);
        MALEFIC_HELM_ENABLED = builder.define("malefic_helm_enabled", true);
        MALEFIC_INTERVAL_MULTIPLIER = builder.defineInRange("malefic_interval_multiplier", 2.0D / 3.0D, 0.0D, Double.MAX_VALUE);
        MALEFIC_VOLLEY_MULTIPLIER = builder.defineInRange("malefic_volley_multiplier", 2, 1, Integer.MAX_VALUE);
        MALEFIC_IGNORE_INVULNERABILITY = builder.define("malefic_ignore_invulnerability", true);
        BONE_MAX_UPGRADES = builder.defineInRange("bone_max_upgrades", 5, 0, Integer.MAX_VALUE);
        BONE_HEALTH = builder.defineInRange("bone_health", 10.0D, 0.0D, Double.MAX_VALUE);
        BONE_MELEE_DAMAGE = builder.defineInRange("bone_melee_damage", 0.7D, 0.0D, Double.MAX_VALUE);
        BONE_ARROW_DAMAGE = builder.defineInRange("bone_arrow_damage", 0.0D, 0.0D, Double.MAX_VALUE);
        BONE_ARMOR = builder.defineInRange("bone_armor", 2.0D, 0.0D, Double.MAX_VALUE);
        BONE_TOUGHNESS = builder.defineInRange("bone_toughness", 1.0D, 0.0D, Double.MAX_VALUE);
        builder.pop();
        builder.pop();
    }

    private MutantSkeletonServantConfig() {
    }
}
