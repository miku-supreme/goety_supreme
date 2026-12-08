package cn.blockforge.generated.goetysupreme.config;

import cn.blockforge.generated.goetysupreme.entity.AbstractGolemServant;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.entity.AbstractFrostGolemServant;
import cn.blockforge.generated.goetysupreme.entity.MagmaGolemFireball;
import cn.blockforge.generated.goetysupreme.config.SupremeServantConfigs;

public final class GolemServantConfig {

    public static class Section {
        public final String sectionName;

        public final Item healItem;
        public final double defHealth;
        public final double defAttack;
        public final double defSpeed;
        public final double defHealPercent;

        public Section(String sectionName, Item healItem,
                double defHealth, double defAttack, double defSpeed, double defHealPercent) {
            this.sectionName = sectionName;
            this.healItem = healItem;
            this.defHealth = defHealth;
            this.defAttack = defAttack;
            this.defSpeed = defSpeed;
            this.defHealPercent = defHealPercent;
        }

        public double defaultFireHeal() {
            return 0.0D;
        }

        public double defaultArmor() {
            return 0.0D;
        }

        public double defaultArmorToughness() {
            return 0.0D;
        }

        public void buildCommon(ForgeConfigSpec.Builder builder) {
            MAX_HEALTH = builder
                    .defineInRange("max_health", defHealth, 1.0D, Double.MAX_VALUE);
            ATTACK_DAMAGE = builder
                    .defineInRange("attack_damage", defAttack, 0.0D, Double.MAX_VALUE);
            MOVEMENT_SPEED = builder
                    .defineInRange("movement_speed", defSpeed, 0.0D, Double.MAX_VALUE);
            KNOCKBACK_RESISTANCE = builder
                    .defineInRange("knockback_resistance", 1.0D, 0.0D, Double.MAX_VALUE);
            ARMOR = builder
                    .defineInRange("armor", defaultArmor(), 0.0D, Double.MAX_VALUE);
            ARMOR_TOUGHNESS = builder
                    .defineInRange("armor_toughness", defaultArmorToughness(), 0.0D, Double.MAX_VALUE);
            FIRE_HEAL_PER_SECOND = builder
                    .defineInRange("fire_heal_per_second", defaultFireHeal(), 0.0D, Double.MAX_VALUE);
            FEED_HEAL_PERCENT = builder
                    .defineInRange("feed_heal_percent", defHealPercent, 0.0D, Double.MAX_VALUE);
        }

        public void build(ForgeConfigSpec.Builder builder) {
            builder.comment(sectionName).push(sectionName);
            buildCommon(builder);
            builder.pop();
        }

        public boolean feedEnabled() {
            return healItem != Items.AIR && FEED_HEAL_PERCENT.get() > 0.0D;
        }

        public ForgeConfigSpec.DoubleValue MAX_HEALTH;
        public ForgeConfigSpec.DoubleValue ATTACK_DAMAGE;
        public ForgeConfigSpec.DoubleValue MOVEMENT_SPEED;
        public ForgeConfigSpec.DoubleValue KNOCKBACK_RESISTANCE;
        public ForgeConfigSpec.DoubleValue ARMOR;
        public ForgeConfigSpec.DoubleValue ARMOR_TOUGHNESS;
        public ForgeConfigSpec.DoubleValue FIRE_HEAL_PER_SECOND;
        public ForgeConfigSpec.DoubleValue FEED_HEAL_PERCENT;
    }

