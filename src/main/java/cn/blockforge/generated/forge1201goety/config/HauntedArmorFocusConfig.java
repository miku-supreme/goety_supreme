package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.spell.HauntedArmorSummonSpell;

public final class HauntedArmorFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;

    public static ForgeConfigSpec.IntValue CAST_DURATION;

    public static ForgeConfigSpec.IntValue COOLDOWN;

    public static ForgeConfigSpec.IntValue SUMMON_DOWN_TICKS;

    public static ForgeConfigSpec.IntValue SUMMON_LIMIT;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Haunted Armor focus.")
                .push("haunted_armor_focus");
        SOUL_COST = builder
                .defineInRange("soul_cost", 24, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 180, 1, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 100, 0, Integer.MAX_VALUE);
        SUMMON_DOWN_TICKS = builder
                .defineInRange("summon_down_ticks", 300, 0, Integer.MAX_VALUE);
        SUMMON_LIMIT = builder
                .defineInRange("summon_limit", 16, 1, Integer.MAX_VALUE);
        builder.pop();
    }

    private HauntedArmorFocusConfig() {
    }
}
