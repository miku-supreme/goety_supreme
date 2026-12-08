package com.Polarice3.Goety.common.entities.util;

import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class MagicLightningTrap extends AreaEffectCloud {

    public MagicLightningTrap(Level level, double x, double y, double z) {
        super(level, x, y, z);
    }

    public void setDamage(float damage) {
    }

    public float getDamage() {
        return 0.0F;
    }

    public void setColor(int color) {
    }

    public int getColor() {
        return 0;
    }

    public float radius() {
        return 0.0F;
    }

    @Override
    public void setOwner(LivingEntity owner) {
    }
}
