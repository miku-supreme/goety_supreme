package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.spell.ServantSummonSpell;
import cn.blockforge.generated.goetysupreme.config.FrostbornFocusConfig;

public final class NewFocusSummonConfig {

    public static Section IRON_TEETH;

    public static Section FIREBALL;

    public static Section BLAZING_SPIRIT;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        IRON_TEETH = Section.build(builder, "iron_teeth_focus",
                2400, 8, 8, 20, 200, 100, 2, 3, 2400);
        FIREBALL = Section.build(builder, "flying_fireball_focus",
                2400, 16, 18, 100, 200, 100, 2, 4, 2400);
        BLAZING_SPIRIT = Section.build(builder, "blazing_spirit_focus",
                2400, 4, 24, 20, 1200, 300, 1, 1, 2400);
    }

    public static final class Section {
        public final ForgeConfigSpec.IntValue soulCost;
        public final ForgeConfigSpec.IntValue castDuration;
        public final ForgeConfigSpec.IntValue cooldown;
        public final ForgeConfigSpec.IntValue summonDownTicks;
        public final ForgeConfigSpec.IntValue summonLimit;
        public final ForgeConfigSpec.IntValue lifespanTicks;
        public final ForgeConfigSpec.IntValue durationBonusTicks;
        public final ForgeConfigSpec.IntValue staffSummonCountMin;
        public final ForgeConfigSpec.IntValue staffSummonCountMax;

        private Section(ForgeConfigSpec.IntValue soulCost, ForgeConfigSpec.IntValue castDuration,
                ForgeConfigSpec.IntValue cooldown, ForgeConfigSpec.IntValue summonDownTicks,
                ForgeConfigSpec.IntValue summonLimit, ForgeConfigSpec.IntValue lifespanTicks,
                ForgeConfigSpec.IntValue durationBonusTicks, ForgeConfigSpec.IntValue staffSummonCountMin,
                ForgeConfigSpec.IntValue staffSummonCountMax) {
            this.soulCost = soulCost;
            this.castDuration = castDuration;
            this.cooldown = cooldown;
            this.summonDownTicks = summonDownTicks;
            this.summonLimit = summonLimit;
            this.lifespanTicks = lifespanTicks;
            this.durationBonusTicks = durationBonusTicks;
            this.staffSummonCountMin = staffSummonCountMin;
            this.staffSummonCountMax = staffSummonCountMax;
        }

        static Section build(ForgeConfigSpec.Builder builder, String name,
                int lifespanDefaultTicks, int summonLimitDefault, int soulCostDefault,
                int castDurationDefault, int cooldownDefault, int summonDownDefault,
                int staffSummonCountMinDefault, int staffSummonCountMaxDefault,
                int durationBonusTicks) {
            builder.comment(name).push(name);
            Section section = new Section(
                    builder
                            .defineInRange("soul_cost", soulCostDefault, 0, Integer.MAX_VALUE),
                    builder
                            .defineInRange("cast_duration", castDurationDefault, 1, Integer.MAX_VALUE),
                    builder
                            .defineInRange("cooldown", cooldownDefault, 0, Integer.MAX_VALUE),
                    builder
                            .defineInRange("summon_down_ticks", summonDownDefault, 0, Integer.MAX_VALUE),
                    builder
                            .defineInRange("summon_limit", summonLimitDefault, 1, Integer.MAX_VALUE),
                    builder
                            .defineInRange("lifespan_ticks", lifespanDefaultTicks, 1, Integer.MAX_VALUE),
                    builder
                            .defineInRange("duration_bonus_ticks", durationBonusTicks, 0, Integer.MAX_VALUE),
                    builder
                            .defineInRange("staff_summon_count_min", staffSummonCountMinDefault, 1,
                                    Integer.MAX_VALUE),
                    builder
                            .defineInRange("staff_summon_count_max", staffSummonCountMaxDefault, 1,
                                    Integer.MAX_VALUE));
            builder.pop();
            return section;
        }
    }

    private NewFocusSummonConfig() {
    }
}
