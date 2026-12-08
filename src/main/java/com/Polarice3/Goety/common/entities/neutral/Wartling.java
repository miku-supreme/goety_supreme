package com.Polarice3.Goety.common.entities.neutral;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Wartling extends Owned {

    public Wartling(EntityType<? extends Wartling> entityType, Level level) {
        super(entityType, level);
    }

    public void setLimitedLife(int life) {
    }

    public void setStoredEffect(MobEffectInstance effect) {
    }

    public boolean isLimitedLife() {
        return false;
    }
}
