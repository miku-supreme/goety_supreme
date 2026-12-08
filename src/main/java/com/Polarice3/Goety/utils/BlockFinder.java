package com.Polarice3.Goety.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public final class BlockFinder {
    private BlockFinder() {
    }

    public static BlockPos SummonRadius(BlockPos origin, Entity entity, Level level) {
        return origin == null ? null : origin;
    }

    public static BlockPos SummonRadius(BlockPos origin, Entity entity, Level level, int radius, int attempts) {
        return origin == null ? null : origin;
    }

    public static BlockPos SummonWaterRadius(BlockPos origin, LivingEntity entity, Level level) {
        return origin == null ? null : origin;
    }

    public static BlockPos SummonWaterRadius(BlockPos origin, LivingEntity entity, Level level,
            int radius, int attempts) {
        return origin == null ? null : origin;
    }

    public static double moveDownToGround(Entity entity) {
        return entity == null ? 0.0D : entity.getY();
    }
}
