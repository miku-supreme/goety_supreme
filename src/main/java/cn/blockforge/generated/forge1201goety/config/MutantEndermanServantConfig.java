package cn.blockforge.generated.goetysupreme.config;

import cn.blockforge.generated.goetysupreme.GeneratedMod;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import cn.blockforge.generated.goetysupreme.config.GolemServantConfig;
import cn.blockforge.generated.goetysupreme.config.MutantSnowGolemServantConfig;
import cn.blockforge.generated.goetysupreme.config.MutantZombieServantConfig;
import cn.blockforge.generated.goetysupreme.config.SupremeServantConfigs;

@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class MutantEndermanServantConfig {

    public static ForgeConfigSpec.DoubleValue MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue ATTACK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue ARMOR;
    public static ForgeConfigSpec.DoubleValue ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue FOLLOW_RANGE;

    public static ForgeConfigSpec.BooleanValue CLAW_ENABLED;
    public static ForgeConfigSpec.IntValue CLAW_REACH;

    public static ForgeConfigSpec.BooleanValue TELEPORT_ENABLED;
    public static ForgeConfigSpec.IntValue TELEPORT_MIN_DISTANCE;
    public static ForgeConfigSpec.IntValue TELEPORT_MAX_DISTANCE;
    public static ForgeConfigSpec.IntValue TELEPORT_COOLDOWN_SECONDS;

    public static ForgeConfigSpec.BooleanValue TELESMASH_ENABLED;
    public static ForgeConfigSpec.IntValue TELESMASH_MIN_DISTANCE;
    public static ForgeConfigSpec.IntValue TELESMASH_MAX_DISTANCE;
    public static ForgeConfigSpec.IntValue TELESMASH_DAMAGE;
    public static ForgeConfigSpec.IntValue TELESMASH_COOLDOWN_SECONDS;

    public static ForgeConfigSpec.BooleanValue SCREAM_ENABLED;
    public static ForgeConfigSpec.IntValue SCREAM_DAMAGE;
    public static ForgeConfigSpec.IntValue SCREAM_RADIUS;
    public static ForgeConfigSpec.IntValue SCREAM_COOLDOWN_SECONDS;
    public static ForgeConfigSpec.BooleanValue SCREAM_DEBUFFS;

    public static ForgeConfigSpec.BooleanValue BLOCK_THROW_ENABLED;
    public static ForgeConfigSpec.BooleanValue BLOCK_GRAB_ENABLED;
    public static ForgeConfigSpec.IntValue BLOCK_THROW_MIN_DISTANCE;
    public static ForgeConfigSpec.IntValue BLOCK_THROW_MAX_DISTANCE;
    public static ForgeConfigSpec.IntValue BLOCK_GRAB_COOLDOWN_SECONDS;
    public static ForgeConfigSpec.DoubleValue RUBBLE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue RUBBLE_AREA_DAMAGE;

    public static ForgeConfigSpec.BooleanValue CLONES_ENABLED;
    public static ForgeConfigSpec.IntValue CLONE_COUNT;
    public static ForgeConfigSpec.IntValue CLONE_COOLDOWN_SECONDS;

    public static ForgeConfigSpec.IntValue DEATH_FADE_TICKS;
    public static ForgeConfigSpec.BooleanValue CHORUS_HEAL_ENABLED;
    public static ForgeConfigSpec.DoubleValue CHORUS_HEAL_AMOUNT;
    public static ForgeConfigSpec.IntValue VOID_TOUCHED_SECONDS;
    public static ForgeConfigSpec.BooleanValue VOID_SHARD_ENABLED;
    public static ForgeConfigSpec.DoubleValue VOID_SHARD_HEALTH;
    public static ForgeConfigSpec.DoubleValue WATCHLING_TELEPORT_CHANCE;

    public static ForgeConfigSpec.IntValue WATCHLING_TELEPORT_COUNT;
    public static ForgeConfigSpec.DoubleValue WATCHLING_CLONE_CHANCE;
    public static ForgeConfigSpec.IntValue WATCHLING_CLONE_MIN;
    public static ForgeConfigSpec.IntValue WATCHLING_CLONE_MAX;
    public static ForgeConfigSpec.IntValue WATCHLING_CAP;
    public static ForgeConfigSpec.BooleanValue VOID_ECHO_ENABLED;
    public static ForgeConfigSpec.DoubleValue VOID_ECHO_HEALTH;
    public static ForgeConfigSpec.DoubleValue VOID_ECHO_DAMAGE_MULTIPLIER;
    public static ForgeConfigSpec.IntValue VOID_ECHO_PROTECTION_TICKS;
    public static ForgeConfigSpec.DoubleValue VOID_TOUCHED_CHANCE;
    public static ForgeConfigSpec.BooleanValue VOID_EYE_ENABLED;
    public static ForgeConfigSpec.DoubleValue VOID_EYE_HEALTH;
    public static ForgeConfigSpec.IntValue VOID_EYE_SHIELDING_LEVEL;
    public static ForgeConfigSpec.IntValue VOID_EYE_RALLYING_LEVEL;
    public static ForgeConfigSpec.IntValue VOID_EYE_DEFLECTIVE_LEVEL;

    public static ForgeConfigSpec.DoubleValue FULL_UPGRADE_ARMOR;

    public static ForgeConfigSpec.DoubleValue FULL_UPGRADE_ARMOR_TOUGHNESS;

    public static ForgeConfigSpec.DoubleValue FULL_UPGRADE_DAMAGE_MULTIPLIER;

    public static ForgeConfigSpec.IntValue TELESMASH_LANDING_DAMAGE;

    public static ForgeConfigSpec.DoubleValue TELESMASH_AOE_RADIUS;

    public static ForgeConfigSpec.DoubleValue TELESMASH_FRONT_RADIUS;

    public static ForgeConfigSpec.DoubleValue TELESMASH_FRONT_HALF_ANGLE;

    public static ForgeConfigSpec.DoubleValue WATCHLING_ENDERMAN_CHANCE;
    private static ForgeConfigSpec.IntValue RESTORED_SKILLS_REVISION;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Mutant Enderman servant.").push("mutant_enderman_servant");

        MAX_HEALTH = builder
                .defineInRange("max_health", 200.0D, 1.0D, Double.MAX_VALUE);
        ATTACK_DAMAGE = builder
                .defineInRange("attack_damage", 10.0D, 0.0D, Double.MAX_VALUE);
        MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.3D, 0.0D, Double.MAX_VALUE);
        KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 1.0D, 0.0D, Double.MAX_VALUE);
        ARMOR = builder
                .defineInRange("armor", 0.0D, 0.0D, Double.MAX_VALUE);
        ARMOR_TOUGHNESS = builder
                .defineInRange("armor_toughness", 0.0D, 0.0D, Double.MAX_VALUE);
        FOLLOW_RANGE = builder
                .defineInRange("follow_range", 64.0D, 1.0D, 2048.0D);

        CLAW_ENABLED = builder
                .define("claw_enabled", true);
        CLAW_REACH = builder
                .defineInRange("claw_reach", 4, 1, Integer.MAX_VALUE);

        TELEPORT_ENABLED = builder
                .define("teleport_enabled", true);
        TELEPORT_MIN_DISTANCE = builder
                .defineInRange("teleport_min_distance", 8, 2, Integer.MAX_VALUE);
        TELEPORT_MAX_DISTANCE = builder
                .defineInRange("teleport_max_distance", 32, 4, Integer.MAX_VALUE);
        TELEPORT_COOLDOWN_SECONDS = builder
                .defineInRange("teleport_cooldown_seconds", 3, 1, Integer.MAX_VALUE);

        TELESMASH_ENABLED = builder
                .define("telesmash_enabled", true);
        TELESMASH_MIN_DISTANCE = builder
                .defineInRange("telesmash_min_distance", 0, 0, Integer.MAX_VALUE);
        TELESMASH_MAX_DISTANCE = builder
                .defineInRange("telesmash_max_distance", 40, 4, Integer.MAX_VALUE);
        TELESMASH_DAMAGE = builder
                .defineInRange("telesmash_damage", 9, 0, Integer.MAX_VALUE);
        TELESMASH_LANDING_DAMAGE = builder
                .defineInRange("telesmash_landing_damage", 5, 0, Integer.MAX_VALUE);
        TELESMASH_COOLDOWN_SECONDS = builder
                .defineInRange("telesmash_cooldown_seconds", 6, 1, Integer.MAX_VALUE);
        TELESMASH_AOE_RADIUS = builder
                .defineInRange("telesmash_aoe_radius", 4.0D, 0.0D, 32.0D);
        TELESMASH_FRONT_RADIUS = builder
                .defineInRange("telesmash_front_radius", 8.0D, 0.0D, 32.0D);
        TELESMASH_FRONT_HALF_ANGLE = builder
                .defineInRange("telesmash_front_half_angle", 60.0D, 1.0D, 180.0D);

        SCREAM_ENABLED = builder
                .define("scream_enabled", true);
        SCREAM_DAMAGE = builder
                .defineInRange("scream_damage", 4, 0, Integer.MAX_VALUE);
        SCREAM_RADIUS = builder
                .defineInRange("scream_radius", 20, 4, Integer.MAX_VALUE);
        SCREAM_COOLDOWN_SECONDS = builder
                .defineInRange("scream_cooldown_seconds", 20, 5, Integer.MAX_VALUE);
        SCREAM_DEBUFFS = builder
                .define("scream_debuffs", true);

        BLOCK_THROW_ENABLED = builder
                .define("block_throw_enabled", true);
        BLOCK_GRAB_ENABLED = builder
                .define("block_grab_enabled", true);
        BLOCK_THROW_MIN_DISTANCE = builder
                .defineInRange("block_throw_min_distance", 6, 1, Integer.MAX_VALUE);
        BLOCK_THROW_MAX_DISTANCE = builder
                .defineInRange("block_throw_max_distance", 28, 4, Integer.MAX_VALUE);
        BLOCK_GRAB_COOLDOWN_SECONDS = builder
                .defineInRange("block_grab_cooldown_seconds", 12, 1, Integer.MAX_VALUE);
        RUBBLE_DAMAGE = builder
                .defineInRange("rubble_damage", 10.0D, 0.0D, Double.MAX_VALUE);
        RUBBLE_AREA_DAMAGE = builder
                .defineInRange("rubble_area_damage", 6.0D, 0.0D, Double.MAX_VALUE);

        CLONES_ENABLED = builder
                .define("clones_enabled", true);
        CLONE_COUNT = builder
                .defineInRange("clone_count", 7, 1, Integer.MAX_VALUE);
        CLONE_COOLDOWN_SECONDS = builder
                .defineInRange("clone_cooldown_seconds", 30, 10, Integer.MAX_VALUE);

        DEATH_FADE_TICKS = builder
                .defineInRange("death_fade_ticks", 280, 20, Integer.MAX_VALUE);

        CHORUS_HEAL_ENABLED = builder
                .define("chorus_fruit_heal_enabled", true);
        CHORUS_HEAL_AMOUNT = builder
                .defineInRange("chorus_fruit_heal_amount", 5.0D, 0.0D, Double.MAX_VALUE);

        VOID_TOUCHED_SECONDS = builder
                .defineInRange("void_touched_seconds", 5, 1, Integer.MAX_VALUE);

        // 【勿改】这是历史配置迁移的游标；改回 0 会重跑全部迁移并将等于旧默认值的项静默改成新默认值。
        RESTORED_SKILLS_REVISION = builder
                .defineInRange("restored_skills_revision", 0, 0, Integer.MAX_VALUE);
        builder.comment("Enhancement config.").push("upgrades");
        VOID_SHARD_ENABLED = builder.define("void_shard_enabled", true);
        VOID_SHARD_HEALTH = builder.defineInRange("void_shard_health", 25.0D, 0.0D, Double.MAX_VALUE);
        WATCHLING_TELEPORT_CHANCE = builder.defineInRange("watchling_teleport_chance", 0.5D, 0.0D, 1.0D);
        WATCHLING_TELEPORT_COUNT = builder.defineInRange("watchling_teleport_count", 2, 1, Integer.MAX_VALUE);
        WATCHLING_CLONE_CHANCE = builder.defineInRange("watchling_clone_chance", 1.0D, 0.0D, 1.0D);
        WATCHLING_CLONE_MIN = builder.defineInRange("watchling_clone_min", 3, 1, Integer.MAX_VALUE);
        WATCHLING_CLONE_MAX = builder.defineInRange("watchling_clone_max", 5, 1, Integer.MAX_VALUE);
        WATCHLING_ENDERMAN_CHANCE = builder
                .defineInRange("watchling_enderman_chance", 0.33D, 0.0D, 1.0D);
        WATCHLING_CAP = builder.defineInRange("watchling_cap", 8, 0, Integer.MAX_VALUE);
        VOID_ECHO_ENABLED = builder.define("void_echo_enabled", true);
        VOID_ECHO_HEALTH = builder.defineInRange("void_echo_health", 50.0D, 0.0D, Double.MAX_VALUE);
        VOID_ECHO_DAMAGE_MULTIPLIER = builder.defineInRange("void_echo_damage_multiplier", 0.85D, 0.0D, Double.MAX_VALUE);
        VOID_ECHO_PROTECTION_TICKS = builder.defineInRange("void_echo_protection_ticks", 15, 0, Integer.MAX_VALUE);
        VOID_TOUCHED_CHANCE = builder.defineInRange("void_touched_chance", 0.40D, 0.0D, 1.0D);
        VOID_EYE_ENABLED = builder.define("void_eye_enabled", true);
        VOID_EYE_HEALTH = builder.defineInRange("void_eye_health", 25.0D, 0.0D, Double.MAX_VALUE);
        VOID_EYE_SHIELDING_LEVEL = builder.defineInRange("void_eye_shielding_level", 2, 1, Integer.MAX_VALUE);
        VOID_EYE_RALLYING_LEVEL = builder.defineInRange("void_eye_rallying_level", 1, 1, Integer.MAX_VALUE);
        VOID_EYE_DEFLECTIVE_LEVEL = builder.defineInRange("void_eye_deflective_level", 3, 1, Integer.MAX_VALUE);
        FULL_UPGRADE_ARMOR = builder
                .defineInRange("full_upgrade_armor", 8.0D, 0.0D, Double.MAX_VALUE);
        FULL_UPGRADE_ARMOR_TOUGHNESS = builder
                .defineInRange("full_upgrade_armor_toughness", 4.0D, 0.0D, Double.MAX_VALUE);
        FULL_UPGRADE_DAMAGE_MULTIPLIER = builder
                .defineInRange("full_upgrade_damage_multiplier", 1.25D, 1.0D, Double.MAX_VALUE);
        builder.pop();
        builder.pop();
    }

    // 迁移逻辑寄居在这里，改动前先确认所有迁移段的默认值。
    @SubscribeEvent
    public static void migrateLegacyDefaults(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == ServantLimitsConfigs.SPEC) {
            if (!BulwarkGuardServantConfig.CHARGE_SPEED_MIGRATED.get()) {
                migrateDefault(BulwarkGuardServantConfig.CHARGE_SPEED_MULTIPLIER, 1.5D, 1.6D);
                BulwarkGuardServantConfig.CHARGE_SPEED_MIGRATED.set(true);
            }
            if (!BulwarkGuardServantConfig.BARE_HEAD_MIGRATED.get()) {
                migrateDefault(BulwarkGuardServantConfig.CHARGE_SPEED_MULTIPLIER, 1.6D, 1.75D);
                migrateDefault(BulwarkGuardServantConfig.ARMOR, 12.0D, 15.0D);
                migrateDefault(BulwarkGuardServantConfig.ARMOR_TOUGHNESS, 5.0D, 8.0D);
                migrateDefault(BulwarkGuardServantConfig.KNOCKBACK_RESISTANCE, 0.6D, 0.7D);
                BulwarkGuardServantConfig.BARE_HEAD_MIGRATED.set(true);
                event.getConfig().save();
            }
            return;
        }
        if (event.getConfig().getSpec() == SupremeFociConfig.SPEC) {
            if (!EndermanServantFocusConfig.CLONE_RANGE_MIGRATED.get()) {
                migrateDefault(EndermanServantFocusConfig.ENDERMAN_CLONE_FOLLOW_RANGE, 96.0D, 64.0D);
                EndermanServantFocusConfig.CLONE_RANGE_MIGRATED.set(true);
                event.getConfig().save();
            }
            return;
        }
        if (event.getConfig().getSpec() != SupremeServantConfigs.SPEC) {
            return;
        }
        if (RESTORED_SKILLS_REVISION.get() == 0) {
            CLONES_ENABLED.set(true);
            if (DEATH_FADE_TICKS.get() == 120) {
                DEATH_FADE_TICKS.set(280);
            }
        }
        if (RESTORED_SKILLS_REVISION.get() < 2) {
            migrateDefault(TELEPORT_COOLDOWN_SECONDS, 5, 3);
            migrateDefault(TELESMASH_MIN_DISTANCE, 8, 0);
            migrateDefault(TELESMASH_COOLDOWN_SECONDS, 10, 6);
            migrateDefault(SCREAM_COOLDOWN_SECONDS, 40, 20);
            migrateDefault(CLONE_COOLDOWN_SECONDS, 90, 30);
            RESTORED_SKILLS_REVISION.set(2);
            event.getConfig().save();
        }
        if (RESTORED_SKILLS_REVISION.get() < 3) {
            migrateDefault(GolemServantConfig.MAGMA.FIREBALL_INTERVAL_TICKS, 20, 40);
            RESTORED_SKILLS_REVISION.set(3);
            event.getConfig().save();
        }
        if (RESTORED_SKILLS_REVISION.get() < 4) {
            migrateDefault(GolemServantConfig.ICE.ATTACK_DAMAGE, 5.0D, 10.0D);
            migrateDefault(GolemServantConfig.SNOW.ATTACK_DAMAGE, 10.0D, 20.0D);
            migrateDefault(GolemServantConfig.ICE.ARMOR, 20.0D, 0.0D);
            migrateDefault(GolemServantConfig.ICE.ARMOR_TOUGHNESS, 10.0D, 0.0D);
            migrateDefault(GolemServantConfig.SNOW.ARMOR, 25.0D, 0.0D);
            migrateDefault(GolemServantConfig.SNOW.ARMOR_TOUGHNESS, 15.0D, 0.0D);
            RESTORED_SKILLS_REVISION.set(4);
            event.getConfig().save();
        }
        if (RESTORED_SKILLS_REVISION.get() < 5) {
            migrateDefault(GolemServantConfig.ICE.FEED_HEAL_PERCENT, 0.0D, 25.0D);
            migrateDefault(GolemServantConfig.SNOW.FEED_HEAL_PERCENT, 0.0D, 25.0D);
            RESTORED_SKILLS_REVISION.set(5);
            event.getConfig().save();
        }
        if (RESTORED_SKILLS_REVISION.get() < 6) {
            migrateDefault(GolemServantConfig.SNOW.RANGED_INTERVAL_TICKS, 40, 10);
            RESTORED_SKILLS_REVISION.set(6);
            event.getConfig().save();
        }
        if (RESTORED_SKILLS_REVISION.get() < 7) {
            migrateDefault(GolemServantConfig.SNOW.FROST_BREATH_RANGE_LEVEL, 1, 2);
            RESTORED_SKILLS_REVISION.set(7);
            event.getConfig().save();
        }
        if (RESTORED_SKILLS_REVISION.get() < 8) {
            migrateDefault(GolemServantConfig.ICE.ARMOR, 0.0D, 3.0D);
            migrateDefault(GolemServantConfig.SNOW.ARMOR, 0.0D, 5.0D);
            migrateDefault(GolemServantConfig.MAGMA.ARMOR, 0.0D, 6.0D);
            migrateDefault(GolemServantConfig.MAGMA.ARMOR_TOUGHNESS, 0.0D, 1.0D);
            migrateDefault(GolemServantConfig.FURNACE.ARMOR, 0.0D, 8.0D);
            migrateDefault(GolemServantConfig.FURNACE.ARMOR_TOUGHNESS, 0.0D, 1.0D);
            migrateDefault(GolemServantConfig.PRISON.ARMOR, 0.0D, 10.0D);
            migrateDefault(GolemServantConfig.PRISON.ARMOR_TOUGHNESS, 0.0D, 2.0D);
            migrateDefault(MutantZombieServantConfig.ARMOR, 0.0D, 3.0D);
            RESTORED_SKILLS_REVISION.set(8);
            event.getConfig().save();
        }
        if (RESTORED_SKILLS_REVISION.get() < 9) {
            migrateDefault(GolemServantConfig.SNOW.SNOW_BLOCK_AOE_DAMAGE, 4.0D, 8.0D);
            migrateDefault(MutantSnowGolemServantConfig.THROW_RANGE, 12, 30);
            migrateDefault(MutantSnowGolemServantConfig.FROSTY_AURA_LEVEL, 1, 2);
            RESTORED_SKILLS_REVISION.set(9);
            event.getConfig().save();
        }
        if (RESTORED_SKILLS_REVISION.get() < 10) {
            migrateDefault(FULL_UPGRADE_ARMOR, 5.0D, 8.0D);
            migrateDefault(WATCHLING_TELEPORT_CHANCE, 0.2D, 0.5D);
            migrateDefault(WATCHLING_CLONE_CHANCE, 0.5D, 1.0D);
            migrateDefault(VOID_TOUCHED_CHANCE, 0.25D, 0.35D);
            RESTORED_SKILLS_REVISION.set(10);
            event.getConfig().save();
        }
        if (RESTORED_SKILLS_REVISION.get() < 11) {
            migrateDefault(VOID_TOUCHED_CHANCE, 0.35D, 0.40D);
            migrateDefault(WATCHLING_CLONE_MIN, 2, 3);
            migrateDefault(WATCHLING_CLONE_MAX, 3, 5);
            RESTORED_SKILLS_REVISION.set(11);
            event.getConfig().save();
        }
        if (RESTORED_SKILLS_REVISION.get() < 12) {
            migrateDefault(GolemServantConfig.MAGMA.FIREBALL_DAMAGE, 6.0D, 15.0D);
            RESTORED_SKILLS_REVISION.set(12);
            event.getConfig().save();
        }
        if (RESTORED_SKILLS_REVISION.get() < 13) {
            migrateDefault(MutantSnowGolemServantConfig.SUMMON_COUNT_MIN, 2, 3);
            migrateDefault(MutantSnowGolemServantConfig.SUMMON_COUNT_MAX, 3, 5);
            migrateDefault(MutantSnowGolemServantConfig.ALLY_CHILL_HIDE_RADIUS, 8.0D, 10.0D);
            RESTORED_SKILLS_REVISION.set(13);
            event.getConfig().save();
        }
        if (RESTORED_SKILLS_REVISION.get() < 14) {
            migrateDefault(FOLLOW_RANGE, 96.0D, 64.0D);
            RESTORED_SKILLS_REVISION.set(14);
            event.getConfig().save();
        }
    }

    private static void migrateDefault(ForgeConfigSpec.IntValue value, int oldDefault, int newDefault) {
        if (value.get() == oldDefault) {
            value.set(newDefault);
        }
    }

    private static void migrateDefault(ForgeConfigSpec.DoubleValue value, double oldDefault, double newDefault) {
        if (Math.abs(value.get() - oldDefault) < 1.0E-6D) {
            value.set(newDefault);
        }
    }

    private MutantEndermanServantConfig() {
    }
}
