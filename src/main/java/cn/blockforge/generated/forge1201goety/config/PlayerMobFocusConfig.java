package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class PlayerMobFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;

    public static ForgeConfigSpec.IntValue COOLDOWN;

    public static ForgeConfigSpec.IntValue CAST_DURATION;

    public static ForgeConfigSpec.IntValue SUMMON_LIMIT;

    public static ForgeConfigSpec.IntValue SUMMON_DOWN_TICKS;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Player Mob focus config.")
                .push("player_mob_focus");
        SOUL_COST = builder
                .defineInRange("soul_cost", 40, 0, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 120, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 40, 1, Integer.MAX_VALUE);
        SUMMON_LIMIT = builder
                .defineInRange("summon_limit", 16, 1, Integer.MAX_VALUE);
        SUMMON_DOWN_TICKS = builder
                .defineInRange("summon_down_ticks", 100, 0, Integer.MAX_VALUE);
        builder.pop();
    }

    private PlayerMobFocusConfig() {
    }
}
