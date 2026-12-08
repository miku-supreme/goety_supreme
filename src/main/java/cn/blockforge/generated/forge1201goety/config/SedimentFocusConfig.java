package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.spell.SedimentSummonSpell;

public final class SedimentFocusConfig {

    public static Section GUARD;
    public static Section SOUL_STABILIZER;
    public static Section HEAVY_GUARD;
    public static Section BULGE;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        GUARD = Section.build(builder, "sediment_guard_focus",
                100 * 20, 16, 24, 180, 100, 300, 120 * 20);
        SOUL_STABILIZER = Section.build(builder, "sediment_soul_stabilizer_focus",
                100 * 20, 12, 24, 60, 100, 300, 120 * 20);
        HEAVY_GUARD = Section.build(builder, "heavy_armored_sediment_guard_focus",
                100 * 20, 8, 24, 180, 400, 300, 120 * 20);
        BULGE = Section.build(builder, "bulge_focus",
                100 * 20, 16, 16, 100, 200, 200, 120 * 20);
    }

    public static final class Section {
        public final ForgeConfigSpec.IntValue soulCost;
        public final ForgeConfigSpec.IntValue castDuration;
        public final ForgeConfigSpec.IntValue cooldown;
        public final ForgeConfigSpec.IntValue summonDownTicks;
        public final ForgeConfigSpec.IntValue summonLimit;
        public final ForgeConfigSpec.IntValue lifespanTicks;
        public final ForgeConfigSpec.IntValue durationBonusTicks;
        public final ForgeConfigSpec.IntValue summonCountMin;
        public final ForgeConfigSpec.IntValue summonCountMax;

        private Section(ForgeConfigSpec.IntValue soulCost, ForgeConfigSpec.IntValue castDuration,
                ForgeConfigSpec.IntValue cooldown, ForgeConfigSpec.IntValue summonDownTicks,
                ForgeConfigSpec.IntValue summonLimit, ForgeConfigSpec.IntValue lifespanTicks,
                ForgeConfigSpec.IntValue durationBonusTicks, ForgeConfigSpec.IntValue summonCountMin,
                ForgeConfigSpec.IntValue summonCountMax) {
            this.soulCost = soulCost;
            this.castDuration = castDuration;
            this.cooldown = cooldown;
            this.summonDownTicks = summonDownTicks;
            this.summonLimit = summonLimit;
            this.lifespanTicks = lifespanTicks;
            this.durationBonusTicks = durationBonusTicks;
            this.summonCountMin = summonCountMin;
            this.summonCountMax = summonCountMax;
        }

        static Section build(ForgeConfigSpec.Builder builder, String name,
                int lifespanDefaultTicks, int summonLimitDefault,
                int soulCostDefault, int castDurationDefault, int cooldownDefault,
                int summonDownDefault, int durationBonusTicks) {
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
                            .defineInRange("summon_count_min", 1, 1, Integer.MAX_VALUE),
                    builder
                            .defineInRange("summon_count_max", 1, 1, Integer.MAX_VALUE));
            builder.pop();
            return section;
        }
    }

    private SedimentFocusConfig() {
    }
}
