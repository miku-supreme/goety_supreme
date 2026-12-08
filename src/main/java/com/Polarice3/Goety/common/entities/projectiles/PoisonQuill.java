package com.Polarice3.Goety.common.entities.projectiles;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;

public class PoisonQuill extends Arrow {

    public PoisonQuill(Level level, LivingEntity shooter) {
        super(level, shooter);
    }

    public void setExtraDamage(float damage) {
    }

    public void setDuration(int duration) {
    }

    public void setSpear(boolean spear, int pierceLevel) {
    }
}
