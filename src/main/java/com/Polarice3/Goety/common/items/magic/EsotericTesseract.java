package com.Polarice3.Goety.common.items.magic;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class EsotericTesseract extends Item {

    public EsotericTesseract() {
        super(new Item.Properties());
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity target) {
        return false;
    }

    public static int getServantsInTesseract(ItemStack stack) {
        return 0;
    }

    public static boolean isSmall(Mob mob) {
        return false;
    }

    public static boolean isMedium(Mob mob) {
        return false;
    }

    public static boolean isLarge(Mob mob) {
        return false;
    }
}
