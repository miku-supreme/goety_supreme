package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.mixin.GoetyGuardianAttackRhythmMixin;

public final class GuardianServantConfig {

    public static ForgeConfigSpec.BooleanValue BURST_ENABLED;
    public static ForgeConfigSpec.IntValue BURST_INTERVAL;
    public static ForgeConfigSpec.IntValue BURST_SHOTS;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Guardian servant laser cadence.").push("guardian_servant");

        BURST_ENABLED = builder
                .define("burst_enabled", true);
        BURST_INTERVAL = builder
                .defineInRange("burst_interval", 10, 1, Integer.MAX_VALUE);
        BURST_SHOTS = builder
                .defineInRange("burst_shots", 0, 0, Integer.MAX_VALUE);

        builder.pop();
    }

    private GuardianServantConfig() {
    }
}
