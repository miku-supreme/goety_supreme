package com.Polarice3.Goety.common.entities.hostile;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Wight extends Summoned {

    public Wight(EntityType<? extends Wight> entityType, Level level) {
        super(entityType, level);
    }

    public boolean isScreaming() {
        return false;
    }

    public boolean isHiding() {
        return false;
    }

    public boolean isHallucination() {
        return false;
    }
}
