package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 墓穴死法（Crypt Necromancer）配置。
 *
 * <p>默认值全部取自 {@code CryptNecromancerServant} 原来的硬编码常量，行为不变，只是变成可调。
 */
public final class CryptNecromancerConfig {

    /** 0~3 级（墓穴等级）各自的最大生命，对应原来的 HEALTH_BY_LEVEL 数组。 */
    public static ForgeConfigSpec.DoubleValue LEVEL_0_HEALTH;
    public static ForgeConfigSpec.DoubleValue LEVEL_1_HEALTH;
    public static ForgeConfigSpec.DoubleValue LEVEL_2_HEALTH;
    public static ForgeConfigSpec.DoubleValue LEVEL_3_HEALTH;

    public static ForgeConfigSpec.DoubleValue BASE_ICE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue BASE_SKULL_DAMAGE;

    public static ForgeConfigSpec.IntValue BLIZZARD_DURATION_TICKS;
    public static ForgeConfigSpec.IntValue BLIZZARD_BATCH_INTERVAL;

    public static ForgeConfigSpec.DoubleValue RANGED_STANDOFF;
    public static ForgeConfigSpec.DoubleValue AVOID_DISTANCE;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Crypt Necromancer.").push("crypt_necromancer");
        LEVEL_0_HEALTH = builder.defineInRange("level_0_health", 220.0D, 1.0D, Double.MAX_VALUE);
        LEVEL_1_HEALTH = builder.defineInRange("level_1_health", 270.0D, 1.0D, Double.MAX_VALUE);
        LEVEL_2_HEALTH = builder.defineInRange("level_2_health", 320.0D, 1.0D, Double.MAX_VALUE);
        LEVEL_3_HEALTH = builder.defineInRange("level_3_health", 550.0D, 1.0D, Double.MAX_VALUE);
        BASE_ICE_DAMAGE = builder.defineInRange("base_ice_damage", 3.0D, 0.0D, Double.MAX_VALUE);
        BASE_SKULL_DAMAGE = builder.defineInRange("base_skull_damage", 5.0D, 0.0D, Double.MAX_VALUE);
        BLIZZARD_DURATION_TICKS = builder.defineInRange("blizzard_duration_ticks", 100, 1, 20000);
        BLIZZARD_BATCH_INTERVAL = builder.defineInRange("blizzard_batch_interval", 4, 1, 200);
        RANGED_STANDOFF = builder.defineInRange("ranged_standoff", 14.0D, 0.0D, 64.0D);
        AVOID_DISTANCE = builder.defineInRange("avoid_distance", 6.0D, 0.0D, 64.0D);
        builder.pop();
    }

    private CryptNecromancerConfig() {
    }
}
