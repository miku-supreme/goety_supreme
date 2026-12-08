package com.Polarice3.Goety.common.entities.projectiles;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;

public class SoulBolt extends SmallFireball {

    public SoulBolt(LivingEntity shooter, double xPower, double yPower, double zPower, Level level) {
        super(EntityType.SMALL_FIREBALL, level);
    }

    public void setExtraDamage(float damage) {
    }

    public void setNecro(boolean necro) {
    }
}
