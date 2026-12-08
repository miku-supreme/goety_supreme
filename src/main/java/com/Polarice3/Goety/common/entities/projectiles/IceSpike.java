package com.Polarice3.Goety.common.entities.projectiles;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;

public class IceSpike extends SmallFireball {

    public IceSpike(LivingEntity shooter, Level level) {
        super(EntityType.SMALL_FIREBALL, level);
    }

    public IceSpike(EntityType<? extends SmallFireball> type, Level level) {
        super(type, level);
    }

    public void setExtraDamage(float damage) {
    }

    public void setRain(boolean rain) {
    }

    public boolean isRain() {
        return false;
    }
}
