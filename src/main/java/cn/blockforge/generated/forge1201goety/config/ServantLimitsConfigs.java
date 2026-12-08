package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ServantLimitsConfigs {

    public static final ForgeConfigSpec SPEC;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Goety Supreme servant limits.");
        ServantCapConfig.buildInto(builder);
        SoarWingServantConfig.buildInto(builder);
        BulwarkGuardServantConfig.buildInto(builder);
        GraveSoulNecromancerServantConfig.buildInto(builder);
        builder.comment("Jerotes Village servant caps.").push("jerotes");
        JerotesVillageServantConfig.defineCaps(builder);
        builder.pop();
        SPEC = builder.build();
    }

    private ServantLimitsConfigs() {
    }
}
