package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.entity.GreenSmith;
import cn.blockforge.generated.goetysupreme.entity.ReaperNecromancer;
import cn.blockforge.generated.goetysupreme.entity.WildMage;
import cn.blockforge.generated.goetysupreme.entity.WitherWarlord;

public final class SupremeMobsConfig {

    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_HEALTH;
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_ATTACK;
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_DAMAGE_CAP;
    // 黑大帅技能参数（默认值 = 原代码里的常量，行为不变）
    public static final ForgeConfigSpec.IntValue WITHER_WARLORD_INVULN_TICKS;
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_HELLFIRE_SLASH_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_SLASH_MAX_HEALTH_RATIO;
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_BLOCK_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue WITHER_WARLORD_BLOCK_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.IntValue WITHER_WARLORD_ELITE_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_BURST_INVULN_THRESHOLD;
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_BACKSTEP_DISTANCE;
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_FEED_BONE_HEAL;
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_ATTACK_TOTAL_CAP;
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_ARMOR_TOTAL_CAP;
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_BASALT_ASH_RADIUS;
    // 通用属性（默认值 = 原来硬编码的数值，行为不变）
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_ARMOR;
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_MOVEMENT_SPEED;
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_KNOCKBACK_RESISTANCE;
    public static final ForgeConfigSpec.DoubleValue WITHER_WARLORD_FOLLOW_RANGE;

    public static final ForgeConfigSpec.DoubleValue GREEN_SMITH_HEALTH;
    public static final ForgeConfigSpec.DoubleValue GREEN_SMITH_ATTACK;
    public static final ForgeConfigSpec.DoubleValue GREEN_SMITH_DAMAGE_CAP;
    // 青苹果死法技能参数（默认值 = 原代码里的常量，行为不变）
    public static final ForgeConfigSpec.DoubleValue GREEN_SMITH_ARMOR;
    public static final ForgeConfigSpec.DoubleValue GREEN_SMITH_ARMOR_TOUGHNESS;
    public static final ForgeConfigSpec.DoubleValue GREEN_SMITH_MOVEMENT_SPEED;
    public static final ForgeConfigSpec.DoubleValue GREEN_SMITH_KNOCKBACK_RESISTANCE;
    public static final ForgeConfigSpec.DoubleValue GREEN_SMITH_TELEPORT_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue GREEN_SMITH_BOLT_DAMAGE;
    public static final ForgeConfigSpec.IntValue GREEN_SMITH_ATTACK_COOLDOWN;
    public static final ForgeConfigSpec.IntValue GREEN_SMITH_SUMMON_COOLDOWN;
    public static final ForgeConfigSpec.IntValue GREEN_SMITH_BORROW_COOLDOWN;
    public static final ForgeConfigSpec.IntValue GREEN_SMITH_LASER_COOLDOWN;
    public static final ForgeConfigSpec.IntValue GREEN_SMITH_RALLY_COOLDOWN;
    public static final ForgeConfigSpec.IntValue GREEN_SMITH_WIND_COOLDOWN;
    public static final ForgeConfigSpec.IntValue GREEN_SMITH_CLOUD_COOLDOWN;
    public static final ForgeConfigSpec.IntValue GREEN_SMITH_LASER_CHARGE_TICKS;
    public static final ForgeConfigSpec.IntValue GREEN_SMITH_BORROW_CHARGE_TICKS;
    public static final ForgeConfigSpec.IntValue GREEN_SMITH_ANTI_HEAL_TICKS;

    public static final ForgeConfigSpec.DoubleValue IFRIT_HEALTH;
    public static final ForgeConfigSpec.DoubleValue IFRIT_ATTACK;
    public static final ForgeConfigSpec.DoubleValue IFRIT_DAMAGE_CAP;
    // 通用属性（默认值 = 原来硬编码的数值，行为不变）
    public static final ForgeConfigSpec.DoubleValue IFRIT_ARMOR;
    public static final ForgeConfigSpec.DoubleValue IFRIT_ARMOR_TOUGHNESS;
    public static final ForgeConfigSpec.DoubleValue IFRIT_ATTACK_KNOCKBACK;
    public static final ForgeConfigSpec.DoubleValue IFRIT_KNOCKBACK_RESISTANCE;
    public static final ForgeConfigSpec.DoubleValue IFRIT_MOVEMENT_SPEED;
    public static final ForgeConfigSpec.DoubleValue IFRIT_FOLLOW_RANGE;

