package com.Polarice3.Goety.common.entities.projectiles;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;

public class HellBlast extends SmallFireball {

    public HellBlast(double x, double y, double z, double dx, double dy, double dz, Level level) {
        super(EntityType.SMALL_FIREBALL, level);
    }

    public void setDamage(float damage) {
    }

    public void setRadius(float radius) {
    }

    public void setFiery(int fiery) {
    }
}
