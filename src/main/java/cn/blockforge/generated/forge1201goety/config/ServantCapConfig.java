package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ServantCapConfig {

    public static ForgeConfigSpec.IntValue FURNACE_GOLEM;
    public static ForgeConfigSpec.IntValue MAGMA_GOLEM;
    public static ForgeConfigSpec.IntValue PRISON_GOLEM;
    public static ForgeConfigSpec.IntValue PRISON_GUARD;
    public static ForgeConfigSpec.IntValue GIANT_SNOW_GOLEM;
    public static ForgeConfigSpec.IntValue WITHER_SERVANT;
    public static ForgeConfigSpec.IntValue MUTANT_ZOMBIE_SERVANT;
    public static ForgeConfigSpec.IntValue MUTANT_SKELETON_SERVANT;
    public static ForgeConfigSpec.IntValue MUTANT_SNOW_GOLEM_SERVANT;
    public static ForgeConfigSpec.IntValue MUTANT_ENDERMAN_SERVANT;

    public static ForgeConfigSpec.IntValue WITHER_WARLORD_SERVANT;

    public static ForgeConfigSpec.IntValue SCORCHBACK;

    public static ForgeConfigSpec.IntValue WILD_MAGE_SERVANT;

    public static ForgeConfigSpec.IntValue REAPER_NECROMANCER_SERVANT;

    public static ForgeConfigSpec.IntValue GREEN_SMITH_SERVANT;

    public static ForgeConfigSpec.IntValue SOUL_REAPER_SERVANT;

    public static ForgeConfigSpec.IntValue GOETY_ZOMBIE_SERVANT;

    public static ForgeConfigSpec.IntValue GOETY_SKELETON_SERVANT;

    public static ForgeConfigSpec.IntValue PRISMARINE_SOLDIER;

    public static ForgeConfigSpec.IntValue SKELETON_HORSE_SERVANT;

    public static ForgeConfigSpec.IntValue WITHER_SKELETON_HORSE_SERVANT;

    public static ForgeConfigSpec.IntValue CRYPT_NECROMANCER_SERVANT;

    public static ForgeConfigSpec.IntValue COAL_GOLEM;

    /** 凌翅（用户 2026-12-08：限量 2）。 */
    public static ForgeConfigSpec.IntValue SOAR_WING_SERVANT;

    /** 无心盾卫（限量 8）。 */
    public static ForgeConfigSpec.IntValue HEARTLESS_BULWARK_GUARD_SERVANT;

    /** 墓灵死灵法师（限量 4）。 */
    public static ForgeConfigSpec.IntValue HAUNT_NECROMANCER_SERVANT;

    /** 海晶石巨像（限量 1）。 */
    public static ForgeConfigSpec.IntValue PRISMARINE_GOLEM;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Goety Supreme servant caps.").push("servant_caps");
        FURNACE_GOLEM = builder.defineInRange("furnace_golem", 4, 1, Integer.MAX_VALUE);
        MAGMA_GOLEM = builder.defineInRange("magma_golem", 4, 1, Integer.MAX_VALUE);
        PRISON_GOLEM = builder.defineInRange("prison_golem", 2, 1, Integer.MAX_VALUE);
        PRISON_GUARD = builder.defineInRange("prison_guard", 16, 1, Integer.MAX_VALUE);
        GIANT_SNOW_GOLEM = builder.defineInRange("giant_snow_golem", 2, 1, Integer.MAX_VALUE);
        WITHER_SERVANT = builder.defineInRange("wither_servant", 1, 1, Integer.MAX_VALUE);
        WILD_MAGE_SERVANT = builder.defineInRange("wild_mage_servant", 2, 1, Integer.MAX_VALUE);
        SCORCHBACK = builder.defineInRange("scorchback", 2, 1, Integer.MAX_VALUE);
        REAPER_NECROMANCER_SERVANT = builder.defineInRange("reaper_necromancer_servant", 2, 1, Integer.MAX_VALUE);
        WITHER_WARLORD_SERVANT = builder.defineInRange("wither_warlord_servant", 1, 1, Integer.MAX_VALUE);
        GREEN_SMITH_SERVANT = builder.defineInRange("green_smith_servant", 1, 1, Integer.MAX_VALUE);
        SOUL_REAPER_SERVANT = builder.defineInRange("soul_reaper_servant", 2, 1, Integer.MAX_VALUE);
        GOETY_ZOMBIE_SERVANT = builder.defineInRange("goety_zombie_servant", 32, 1, Integer.MAX_VALUE);
        GOETY_SKELETON_SERVANT = builder.defineInRange("goety_skeleton_servant", 32, 1, Integer.MAX_VALUE);
        PRISMARINE_SOLDIER = builder.defineInRange("prismarine_soldier", 4, 1, Integer.MAX_VALUE);
        SKELETON_HORSE_SERVANT = builder.defineInRange("skeleton_horse_servant", 16, 1, Integer.MAX_VALUE);
        WITHER_SKELETON_HORSE_SERVANT = builder.defineInRange("wither_skeleton_horse_servant", 8, 1, Integer.MAX_VALUE);
        CRYPT_NECROMANCER_SERVANT = builder.defineInRange("crypt_necromancer_servant", 2, 1, Integer.MAX_VALUE);
        COAL_GOLEM = builder.defineInRange("coal_golem", 2, 1, Integer.MAX_VALUE);
        SOAR_WING_SERVANT = builder.defineInRange("soar_wing_servant", 2, 1, Integer.MAX_VALUE);
        HEARTLESS_BULWARK_GUARD_SERVANT = builder.defineInRange(
                "heartless_bulwark_guard_servant", 8, 1, Integer.MAX_VALUE);
        HAUNT_NECROMANCER_SERVANT = builder.defineInRange(
                "haunt_necromancer_servant", 4, 1, Integer.MAX_VALUE);
        PRISMARINE_GOLEM = builder.defineInRange("prismarine_golem", 1, 1, Integer.MAX_VALUE);
        builder.pop();

        builder.comment("Mutant Monsters servant caps.").push("mutant");
        MUTANT_ZOMBIE_SERVANT = builder.defineInRange("mutant_zombie_servant", 2, 1, Integer.MAX_VALUE);
        MUTANT_SKELETON_SERVANT = builder.defineInRange("mutant_skeleton_servant", 2, 1, Integer.MAX_VALUE);
        MUTANT_SNOW_GOLEM_SERVANT = builder.defineInRange("mutant_snow_golem_servant", 2, 1, Integer.MAX_VALUE);
        MUTANT_ENDERMAN_SERVANT = builder.defineInRange("mutant_enderman_servant", 2, 1, Integer.MAX_VALUE);
        builder.pop();
    }

    private ServantCapConfig() {
    }
}
