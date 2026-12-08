package com.Polarice3.Goety.init;

import com.Polarice3.Goety.api.magic.ISpell;
import net.minecraft.world.entity.LivingEntity;

public final class ModAttributes {
    private ModAttributes() {
    }

    public static int getPotency(LivingEntity entity) {
        return 0;
    }

    public static int getPotency(LivingEntity entity, ISpell spell) {
        return 0;
    }

    public static int getDuration(LivingEntity entity) {
        return 0;
    }

    public static int getRange(LivingEntity entity) {
        return 0;
    }

    public static double getRadius(LivingEntity entity) {
        return 0.0D;
    }

    public static int getBurning(LivingEntity entity) {
        return 0;
    }

    public static float getVelocity(LivingEntity entity) {
        return 0.0F;
    }

    public static double getCastingSpeed(LivingEntity entity) {
        return 1.0D;
    }

    public static double getCooldownDiscount(LivingEntity entity) {
        return 1.0D;
    }

    public static double getSoulDiscount(LivingEntity entity, ISpell spell) {
        return 1.0D;
    }
}
