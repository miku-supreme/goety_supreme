package com.Polarice3.Goety.utils;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class CuriosFinder {
    private CuriosFinder() {
    }

    public static ItemStack findCurio(LivingEntity entity, Item item) { return ItemStack.EMPTY; }

    public static ItemStack findCurio(LivingEntity entity,
            java.util.function.Predicate<ItemStack> filter) { return ItemStack.EMPTY; }

    public static boolean hasCurio(LivingEntity entity, Item item) { return false; }

    public static boolean hasCurio(LivingEntity entity,
            java.util.function.Predicate<ItemStack> filter) { return false; }

    public static boolean hasDarkRobe(LivingEntity entity) { return false; }
    public static boolean hasIllusionRobe(LivingEntity entity) { return false; }
    public static boolean hasWitchRobe(LivingEntity entity) { return false; }
    public static boolean hasWarlockRobe(LivingEntity entity) { return false; }
    public static boolean hasWildRobe(LivingEntity entity) { return false; }
    public static boolean hasWildSet(LivingEntity entity) { return false; }
    public static boolean hasGeoRobe(LivingEntity entity) { return false; }
    public static boolean hasVoidRobe(LivingEntity entity) { return false; }
    public static boolean hasNetherRobe(LivingEntity entity) { return false; }
    public static boolean hasNetherSet(LivingEntity entity) { return false; }
    public static boolean hasUnholyRobe(LivingEntity entity) { return false; }
    public static boolean hasUnholySet(LivingEntity entity) { return false; }
    public static boolean hasNamelessCape(LivingEntity entity) { return false; }
    public static boolean hasNamelessSet(LivingEntity entity) { return false; }
    public static boolean hasUndeadCape(LivingEntity entity) { return false; }
    public static boolean hasNecroCape(LivingEntity entity) { return false; }
    public static boolean hasNecroSet(LivingEntity entity) { return false; }
    public static boolean hasFrostRobes(LivingEntity entity) { return false; }
    public static boolean hasWindyRobes(LivingEntity entity) { return false; }
    public static boolean hasWindRobes(LivingEntity entity) { return false; }
    public static boolean hasStormRobes(LivingEntity entity) { return false; }
    public static boolean hasAbyssRobes(LivingEntity entity) { return false; }

    public static boolean hasFrostCrown(LivingEntity entity) { return false; }
    public static boolean hasWindCrown(LivingEntity entity) { return false; }
    public static boolean hasStormCrown(LivingEntity entity) { return false; }
    public static boolean hasWildCrown(LivingEntity entity) { return false; }
    public static boolean hasAbyssCrown(LivingEntity entity) { return false; }
    public static boolean hasVoidCrown(LivingEntity entity) { return false; }
    public static boolean hasNetherCrown(LivingEntity entity) { return false; }
    public static boolean hasUndeadCrown(LivingEntity entity) { return false; }
    public static boolean hasNamelessCrown(LivingEntity entity) { return false; }
    public static boolean hasUnholyHat(LivingEntity entity) { return false; }
    public static boolean hasAmethystNecklace(LivingEntity entity) { return false; }

    public static boolean neutralNamelessSet(LivingEntity entity) { return false; }
    public static boolean validNecroUndead(LivingEntity entity) { return false; }
    public static boolean validNamelessUndead(LivingEntity entity) { return false; }
}