    public static final class FurnaceSection extends Section {
        public ForgeConfigSpec.DoubleValue COAL_BLOCK_HEALTH_BONUS;
        public ForgeConfigSpec.IntValue FURNACE_SCAN_HORIZONTAL;
        public ForgeConfigSpec.IntValue FURNACE_SCAN_VERTICAL;
        public ForgeConfigSpec.BooleanValue FIRE_BREATH_ENABLED;
        public ForgeConfigSpec.IntValue FIRE_BREATH_POTENCY;
        public ForgeConfigSpec.IntValue FIRE_BREATH_RANGE_LEVEL;
        public ForgeConfigSpec.DoubleValue FIRE_BREATH_RADIUS;
        public ForgeConfigSpec.IntValue FIRE_BREATH_DAMAGE_INTERVAL;
        public ForgeConfigSpec.DoubleValue FIRE_BREATH_DAMAGE;
        public ForgeConfigSpec.DoubleValue FIRE_BREATH_LAVA_DAMAGE;
        public ForgeConfigSpec.IntValue FIRE_BREATH_LAVA_INTERVAL_TICKS;
        public ForgeConfigSpec.DoubleValue FIRE_BREATH_FIREBALL_DAMAGE;
        public ForgeConfigSpec.IntValue FIRE_BREATH_BURNING;
        public ForgeConfigSpec.BooleanValue FIRE_BREATH_GUARANTEED_ENABLED;
        public ForgeConfigSpec.DoubleValue FIRE_BREATH_GUARANTEED_RANGE;
        public ForgeConfigSpec.IntValue FIRE_BREATH_GUARANTEED_COOLDOWN_TICKS;
        public ForgeConfigSpec.IntValue BURNING_PARTICLE_INTERVAL_TICKS;
        public ForgeConfigSpec.DoubleValue BURNING_PARTICLE_RADIUS;
        public ForgeConfigSpec.DoubleValue COAL_BLOCK_AURA_RADIUS;
        public ForgeConfigSpec.IntValue COAL_BLOCK_AURA_INTERVAL_TICKS;
        public ForgeConfigSpec.IntValue COAL_BLOCK_AURA_IGNITE_SECONDS;

        private FurnaceSection(String name, double health, double attack) {
            super(name, Items.IRON_INGOT, health, attack, 0.25D, 25.0D);
        }

        @Override
        public double defaultFireHeal() {
            return 1.0D;
        }

        @Override
        public double defaultArmor() {
            return 8.0D;
        }

        @Override
        public double defaultArmorToughness() {
            return 1.0D;
        }

        @Override
        public void build(ForgeConfigSpec.Builder builder) {
            builder.comment(sectionName).push(sectionName);
            buildCommon(builder);
            COAL_BLOCK_HEALTH_BONUS = builder
                    
                    .defineInRange("coal_block_health_bonus", 15.0D, 0.0D, Double.MAX_VALUE);
            FURNACE_SCAN_HORIZONTAL = builder
                    
                    .defineInRange("furnace_scan_horizontal", 8, 1, Integer.MAX_VALUE);
            FURNACE_SCAN_VERTICAL = builder
                    
                    .defineInRange("furnace_scan_vertical", 3, 0, Integer.MAX_VALUE);

            builder.comment("Flame call.").push("fire_breath");
            FIRE_BREATH_ENABLED = builder.define("enabled", true);
            FIRE_BREATH_POTENCY = builder
                    .defineInRange("potency", 2, 0, Integer.MAX_VALUE);
            FIRE_BREATH_RANGE_LEVEL = builder
                    .defineInRange("range_level", 1, 0, Integer.MAX_VALUE);
            FIRE_BREATH_RADIUS = builder
                    .defineInRange("radius", 3.0D, 0.5D, Double.MAX_VALUE);
            FIRE_BREATH_DAMAGE_INTERVAL = builder
                    .defineInRange("damage_interval_ticks", 10, 1, Integer.MAX_VALUE);
            FIRE_BREATH_DAMAGE = builder
                    .defineInRange("damage", 5.0D, 0.0D, Double.MAX_VALUE);
            FIRE_BREATH_LAVA_DAMAGE = builder
                    .defineInRange("lava_damage", 5.0D, 0.0D, Double.MAX_VALUE);
            FIRE_BREATH_LAVA_INTERVAL_TICKS = builder
                    .defineInRange("lava_interval_ticks", 10, 1, Integer.MAX_VALUE);
            FIRE_BREATH_FIREBALL_DAMAGE = builder
                    .defineInRange("fireball_damage", 6.0D, 0.0D, Double.MAX_VALUE);
            FIRE_BREATH_BURNING = builder
                    .defineInRange("burning", 1, 0, Integer.MAX_VALUE);
            FIRE_BREATH_GUARANTEED_ENABLED = builder
                    .define("guaranteed_enabled", true);
            FIRE_BREATH_GUARANTEED_RANGE = builder
                    .defineInRange("guaranteed_range", 6.0D, 1.0D, Double.MAX_VALUE);
            FIRE_BREATH_GUARANTEED_COOLDOWN_TICKS = builder
                    .defineInRange("guaranteed_cooldown_ticks", 300, 0, Integer.MAX_VALUE);
            builder.pop();

            builder.comment("Burning passive.").push("burning_passive");
            BURNING_PARTICLE_INTERVAL_TICKS = builder
                    .defineInRange("particle_interval_ticks", 30, 5, Integer.MAX_VALUE);
            BURNING_PARTICLE_RADIUS = builder
                    .defineInRange("particle_radius", 1.0D, 0.1D, Double.MAX_VALUE);
            COAL_BLOCK_AURA_RADIUS = builder
                    .defineInRange("coal_block_aura_radius", 1.0D, 0.1D, Double.MAX_VALUE);
            COAL_BLOCK_AURA_INTERVAL_TICKS = builder
                    .defineInRange("coal_block_aura_interval_ticks", 10, 2, Integer.MAX_VALUE);
            COAL_BLOCK_AURA_IGNITE_SECONDS = builder
                    .defineInRange("coal_block_aura_ignite_seconds", 3, 0, Integer.MAX_VALUE);
            builder.pop();

            builder.pop();
        }
    }

