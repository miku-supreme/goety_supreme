package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 墓灵死灵法师仆从（GraveSoulNecromancerServant）的可配置数值。
 *
 * <p>7 项基础属性 + 该生物的专属数值（用户 2026-12-08 口径）。
 * 默认值全部照搬原先写死在 {@code GraveSoulNecromancerServant:83-90,336-341,51-52,463}
 * 的字面量和常量。
 */
public final class GraveSoulNecromancerServantConfig {

    // ---- 7 项基础属性 ----
    public static ForgeConfigSpec.DoubleValue MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue ATTACK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue ARMOR;
    public static ForgeConfigSpec.DoubleValue ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue FOLLOW_RANGE;

    // ---- 墓灵死法专属 ----
    /** 飞行速度（原 Attributes.FLYING_SPEED 的 0.1875）。 */
    public static ForgeConfigSpec.DoubleValue FLYING_SPEED;
    /** 同时存在的墓灵上限（原 MAX_HAUNTS）。 */
    public static ForgeConfigSpec.IntValue MAX_HAUNTS;
    /** 灵魂罐可升级到的最高等级（原 MAX_GRAVE_LEVEL）。 */
    public static ForgeConfigSpec.IntValue MAX_GRAVE_LEVEL;
    /** 灵魂束每级额外伤害（原 bolt.setExtraDamage(1.0F + level) 里的 1.0）。 */
    public static ForgeConfigSpec.DoubleValue BOLT_EXTRA_DAMAGE_PER_LEVEL;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Grave soul necromancer servant.").push("grave_soul_necromancer_servant");

        MAX_HEALTH = builder
                .defineInRange("max_health", 30.0D, 1.0D, Double.MAX_VALUE);
        ATTACK_DAMAGE = builder
                .defineInRange("attack_damage", 3.0D, 0.0D, Double.MAX_VALUE);
        MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.15D, 0.0D, Double.MAX_VALUE);
        ARMOR = builder
                .defineInRange("armor", 0.0D, 0.0D, Double.MAX_VALUE);
        ARMOR_TOUGHNESS = builder
                .defineInRange("armor_toughness", 0.0D, 0.0D, Double.MAX_VALUE);
        KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 1.0D, 0.0D, 1.0D);
        FOLLOW_RANGE = builder
                .defineInRange("follow_range", 32.0D, 1.0D, 2048.0D);

        FLYING_SPEED = builder
                .defineInRange("flying_speed", 0.1875D, 0.0D, Double.MAX_VALUE);
        MAX_HAUNTS = builder
                .defineInRange("max_haunts", 6, 1, 256);
        MAX_GRAVE_LEVEL = builder
                .defineInRange("max_grave_level", 2, 0, 64);
        BOLT_EXTRA_DAMAGE_PER_LEVEL = builder
                .defineInRange("bolt_extra_damage_per_level", 1.0D, 0.0D, Double.MAX_VALUE);

        builder.pop();
    }

    private GraveSoulNecromancerServantConfig() {
    }
}
