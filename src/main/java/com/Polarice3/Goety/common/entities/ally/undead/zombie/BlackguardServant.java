package com.Polarice3.Goety.common.entities.ally.undead.zombie;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class BlackguardServant extends Summoned {
    public BlackguardServant(EntityType<? extends Summoned> type, Level level) {
        super(type, level);
    }

    public boolean hasShield() {
        throw new IllegalStateException("Replaced by the Goety class at runtime");
    }

    public void setShield(boolean shield) {
        throw new IllegalStateException("Replaced by the Goety class at runtime");
    }

    public int getShieldHealth() {
        throw new IllegalStateException("Replaced by the Goety class at runtime");
    }

    public void setShieldHealth(int shieldHealth) {
        throw new IllegalStateException("Replaced by the Goety class at runtime");
    }

    public void destroyShield() {
        throw new IllegalStateException("Replaced by the Goety class at runtime");
    }
}
