package com.Polarice3.Goety.common.entities.projectiles;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class BioMine extends Entity {

    public BioMine(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public void setLifeTicks(int ticks) {
    }

    public int getLifeTicks() {
        return 0;
    }

    public void setOwner(Entity owner) {
    }

    public void setExtraDamage(float value) {
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
    }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getAddEntityPacket() {
        return null;
    }
}
