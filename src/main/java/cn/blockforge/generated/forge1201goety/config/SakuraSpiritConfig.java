package cn.blockforge.generated.goetysupreme.config;

import java.util.List;
import net.minecraftforge.common.ForgeConfigSpec;

public final class SakuraSpiritConfig {

    public static ForgeConfigSpec.DoubleValue MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue ATTACK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue ARMOR;
    public static ForgeConfigSpec.DoubleValue ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue FOLLOW_RANGE;

    public static ForgeConfigSpec.DoubleValue SLASH_DAMAGE;
    public static ForgeConfigSpec.DoubleValue SLASH_MIN_RANGE;
    public static ForgeConfigSpec.DoubleValue SLASH_MAX_RANGE;
    public static ForgeConfigSpec.DoubleValue SLASH_SELF_HEAL;
    public static ForgeConfigSpec.IntValue LOW_HEALTH_PERCENT;
    public static ForgeConfigSpec.DoubleValue FLEE_KEEP_DISTANCE;
    public static ForgeConfigSpec.DoubleValue REENGAGE_DISTANCE;

    public static ForgeConfigSpec.IntValue SUMMON_LIMIT;
    public static ForgeConfigSpec.IntValue SUMMON_LIFESPAN;
    public static ForgeConfigSpec.IntValue SUMMON_LIFESPAN_RANDOM;
    public static ForgeConfigSpec.IntValue SUMMON_DURATION_BONUS;
    public static ForgeConfigSpec.BooleanValue SCAVENGE_GEAR;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> PINK_ARMOR_KEYWORDS;
    public static ForgeConfigSpec.BooleanValue NEAR_DEATH_TELEPORT;
    public static ForgeConfigSpec.BooleanValue SLASH_VOLLEY;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Sakura Spirit config.").push("sakura_spirit");

        MAX_HEALTH = builder
                .defineInRange("max_health", 15.0D, 1.0D, Double.MAX_VALUE);
        ATTACK_DAMAGE = builder
                .defineInRange("attack_damage", 3.0D, 0.0D, Double.MAX_VALUE);
        ARMOR = builder
                .defineInRange("armor", 0.0D, 0.0D, Double.MAX_VALUE);
        ARMOR_TOUGHNESS = builder
                .defineInRange("armor_toughness", 0.0D, 0.0D, Double.MAX_VALUE);
        KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 0.0D, 0.0D, Double.MAX_VALUE);
        MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.25D, 0.0D, Double.MAX_VALUE);
        FOLLOW_RANGE = builder
                .defineInRange("follow_range", 64.0D, 1.0D, 2048.0D);

        SLASH_DAMAGE = builder
                .defineInRange("slash_damage", 0.0D, 0.0D, Double.MAX_VALUE);
        SLASH_MIN_RANGE = builder
                .defineInRange("slash_min_range", 3.0D, 0.0D, Double.MAX_VALUE);
        SLASH_MAX_RANGE = builder
                .defineInRange("slash_max_range", 8.0D, 1.0D, Double.MAX_VALUE);
        SLASH_SELF_HEAL = builder
                .defineInRange("slash_self_heal", 2.0D, 0.0D, Double.MAX_VALUE);
        LOW_HEALTH_PERCENT = builder
                .defineInRange("low_health_percent", 30, 1, Integer.MAX_VALUE);
        FLEE_KEEP_DISTANCE = builder
                .defineInRange("flee_keep_distance", 6.0D, 1.0D, Double.MAX_VALUE);
        REENGAGE_DISTANCE = builder
                .defineInRange("reengage_distance", 12.0D, 0.0D, Double.MAX_VALUE);

        SUMMON_LIMIT = builder
                .defineInRange("summon_limit", 12, 1, Integer.MAX_VALUE);
        SUMMON_LIFESPAN = builder
                .defineInRange("summon_lifespan", 100 * 20, 20, Integer.MAX_VALUE);
        SUMMON_LIFESPAN_RANDOM = builder
                .defineInRange("summon_lifespan_random", 100 * 20, 0, Integer.MAX_VALUE);
        SUMMON_DURATION_BONUS = builder
                .defineInRange("summon_duration_bonus", 66 * 20, 0, Integer.MAX_VALUE);
        SCAVENGE_GEAR = builder
                .define("scavenge_gear", true);
        PINK_ARMOR_KEYWORDS = builder
                .defineList("pink_armor_keywords",
                        List.of("pink", "cherry", "sakura", "blossom", "rose", "petal", "magenta", "fuchsia"),
                        each -> each instanceof String);
        NEAR_DEATH_TELEPORT = builder
                .define("near_death_teleport", true);
        SLASH_VOLLEY = builder
                .define("slash_volley", true);

        builder.pop();
    }

    public static float lowHealthRatio() {
        return Math.max(1, LOW_HEALTH_PERCENT.get()) / 100.0F;
    }

    public static double fleeKeepDistance() {
        return Math.max(1.0D, FLEE_KEEP_DISTANCE.get());
    }

    public static double reengageDistance() {
        return Math.max(0.0D, REENGAGE_DISTANCE.get());
    }

    public static float slashDamageOrZero() {
        return SLASH_DAMAGE.get().floatValue() > 0.0F ? SLASH_DAMAGE.get().floatValue() : 0.0F;
    }

    private SakuraSpiritConfig() {
    }
}
