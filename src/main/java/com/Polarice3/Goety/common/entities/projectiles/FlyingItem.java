package com.Polarice3.Goety.common.entities.projectiles;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FlyingItem extends Entity implements ItemSupplier {
    public FlyingItem(EntityType<? extends FlyingItem> type, Level level) {
        super(type, level);
    }

    public FlyingItem(EntityType<? extends FlyingItem> type, Level level, double x, double y, double z) {
        super(type, level);
        this.setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    public void setOwner(LivingEntity owner) {
    }

    public void setItem(ItemStack stack) {
    }

    public void setParticle(ParticleOptions particle) {
    }

    public void setSecondsCool(int seconds) {
    }

    public int getSecondsCool() {
        return 0;
    }

    @Override
    public ItemStack getItem() {
        return ItemStack.EMPTY;
    }
}
