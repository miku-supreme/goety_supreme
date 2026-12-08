package com.Polarice3.Goety.common.entities.util;

import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class SummonApostle extends AreaEffectCloud {

    public SummonApostle(EntityType<?> type, Level level) {
        super(level, 0.0D, 0.0D, 0.0D);
    }
}
