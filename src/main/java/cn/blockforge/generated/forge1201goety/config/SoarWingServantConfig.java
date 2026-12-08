package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 凌翅仆从（SoarWingServant）的可配置数值。
 *
 * <p>7 项基础属性 + 该生物的专属数值（用户 2026-12-08 口径）。
 * 默认值全部照搬原先写死在 {@code SoarWingServant:294-302} 与
 * {@code SoarWingServant:47/63/77/78/780}、{@code SoarWingBase:132} 的常量和字面量，
 * 默认值改了会让现有存档里的凌翅行为发生变化。
 */
public final class SoarWingServantConfig {

    // ---- 7 项基础属性 ----
    public static ForgeConfigSpec.DoubleValue MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue ATTACK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue ARMOR;
    public static ForgeConfigSpec.DoubleValue ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue FOLLOW_RANGE;

    // ---- 凌翅专属 ----
    /** 俯冲撞击伤害倍率（原 IMPACT_DAMAGE_MULTIPLIER）。 */
    public static ForgeConfigSpec.DoubleValue IMPACT_DAMAGE_MULTIPLIER;
    /** 俯冲时移速倍率（原 DIVE_SPEED_MULTIPLIER）。 */
    public static ForgeConfigSpec.DoubleValue DIVE_SPEED_MULTIPLIER;
    /** 日影/遮天范围（原 SHADE_RADIUS）。 */
    public static ForgeConfigSpec.DoubleValue SHADE_RADIUS;
    /** 哀嚎作用半径（原 WAIL_RADIUS）。 */
    public static ForgeConfigSpec.DoubleValue WAIL_RADIUS;
    /** 哀嚎持续时间（tick，原 WAIL_DURATION_TICKS）。 */
    public static ForgeConfigSpec.IntValue WAIL_DURATION_TICKS;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Soar wing servant.").push("soar_wing_servant");

        MAX_HEALTH = builder
                .defineInRange("max_health", 125.0D, 1.0D, Double.MAX_VALUE);
        ATTACK_DAMAGE = builder
                .defineInRange("attack_damage", 12.0D, 0.0D, Double.MAX_VALUE);
        MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.8D, 0.0D, Double.MAX_VALUE);
        ARMOR = builder
                .defineInRange("armor", 4.0D, 0.0D, Double.MAX_VALUE);
        ARMOR_TOUGHNESS = builder
                .defineInRange("armor_toughness", 0.0D, 0.0D, Double.MAX_VALUE);
        KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 0.75D, 0.0D, 1.0D);
        FOLLOW_RANGE = builder
                .defineInRange("follow_range", 64.0D, 1.0D, 2048.0D);

        IMPACT_DAMAGE_MULTIPLIER = builder
                .defineInRange("impact_damage_multiplier", 1.5D, 0.0D, Double.MAX_VALUE);
        DIVE_SPEED_MULTIPLIER = builder
                .defineInRange("dive_speed_multiplier", 1.2D, 0.0D, Double.MAX_VALUE);
        SHADE_RADIUS = builder
                .defineInRange("shade_radius", 12.0D, 0.0D, 128.0D);
        WAIL_RADIUS = builder
                .defineInRange("wail_radius", 6.0D, 0.0D, 128.0D);
        WAIL_DURATION_TICKS = builder
                .defineInRange("wail_duration_ticks", 200, 0, 100000);

        builder.pop();
    }

    private SoarWingServantConfig() {
    }
}
