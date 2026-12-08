package com.Polarice3.Goety.common.entities.ai;

import net.minecraft.world.entity.PathfinderMob;

public class NeutralZombieAttackGoal extends ModMeleeAttackGoal {
    public NeutralZombieAttackGoal(PathfinderMob mob, double speedModifier, boolean followingTargetEvenIfNotSeen) {
        super(mob, speedModifier, followingTargetEvenIfNotSeen);
    }
}
