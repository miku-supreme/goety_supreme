package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class AnimatedIronFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.IntValue CAST_DURATION;
    public static ForgeConfigSpec.IntValue COOLDOWN;
    public static ForgeConfigSpec.IntValue SUMMON_DOWN_TICKS;
    public static ForgeConfigSpec.IntValue LIFESPAN_TICKS;
    public static ForgeConfigSpec.IntValue DURATION_BONUS_TICKS;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Animated Iron focus.")
                .push("animated_iron_focus");
        SOUL_COST = builder
                .defineInRange("soul_cost", 20, 0, Integer.MAX_VALUE);
        CAST_DURATION = builder
                .defineInRange("cast_duration", 100, 1, Integer.MAX_VALUE);
        COOLDOWN = builder
                .defineInRange("cooldown", 400, 0, Integer.MAX_VALUE);
        SUMMON_DOWN_TICKS = builder
                .defineInRange("summon_down_ticks", 200, 0, Integer.MAX_VALUE);
        LIFESPAN_TICKS = builder
                .defineInRange("lifespan_ticks", 1200, 1, Integer.MAX_VALUE);
        DURATION_BONUS_TICKS = builder
                .defineInRange("duration_bonus_ticks", 2400, 0, Integer.MAX_VALUE);
        builder.pop();
    }

    private AnimatedIronFocusConfig() {
    }
}
