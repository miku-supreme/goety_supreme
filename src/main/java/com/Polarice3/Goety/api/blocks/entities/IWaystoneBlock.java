package com.Polarice3.Goety.api.blocks.entities;

import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;

public interface IWaystoneBlock {

    default Direction getDirection() {
        return Direction.NORTH;
    }

    default GlobalPos getPosition() {
        return null;
    }

    default int getSoulCost() {
        return 0;
    }

    default boolean isShowBlock() {
        return false;
    }

    default void setShowBlock(boolean show) {
    }
}
