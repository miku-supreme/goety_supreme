package com.Polarice3.Goety.common.entities.ai;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

public class SummonTargetGoal extends NearestAttackableTargetGoal<LivingEntity> {
    public SummonTargetGoal(Mob mob) {
        super(mob, LivingEntity.class, 5, true, false, predicate(mob));
    }

    public SummonTargetGoal(Mob mob, Predicate<LivingEntity> filter) {
        super(mob, LivingEntity.class, 5, true, false, filter);
    }

    public SummonTargetGoal(Mob mob, boolean mustSee, boolean mustReach) {
        super(mob, LivingEntity.class, 5, mustSee, mustReach, predicate(mob));
    }

    public SummonTargetGoal(Mob mob, boolean mustSee, boolean mustReach, Predicate<LivingEntity> filter) {
        super(mob, LivingEntity.class, 5, mustSee, mustReach, filter);
    }

    public SummonTargetGoal(Mob mob, int randomInterval, boolean mustSee, boolean mustReach,
            Predicate<LivingEntity> filter) {
        super(mob, LivingEntity.class, randomInterval, mustSee, mustReach, filter);
    }

    public static Predicate<LivingEntity> predicate(LivingEntity entity) {
        return candidate -> com.Polarice3.Goety.utils.MobUtil.isOwnedTargetable(entity, candidate);
    }
}
