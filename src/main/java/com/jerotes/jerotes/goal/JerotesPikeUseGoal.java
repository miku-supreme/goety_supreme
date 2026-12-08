package com.jerotes.jerotes.goal;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

public class JerotesPikeUseGoal extends Goal {
    public JerotesPikeUseGoal(PathfinderMob mob, double speedModifier,
            boolean followingTargetEvenIfNotSeen) {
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