    public static final class MagmaSection extends Section {
        public ForgeConfigSpec.DoubleValue FIREBALL_DAMAGE;
        public ForgeConfigSpec.DoubleValue FIREBALL_EXPLOSION_RADIUS;
        public ForgeConfigSpec.DoubleValue RANGED_RANGE;
        public ForgeConfigSpec.DoubleValue MELEE_RANGE;
        public ForgeConfigSpec.DoubleValue CHASE_RANGE;
        public ForgeConfigSpec.IntValue FIREBALL_INTERVAL_TICKS;
        public ForgeConfigSpec.DoubleValue MELEE_FIRE_DAMAGE;
        public ForgeConfigSpec.IntValue MELEE_IGNITE_SECONDS;
        public ForgeConfigSpec.IntValue WATER_SLOWNESS_LEVEL;
        public ForgeConfigSpec.IntValue WATER_PETRIFY_SECONDS;
        public ForgeConfigSpec.IntValue STONE_RECOVERY_MIN_SECONDS;
        public ForgeConfigSpec.IntValue STONE_RECOVERY_MAX_SECONDS;
        public ForgeConfigSpec.DoubleValue STONE_DAMAGE_MULTIPLIER;
        public ForgeConfigSpec.DoubleValue LAVA_HEAL_PER_SECOND;

        private MagmaSection() {
            super("magma_golem",
                    Blocks.MAGMA_BLOCK.asItem(), 140.0D, 17.0D, 0.24D, 25.0D);
        }

        @Override
        public double defaultFireHeal() {
            return 1.0D;
        }

        @Override
        public double defaultArmor() {
            return 6.0D;
        }

        @Override
        public double defaultArmorToughness() {
            return 1.0D;
        }

        @Override
        public void build(ForgeConfigSpec.Builder builder) {
            builder.comment(sectionName).push(sectionName);
            buildCommon(builder);
            FIREBALL_DAMAGE = builder
                    .defineInRange("fireball_damage", 15.0D, 0.0D, Double.MAX_VALUE);
            FIREBALL_EXPLOSION_RADIUS = builder
                    .defineInRange("fireball_explosion_radius", 3.0D, 0.0D, Double.MAX_VALUE);
            RANGED_RANGE = builder
                    .defineInRange("ranged_range", 24.0D, 1.0D, Double.MAX_VALUE);
            MELEE_RANGE = builder
                    .defineInRange("melee_range", 8.0D, 1.0D, Double.MAX_VALUE);
            CHASE_RANGE = builder
                    .defineInRange("chase_range", 32.0D, 1.0D, Double.MAX_VALUE);
            FIREBALL_INTERVAL_TICKS = builder
                    .defineInRange("fireball_interval_ticks", 40, 5, Integer.MAX_VALUE);
            MELEE_FIRE_DAMAGE = builder
                    .defineInRange("melee_fire_damage", 2.0D, 0.0D, Double.MAX_VALUE);
            MELEE_IGNITE_SECONDS = builder
                    .defineInRange("melee_ignite_seconds", 10, 0, Integer.MAX_VALUE);
            WATER_SLOWNESS_LEVEL = builder
                    .defineInRange("water_slowness_level", 8, 1, Integer.MAX_VALUE);
            WATER_PETRIFY_SECONDS = builder
                    .defineInRange("water_petrify_seconds", 1, 0, Integer.MAX_VALUE);
            STONE_RECOVERY_MIN_SECONDS = builder
                    .defineInRange("stone_recovery_min_seconds", 5, 0, Integer.MAX_VALUE);
            STONE_RECOVERY_MAX_SECONDS = builder
                    .defineInRange("stone_recovery_max_seconds", 15, 0, Integer.MAX_VALUE);
            STONE_DAMAGE_MULTIPLIER = builder
                    .defineInRange("stone_damage_multiplier", 2.0D, 1.0D, Double.MAX_VALUE);
            LAVA_HEAL_PER_SECOND = builder
                    .defineInRange("lava_heal_per_second", 4.0D, 0.0D, Double.MAX_VALUE);
            builder.pop();
        }
    }

