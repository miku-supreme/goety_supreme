package com.Polarice3.Goety.common.entities.neutral;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class AbstractCairnNecromancer extends AbstractNecromancer {

    public AbstractCairnNecromancer(EntityType<? extends AbstractNecromancer> entityType, Level level) {
        super(entityType, level);
    }

    public void summonSpells(int priority) {
    }

    public void performRangedAttack(LivingEntity target, float power) {
    }
}
