package com.Polarice3.Goety.common.entities.neutral;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public abstract class AbstractVine extends Owned {

    public AbstractVine(EntityType<? extends Owned> entityType, Level level) {
        super(entityType, level);
    }

    public void setPerpetual(boolean perpetual) {
    }

    public void setWarmup(int ticks) {
    }

    public void setProximity(boolean proximity) {
    }

    public void setLifeSpan(int lifeSpan) {
    }

    public int getLifeSpan() {
        return 0;
    }
}
