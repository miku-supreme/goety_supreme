package com.Polarice3.Goety.common.entities.util;

import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class TridentStorm extends AreaEffectCloud {

    public TridentStorm(EntityType<?> entityType, Level level) {
        super(level, 0.0D, 0.0D, 0.0D);
    }

    public void setWarmUp(int warmUp) {
    }

    public int getWarmUp() {
        return 0;
    }

    public void setExtraDamage(float extraDamage) {
    }

    public float getExtraDamage() {
        return 0.0F;
    }

    public int delay;
}
