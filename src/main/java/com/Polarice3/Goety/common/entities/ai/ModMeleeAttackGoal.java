package com.Polarice3.Goety.common.entities.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

public class ModMeleeAttackGoal extends Goal {
    public final PathfinderMob mob;

    public ModMeleeAttackGoal(PathfinderMob mob, double speedModifier, boolean followingTargetEvenIfNotSeen) {
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        return false;
    }

    protected double getAttackReachSqr(LivingEntity target) {
        return 0.0D;
    }
}