    public static final ForgeConfigSpec.DoubleValue REAPER_HEALTH;
    public static final ForgeConfigSpec.DoubleValue REAPER_ATTACK;
    // 通用属性（默认值 = 原来硬编码的数值，行为不变）
    public static final ForgeConfigSpec.DoubleValue REAPER_ARMOR;
    public static final ForgeConfigSpec.DoubleValue REAPER_MOVEMENT_SPEED;
    public static final ForgeConfigSpec.DoubleValue REAPER_FLYING_SPEED;
    public static final ForgeConfigSpec.DoubleValue REAPER_KNOCKBACK_RESISTANCE;
    public static final ForgeConfigSpec.DoubleValue REAPER_FOLLOW_RANGE;

    public static final ForgeConfigSpec.DoubleValue WILD_MAGE_HEALTH;
    public static final ForgeConfigSpec.DoubleValue WILD_MAGE_ATTACK;
    // 通用属性（默认值 = 原来硬编码的数值，行为不变）
    public static final ForgeConfigSpec.DoubleValue WILD_MAGE_ARMOR;
    public static final ForgeConfigSpec.DoubleValue WILD_MAGE_MOVEMENT_SPEED;
    public static final ForgeConfigSpec.DoubleValue WILD_MAGE_KNOCKBACK_RESISTANCE;
    public static final ForgeConfigSpec.DoubleValue WILD_MAGE_FOLLOW_RANGE;

    // ===== 煤炭傀儡 / 敌对煤炭傀儡（两者共用，敌对版继承本体）=====
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_HEALTH;
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_ATTACK;
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_ARMOR;
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_SPEED;
    /** 击退抗性（默认 1.0 = 原硬编码值）。 */
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_KNOCKBACK_RESISTANCE;
    /** 攻击附带击退强度（默认 3.0 = 原硬编码值）。 */
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_ATTACK_KNOCKBACK;

    /** 掀地板：每次攻击 roll 的概率（%）。 */
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_SLAM_CHANCE;
    /** 掀地板：连续多少次没触发后必定触发。 */
    public static final ForgeConfigSpec.IntValue COAL_GOLEM_SLAM_GUARANTEE;
    /** 掀地板：双手插地时的伤害半径（格）。 */
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_SLAM_HAND_RADIUS;
    /** 掀地板：双手插地时的固定伤害。 */
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_SLAM_HAND_DAMAGE;
    /** 掀地板：地震波伤害倍率（× 攻击力）。 */
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_SLAM_QUAKE_MULTIPLIER;
    /** 掀地板：地震波击退强度。 */
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_SLAM_QUAKE_KNOCKBACK;
    /** 掀地板：地震波起始距离（格）。 */
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_SLAM_QUAKE_START;
    /** 掀地板：地震波每刻推进距离（格）。 */
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_SLAM_QUAKE_SPEED;
    /** 掀地板：地震波持续刻数。 */
    public static final ForgeConfigSpec.IntValue COAL_GOLEM_SLAM_QUAKE_TICKS;
    /** 掀地板：地震波每一列的半宽（格）。 */
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_SLAM_QUAKE_COLUMN;

    /** 重击：概率（%，对齐监狱傀儡）。 */
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_SMASH_CHANCE;
    /** 重击：保底次数（对齐监狱傀儡）。 */
    public static final ForgeConfigSpec.IntValue COAL_GOLEM_SMASH_GUARANTEE;
    /** 重击：半径（格，对齐监狱傀儡）。 */
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_SMASH_RADIUS;
    /** 重击：额外伤害（攻击力 + 该值）。 */
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_SMASH_BONUS;
    /** 重击：击退强度。 */
    public static final ForgeConfigSpec.DoubleValue COAL_GOLEM_SMASH_KNOCKBACK;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ROAR_SOUND;

