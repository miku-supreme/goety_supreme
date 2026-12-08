package com.Polarice3.Goety.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ItemConfig {
    public static final ForgeConfigSpec.ConfigValue<Integer> ReviveSecondsCool;

    public static final ForgeConfigSpec.ConfigValue<Double> BladeOfEnderDamage;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        ReviveSecondsCool = builder
                .comment("How many seconds until a revival item can be used when the servant dies, "
                        + "ie, Soul Jars, Howling Souls, Default: 90")
                .defineInRange("reviveSecondsCool", 90, 0, Integer.MAX_VALUE);
        BladeOfEnderDamage = builder
                .comment("How much damage the Blade of Ender's slash deals, Default: 9.0")
                .defineInRange("bladeOfEnderDamage", 9.0D, 0.0D, Double.MAX_VALUE);
    }

    private ItemConfig() {
    }
}
