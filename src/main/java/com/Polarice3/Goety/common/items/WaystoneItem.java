package com.Polarice3.Goety.common.items;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class WaystoneItem extends Item {

    public static final String TAG_POS = "Pos";
    public static final String TAG_DIMENSION = "Dimension";
    public static final String TAG_DIRECTION = "Direction";

    public WaystoneItem() {
        super(new Item.Properties());
    }

    public static boolean hasBlock(ItemStack stack) {
        return false;
    }

    public static GlobalPos getPosition(ItemStack stack) {
        return null;
    }

    public static GlobalPos getPosition(CompoundTag tag) {
        return null;
    }

    public static BlockPos getBlockPos(ItemStack stack) {
        return null;
    }
}
