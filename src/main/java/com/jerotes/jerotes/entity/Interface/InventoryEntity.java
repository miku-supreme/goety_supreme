package com.jerotes.jerotes.entity.Interface;

import net.minecraft.world.SimpleContainer;

public interface InventoryEntity {
    SimpleContainer mobInventory();

    int inventoryCount();

    boolean isCanChangeInventory();

    void setCanChangeInventory(boolean value);

    boolean isCanChangeMeleeOrRange();

    void setCanChangeMeleeOrRange(boolean value);
}
