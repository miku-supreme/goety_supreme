package com.Polarice3.Goety.common.entities.ally;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class GuardianServant extends Summoned {
    public GuardianServant(EntityType<? extends Summoned> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public void targetSelectGoal() {
    }

    @Override
    public void targetRetaliateGoal() {
    }

    public int getAttackDuration() {
        return 80;
    }
}
