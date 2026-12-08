package com.jerotes.jerotes.item.Interface;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;

public interface JerotesItemThrownJavelinUse {

    default boolean isJerotesThrownJavelin() {
        return true;
    }

    Projectile JerotesThrownJavelin(LivingEntity entity, ItemStack stack);

    default boolean JerotesNormalThrownJavelin() {
        return true;
    }

    default boolean JerotesThrownJavelinCanRange() {
        return true;
    }

    default float getJavelinSpeed() {
        return 2.5F;
    }

    default void JerotesNotNormalThrownJavelinUse() {
    }
}
