package com.Polarice3.Goety.common.entities.neutral;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

public class Owned extends PathfinderMob {

    public Owned(EntityType<? extends Owned> entityType, Level level) {
        super(entityType, level);
    }

    public LivingEntity getTrueOwner() {
        return null;
    }

    public void setTrueOwner(LivingEntity owner) {
    }

    public void setHostile(boolean hostile) {
    }

    public boolean isHostile() {
        return false;
    }

    public void ownerHurtGoals() {
    }
}
