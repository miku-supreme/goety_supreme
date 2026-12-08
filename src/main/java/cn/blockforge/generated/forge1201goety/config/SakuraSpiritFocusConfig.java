package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.config.SakuraSpiritConfig;

public final class SakuraSpiritFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.IntValue SUMMON_DOWN_DURATION;
    public static ForgeConfigSpec.IntValue SUMMON_COUNT_MIN;
    public static ForgeConfigSpec.IntValue SUMMON_COUNT_MAX;
    public static ForgeConfigSpec.IntValue STAFF_SUMMON_COUNT_MIN;
    public static ForgeConfigSpec.IntValue STAFF_SUMMON_COUNT_MAX;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Sakura Spirit focus.")
                .push("sakura_guardian_focus");

        SOUL_COST = builder
                .defineInRange("soul_cost", 80, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 78, 1, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 200, 0, Integer.MAX_VALUE);
        SUMMON_DOWN_DURATION = builder
                .defineInRange("summon_down_duration", 600, 0, Integer.MAX_VALUE);
        SUMMON_COUNT_MIN = builder
                .defineInRange("summon_count_min", 1, 1, Integer.MAX_VALUE);
        SUMMON_COUNT_MAX = builder
                .defineInRange("summon_count_max", 2, 1, Integer.MAX_VALUE);
        STAFF_SUMMON_COUNT_MIN = builder
                .defineInRange("staff_summon_count_min", 3, 1, Integer.MAX_VALUE);
        STAFF_SUMMON_COUNT_MAX = builder
                .defineInRange("staff_summon_count_max", 4, 1, Integer.MAX_VALUE);
        builder.pop();
    }

    private SakuraSpiritFocusConfig() {
    }
}
