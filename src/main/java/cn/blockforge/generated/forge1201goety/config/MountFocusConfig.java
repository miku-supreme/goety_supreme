package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class MountFocusConfig {

    public static Section SKELETON;

    public static Section WITHER;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        SKELETON = Section.build(builder, "skeleton_mount_focus",
                2400, 4, 16, 60, 100, 200, 2400);
        WITHER = Section.build(builder, "wither_skeleton_mount_focus",
                2400, 4, 24, 80, 150, 300, 2400);
    }

    public static final class Section {
        public final ForgeConfigSpec.IntValue soulCost;
        public final ForgeConfigSpec.IntValue castDuration;
        public final ForgeConfigSpec.IntValue cooldown;
        public final ForgeConfigSpec.IntValue summonDownTicks;
        public final ForgeConfigSpec.IntValue summonLimit;
        public final ForgeConfigSpec.IntValue lifespanTicks;
        public final ForgeConfigSpec.IntValue durationBonusTicks;

        private Section(ForgeConfigSpec.IntValue soulCost, ForgeConfigSpec.IntValue castDuration,
                ForgeConfigSpec.IntValue cooldown, ForgeConfigSpec.IntValue summonDownTicks,
                ForgeConfigSpec.IntValue summonLimit, ForgeConfigSpec.IntValue lifespanTicks,
                ForgeConfigSpec.IntValue durationBonusTicks) {
            this.soulCost = soulCost;
            this.castDuration = castDuration;
            this.cooldown = cooldown;
            this.summonDownTicks = summonDownTicks;
            this.summonLimit = summonLimit;
            this.lifespanTicks = lifespanTicks;
            this.durationBonusTicks = durationBonusTicks;
        }

        static Section build(ForgeConfigSpec.Builder builder, String name,
                int lifespanDefaultTicks, int summonLimitDefault, int soulCostDefault,
                int castDurationDefault, int cooldownDefault, int summonDownDefault,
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
                            .defineInRange("duration_bonus_ticks", durationBonusTicks, 0, Integer.MAX_VALUE));
            builder.pop();
            return section;
        }
    }

    private MountFocusConfig() {
    }
}
