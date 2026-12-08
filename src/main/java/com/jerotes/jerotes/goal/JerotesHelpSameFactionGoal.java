package com.jerotes.jerotes.goal;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

public class JerotesHelpSameFactionGoal extends NearestAttackableTargetGoal<LivingEntity> {

    public JerotesHelpSameFactionGoal(Mob mob, Class<LivingEntity> type, boolean mustReach,
            boolean mustSee, Predicate<LivingEntity> predicate) {
        super(mob, type, 10, mustReach, mustSee, predicate);
    }
}
