package com.jerotes.jerotes.goal;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

public class JerotesSpearUseGoal<T extends PathfinderMob> extends Goal {
    public JerotesSpearUseGoal(T mob, double speedModifierWhenCharging,
            double speedModifierWhenRepositioning, float attackRadius, float targetInRange) {
    }

    public JerotesSpearUseGoal(T mob, double speedModifierWhenCharging,
            double speedModifierWhenRepositioning, float attackRadius, float targetInRange,
            boolean canNormalAttack) {
    }

    public JerotesSpearUseGoal(T mob, double speedModifierWhenCharging,
            double speedModifierWhenRepositioning, float attackRadius, float targetInRange,
            boolean canNormalAttack, boolean canChargeAttack) {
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
