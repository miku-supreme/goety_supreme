package cn.blockforge.generated.goetysupreme.config;

import java.util.function.Consumer;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeConfigSpec;

public final class JerotesVillageServantConfig {

    public static Section SEDIMENT_GUARD;

    public static Section SEDIMENT_SOUL_STABILIZER;

    public static Section HEAVY_ARMORED_SEDIMENT_GUARD;

    public static Section SEDIMENT_LORD;

    public static Section CORROSIVER;
    public static Section LIGHTNING_WORM;

    public static Section FLAMOAR;

    public static Section PRIMORDIER;

    public static Section FROST_YETI;

    public static Section BULGE;

    public static Section SEA_WAVE;

    public static DroughtWildfireSection DROUGHT_WILDFIRE;

    public static Section DROUGHT_BLAZE;

    public static Section ENDER_STOWAWAY;

    public static Section SERPON_COLONIAL_SOLDIER;

    public static Section SERPON_RIOTER;

    public static Section SERPON_PIONEER;

    public static Section SERPON_FIRE_APOSTLE;

    public static Section SERPON_INTRUDER;

    public static Section SERPON_FLAME_WIZARD;

    public static Section WAR_PYTHON;

    public static Section ROYAL_WAR_PYTHON;

    public static Section SERPON_COMBAT_EXECUTER;

    public static ForgeConfigSpec.BooleanValue SERPON_WEAKNESS_IN_NON_HOT_BIOMES;

    public static ForgeConfigSpec.DoubleValue CORROSIVER_SPECIAL_KNOCKBACK_CAP;

    public static ForgeConfigSpec.IntValue CORROSIVER_TOUGH_INVULN_TICKS;

    public static ForgeConfigSpec.BooleanValue CORROSIVER_CAIRN_JAR_ENABLED;

    public static ForgeConfigSpec.DoubleValue CORROSIVER_CAIRN_JAR_HEALTH;

    public static ForgeConfigSpec.DoubleValue CORROSIVER_CAIRN_JAR_COOLDOWN_SCALE;

    public static ForgeConfigSpec.BooleanValue CORROSIVER_FROSTBORN_ENABLED;

    public static ForgeConfigSpec.DoubleValue CORROSIVER_FROSTBORN_HEALTH;

    public static ForgeConfigSpec.DoubleValue CORROSIVER_FROSTBORN_GOLEM_CHANCE;

    public static ForgeConfigSpec.IntValue CORROSIVER_FROSTBORN_GOLEM_CAP;

    public static ForgeConfigSpec.DoubleValue CORROSIVER_FROSTBORN_DAMAGE_SCALE;

    public static ForgeConfigSpec.BooleanValue CORROSIVER_RIDING_ENABLED;

    public static ForgeConfigSpec.DoubleValue CORROSIVER_RIDING_SPEED;

    public static GiantSection SECOND_ROUNDER_ZOMBIE;

    public static GiantSection SECOND_ROUNDER_SKELETON;

    public static Section SECOND_ROUNDER_SPIDER;

    public static Section SECOND_ROUNDER_ANIMATED_ARMOR;

    public static Section FLYING_FIREBALL;

    public static Section IRON_TEETH;

    public static Section BITTER_COLD_WIND;

    /** 蛇龙战车（仆从版）：数值照 J 村 SerponChariotEntity#createAttributes。 */
    public static Section SERPON_CHARIOT;

    /** 蛇龙弩台（仆从版）：数值照 J 村 SerponCrossbowTurretEntity#createAttributes。 */
    public static Section SERPON_CROSSBOW_TURRET;

