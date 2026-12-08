package com.Polarice3.Goety.api.magic;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface IChargingSpell extends ISpell {

    int Cooldown();

    default int Cooldown(LivingEntity caster, ItemStack wandStack, int shotsFired) {
        return Cooldown();
    }

    default boolean everCharge() {
        return false;
    }

    default int defaultCastUp() {
        return 0;
    }

    default int castUp(LivingEntity caster, ItemStack wandStack) {
        return defaultCastUp();
    }

    default int shotsNumber() {
        return 0;
    }

    default int shotsNumber(LivingEntity caster, ItemStack wandStack) {
        return shotsNumber();
    }
}
