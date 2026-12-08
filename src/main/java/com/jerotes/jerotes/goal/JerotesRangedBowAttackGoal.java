package com.jerotes.jerotes.goal;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.RangedAttackMob;

public class JerotesRangedBowAttackGoal<T extends Mob & RangedAttackMob> extends Goal {

    public JerotesRangedBowAttackGoal(T mob, double speedModifier, int attackInterval,
            float attackRadiusSqr) {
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
