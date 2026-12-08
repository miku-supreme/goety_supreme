package com.Polarice3.Goety.api.entities;

import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;

public interface IOwned {
    LivingEntity getTrueOwner();
    UUID getOwnerId();
    void setOwnerId(UUID ownerId);
    void setTrueOwner(LivingEntity owner);
    void setHostile(boolean hostile);
    boolean isHostile();

    default void setOwnerClientId(int clientId) {
    }

    default void removeTrueOwner() {
        setOwnerId(null);
        setOwnerClientId(-1);
    }

    default void checkHostility() {
    }

    default void setNatural(boolean natural) {
    }

    default boolean isNatural() {
        return false;
    }

    default void setLimitedLife(int ticks) {
        setHasLifespan(true);
        setLifespan(ticks);
    }

    default void setHasLifespan(boolean hasLifespan) {
    }

    default boolean hasLifespan() {
        return false;
    }

    default void setLifespan(int ticks) {
    }

    default int getLifespan() {
        return 0;
    }

    default boolean isLimitedLife() {
        return hasLifespan();
    }

    default LivingEntity getMasterOwner() {
        return getTrueOwner();
    }

    default boolean isAllyWith(LivingEntity entity) {
        return entity != null && (entity == getTrueOwner() || entity.isAlliedTo(getTrueOwner()));
    }

    default void convertNewEquipment(net.minecraft.world.entity.Entity original) {
    }

    default int getSummonLimit(LivingEntity owner) {
        return 64;
    }

    default void lifeSpanDamage() {
        setLifespan(20);
        if (this instanceof LivingEntity living) {
            living.hurt(living.damageSources().genericKill(), 1.0F);
        }
    }

    default java.util.function.Predicate<net.minecraft.world.entity.Entity> summonPredicate() {
        if (this instanceof net.minecraft.world.entity.Mob) {
            return entity -> this.getClass().isAssignableFrom(entity.getClass());
        }
        return entity -> entity instanceof IOwned;
    }
}
