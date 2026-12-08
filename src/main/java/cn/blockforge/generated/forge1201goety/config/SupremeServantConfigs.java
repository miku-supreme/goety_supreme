package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.config.GolemServantConfig;
import cn.blockforge.generated.goetysupreme.config.GuardianServantConfig;
import cn.blockforge.generated.goetysupreme.config.CryptNecromancerConfig;
import cn.blockforge.generated.goetysupreme.config.JerotesVillageServantConfig;
import cn.blockforge.generated.goetysupreme.config.MutantEndermanServantConfig;
import cn.blockforge.generated.goetysupreme.config.MutantSkeletonServantConfig;
import cn.blockforge.generated.goetysupreme.config.MutantSnowGolemServantConfig;
import cn.blockforge.generated.goetysupreme.config.MutantZombieServantConfig;
import cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig;
import cn.blockforge.generated.goetysupreme.config.SakuraSpiritConfig;
import cn.blockforge.generated.goetysupreme.config.ServantCapConfig;
import cn.blockforge.generated.goetysupreme.config.SnowGolemServantConfig;
import cn.blockforge.generated.goetysupreme.config.WitherServantConfig;

public final class SupremeServantConfigs {

    public static final ForgeConfigSpec SPEC;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Goety Supreme servant configs.");
        builder.comment("Mutant Monsters servants.").push("mutant_monsters");
        MutantZombieServantConfig.buildInto(builder);
        MutantSnowGolemServantConfig.buildInto(builder);
        MutantSkeletonServantConfig.buildInto(builder);
        MutantEndermanServantConfig.buildInto(builder);
        builder.pop();
        SnowGolemServantConfig.buildInto(builder);
        PlayerMobServantConfig.buildInto(builder);
        GuardianServantConfig.buildInto(builder);
        SakuraSpiritConfig.buildInto(builder);
        WitherServantConfig.buildInto(builder);
        NamelessWitherConfig.buildInto(builder);
        builder.comment("Golem servants.").push("golem");
        GolemServantConfig.buildInto(builder);
        builder.pop();
        JerotesVillageServantConfig.buildInto(builder);
        PrismarineSoldierConfig.buildInto(builder);
        CryptNecromancerConfig.buildInto(builder);
        SoulReaperConfig.buildServantInto(builder);
        SPEC = builder.build();
    }

    private SupremeServantConfigs() {
    }
}
