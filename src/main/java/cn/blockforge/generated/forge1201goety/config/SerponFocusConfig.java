package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.spell.SerponSummonSpell;

public final class SerponFocusConfig {

    public static Section HEAD;
    public static Section CROWN;
    public static Section FLAME;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        HEAD = Section.build(builder, "serpon_head_focus",
                60 * 20, 16, 16, 100, 200, 400, 120 * 20);
        CROWN = Section.build(builder, "serpon_crown_focus",
                60 * 20, 8, 24, 60, 100, 300, 120 * 20);
        FLAME = Section.build(builder, "serpon_flame_focus",
                60 * 20, 4, 24, 100, 1200, 300, 120 * 20);
    }

    public static final class Section {
        public final ForgeConfigSpec.IntValue soulCost;
        public final ForgeConfigSpec.IntValue castDuration;
        public final ForgeConfigSpec.IntValue cooldown;
        public final ForgeConfigSpec.IntValue summonLimit;
        public final ForgeConfigSpec.IntValue summonDownTicks;
        public final ForgeConfigSpec.IntValue lifespanTicks;
        public final ForgeConfigSpec.IntValue durationBonusTicks;

        private Section(ForgeConfigSpec.IntValue soulCost, ForgeConfigSpec.IntValue castDuration,
                ForgeConfigSpec.IntValue cooldown, ForgeConfigSpec.IntValue summonLimit,
                ForgeConfigSpec.IntValue summonDownTicks, ForgeConfigSpec.IntValue lifespanTicks,
                ForgeConfigSpec.IntValue durationBonusTicks) {
            this.soulCost = soulCost;
            this.castDuration = castDuration;
            this.cooldown = cooldown;
            this.summonLimit = summonLimit;
            this.summonDownTicks = summonDownTicks;
            this.lifespanTicks = lifespanTicks;
            this.durationBonusTicks = durationBonusTicks;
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
                            .defineInRange("summon_limit", summonLimitDefault, 1, Integer.MAX_VALUE),
                    builder
                            .defineInRange("summon_down_ticks", summonDownDefault, 0, Integer.MAX_VALUE),
                    builder
                            .defineInRange("lifespan_ticks", lifespanDefaultTicks, 1, Integer.MAX_VALUE),
                    builder
                            .defineInRange("duration_bonus_ticks", durationBonusTicks, 0, Integer.MAX_VALUE));
            builder.pop();
            return section;
        }
    }

    private SerponFocusConfig() {
    }
}
