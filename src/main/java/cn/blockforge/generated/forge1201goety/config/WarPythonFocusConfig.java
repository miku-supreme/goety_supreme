package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.spell.WarPythonSummonSpell;

public final class WarPythonFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.IntValue SUMMON_DOWN_TICKS;
    public static ForgeConfigSpec.IntValue SUMMON_LIMIT;
    public static ForgeConfigSpec.IntValue ROYAL_SUMMON_LIMIT;
    public static ForgeConfigSpec.IntValue LIFESPAN_TICKS;
    public static ForgeConfigSpec.IntValue DURATION_BONUS_TICKS;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("War Python focus.")
                .push("war_python_focus");
        SOUL_COST = builder
                .defineInRange("soul_cost", 16, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 20, 1, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 600, 0, Integer.MAX_VALUE);
        SUMMON_DOWN_TICKS = builder
                .defineInRange("summon_down_ticks", 150, 0, Integer.MAX_VALUE);
        SUMMON_LIMIT = builder
                .defineInRange("summon_limit", 8, 1, Integer.MAX_VALUE);
        ROYAL_SUMMON_LIMIT = builder
                .defineInRange("royal_summon_limit", 4, 1, Integer.MAX_VALUE);
        LIFESPAN_TICKS = builder
                .defineInRange("lifespan_ticks", 1200, 1, Integer.MAX_VALUE);
        DURATION_BONUS_TICKS = builder
                .defineInRange("duration_bonus_ticks", 2400, 0, Integer.MAX_VALUE);
        builder.pop();
    }

    private WarPythonFocusConfig() {
    }
}