    static {
        ForgeConfigSpec.Builder builder = new BilingualBuilder();
        PrisonGuardConfig.build(builder);
        builder.push("corpse_dark_general");
        ENABLE_ROAR_SOUND = builder.define("enable_roar_sound", true);
        builder.pop();
        builder.comment("Hostile mob configs.");

        builder.comment("Wither Warlord.").push("wither_warlord");
        WITHER_WARLORD_HEALTH = builder.defineInRange("max_health", 500.0D, 1.0D, Double.MAX_VALUE);
        WITHER_WARLORD_ATTACK = builder
                .defineInRange("attack_damage", 5.0D, 0.0D, Double.MAX_VALUE);
        WITHER_WARLORD_DAMAGE_CAP = builder
                .defineInRange("damage_cap", 25.0D, 0.0D, Double.MAX_VALUE);
        WITHER_WARLORD_INVULN_TICKS = builder
                .defineInRange("invuln_ticks", 16, 0, 200);
        WITHER_WARLORD_HELLFIRE_SLASH_DAMAGE = builder
                .defineInRange("hellfire_slash_damage", 15.0D, 0.0D, Double.MAX_VALUE);
        WITHER_WARLORD_SLASH_MAX_HEALTH_RATIO = builder
                .defineInRange("slash_max_health_ratio", 0.05D, 0.0D, 1.0D);
        WITHER_WARLORD_BLOCK_DAMAGE_MULTIPLIER = builder
                .defineInRange("block_damage_multiplier", 0.5D, 0.0D, 1.0D);
        WITHER_WARLORD_BLOCK_COOLDOWN_TICKS = builder
                .defineInRange("block_cooldown_ticks", 300, 0, 20000);
        WITHER_WARLORD_ELITE_COOLDOWN_TICKS = builder
                .defineInRange("elite_cooldown_ticks", 600, 0, 20000);
        WITHER_WARLORD_BURST_INVULN_THRESHOLD = builder
                .defineInRange("burst_invuln_threshold", 40.0D, 0.0D, Double.MAX_VALUE);
        WITHER_WARLORD_BACKSTEP_DISTANCE = builder
                .defineInRange("backstep_distance", 5.0D, 0.0D, 64.0D);
        WITHER_WARLORD_FEED_BONE_HEAL = builder
                .defineInRange("feed_bone_heal", 2.0D, 0.0D, Double.MAX_VALUE);
        WITHER_WARLORD_ATTACK_TOTAL_CAP = builder
                .defineInRange("attack_total_cap", 24.0D, 0.0D, Double.MAX_VALUE);
        WITHER_WARLORD_ARMOR_TOTAL_CAP = builder
                .defineInRange("armor_total_cap", 25.0D, 0.0D, Double.MAX_VALUE);
        WITHER_WARLORD_BASALT_ASH_RADIUS = builder
                .defineInRange("basalt_ash_radius", 48.0D, 0.0D, 256.0D);
        WITHER_WARLORD_ARMOR = builder.defineInRange("armor", 15.0D, 0.0D, Double.MAX_VALUE);
        WITHER_WARLORD_MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.3D, 0.0D, 10.0D);
        WITHER_WARLORD_KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 1.0D, 0.0D, 1.0D);
        WITHER_WARLORD_FOLLOW_RANGE = builder
                .defineInRange("follow_range", 64.0D, 0.0D, 256.0D);
        builder.pop();

        builder.comment("green smith.").push("green_smith");
        GREEN_SMITH_HEALTH = builder.defineInRange("max_health", 360.0D, 1.0D, Double.MAX_VALUE);
        GREEN_SMITH_ATTACK = builder.defineInRange("attack_damage", 12.0D, 0.0D, Double.MAX_VALUE);
        GREEN_SMITH_DAMAGE_CAP = builder
                .defineInRange("damage_cap", 20.0D, 0.0D, Double.MAX_VALUE);
        GREEN_SMITH_ARMOR = builder.defineInRange("armor", 12.0D, 0.0D, Double.MAX_VALUE);
        GREEN_SMITH_ARMOR_TOUGHNESS = builder
                .defineInRange("armor_toughness", 6.0D, 0.0D, Double.MAX_VALUE);
        GREEN_SMITH_MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.25D, 0.0D, 10.0D);
        GREEN_SMITH_KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 1.0D, 0.0D, 1.0D);
        GREEN_SMITH_TELEPORT_DAMAGE = builder
                .defineInRange("teleport_damage", 12.0D, 0.0D, Double.MAX_VALUE);
        GREEN_SMITH_BOLT_DAMAGE = builder
                .defineInRange("bolt_damage", 12.0D, 0.0D, Double.MAX_VALUE);
        GREEN_SMITH_ATTACK_COOLDOWN = builder
                .defineInRange("attack_cooldown", 26, 0, 20000);
        GREEN_SMITH_SUMMON_COOLDOWN = builder
                .defineInRange("summon_cooldown", 600, 0, 20000);
        GREEN_SMITH_BORROW_COOLDOWN = builder
                .defineInRange("borrow_cooldown", 200, 0, 20000);
        GREEN_SMITH_LASER_COOLDOWN = builder
                .defineInRange("laser_cooldown", 600, 0, 20000);
        GREEN_SMITH_RALLY_COOLDOWN = builder
                .defineInRange("rally_cooldown", 600, 0, 20000);
        GREEN_SMITH_WIND_COOLDOWN = builder
                .defineInRange("wind_cooldown", 400, 0, 20000);
        GREEN_SMITH_CLOUD_COOLDOWN = builder
                .defineInRange("cloud_cooldown", 400, 0, 20000);
        GREEN_SMITH_LASER_CHARGE_TICKS = builder
                .defineInRange("laser_charge_ticks", 45, 0, 2000);
        GREEN_SMITH_BORROW_CHARGE_TICKS = builder
                .comment("阴司借力基础前摇，缩减只作用于前摇；释放后固定20刻。")
                .defineInRange("borrow_charge_ticks", 40, 0, 2000);
        GREEN_SMITH_ANTI_HEAL_TICKS = builder
                .defineInRange("anti_heal_ticks", 100, 0, 20000);
        builder.pop();

        builder.comment("Infernal Heir Ifrit.").push("ifrit");
        IFRIT_HEALTH = builder.defineInRange("max_health", 360.0D, 1.0D, Double.MAX_VALUE);
        IFRIT_ATTACK = builder.defineInRange("attack_damage", 20.0D, 0.0D, Double.MAX_VALUE);
        IFRIT_DAMAGE_CAP = builder
                .defineInRange("damage_cap", 20.0D, 0.0D, Double.MAX_VALUE);
        IFRIT_ARMOR = builder.defineInRange("armor", 8.0D, 0.0D, Double.MAX_VALUE);
        IFRIT_ARMOR_TOUGHNESS = builder
                .defineInRange("armor_toughness", 4.0D, 0.0D, Double.MAX_VALUE);
        IFRIT_ATTACK_KNOCKBACK = builder
                .defineInRange("attack_knockback", 0.5D, 0.0D, 10.0D);
        IFRIT_KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 1.0D, 0.0D, 1.0D);
        IFRIT_MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.32D, 0.0D, 10.0D);
        IFRIT_FOLLOW_RANGE = builder
                .defineInRange("follow_range", 64.0D, 0.0D, 256.0D);
        builder.pop();

        builder.comment("Reaper Necromancer.").push("reaper_necromancer");
        REAPER_HEALTH = builder.defineInRange("max_health", 220.0D, 1.0D, Double.MAX_VALUE);
        REAPER_ATTACK = builder.defineInRange("attack_damage", 8.0D, 0.0D, Double.MAX_VALUE);
        REAPER_ARMOR = builder.defineInRange("armor", 0.0D, 0.0D, Double.MAX_VALUE);
        REAPER_MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.25D, 0.0D, 10.0D);
        REAPER_FLYING_SPEED = builder
                .defineInRange("flying_speed", 0.5D, 0.0D, 10.0D);
        REAPER_KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 1.0D, 0.0D, 1.0D);
        REAPER_FOLLOW_RANGE = builder
                .defineInRange("follow_range", 32.0D, 0.0D, 256.0D);
        builder.pop();

        builder.comment("Wild Mage.").push("wild_mage");
        WILD_MAGE_HEALTH = builder.defineInRange("max_health", 220.0D, 1.0D, Double.MAX_VALUE);
        WILD_MAGE_ATTACK = builder.defineInRange("attack_damage", 4.0D, 0.0D, Double.MAX_VALUE);
        WILD_MAGE_ARMOR = builder.defineInRange("armor", 0.0D, 0.0D, Double.MAX_VALUE);
        WILD_MAGE_MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.25D, 0.0D, 10.0D);
        WILD_MAGE_KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 0.6D, 0.0D, 1.0D);
        WILD_MAGE_FOLLOW_RANGE = builder
                .defineInRange("follow_range", 32.0D, 0.0D, 256.0D);
        builder.pop();

        SoulReaperConfig.buildHostileInto(builder);

        builder.comment("Coal Golem (hostile version inherits these).").push("coal_golem");
        COAL_GOLEM_HEALTH = builder.defineInRange("max_health", 200.0D, 1.0D, Double.MAX_VALUE);
        COAL_GOLEM_ATTACK = builder.defineInRange("attack_damage", 16.0D, 0.0D, Double.MAX_VALUE);
        COAL_GOLEM_ARMOR = builder.defineInRange("armor", 6.0D, 0.0D, Double.MAX_VALUE);
        COAL_GOLEM_SPEED = builder.defineInRange("movement_speed", 0.28D, 0.0D, 10.0D);
        COAL_GOLEM_KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 1.0D, 0.0D, 1.0D);
        COAL_GOLEM_ATTACK_KNOCKBACK = builder
                .defineInRange("attack_knockback", 3.0D, 0.0D, 10.0D);

        builder.comment("Floor slam: 20% per attack, guaranteed on the 6th try.").push("floor_slam");
        COAL_GOLEM_SLAM_CHANCE = builder.defineInRange("chance_percent", 20.0D, 0.0D, 100.0D);
        COAL_GOLEM_SLAM_GUARANTEE = builder.defineInRange("guarantee_after", 5, 0, 1000);
        COAL_GOLEM_SLAM_HAND_RADIUS = builder.defineInRange("hand_damage_radius", 1.0D, 0.0D, 32.0D);
        COAL_GOLEM_SLAM_HAND_DAMAGE = builder.defineInRange("hand_damage", 2.0D, 0.0D, Double.MAX_VALUE);
        COAL_GOLEM_SLAM_QUAKE_MULTIPLIER = builder.defineInRange("quake_damage_multiplier", 1.25D, 0.0D, 100.0D);
        COAL_GOLEM_SLAM_QUAKE_KNOCKBACK = builder.defineInRange("quake_knockback", 1.1D, 0.0D, 10.0D);
        COAL_GOLEM_SLAM_QUAKE_START = builder.defineInRange("quake_start", 0.48D, 0.0D, 64.0D);
        COAL_GOLEM_SLAM_QUAKE_SPEED = builder.defineInRange("quake_speed_per_tick", 0.48D, 0.0D, 8.0D);
        COAL_GOLEM_SLAM_QUAKE_TICKS = builder.defineInRange("quake_ticks", 18, 1, 200);
        COAL_GOLEM_SLAM_QUAKE_COLUMN = builder.defineInRange("quake_column_half_width", 0.36D, 0.0D, 16.0D);
        builder.pop();

        builder.comment("Smash: same probability / radius / guarantee as the Prison Golem.").push("smash");
        COAL_GOLEM_SMASH_CHANCE = builder.defineInRange("chance_percent", 30.0D, 0.0D, 100.0D);
        COAL_GOLEM_SMASH_GUARANTEE = builder.defineInRange("guarantee_after", 3, 0, 1000);
        COAL_GOLEM_SMASH_RADIUS = builder.defineInRange("radius", 3.0D, 0.0D, 64.0D);
        COAL_GOLEM_SMASH_BONUS = builder.defineInRange("bonus_damage", 5.0D, 0.0D, Double.MAX_VALUE);
        COAL_GOLEM_SMASH_KNOCKBACK = builder.defineInRange("knockback", 1.3D, 0.0D, 10.0D);
        builder.pop();
        builder.pop();

        SPEC = builder.build();
    }

    private SupremeMobsConfig() {
    }
}
