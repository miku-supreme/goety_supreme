package com.Polarice3.Goety.common.entities.ally.undead.skeleton;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public abstract class AbstractSkeletonServant extends Summoned implements RangedAttackMob {
    protected AbstractSkeletonServant(EntityType<? extends Summoned> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Summoned.createMobAttributes();
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
    }

    protected AbstractArrow getMobArrow(ItemStack projectile, float power) {
        return null;
    }

    public double getArrowPower() {
        return 0.0D;
    }

    public double getBaseRangeDamage() {
        return 0.0D;
    }

    public boolean canUseBow() {
        return false;
    }

    public net.minecraft.sounds.SoundEvent getShootSound() {
        return null;
    }
}
