package cn.blockforge.generated.goetysupreme.config;

import java.util.List;
import net.minecraft.util.Mth;
import net.minecraftforge.common.ForgeConfigSpec;

public final class SoulReaperConfig {
    public static final SoulGrowth HOSTILE_GROWTH = new SoulGrowth();
    public static final SoulGrowth SERVANT_GROWTH = new SoulGrowth();

    public static final class SoulGrowth {
        private ForgeConfigSpec.BooleanValue enabled;
        private ForgeConfigSpec.IntValue threshold, step;

        private void define(ForgeConfigSpec.Builder builder) {
            enabled = builder.comment("启用灵魂能量属性成长，不影响生成或仆从升级。")
                    .define("soul_growth_enabled", true);
            threshold = builder.comment("成长起点，独立于敌对渡魂之镰的生成门槛。")
                    .defineInRange("soul_growth_threshold", 90000, 0, Integer.MAX_VALUE);
            step = builder.comment("超过起点后，每满多少灵魂获得一档。旧键名 per_1000 的数值按每档结算。")
                    .defineInRange("soul_growth_step", 1000, 1, Integer.MAX_VALUE);
        }

        public int tier(int souls) {
            return enabled.get() ? tierFor(souls, threshold.get(), step.get()) : 0;
        }

        static int tierFor(int souls, int start, int interval) {
            return souls <= start ? 0 : (souls - start) / interval;
        }
    }

    public static ForgeConfigSpec.DoubleValue HEALTH;
    public static ForgeConfigSpec.DoubleValue ATTACK;
    public static ForgeConfigSpec.DoubleValue FOLLOW_RANGE;

    public static ForgeConfigSpec.DoubleValue HOSTILE_SOUL_FLYING_SPEED_PER_1000;

    public static ForgeConfigSpec.DoubleValue HOSTILE_SOUL_DAMAGE_PER_1000;

    public static ForgeConfigSpec.DoubleValue HOSTILE_SOUL_HEALTH_PER_1000;

    public static ForgeConfigSpec.DoubleValue SPAWN_CHANCE;

    public static ForgeConfigSpec.DoubleValue SPAWN_CHANCE_BONUS;

    public static ForgeConfigSpec.IntValue SPAWN_SOUL_THRESHOLD;

    public static ForgeConfigSpec.IntValue SPAWN_SOUL_HIGH_THRESHOLD;

    public static ForgeConfigSpec.DoubleValue SPAWN_RADIUS;

    public static ForgeConfigSpec.DoubleValue SPAWN_HEIGHT;

    public static ForgeConfigSpec.DoubleValue SPAWN_BOSS_RADIUS;

    public static ForgeConfigSpec.IntValue SPAWN_RITUAL_TICKS;

    public static ForgeConfigSpec.IntValue SPAWN_WIGHT_DEATH_TICKS;

    public static ForgeConfigSpec.IntValue SPAWN_SEEK_TIMEOUT;

    public static ForgeConfigSpec.IntValue SOUL_STEAL;

    public static ForgeConfigSpec.IntValue SAPPED_TICKS;

    public static ForgeConfigSpec.DoubleValue BURST_DAMAGE;
    public static ForgeConfigSpec.DoubleValue BURST_RADIUS;

    public static ForgeConfigSpec.DoubleValue SHOCKWAVE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue SHOCKWAVE_RADIUS;
    public static ForgeConfigSpec.IntValue SHOCKWAVE_WEAKNESS_TICKS;

    public static ForgeConfigSpec.DoubleValue SLAM_DAMAGE;
    public static ForgeConfigSpec.DoubleValue SLAM_RADIUS;

    public static ForgeConfigSpec.DoubleValue SLAM_SPLASH_DAMAGE;

    public static ForgeConfigSpec.DoubleValue CONTROL_NEAR_RANGE;

    public static ForgeConfigSpec.DoubleValue COFFIN_HEALTH;

    public static ForgeConfigSpec.DoubleValue COFFIN_DRAIN_RADIUS;
    public static ForgeConfigSpec.DoubleValue COFFIN_DRAIN_HEALTH;
    public static ForgeConfigSpec.IntValue COFFIN_DRAIN_SOUL;

    public static ForgeConfigSpec.DoubleValue COFFIN_DRAIN_BACK_RATIO;
    public static ForgeConfigSpec.DoubleValue COFFIN_DRAIN_BACK_CAP;

    public static ForgeConfigSpec.IntValue COFFIN_REVIVE_PAUSE_TICKS;

    public static ForgeConfigSpec.DoubleValue SERVANT_SOUL_DAMAGE_PERCENT_PER_1000;

    public static ForgeConfigSpec.DoubleValue SERVANT_LIFESTEAL_RATIO;

    public static ForgeConfigSpec.ConfigValue<List<? extends Double>> SERVANT_HEALTH_BY_LEVEL;

    public static ForgeConfigSpec.DoubleValue SERVANT_MOVEMENT_SPEED_PER_LEVEL;

    public static ForgeConfigSpec.DoubleValue SERVANT_COFFIN_HEAL_CAP;

