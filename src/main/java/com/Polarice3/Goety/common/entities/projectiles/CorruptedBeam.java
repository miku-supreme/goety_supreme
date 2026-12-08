package com.Polarice3.Goety.common.entities.projectiles;

import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class CorruptedBeam extends AreaEffectCloud {

    public CorruptedBeam(EntityType<?> entityType, Level level) {
        super(EntityType.AREA_EFFECT_CLOUD, level);
    }

    public CorruptedBeam(EntityType<?> entityType, Level level, LivingEntity owner) {
        super(EntityType.AREA_EFFECT_CLOUD, level);
    }

    public void setExtraDamage(float extraDamage) {
    }

    public float extraDamage;

    public boolean itemBase;

    public void setItemBase(boolean itemBase) {
    }

    public double beamTraceDistance(double maxDistance, float partialTick, boolean hitBlocks) {
        return 0.0D;
    }

    public net.minecraft.world.phys.HitResult beamTraceResult(double maxDistance, float partialTick, boolean hitBlocks) {
        return net.minecraft.world.phys.BlockHitResult.miss(net.minecraft.world.phys.Vec3.ZERO,
                net.minecraft.core.Direction.UP, net.minecraft.core.BlockPos.ZERO);
    }

    public float getBeamWidth() {
        return 0.2F;
    }

    public net.minecraft.world.phys.Vec3 getOffsetVector(LivingEntity owner, float partialTick) {
        return net.minecraft.world.phys.Vec3.ZERO;
    }
}
