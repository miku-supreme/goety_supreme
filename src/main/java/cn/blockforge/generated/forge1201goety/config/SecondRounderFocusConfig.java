package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.spell.SecondRounderSummonSpell;

public final class SecondRounderFocusConfig {

    public static Values ROTTING;

    public static Values OSSEOUS;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        ROTTING = Values.build(builder, "second_rounder_rotting_focus",
                10, 30, 100, 160);
        OSSEOUS = Values.build(builder, "second_rounder_osseous_focus",
                12, 80, 100, 160);
    }

    public static final class Values {
        public final ForgeConfigSpec.IntValue soulCost;
        public final ForgeConfigSpec.IntValue castDuration;
        public final ForgeConfigSpec.IntValue cooldown;
        public final ForgeConfigSpec.IntValue summonDownTicks;

        private Values(ForgeConfigSpec.IntValue soulCost, ForgeConfigSpec.IntValue castDuration,
                ForgeConfigSpec.IntValue cooldown, ForgeConfigSpec.IntValue summonDownTicks) {
            this.soulCost = soulCost;
            this.castDuration = castDuration;
            this.cooldown = cooldown;
            this.summonDownTicks = summonDownTicks;
        }

        static Values build(ForgeConfigSpec.Builder builder, String name,
                int soulCost, int castDuration, int cooldown, int summonDownTicks) {
            builder.comment(name).push(name);
            Values values = new Values(
                    builder
                            .defineInRange("soul_cost", soulCost, 0, Integer.MAX_VALUE),
                    builder
                            .defineInRange("cast_duration", castDuration, 1, Integer.MAX_VALUE),
                    builder
                            .defineInRange("cooldown", cooldown, 0, Integer.MAX_VALUE),
                    builder
                            .defineInRange("summon_down_ticks", summonDownTicks, 0, Integer.MAX_VALUE));
            builder.pop();
            return values;
        }
    }

    private SecondRounderFocusConfig() {
    }
}
