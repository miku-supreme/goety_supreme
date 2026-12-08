package com.Polarice3.Goety.common.entities.ai;

import com.Polarice3.Goety.api.entities.IOwned;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;

public class ServantHurtByTargetGoal extends HurtByTargetGoal {
    public ServantHurtByTargetGoal(PathfinderMob mob, Class<?>... excludedReinforcementTypes) {
        super(mob, excludedReinforcementTypes);
    }

    @Override
    public boolean canUse() {
        if (mob instanceof IOwned owned && mob.getLastHurtByMob() instanceof IOwned hurtBy
                && owned.getOwnerId() != null && owned.getOwnerId().equals(hurtBy.getOwnerId())) {
            return false;
        }
        return super.canUse();
    }
}
