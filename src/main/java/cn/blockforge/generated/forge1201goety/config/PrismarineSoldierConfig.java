package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class PrismarineSoldierConfig {

    public static ForgeConfigSpec.DoubleValue MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue ATTACK_DAMAGE;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Prismarine Soldier.").push("prismarine_soldier");
        MAX_HEALTH = builder.defineInRange("max_health", 75.0D, 1.0D, Double.MAX_VALUE);
        ATTACK_DAMAGE = builder.defineInRange("attack_damage", 7.0D, 0.0D, Double.MAX_VALUE);
        builder.pop();
    }

    private PrismarineSoldierConfig() {
    }
}
