package com.Polarice3.Goety.common.entities.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class SummonCircleBoss extends AreaEffectCloud {

    public Entity entity;

    public SummonCircleBoss(Level level, BlockPos pos, Entity entity) {
        super(level, pos.getX(), pos.getY(), pos.getZ());
        this.entity = entity;
    }

    public void setLifeSpan(int lifeSpan) {
    }

    public int getLifeSpan() {
        return 0;
    }
}
