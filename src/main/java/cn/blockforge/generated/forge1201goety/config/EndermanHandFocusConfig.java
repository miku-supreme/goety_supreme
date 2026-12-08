package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class EndermanHandFocusConfig {

    public static ForgeConfigSpec.IntValue SOUL_COST;
    public static ForgeConfigSpec.DoubleValue PICK_RANGE;
    public static ForgeConfigSpec.IntValue TELEPORT_COOLDOWN;
    public static ForgeConfigSpec.DoubleValue TELEPORT_RANGE;
    public static ForgeConfigSpec.IntValue VOID_ECLIPSE_DURATION;
    public static ForgeConfigSpec.DoubleValue BLOCK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue BLOCK_AREA_DAMAGE;
    public static ForgeConfigSpec.DoubleValue POTENCY_BONUS;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Enderman Hand focus.").push("enderman_hand_focus");

        SOUL_COST = builder
                .defineInRange("soul_cost", 1, 0, Integer.MAX_VALUE);
        PICK_RANGE = builder
                .defineInRange("pick_range", 6.0D, 1.0D, Double.MAX_VALUE);
        TELEPORT_COOLDOWN = builder
                .defineInRange("teleport_cooldown", 40, 0, Integer.MAX_VALUE);
        TELEPORT_RANGE = builder
                .defineInRange("teleport_range", 512.0D, 4.0D, Double.MAX_VALUE);
        VOID_ECLIPSE_DURATION = builder
                .defineInRange("void_eclipse_duration", 100, 0, Integer.MAX_VALUE);
        BLOCK_DAMAGE = builder
                .defineInRange("block_damage", 10.0D, 0.0D, Double.MAX_VALUE);
        BLOCK_AREA_DAMAGE = builder
                .defineInRange("block_area_damage", 6.0D, 0.0D, Double.MAX_VALUE);
        POTENCY_BONUS = builder
                .defineInRange("potency_bonus", 1.0D, 0.0D, Double.MAX_VALUE);
        builder.pop();
    }

    private EndermanHandFocusConfig() {
    }
}
