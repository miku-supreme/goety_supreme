package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.spell.RagingSharkSummonSpell;

public final class RagingSharkFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.IntValue SUMMON_DOWN_TICKS;
    public static ForgeConfigSpec.IntValue SUMMON_LIMIT;

    public static ForgeConfigSpec.DoubleValue SHARK_MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue SHARK_ATTACK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue SHARK_MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue SHARK_ARMOR;
    public static ForgeConfigSpec.DoubleValue SHARK_ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue SHARK_KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue SHARK_FOLLOW_RANGE;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Raging Shark focus.").push("raging_shark_focus");
        SOUL_COST = builder
                .defineInRange("soul_cost", 16, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 20, 1, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 600, 0, Integer.MAX_VALUE);
        SUMMON_DOWN_TICKS = builder
                .defineInRange("summon_down_ticks", 150, 0, Integer.MAX_VALUE);
        SUMMON_LIMIT = builder
                .defineInRange("summon_limit", 8, 1, Integer.MAX_VALUE);
        SHARK_MAX_HEALTH = builder
                .defineInRange("shark_max_health", 90.0D, 1.0D, Double.MAX_VALUE);
        SHARK_ATTACK_DAMAGE = builder
                .defineInRange("shark_attack_damage", 15.0D, 0.0D, Double.MAX_VALUE);
        SHARK_MOVEMENT_SPEED = builder
                .defineInRange("shark_movement_speed", 0.32D, 0.0D, Double.MAX_VALUE);
        SHARK_ARMOR = builder
                .defineInRange("shark_armor", 8.0D, 0.0D, Double.MAX_VALUE);
        SHARK_ARMOR_TOUGHNESS = builder
                .defineInRange("shark_armor_toughness", 0.0D, 0.0D, Double.MAX_VALUE);
        SHARK_KNOCKBACK_RESISTANCE = builder
                .defineInRange("shark_knockback_resistance", 0.5D, 0.0D, 1.0D);
        SHARK_FOLLOW_RANGE = builder
                .defineInRange("shark_follow_range", 32.0D, 1.0D, 2048.0D);
        builder.pop();
    }

    private RagingSharkFocusConfig() {
    }
}
