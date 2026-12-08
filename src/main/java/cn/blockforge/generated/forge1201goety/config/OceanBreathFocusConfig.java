package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.util.MalignasaurSpells;
import cn.blockforge.generated.goetysupreme.config.BitterColdWindFocusConfig;

public final class OceanBreathFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.IntValue BASE_LEVEL;
    public static ForgeConfigSpec.IntValue STAFF_LEVEL_BONUS;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Ocean Breath focus.")
                .push("ocean_breath_focus");

        SOUL_COST = builder
                .defineInRange("soul_cost", 24, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 60, 1, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 100, 0, Integer.MAX_VALUE);
        BASE_LEVEL = builder
                .defineInRange("base_level", 1, 1, Integer.MAX_VALUE);
        STAFF_LEVEL_BONUS = builder
                .defineInRange("staff_level_bonus", 1, 0, Integer.MAX_VALUE);
        builder.pop();
    }

    private OceanBreathFocusConfig() {
    }
}