    public static ForgeConfigSpec.IntValue CAP_SEDIMENT_LORD;    public static ForgeConfigSpec.IntValue CAP_SEA_WAVE;
    public static ForgeConfigSpec.IntValue CAP_CORROSIVER;
    public static ForgeConfigSpec.IntValue CAP_LIGHTNING_WORM;
    public static ForgeConfigSpec.IntValue CAP_FLAMOAR;
    public static ForgeConfigSpec.IntValue CAP_PRIMORDIER;
    public static ForgeConfigSpec.IntValue CAP_FROST_YETI;
    public static ForgeConfigSpec.IntValue CAP_DROUGHT_WILDFIRE;
    public static ForgeConfigSpec.IntValue CAP_SECOND_ROUNDER_ZOMBIE;
    public static ForgeConfigSpec.IntValue CAP_SECOND_ROUNDER_SKELETON;
    public static ForgeConfigSpec.IntValue CAP_SECOND_ROUNDER_SPIDER;
    public static ForgeConfigSpec.IntValue CAP_ENDER_STOWAWAY;
    public static ForgeConfigSpec.IntValue CAP_SERPON_COLONIAL_SOLDIER;
    public static ForgeConfigSpec.IntValue CAP_SERPON_RIOTER;
    public static ForgeConfigSpec.IntValue CAP_SERPON_PIONEER;
    public static ForgeConfigSpec.IntValue CAP_SERPON_FIRE_APOSTLE;
    public static ForgeConfigSpec.IntValue CAP_SERPON_INTRUDER;
    public static ForgeConfigSpec.IntValue CAP_SERPON_FLAME_WIZARD;
    public static ForgeConfigSpec.IntValue CAP_WAR_PYTHON;
    public static ForgeConfigSpec.IntValue CAP_ROYAL_WAR_PYTHON;
    public static ForgeConfigSpec.IntValue CAP_SERPON_COMBAT_EXECUTER;
    public static ForgeConfigSpec.IntValue CAP_SECOND_ROUNDER_ANIMATED_ARMOR;
    public static ForgeConfigSpec.IntValue CAP_FLYING_FIREBALL;
    public static ForgeConfigSpec.IntValue CAP_IRON_TEETH;
    public static ForgeConfigSpec.IntValue CAP_SERPON_CHARIOT;
    public static ForgeConfigSpec.IntValue CAP_SERPON_CROSSBOW_TURRET;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Jerotes Village servants.")
                .push("jerotes_village");

        SEDIMENT_GUARD = Section.build(builder, "sediment_guard_servant",
                0.27D, 30.0D, 0.0D, 5.0D, 0.0D, 0.0D);
        SEDIMENT_SOUL_STABILIZER = Section.build(builder, "sediment_soul_stabilizer_servant",
                0.27D, 35.0D, 0.0D, 5.0D, 0.0D, 0.0D);
        HEAVY_ARMORED_SEDIMENT_GUARD = Section.build(builder, "heavy_armored_sediment_guard_servant",
                0.24D, 40.0D, 5.0D, 5.0D, 0.5D, 0.0D);
        SEDIMENT_LORD = Section.build(builder, "sediment_lord_servant",
                0.2D, 170.0D, 3.0D, 6.0D, 0.5D, 0.0D);
        CORROSIVER = Section.build(builder, "corrosiver_servant",
                0.32D, 225.0D, 5.0D, 12.0D, 1.0D, 0.0D);
        LIGHTNING_WORM = Section.build(builder, "lightning_worm_servant",
                0.35D, 135.0D, 11.0D, 16.0D, 0.3D, 0.0D);
        FLAMOAR = Section.build(builder, "flamoar_servant",
                0.33D, 80.0D, 18.0D, 5.0D, 1.0D, 4.0D);

        PRIMORDIER = Section.build(builder, "primordier_servant",
                0.35D, 320.0D, 8.0D, 25.0D, 1.0D, 0.0D);
        FROST_YETI = Section.build(builder, "frost_yeti_servant",
                0.35D, 128.0D, 12.0D, 14.0D, 0.8D, 0.0D);

        BULGE = Section.build(builder, "bulge_servant",
                0.3D, 20.0D, 0.0D, 2.0D, 0.0D, 0.0D);
        SEA_WAVE = Section.build(builder, "sea_wave_servant",
                0.3D, 80.0D, 8.0D, 8.0D, 0.6D, 0.0D);

        DROUGHT_WILDFIRE = DroughtWildfireSection.build(builder);
        DROUGHT_BLAZE = Section.build(builder, "drought_blaze_servant",
                0.25D, 25.0D, 0.0D, 6.0D, 0.0D, 0.0D);