    public static void buildHostileInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Soul Reaper.").push("soul_reaper");
        HOSTILE_GROWTH.define(builder);
        HEALTH = builder.defineInRange("max_health", 225.0D, 1.0D, Double.MAX_VALUE);
        ATTACK = builder.defineInRange("attack_damage", 15.0D, 0.0D, Double.MAX_VALUE);
        FOLLOW_RANGE = builder.defineInRange("follow_range", 40.0D, 1.0D, 256.0D);
        HOSTILE_SOUL_FLYING_SPEED_PER_1000 = builder
                .defineInRange("soul_flying_speed_per_1000", 0.01D, 0.0D, 10.0D);
        HOSTILE_SOUL_DAMAGE_PER_1000 = builder
                .defineInRange("soul_damage_per_1000", 1.0D, 0.0D, 1000.0D);
        HOSTILE_SOUL_HEALTH_PER_1000 = builder
                .defineInRange("soul_health_per_1000", 10.0D, 0.0D, 10000.0D);
        SOUL_STEAL = builder.defineInRange("soul_steal", 20, 0, 1000000);
        SAPPED_TICKS = builder.defineInRange("sapped_ticks", 60, 0, 100000);
        BURST_DAMAGE = builder.defineInRange("burst_damage", 20.0D, 0.0D, Double.MAX_VALUE);
        BURST_RADIUS = builder.defineInRange("burst_radius", 8.0D, 0.0D, 64.0D);
        SHOCKWAVE_DAMAGE = builder.defineInRange("shockwave_damage", 15.0D, 0.0D, Double.MAX_VALUE);
        SHOCKWAVE_RADIUS = builder.defineInRange("shockwave_radius", 5.0D, 0.0D, 64.0D);
        SHOCKWAVE_WEAKNESS_TICKS = builder.defineInRange("shockwave_weakness_ticks", 100, 0, 100000);
        SLAM_DAMAGE = builder.defineInRange("slam_damage", 12.0D, 0.0D, Double.MAX_VALUE);
        SLAM_RADIUS = builder.defineInRange("slam_radius", 3.0D, 0.0D, 64.0D);
        SLAM_SPLASH_DAMAGE = builder.defineInRange("slam_splash_damage", 5.0D, 0.0D, Double.MAX_VALUE);
        CONTROL_NEAR_RANGE = builder.defineInRange("control_near_range", 5.0D, 0.0D, 64.0D);
        builder.pop();

        builder.comment("Soul Reaper ambush spawn.").push("ambush");
        SPAWN_CHANCE = builder.defineInRange("chance", 0.25D, 0.0D, 1.0D);
        SPAWN_CHANCE_BONUS = builder.defineInRange("chance_bonus", 0.10D, 0.0D, 1.0D);
        SPAWN_SOUL_THRESHOLD = builder.defineInRange("soul_threshold", 90000, 0, Integer.MAX_VALUE);
        SPAWN_SOUL_HIGH_THRESHOLD = builder
                .defineInRange("soul_high_threshold", 95000, 0, Integer.MAX_VALUE);
        SPAWN_RADIUS = builder.defineInRange("radius", 32.0D, 1.0D, 256.0D);
        SPAWN_HEIGHT = builder.defineInRange("height", 2.0D, 0.0D, 64.0D);
        SPAWN_BOSS_RADIUS = builder.defineInRange("boss_radius", 32.0D, 0.0D, 256.0D);
        SPAWN_RITUAL_TICKS = builder.defineInRange("ritual_ticks", 30, 1, 600);
        SPAWN_WIGHT_DEATH_TICKS = builder.defineInRange("wight_death_ticks", 60, 0, 600);
        SPAWN_SEEK_TIMEOUT = builder.defineInRange("seek_timeout", 600, 1, 24000);
        builder.pop();
    }

    public static void buildServantInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Soul Coffin.").push("soul_coffin");
        COFFIN_HEALTH = builder.defineInRange("max_health", 20.0D, 1.0D, Double.MAX_VALUE);
        COFFIN_DRAIN_RADIUS = builder.defineInRange("drain_radius", 12.0D, 0.0D, 64.0D);
        COFFIN_DRAIN_HEALTH = builder.defineInRange("drain_health", 4.0D, 0.0D, Double.MAX_VALUE);
        COFFIN_DRAIN_SOUL = builder.defineInRange("drain_soul", 5, 0, 1000000);
        COFFIN_DRAIN_BACK_RATIO = builder.defineInRange("drain_back_ratio", 0.5D, 0.0D, 1.0D);
        COFFIN_DRAIN_BACK_CAP = builder.defineInRange("drain_back_cap", 2.0D, 0.0D, Double.MAX_VALUE);
        COFFIN_REVIVE_PAUSE_TICKS = builder.defineInRange("revive_pause_ticks", 100, 0, 100000);
        builder.pop();

        builder.comment("Soul Reaper servant mechanics.").push("servant");
        SERVANT_GROWTH.define(builder);
        SERVANT_SOUL_DAMAGE_PERCENT_PER_1000 = builder
                .defineInRange("soul_damage_percent_per_1000", 0.10D, 0.0D, 100.0D);
        SERVANT_LIFESTEAL_RATIO = builder.defineInRange("lifesteal_ratio", 0.10D, 0.0D, 10.0D);
        SERVANT_HEALTH_BY_LEVEL = builder
                .defineList("health_by_level", List.of(225.0D, 300.0D, 400.0D, 575.0D),
                        value -> value instanceof Number number && number.doubleValue() > 0.0D);
        SERVANT_MOVEMENT_SPEED_PER_LEVEL = builder
                .defineInRange("movement_speed_per_level", 0.02D, 0.0D, 10.0D);
        SERVANT_COFFIN_HEAL_CAP = builder
                .defineInRange("coffin_heal_cap", 2.0D, 0.0D, Double.MAX_VALUE);
        builder.pop();
    }

    public static double servantHealthForLevel(int level) {
        List<?> table = SERVANT_HEALTH_BY_LEVEL.get();
        if (table.isEmpty()) {
            return 225.0D;
        }
        int index = Mth.clamp(level, 0, table.size() - 1);
        Object value = table.get(index);
        return value instanceof Number number ? number.doubleValue() : 225.0D;
    }

    public static double coffinHealCapForLevel(int level) {
        return SERVANT_COFFIN_HEAL_CAP.get() + Math.max(0, level);
    }

    private SoulReaperConfig() {
    }
}