    public static final Section IRON = new Section("iron_golem",
            Items.IRON_INGOT, 100.0D, 15.0D, 0.25D, 25.0D) {
    };

    /** 海晶石巨像（用户 2026-12-08：400 血 / 25 攻 / 0.25 速 / 击退抗性 100% / 12 护甲 / 4 韧性）。 */
    public static final Section PRISMARINE = new Section("prismarine_golem",
            Items.PRISMARINE_SHARD, 400.0D, 25.0D, 0.25D, 0.0D) {
        @Override
        public double defaultArmor() {
            return 12.0D;
        }

        @Override
        public double defaultArmorToughness() {
            return 4.0D;
        }
    };

    public static final FurnaceSection FURNACE = new FurnaceSection("furnace_golem", 125.0D, 16.5D);

    public static final MagmaSection MAGMA = new MagmaSection();

    public static final class PrisonSection extends Section {
        public ForgeConfigSpec.DoubleValue CONVERT_CHANCE_PERCENT;
        public ForgeConfigSpec.DoubleValue CONVERT_HEALTH_PERCENT;
        public ForgeConfigSpec.DoubleValue CONVERT_MAX_HEALTH;
        public ForgeConfigSpec.BooleanValue CONVERT_REQUIRES_PRISON;
        public ForgeConfigSpec.BooleanValue TELEPORT_TO_PRISON;
        public ForgeConfigSpec.DoubleValue FEED_HEAL_AMOUNT;

        private PrisonSection(String name, double health, double attack,
                double speed) {
            super(name, Items.AIR, health, attack, speed, 0.0D);
        }

        @Override
        public double defaultArmor() {
            return 10.0D;
        }

        @Override
        public double defaultArmorToughness() {
            return 2.0D;
        }

        @Override
        public void build(ForgeConfigSpec.Builder builder) {
            builder.comment(sectionName).push(sectionName);
            buildCommon(builder);
            FEED_HEAL_AMOUNT = builder
                    .defineInRange("feed_heal_amount", 100.0D, 0.0D, Double.MAX_VALUE);
            CONVERT_CHANCE_PERCENT = builder
                    .defineInRange("convert_chance_percent", 50.0D, 0.0D, Double.MAX_VALUE);
            CONVERT_MAX_HEALTH = builder
                    .defineInRange("convert_max_health", 60.0D, 1.0D, Double.MAX_VALUE);
            CONVERT_HEALTH_PERCENT = builder
                    .defineInRange("convert_health_percent", 25.0D, 1.0D, Double.MAX_VALUE);
            CONVERT_REQUIRES_PRISON = builder
                    .define("convert_requires_prison", true);
            TELEPORT_TO_PRISON = builder
                    .define("teleport_to_prison", true);
            builder.pop();
        }
    }

    public static final PrisonSection PRISON = new PrisonSection("prison_golem",
            220.0D, 20.0D, 0.3D);

    public static class FrostSection extends Section {
        public ForgeConfigSpec.DoubleValue RANGED_DAMAGE;
        public ForgeConfigSpec.IntValue RANGED_INTERVAL_TICKS;
        public ForgeConfigSpec.DoubleValue RANGED_RANGE;
        public ForgeConfigSpec.DoubleValue MELEE_RANGE;
        public ForgeConfigSpec.DoubleValue CHASE_RANGE;

        private final double defArmorValue;
        private final double defToughnessValue;
        private final double defRangedDamage;
        private final double defRangedRange;

        public FrostSection(String name, double health, double attack, double speed,
                double armor, double toughness, double rangedDamage, double rangedRange) {
            super(name, Items.AIR, health, attack, speed, 25.0D);
            this.defArmorValue = armor;
            this.defToughnessValue = toughness;
            this.defRangedDamage = rangedDamage;
            this.defRangedRange = rangedRange;
        }