        ENDER_STOWAWAY = Section.build(builder, "ender_stowaway_servant",
                0.32D, 45.0D, 0.0D, 7.0D, 0.0D, 0.0D);
        SERPON_COLONIAL_SOLDIER = Section.build(builder, "serpon_colonial_soldier",
                0.35D, 40.0D, 0.0D, 5.0D, 0.0D, 0.0D);
        SERPON_RIOTER = Section.build(builder, "serpon_rioter",
                0.35D, 55.0D, 15.0D, 8.0D, 0.0D, 0.0D);
        SERPON_PIONEER = Section.build(builder, "serpon_pioneer",
                0.37D, 40.0D, 0.0D, 5.0D, 0.0D, 0.0D);
        SERPON_FIRE_APOSTLE = Section.build(builder, "serpon_fire_apostle",
                0.35D, 70.0D, 5.0D, 8.0D, 1.0D, 0.0D);
        SERPON_INTRUDER = Section.build(builder, "serpon_intruder",
                0.37D, 55.0D, 2.0D, 7.0D, 0.0D, 0.0D);
        SERPON_FLAME_WIZARD = Section.build(builder, "serpon_flame_wizard",
                0.4D, 40.0D, 0.0D, 5.0D, 0.0D, 0.0D);
        WAR_PYTHON = Section.build(builder, "war_python",
                0.35D, 45.0D, 2.0D, 8.0D, 0.3D, 0.0D);
        ROYAL_WAR_PYTHON = Section.build(builder, "royal_war_python",
                0.35D, 65.0D, 12.0D, 12.0D, 0.75D, 0.0D);
        SERPON_COMBAT_EXECUTER = Section.build(builder, "serpon_combat_executer",
                0.4D, 270.0D, 5.0D, 8.0D, 0.8D, 0.0D);

        SECOND_ROUNDER_ZOMBIE = GiantSection.build(builder, "second_rounder_zombie_servant",
                0.26D, 35.0D, 2.0D, 3.0D, 0.0D, 0.0D, 2.0D, 2.0D);
        SECOND_ROUNDER_SKELETON = GiantSection.build(builder, "second_rounder_skeleton_servant",
                0.3D, 30.0D, 0.0D, 4.0D, 0.0D, 0.0D, 2.0D, 2.0D);
        SECOND_ROUNDER_SPIDER = Section.build(builder, "second_rounder_spider_servant",
                0.34D, 28.0D, 2.0D, 4.0D, 0.0D, 0.0D);
        SECOND_ROUNDER_ANIMATED_ARMOR = Section.build(builder, "second_rounder_animated_armor_servant",
                0.28D, 54.0D, 0.0D, 5.0D, 0.8D, 0.0D);

        FLYING_FIREBALL = Section.build(builder, "flying_fireball_servant",
                0.15D, 12.0D, 0.0D, 5.0D, 0.0D, 0.0D);
        IRON_TEETH = Section.build(builder, "iron_teeth_servant",
                0.38D, 16.0D, 15.0D, 18.0D, 0.6D, 0.0D);

        BITTER_COLD_WIND = Section.build(builder, "bitter_cold_wind_servant",
                0.38D, 26.0D, 3.6D, 4.0D, 0.0D, 0.0D);

        SERPON_CHARIOT = Section.build(builder, "serpon_chariot_servant",
                0.4D, 60.0D, 10.0D, 8.0D, 0.8D, 0.0D);

        SERPON_CROSSBOW_TURRET = Section.build(builder, "serpon_crossbow_turret_servant",
                0.0D, 50.0D, 10.0D, 5.0D, 1.0D, 0.0D);

        SERPON_WEAKNESS_IN_NON_HOT_BIOMES = builder
                
                .define("serpon_weakness_in_non_hot_biomes", true);

        CORROSIVER_SPECIAL_KNOCKBACK_CAP = builder
                
                .defineInRange("corrosiver_special_knockback_cap", 2.0D, 0.0D, Double.MAX_VALUE);

        CORROSIVER_TOUGH_INVULN_TICKS = builder
                
                .defineInRange("corrosiver_tough_invuln_ticks", 20, 0, 200);
        CORROSIVER_CAIRN_JAR_ENABLED = builder
                
                .define("corrosiver_cairn_jar_enabled", true);
        CORROSIVER_CAIRN_JAR_HEALTH = builder
                
                .defineInRange("corrosiver_cairn_jar_health", 50.0D, 0.0D, Double.MAX_VALUE);
        CORROSIVER_CAIRN_JAR_COOLDOWN_SCALE = builder
                
                .defineInRange("corrosiver_cairn_jar_cooldown_scale", 0.75D, 0.0D, 1.0D);
        CORROSIVER_FROSTBORN_ENABLED = builder
                
                .define("corrosiver_frostborn_enabled", true);
        CORROSIVER_FROSTBORN_HEALTH = builder
                
                .defineInRange("corrosiver_frostborn_health", 25.0D, 0.0D, Double.MAX_VALUE);
        CORROSIVER_FROSTBORN_GOLEM_CHANCE = builder
                
                .defineInRange("corrosiver_frostborn_golem_chance", 0.5D, 0.0D, 1.0D);
        CORROSIVER_FROSTBORN_GOLEM_CAP = builder
                
