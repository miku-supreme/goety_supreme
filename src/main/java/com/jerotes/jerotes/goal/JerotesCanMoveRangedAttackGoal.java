package com.jerotes.jerotes.goal;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.RangedAttackMob;

public class JerotesCanMoveRangedAttackGoal extends Goal {

    public JerotesCanMoveRangedAttackGoal(RangedAttackMob mob, double speedModifier,
            int attackIntervalMin, float attackRadiusSqr) {
    }

    public JerotesCanMoveRangedAttackGoal(RangedAttackMob mob, double speedModifier,
            int attackIntervalMin, int attackIntervalMax, float attackRadiusSqr) {
    }

    @Override
    public boolean canUse() {
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
    }

    @Override
    public void stop() {
    }

    @Override
    public void tick() {
    }
}
