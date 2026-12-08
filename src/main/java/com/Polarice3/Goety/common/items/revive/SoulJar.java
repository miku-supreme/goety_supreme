package com.Polarice3.Goety.common.items.revive;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class SoulJar extends Item {
    public static final String TAG_CAIRN = "Cairn";
    public static final String TAG_MOSSY = "Mossy";
    public static final String TAG_DROWNED = "Drowned";
    public static final String TAG_WITHER = "Wither";

    public SoulJar() {
        super(new Item.Properties());
    }

    public static boolean isCairn(ItemStack stack) {
        return hasVariant(stack, TAG_CAIRN);
    }

    public static boolean isMossy(ItemStack stack) {
        return hasVariant(stack, TAG_MOSSY);
    }

    public static boolean isDrowned(ItemStack stack) {
        return hasVariant(stack, TAG_DROWNED);
    }

    public static boolean isWither(ItemStack stack) {
        return hasVariant(stack, TAG_WITHER);
    }

    private static boolean hasVariant(ItemStack stack, String key) {
        return stack.hasTag() && stack.getTag().getBoolean(key);
    }
}
