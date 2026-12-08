package com.Polarice3.Goety.common.entities.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ModFallingBlock extends Entity {

    public ModFallingBlock(EntityType<?> entityTypeIn, Level worldIn) {
        super(entityTypeIn, worldIn);
    }

    public ModFallingBlock(Level worldIn, int duration, BlockState blockState) {
        super(null, worldIn);
    }

    public ModFallingBlock(Level worldIn, BlockState blockState, float popUp) {
        super(null, worldIn);
    }

    public ModFallingBlock(Level worldIn, Vec3 vec3, BlockState blockState, float popUp) {
        super(null, worldIn);
    }

    public ModFallingBlock(Level worldIn, double x, double y, double z, BlockState blockState, int duration) {
        super(null, worldIn);
    }

    public void setBlock(BlockState block) {
    }

    public BlockState getBlock() {
        return Blocks.DIRT.defaultBlockState();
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
}
