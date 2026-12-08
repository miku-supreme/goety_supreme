package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.common.research.Research;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class SEHelper {
    private SEHelper() {
    }

    public static int getSoulGiven(LivingEntity entity) {
        return 0;
    }

    public static boolean getSoulsAmount(Player player, int amount) {
        return true;
    }

    public static int getSESouls(Player player) {
        return 0;
    }

    public static void decreaseSouls(Player player, int amount) {
    }

    public static void increaseSouls(Player player, int amount) {
    }

    public static boolean hasResearch(Player player, Research research) {
        return false;
    }

    public static boolean addResearch(Player player, Research research) {
        return true;
    }

    public static void addCooldown(Player player, Item item, int duration) {
    }

    public static void addSpecificCooldown(Player player, ItemStack stack, int duration) {
    }

    public static boolean isOnCooldown(Player player, ItemStack stack) {
        return false;
    }
}
