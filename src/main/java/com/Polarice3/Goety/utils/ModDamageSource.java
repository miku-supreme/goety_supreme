package com.Polarice3.Goety.utils;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public final class ModDamageSource {
    public static final ResourceKey<DamageType> SUMMON = null;

    public static final ResourceKey<DamageType> DISMISSED = null;

    private ModDamageSource() {
    }

    public static DamageSource ownedDamageSource(Level level, ResourceKey<DamageType> type,
            Entity entity, LivingEntity owner) {
        return new DamageSource(level.damageSources().generic().typeHolder(), entity);
    }

    public static DamageSource summonAttack(LivingEntity attacker, LivingEntity owner) {
        return new DamageSource(attacker.level().damageSources().generic().typeHolder(), attacker);
    }

    public static DamageSource directFreeze(LivingEntity caster) {
        return new DamageSource(caster.level().damageSources().generic().typeHolder(), caster);
    }

    public static DamageSource hellfire(Entity entity, Entity owner) {
        return new DamageSource(entity.level().damageSources().generic().typeHolder(), entity);
    }

    public static final ResourceKey<DamageType> FIRE_BREATH = null;

    public static DamageSource magicFireBreath(Entity entity, Entity owner) {
        return new DamageSource(entity.level().damageSources().generic().typeHolder(), entity);
    }

    public static boolean isMagicFire(DamageSource source) {
        return false;
    }

    public static DamageSource getDamageSource(Level level, ResourceKey<DamageType> type) {
        return new DamageSource(level.damageSources().generic().typeHolder());
    }

    public static DamageSource getDamageSource(Level level, ResourceKey<DamageType> type,
            net.minecraft.world.entity.EntityType<?>... damagers) {
        return new DamageSource(level.damageSources().generic().typeHolder());
    }

    public static boolean freezeAttacks(DamageSource source) {
        return false;
    }

    public static boolean hellfireAttacks(DamageSource source) {
        return false;
    }
}
