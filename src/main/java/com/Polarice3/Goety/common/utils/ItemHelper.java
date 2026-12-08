package com.Polarice3.Goety.common.utils;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class ItemHelper {
    private ItemHelper() {
    }

    public static void hurtAndBreak(ItemStack stack, int amount, LivingEntity entity) {
        stack.hurtAndBreak(amount, entity, e -> {});
    }
}