        @Override
        public double defaultArmor() {
            return defArmorValue;
        }

        @Override
        public double defaultArmorToughness() {
            return defToughnessValue;
        }

        @Override
        public void build(ForgeConfigSpec.Builder builder) {
            builder.comment(sectionName).push(sectionName);
            buildCommon(builder);
            buildRanged(builder);
            buildExtra(builder);
            builder.pop();
        }

        public void buildRanged(ForgeConfigSpec.Builder builder) {
            RANGED_DAMAGE = builder
                    .defineInRange("ranged_damage", defRangedDamage, 0.0D, Double.MAX_VALUE);
            int rangedInterval = defaultRangedIntervalTicks();
            RANGED_INTERVAL_TICKS = builder
                    .defineInRange("ranged_interval_ticks", rangedInterval, 10, Integer.MAX_VALUE);
            RANGED_RANGE = builder
                    .defineInRange("ranged_range", defRangedRange, 1.0D, Double.MAX_VALUE);
            MELEE_RANGE = builder
                    .defineInRange("melee_range", 10.0D, 1.0D, Double.MAX_VALUE);
            CHASE_RANGE = builder
                    .defineInRange("chase_range", 48.0D, 1.0D, Double.MAX_VALUE);
        }

        public int defaultRangedIntervalTicks() {
            return 40;
        }

        public void buildExtra(ForgeConfigSpec.Builder builder) {
        }
    }

    public static final class IceSection extends FrostSection {
        public ForgeConfigSpec.DoubleValue MELT_DAMAGE_PER_SECOND;

        private IceSection() {
            super("ice_golem",
                    60.0D, 10.0D, 0.255D, 3.0D, 0.0D, 4.0D, 32.0D);
        }

        @Override
        public void buildExtra(ForgeConfigSpec.Builder builder) {
            MELT_DAMAGE_PER_SECOND = builder
                    .defineInRange("melt_damage_per_second", 1.0D, 0.0D, Double.MAX_VALUE);
        }
    }

    public static final class SnowSection extends FrostSection {
        public ForgeConfigSpec.IntValue DEATH_COLLAPSE_TICKS;
        public ForgeConfigSpec.DoubleValue SNOW_BLOCK_AOE_DAMAGE;
        public ForgeConfigSpec.DoubleValue SLAM_RADIUS;
        public ForgeConfigSpec.DoubleValue SLAM_KNOCKBACK;
        public ForgeConfigSpec.DoubleValue SLAM_LAUNCH;
        public ForgeConfigSpec.DoubleValue SLAM_MAX_HEALTH_DAMAGE_PERCENT;
        public ForgeConfigSpec.DoubleValue SNOWBALL_VOLLEY_CHANCE;
        public ForgeConfigSpec.DoubleValue SNOWBALL_VOLLEY_HIGH_VALUE_CHANCE;
        public ForgeConfigSpec.DoubleValue SNOWBALL_VOLLEY_SWARM_CHANCE;
        public ForgeConfigSpec.DoubleValue SNOWBALL_VOLLEY_HIGH_HEALTH;
        public ForgeConfigSpec.DoubleValue SNOWBALL_VOLLEY_WEAK_HEALTH;
        public ForgeConfigSpec.IntValue SNOWBALL_VOLLEY_SWARM_COUNT;
        public ForgeConfigSpec.IntValue SNOWBALL_VOLLEY_COOLDOWN_TICKS;
        public ForgeConfigSpec.IntValue SNOWBALL_VOLLEY_INTERVAL_TICKS;
        public ForgeConfigSpec.IntValue SNOWBALL_VOLLEY_MAX_TARGETS;
        public ForgeConfigSpec.IntValue SNOWBALL_VOLLEY_ROUNDS;
        public ForgeConfigSpec.DoubleValue SNOWBALL_VOLLEY_DAMAGE;
        public ForgeConfigSpec.BooleanValue FROST_BREATH_ENABLED;
        public ForgeConfigSpec.DoubleValue FROST_BREATH_CLUSTER_RADIUS;
        public ForgeConfigSpec.IntValue FROST_BREATH_POTENCY;
        public ForgeConfigSpec.IntValue FROST_BREATH_RANGE_LEVEL;
        public ForgeConfigSpec.DoubleValue FROST_BREATH_RADIUS;
        public ForgeConfigSpec.DoubleValue FROST_BREATH_WIDTH_BONUS;
        public ForgeConfigSpec.DoubleValue FROST_BREATH_DAMAGE;
        public ForgeConfigSpec.IntValue FROST_BREATH_SLOW_AMPLIFIER;
        public ForgeConfigSpec.IntValue FROST_BREATH_SLOW_TICKS;
        public ForgeConfigSpec.IntValue FROST_BREATH_DAMAGE_INTERVAL;
        public ForgeConfigSpec.BooleanValue FROST_BREATH_GUARANTEED_ENABLED;
        public ForgeConfigSpec.DoubleValue FROST_BREATH_GUARANTEED_RANGE;
        public ForgeConfigSpec.IntValue FROST_BREATH_GUARANTEED_COOLDOWN_TICKS;
        public ForgeConfigSpec.BooleanValue FROST_BREATH_SNOWBALL_ENABLED;
        public ForgeConfigSpec.DoubleValue FROST_BREATH_SNOWBALL_DAMAGE;
        public ForgeConfigSpec.BooleanValue CHILLING_ENABLED;
        public ForgeConfigSpec.IntValue CHILL_HIDE_TICKS;
        public ForgeConfigSpec.IntValue CHILL_HIDE_LEVEL;
        public ForgeConfigSpec.IntValue CHILL_HIDE_ALLY_LEVEL;
        public ForgeConfigSpec.IntValue CHILL_HIDE_ALLY_TICKS;
        public ForgeConfigSpec.DoubleValue CHILL_HIDE_ALLY_RADIUS;
        public ForgeConfigSpec.IntValue CHILL_HIDE_COOLDOWN_TICKS;

