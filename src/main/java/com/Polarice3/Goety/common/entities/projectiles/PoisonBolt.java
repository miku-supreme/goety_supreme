package com.Polarice3.Goety.common.entities.projectiles;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;

public class PoisonBolt extends AbstractHurtingProjectile {

    public PoisonBolt(EntityType<? extends AbstractHurtingProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public PoisonBolt(LivingEntity shooter, double dx, double dy, double dz, Level level) {
        super(null, level);
        this.setOwner(shooter);
    }

    public void setExtraDamage(float extraDamage) {
    }

    public float getExtraDamage() {
        return 0.0F;
    }
}
