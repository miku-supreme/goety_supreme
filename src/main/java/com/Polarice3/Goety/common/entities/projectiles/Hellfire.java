package com.Polarice3.Goety.common.entities.projectiles;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class Hellfire extends Entity {

    public int lifeTicks = 200;

    public Hellfire(EntityType<? extends Entity> type, Level level) {
        super(type, level);
    }

    public Hellfire(Level world, Vec3 pos, LivingEntity owner) {
        super(EntityType.AREA_EFFECT_CLOUD, world);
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
}
