package com.Polarice3.Goety.common.entities.projectiles;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;

public class HauntedSkullProjectile extends SmallFireball {

    public HauntedSkullProjectile(LivingEntity shooter, double xPower, double yPower, double zPower, Level level) {
        super(EntityType.SMALL_FIREBALL, level);
    }

    public void setDamage(double damage) {
    }

    public void defaultExplosionAndDamage() {
    }
}