        private SnowSection() {
            super("abominable_snow_golem",
                    200.0D, 20.0D, 0.25D, 5.0D, 0.0D, 8.0D, 32.0D);
        }

        @Override
        public int defaultRangedIntervalTicks() {
            return 10;
        }

        @Override
        public void buildExtra(ForgeConfigSpec.Builder builder) {
            DEATH_COLLAPSE_TICKS = builder
                    .defineInRange("death_collapse_ticks", 100, 0, Integer.MAX_VALUE);
            SNOW_BLOCK_AOE_DAMAGE = builder
                    .defineInRange("snow_block_aoe_damage", 8.0D, 0.0D, Double.MAX_VALUE);

            builder.comment("Ground slam.").push("slam");
            SLAM_RADIUS = builder
                    .defineInRange("radius", 4.0D, 1.0D, Double.MAX_VALUE);
            SLAM_KNOCKBACK = builder
                    .defineInRange("knockback", 1.3D, 0.0D, Double.MAX_VALUE);
            SLAM_LAUNCH = builder
                    .defineInRange("launch", AbstractGolemServant.SLAM_LAUNCH, 0.0D, Double.MAX_VALUE);
            SLAM_MAX_HEALTH_DAMAGE_PERCENT = builder
                    .defineInRange("max_health_damage_percent", 4.0D, 0.0D, Double.MAX_VALUE);
            builder.pop();

            builder.comment("Snowball barrage.").push("snowball_volley");
            SNOWBALL_VOLLEY_CHANCE = builder
                    .defineInRange("chance", 0.3D, 0.0D, Double.MAX_VALUE);
            SNOWBALL_VOLLEY_HIGH_VALUE_CHANCE = builder
                    .defineInRange("high_value_chance", 0.1D, 0.0D, Double.MAX_VALUE);
            SNOWBALL_VOLLEY_SWARM_CHANCE = builder
                    .defineInRange("swarm_chance", 0.5D, 0.0D, Double.MAX_VALUE);
            SNOWBALL_VOLLEY_HIGH_HEALTH = builder
                    .defineInRange("high_health_threshold", 50.0D, 0.0D, Double.MAX_VALUE);
            SNOWBALL_VOLLEY_WEAK_HEALTH = builder
                    .defineInRange("weak_health_threshold", 30.0D, 0.0D, Double.MAX_VALUE);
            SNOWBALL_VOLLEY_SWARM_COUNT = builder
                    .defineInRange("swarm_count", 3, 1, Integer.MAX_VALUE);
            SNOWBALL_VOLLEY_COOLDOWN_TICKS = builder
                    .defineInRange("cooldown_ticks", 300, 0, Integer.MAX_VALUE);
            SNOWBALL_VOLLEY_INTERVAL_TICKS = builder
                    .defineInRange("interval_ticks", 4, 1, Integer.MAX_VALUE);
            SNOWBALL_VOLLEY_MAX_TARGETS = builder
                    .defineInRange("max_targets", 8, 1, Integer.MAX_VALUE);
            SNOWBALL_VOLLEY_ROUNDS = builder
                    .defineInRange("rounds", 16, 1, Integer.MAX_VALUE);
            SNOWBALL_VOLLEY_DAMAGE = builder
                    .defineInRange("damage", 2.0D, 0.0D, Double.MAX_VALUE);
            builder.pop();

            builder.comment("Frost call.").push("frost_breath");
            FROST_BREATH_ENABLED = builder.define("enabled", true);
            FROST_BREATH_CLUSTER_RADIUS = builder
                    .defineInRange("cluster_radius", 16.0D, 1.0D, Double.MAX_VALUE);
            FROST_BREATH_POTENCY = builder
                    .defineInRange("potency", 2, 0, Integer.MAX_VALUE);
            FROST_BREATH_RANGE_LEVEL = builder
                    .defineInRange("range_level", 2, 0, Integer.MAX_VALUE);
            FROST_BREATH_RADIUS = builder
                    .defineInRange("radius", 4.0D, 0.5D, Double.MAX_VALUE);
            FROST_BREATH_WIDTH_BONUS = builder
                    .defineInRange("width_bonus", 1.0D, 0.0D, Double.MAX_VALUE);
            FROST_BREATH_DAMAGE = builder
                    .defineInRange("damage", 4.0D, 0.0D, Double.MAX_VALUE);
            FROST_BREATH_SLOW_AMPLIFIER = builder
                    .defineInRange("slow_amplifier", 1, 0, 255);
            FROST_BREATH_SLOW_TICKS = builder
                    .defineInRange("slow_ticks", 100, 0, Integer.MAX_VALUE);
            FROST_BREATH_DAMAGE_INTERVAL = builder
                    .defineInRange("damage_interval_ticks", 10, 1, Integer.MAX_VALUE);
            FROST_BREATH_GUARANTEED_ENABLED = builder
                    .define("guaranteed_enabled", true);
            FROST_BREATH_GUARANTEED_RANGE = builder
                    .defineInRange("guaranteed_range", 8.0D, 1.0D, Double.MAX_VALUE);
            FROST_BREATH_GUARANTEED_COOLDOWN_TICKS = builder
                    .defineInRange("guaranteed_cooldown_ticks", 400, 0, Integer.MAX_VALUE);
            FROST_BREATH_SNOWBALL_ENABLED = builder
                    .define("snowball_enabled", true);
            FROST_BREATH_SNOWBALL_DAMAGE = builder
                    .defineInRange("snowball_damage", 2.0D, 0.0D, Double.MAX_VALUE);
            builder.pop();

            builder.comment("Cold ward.").push("chilling");
            CHILLING_ENABLED = builder.define("enabled", true);
            CHILL_HIDE_TICKS = builder
                    .defineInRange("self_ticks", 350, 1, Integer.MAX_VALUE);
            CHILL_HIDE_LEVEL = builder
                    .defineInRange("self_level", 4, 1, Integer.MAX_VALUE);
            CHILL_HIDE_ALLY_LEVEL = builder
                    .defineInRange("ally_level", 1, 1, Integer.MAX_VALUE);
            CHILL_HIDE_ALLY_TICKS = builder
                    .defineInRange("ally_ticks", 350, 1, Integer.MAX_VALUE);
            CHILL_HIDE_ALLY_RADIUS = builder
                    .defineInRange("ally_radius", 12.0D, 0.0D, Double.MAX_VALUE);
            CHILL_HIDE_COOLDOWN_TICKS = builder
                    .defineInRange("cooldown_ticks", 500, 0, Integer.MAX_VALUE);
            builder.pop();
        }
    }

    public static final IceSection ICE = new IceSection();

    public static final SnowSection SNOW = new SnowSection();

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        IRON.build(builder);
        FURNACE.build(builder);
        MAGMA.build(builder);
        PRISON.build(builder);
        PRISMARINE.build(builder);
        ICE.build(builder);
        SNOW.build(builder);
    }

    private GolemServantConfig() {
    }
}
