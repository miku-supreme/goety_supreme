package com.Polarice3.Goety.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class MobsConfig {
    public static final ForgeConfigSpec.ConfigValue<Boolean> ServantTeleport;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ServantOwnedServantPlayerBenefit;

    public static final ForgeConfigSpec.ConfigValue<Boolean> UndeadMinionHeal;
    public static final ForgeConfigSpec.ConfigValue<Boolean> NecromancerSummonsLife;
    public static final ForgeConfigSpec.ConfigValue<Boolean> NecromancerSoulJar;
    public static final ForgeConfigSpec.ConfigValue<Boolean> NecroRobeUndead;
    public static final ForgeConfigSpec.ConfigValue<Integer> UndeadMinionHealCost;
    public static final ForgeConfigSpec.ConfigValue<Integer> UndeadMinionHealTime;
    public static final ForgeConfigSpec.ConfigValue<Double> UndeadMinionHealAmount;
    public static final ForgeConfigSpec.ConfigValue<Boolean> WaterMinionHeal;
    public static final ForgeConfigSpec.ConfigValue<Integer> WaterMinionHealCost;
    public static final ForgeConfigSpec.ConfigValue<Integer> WaterMinionHealTime;
    public static final ForgeConfigSpec.ConfigValue<Double> WaterMinionHealAmount;
    public static final ForgeConfigSpec.ConfigValue<Boolean> NaturalMinionHeal;
    public static final ForgeConfigSpec.ConfigValue<Integer> NaturalMinionHealCost;
    public static final ForgeConfigSpec.ConfigValue<Integer> NaturalMinionHealTime;
    public static final ForgeConfigSpec.ConfigValue<Double> NaturalMinionHealAmount;
    public static final ForgeConfigSpec.ConfigValue<Boolean> GeoMinionHeal;
    public static final ForgeConfigSpec.ConfigValue<Integer> GeoMinionHealCost;
    public static final ForgeConfigSpec.ConfigValue<Integer> GeoMinionHealTime;
    public static final ForgeConfigSpec.ConfigValue<Double> GeoMinionHealAmount;
    public static final ForgeConfigSpec.ConfigValue<Boolean> FrostMinionHeal;
    public static final ForgeConfigSpec.ConfigValue<Integer> FrostMinionHealCost;
    public static final ForgeConfigSpec.ConfigValue<Integer> FrostMinionHealTime;
    public static final ForgeConfigSpec.ConfigValue<Double> FrostMinionHealAmount;
    public static final ForgeConfigSpec.ConfigValue<Boolean> WindMinionHeal;
    public static final ForgeConfigSpec.ConfigValue<Integer> WindMinionHealCost;
    public static final ForgeConfigSpec.ConfigValue<Integer> WindMinionHealTime;
    public static final ForgeConfigSpec.ConfigValue<Double> WindMinionHealAmount;
    public static final ForgeConfigSpec.ConfigValue<Boolean> StormMinionHeal;
    public static final ForgeConfigSpec.ConfigValue<Integer> StormMinionHealCost;
    public static final ForgeConfigSpec.ConfigValue<Integer> StormMinionHealTime;
    public static final ForgeConfigSpec.ConfigValue<Double> StormMinionHealAmount;
    public static final ForgeConfigSpec.ConfigValue<Boolean> NetherMinionHeal;
    public static final ForgeConfigSpec.ConfigValue<Integer> NetherMinionHealCost;
    public static final ForgeConfigSpec.ConfigValue<Integer> NetherMinionHealTime;
    public static final ForgeConfigSpec.ConfigValue<Double> NetherMinionHealAmount;
    public static final ForgeConfigSpec.ConfigValue<Boolean> VoidMinionHeal;
    public static final ForgeConfigSpec.ConfigValue<Integer> VoidMinionHealCost;
    public static final ForgeConfigSpec.ConfigValue<Integer> VoidMinionHealTime;
    public static final ForgeConfigSpec.ConfigValue<Double> VoidMinionHealAmount;
    public static final ForgeConfigSpec.ConfigValue<Boolean> RedstoneMonstrosityTexture;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        ServantTeleport = builder.define("servantTeleport", false);
        ServantOwnedServantPlayerBenefit = builder.define("servantOwnedServantPlayerBenefit", false);

        UndeadMinionHeal = builder.define("undeadMinionHeal", true);
        NecromancerSummonsLife = builder.define("necromancerSummonsLife", true);
        NecromancerSoulJar = builder.define("necromancerSoulJar", true);
        NecroRobeUndead = builder.define("necroRobeUndead", false);
        UndeadMinionHealCost = builder.defineInRange("undeadMinionHealCost", 1, 0, Integer.MAX_VALUE);
        UndeadMinionHealTime = builder.defineInRange("undeadMinionHealTime", 1, 0, Integer.MAX_VALUE);
        UndeadMinionHealAmount = builder.defineInRange("undeadMinionHealAmount", 1.0D, 0.0D, Double.MAX_VALUE);
        WaterMinionHeal = builder.define("waterMinionHeal", true);
        WaterMinionHealCost = builder.defineInRange("waterMinionHealCost", 1, 0, Integer.MAX_VALUE);
        WaterMinionHealTime = builder.defineInRange("waterMinionHealTime", 1, 0, Integer.MAX_VALUE);
        WaterMinionHealAmount = builder.defineInRange("waterMinionHealAmount", 1.0D, 0.0D, Double.MAX_VALUE);
        NaturalMinionHeal = builder.define("naturalMinionHeal", true);
        NaturalMinionHealCost = builder.defineInRange("naturalMinionHealCost", 1, 0, Integer.MAX_VALUE);
        NaturalMinionHealTime = builder.defineInRange("naturalMinionHealTime", 1, 0, Integer.MAX_VALUE);
        NaturalMinionHealAmount = builder.defineInRange("naturalMinionHealAmount", 1.0D, 0.0D, Double.MAX_VALUE);
        GeoMinionHeal = builder.define("geoMinionHeal", true);
        GeoMinionHealCost = builder.defineInRange("geoMinionHealCost", 1, 0, Integer.MAX_VALUE);
        GeoMinionHealTime = builder.defineInRange("geoMinionHealTime", 1, 0, Integer.MAX_VALUE);
        GeoMinionHealAmount = builder.defineInRange("geoMinionHealAmount", 1.0D, 0.0D, Double.MAX_VALUE);
        FrostMinionHeal = builder.define("frostMinionHeal", true);
        FrostMinionHealCost = builder.defineInRange("frostMinionHealCost", 1, 0, Integer.MAX_VALUE);
        FrostMinionHealTime = builder.defineInRange("frostMinionHealTime", 1, 0, Integer.MAX_VALUE);
        FrostMinionHealAmount = builder.defineInRange("frostMinionHealAmount", 1.0D, 0.0D, Double.MAX_VALUE);
        WindMinionHeal = builder.define("windMinionHeal", true);
        WindMinionHealCost = builder.defineInRange("windMinionHealCost", 1, 0, Integer.MAX_VALUE);
        WindMinionHealTime = builder.defineInRange("windMinionHealTime", 1, 0, Integer.MAX_VALUE);
        WindMinionHealAmount = builder.defineInRange("windMinionHealAmount", 1.0D, 0.0D, Double.MAX_VALUE);
        StormMinionHeal = builder.define("stormMinionHeal", true);
        StormMinionHealCost = builder.defineInRange("stormMinionHealCost", 1, 0, Integer.MAX_VALUE);
        StormMinionHealTime = builder.defineInRange("stormMinionHealTime", 1, 0, Integer.MAX_VALUE);
        StormMinionHealAmount = builder.defineInRange("stormMinionHealAmount", 1.0D, 0.0D, Double.MAX_VALUE);
        NetherMinionHeal = builder.define("netherMinionHeal", true);
        NetherMinionHealCost = builder.defineInRange("netherMinionHealCost", 1, 0, Integer.MAX_VALUE);
        NetherMinionHealTime = builder.defineInRange("netherMinionHealTime", 1, 0, Integer.MAX_VALUE);
        NetherMinionHealAmount = builder.defineInRange("netherMinionHealAmount", 1.0D, 0.0D, Double.MAX_VALUE);
        VoidMinionHeal = builder.define("voidMinionHeal", true);
        VoidMinionHealCost = builder.defineInRange("voidMinionHealCost", 1, 0, Integer.MAX_VALUE);
        VoidMinionHealTime = builder.defineInRange("voidMinionHealTime", 1, 0, Integer.MAX_VALUE);
        VoidMinionHealAmount = builder.defineInRange("voidMinionHealAmount", 1.0D, 0.0D, Double.MAX_VALUE);
        RedstoneMonstrosityTexture = builder.define("redstoneMonstrosityTexture", true);
    }

    private MobsConfig() {
    }
}
