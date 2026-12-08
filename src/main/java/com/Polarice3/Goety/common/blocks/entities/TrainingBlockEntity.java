package com.Polarice3.Goety.common.blocks.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TrainingBlockEntity extends BlockEntity {

    public TrainingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void setVariant(ItemStack itemStack, Level level, BlockPos blockPos) {
    }

    public EntityType<?> getTrainMob() {
        return null;
    }

    public void setEntityType(EntityType<?> entityType) {
    }
}