                .defineInRange("corrosiver_frostborn_golem_cap", 2, 0, Integer.MAX_VALUE);
        CORROSIVER_FROSTBORN_DAMAGE_SCALE = builder
                
                .defineInRange("corrosiver_frostborn_damage_scale", 1.2D, 0.0D, Double.MAX_VALUE);
        CORROSIVER_RIDING_ENABLED = builder
                
                .define("corrosiver_riding_enabled", true);
        CORROSIVER_RIDING_SPEED = builder
                
                .defineInRange("corrosiver_riding_speed", 0.55D, 0.1D, Double.MAX_VALUE);

        builder.pop();
    }

    public static void defineCaps(ForgeConfigSpec.Builder builder) {
        builder.comment("Jerotes Village servant caps.").push("servant_caps");
        CAP_SEDIMENT_LORD = builder.defineInRange("sediment_lord_servant", 2, 1, Integer.MAX_VALUE);
        CAP_CORROSIVER = builder.defineInRange("corrosiver_servant", 1, 1, Integer.MAX_VALUE);
        CAP_LIGHTNING_WORM = builder.defineInRange("lightning_worm_servant", 2, 1, Integer.MAX_VALUE);
        CAP_FLAMOAR = builder.defineInRange("flamoar_servant", 2, 1, Integer.MAX_VALUE);
        CAP_PRIMORDIER = builder.defineInRange("primordier_servant", 2, 1, Integer.MAX_VALUE);
        CAP_FROST_YETI = builder.defineInRange("frost_yeti_servant", 2, 1, Integer.MAX_VALUE);
        CAP_SEA_WAVE = builder.defineInRange("sea_wave_servant", 2, 1, Integer.MAX_VALUE);
        CAP_DROUGHT_WILDFIRE = builder.defineInRange("drought_wildfire_servant", 2, 1, Integer.MAX_VALUE);
        CAP_SECOND_ROUNDER_ZOMBIE = builder.defineInRange("second_rounder_zombie_servant", 16, 1, Integer.MAX_VALUE);
        CAP_SECOND_ROUNDER_SKELETON = builder.defineInRange("second_rounder_skeleton_servant", 16, 1, Integer.MAX_VALUE);
        CAP_SECOND_ROUNDER_SPIDER = builder.defineInRange("second_rounder_spider_servant", 16, 1, Integer.MAX_VALUE);
        CAP_ENDER_STOWAWAY = builder.defineInRange("ender_stowaway_servant", 8, 1, Integer.MAX_VALUE);
        CAP_SERPON_COLONIAL_SOLDIER = builder.defineInRange("serpon_colonial_soldier", 16, 1, Integer.MAX_VALUE);
        CAP_SERPON_RIOTER = builder.defineInRange("serpon_rioter", 8, 1, Integer.MAX_VALUE);
        CAP_SERPON_PIONEER = builder.defineInRange("serpon_pioneer", 16, 1, Integer.MAX_VALUE);
        CAP_SERPON_FIRE_APOSTLE = builder.defineInRange("serpon_fire_apostle", 2, 1, Integer.MAX_VALUE);
        CAP_SERPON_INTRUDER = builder.defineInRange("serpon_intruder", 8, 1, Integer.MAX_VALUE);
        CAP_SERPON_FLAME_WIZARD = builder.defineInRange("serpon_flame_wizard", 4, 1, Integer.MAX_VALUE);
        CAP_WAR_PYTHON = builder.defineInRange("war_python", 4, 1, Integer.MAX_VALUE);
        CAP_ROYAL_WAR_PYTHON = builder.defineInRange("royal_war_python", 2, 1, Integer.MAX_VALUE);
        CAP_SERPON_COMBAT_EXECUTER = builder.defineInRange("serpon_combat_executer", 1, 1, Integer.MAX_VALUE);
        CAP_SECOND_ROUNDER_ANIMATED_ARMOR = builder.defineInRange("second_rounder_animated_armor_servant", 8, 1, Integer.MAX_VALUE);
        CAP_FLYING_FIREBALL = builder.defineInRange("flying_fireball_servant", 16, 1, Integer.MAX_VALUE);
        CAP_IRON_TEETH = builder.defineInRange("iron_teeth_servant", 8, 1, Integer.MAX_VALUE);
        CAP_SERPON_CHARIOT = builder.defineInRange("serpon_chariot_servant", 4, 1, Integer.MAX_VALUE);
        CAP_SERPON_CROSSBOW_TURRET = builder.defineInRange("serpon_crossbow_turret_servant", 8, 1, Integer.MAX_VALUE);
        builder.pop();
    }

    public static class Section {
        public final ForgeConfigSpec.DoubleValue MAX_HEALTH;
        public final ForgeConfigSpec.DoubleValue ATTACK_DAMAGE;
        public final ForgeConfigSpec.DoubleValue MOVEMENT_SPEED;
        public final ForgeConfigSpec.DoubleValue ARMOR;
        public final ForgeConfigSpec.DoubleValue ARMOR_TOUGHNESS;
        public final ForgeConfigSpec.DoubleValue KNOCKBACK_RESISTANCE;

        Section(ForgeConfigSpec.DoubleValue maxHealth, ForgeConfigSpec.DoubleValue attackDamage,
                ForgeConfigSpec.DoubleValue movementSpeed, ForgeConfigSpec.DoubleValue armor,
                ForgeConfigSpec.DoubleValue armorToughness, ForgeConfigSpec.DoubleValue knockbackResistance) {
            this.MAX_HEALTH = maxHealth;
            this.ATTACK_DAMAGE = attackDamage;
            this.MOVEMENT_SPEED = movementSpeed;
            this.ARMOR = armor;
            this.ARMOR_TOUGHNESS = armorToughness;
            this.KNOCKBACK_RESISTANCE = knockbackResistance;
        }

        public void applyTo(net.minecraft.world.entity.LivingEntity entity) {
            float healthBefore = entity.getHealth();
            setBaseAttribute(entity, Attributes.MAX_HEALTH, MAX_HEALTH.get());
            setBaseAttribute(entity, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE.get());
            setBaseAttribute(entity, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED.get());
            setBaseAttribute(entity, Attributes.ARMOR, ARMOR.get());
            setBaseAttribute(entity, Attributes.ARMOR_TOUGHNESS, ARMOR_TOUGHNESS.get());
            setBaseAttribute(entity, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE.get());
            float maxHealth = entity.getMaxHealth();
            if (healthBefore > maxHealth) {
                entity.setHealth(maxHealth);
            }
        }

        public static void setBaseAttribute(net.minecraft.world.entity.LivingEntity entity,
                net.minecraft.world.entity.ai.attributes.Attribute attribute, double value) {
            net.minecraft.world.entity.ai.attributes.AttributeInstance instance = entity.getAttribute(attribute);
            if (instance != null) {
                instance.setBaseValue(value);
            }
        }

        static <T extends Section> T build(ForgeConfigSpec.Builder builder, String name,
                double speed, double health, double armor, double attack, double knockback,
                double toughness, java.util.function.BiFunction<ForgeConfigSpec.Builder, String, T> factory,
                Consumer<ForgeConfigSpec.Builder> extra) {
            builder.comment(name).push(name);
            T section = factory.apply(builder, name);
            if (extra != null) {
                extra.accept(builder);
            }
            builder.pop();
            return section;
        }

        static Section build(ForgeConfigSpec.Builder builder, String name,
                double speed, double health, double armor, double attack, double knockback,
                double toughness) {
            return build(builder, name, speed, health, armor, attack, knockback, toughness,
                    (b, n) -> new Section(
                            defineHealth(b, health),
                            defineAttack(b, attack),
                            defineSpeed(b, speed),
                            defineArmor(b, armor),
                            defineToughness(b, toughness),
                            defineKnockback(b, knockback)),
                    null);
        }

        static ForgeConfigSpec.DoubleValue defineHealth(ForgeConfigSpec.Builder builder, double value) {
            return builder.defineInRange("max_health", value, 1.0D, Double.MAX_VALUE);
        }

        static ForgeConfigSpec.DoubleValue defineAttack(ForgeConfigSpec.Builder builder, double value) {
            return builder
                    .defineInRange("attack_damage", value, 0.0D, Double.MAX_VALUE);
        }

        static ForgeConfigSpec.DoubleValue defineSpeed(ForgeConfigSpec.Builder builder, double value) {
            return builder.defineInRange("movement_speed", value, 0.0D, Double.MAX_VALUE);
        }

        static ForgeConfigSpec.DoubleValue defineArmor(ForgeConfigSpec.Builder builder, double value) {
            return builder.defineInRange("armor", value, 0.0D, Double.MAX_VALUE);
        }

        static ForgeConfigSpec.DoubleValue defineToughness(ForgeConfigSpec.Builder builder, double value) {
            return builder.defineInRange("armor_toughness", value, 0.0D, Double.MAX_VALUE);
        }

        static ForgeConfigSpec.DoubleValue defineKnockback(ForgeConfigSpec.Builder builder, double value) {
            return builder
                    .defineInRange("knockback_resistance", value, 0.0D, Double.MAX_VALUE);
        }
    }

    public static final class DroughtWildfireSection extends Section {
        public final ForgeConfigSpec.DoubleValue SHIELD_MAX_HEALTH;

        private DroughtWildfireSection(ForgeConfigSpec.DoubleValue shieldMaxHealth,
                ForgeConfigSpec.DoubleValue maxHealth, ForgeConfigSpec.DoubleValue attackDamage,
                ForgeConfigSpec.DoubleValue movementSpeed, ForgeConfigSpec.DoubleValue armor,
                ForgeConfigSpec.DoubleValue armorToughness, ForgeConfigSpec.DoubleValue knockbackResistance) {
            super(maxHealth, attackDamage, movementSpeed, armor, armorToughness, knockbackResistance);
            this.SHIELD_MAX_HEALTH = shieldMaxHealth;
        }

        static DroughtWildfireSection build(ForgeConfigSpec.Builder builder) {
            return build(builder, "drought_wildfire_servant", 0.3D, 120.0D, 8.0D, 7.0D, 0.6D, 0.0D);
        }

        static DroughtWildfireSection build(ForgeConfigSpec.Builder builder, String name,
                double speed, double health, double armor, double attack, double knockback, double toughness) {
            return Section.build(builder, name, speed, health, armor, attack, knockback, toughness,
                    (b, n) -> new DroughtWildfireSection(
                            b
                                    .defineInRange("shield_max_health", 10.0D, 1.0D, Double.MAX_VALUE),
                            defineHealth(b, health),
                            defineAttack(b, attack),
                            defineSpeed(b, speed),
                            defineArmor(b, armor),
                            defineToughness(b, toughness),
                            defineKnockback(b, knockback)),
                    null);
        }
    }

    public static final class GiantSection extends Section {
        public final ForgeConfigSpec.DoubleValue GIANT_HEALTH_MULTIPLIER;
        public final ForgeConfigSpec.DoubleValue GIANT_ATTACK_MULTIPLIER;

        private GiantSection(ForgeConfigSpec.DoubleValue giantHealthMultiplier,
                ForgeConfigSpec.DoubleValue giantAttackMultiplier,
                ForgeConfigSpec.DoubleValue maxHealth, ForgeConfigSpec.DoubleValue attackDamage,
                ForgeConfigSpec.DoubleValue movementSpeed, ForgeConfigSpec.DoubleValue armor,
                ForgeConfigSpec.DoubleValue armorToughness, ForgeConfigSpec.DoubleValue knockbackResistance) {
            super(maxHealth, attackDamage, movementSpeed, armor, armorToughness, knockbackResistance);
            this.GIANT_HEALTH_MULTIPLIER = giantHealthMultiplier;
            this.GIANT_ATTACK_MULTIPLIER = giantAttackMultiplier;
        }

        public double giantHealth() {
            return Math.max(1.0D, Math.round(MAX_HEALTH.get() * GIANT_HEALTH_MULTIPLIER.get()));
        }

        public double giantAttack() {
            return Math.max(0.0D, Math.round(ATTACK_DAMAGE.get() * GIANT_ATTACK_MULTIPLIER.get()));
        }

        static GiantSection build(ForgeConfigSpec.Builder builder, String name,
                double speed, double health, double armor, double attack, double knockback, double toughness,
                double giantHealthMultiplier, double giantAttackMultiplier) {
            return Section.build(builder, name, speed, health, armor, attack, knockback, toughness,
                    (b, n) -> new GiantSection(
                            b
                                    .defineInRange("giant_health_multiplier", giantHealthMultiplier,
                                            1.0D, Double.MAX_VALUE),
                            b
                                    .defineInRange("giant_attack_multiplier", giantAttackMultiplier,
                                            1.0D, Double.MAX_VALUE),
                            defineHealth(b, health),
                            defineAttack(b, attack),
                            defineSpeed(b, speed),
                            defineArmor(b, armor),
                            defineToughness(b, toughness),
                            defineKnockback(b, knockback)),
                    null);
        }

        private static String trim(double value) {
            return value == Math.floor(value) ? String.valueOf((long) value) : String.valueOf(value);
        }
    }

    private JerotesVillageServantConfig() {
    }
}
