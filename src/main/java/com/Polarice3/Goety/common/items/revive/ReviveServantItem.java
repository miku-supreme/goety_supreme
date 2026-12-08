package com.Polarice3.Goety.common.items.revive;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ReviveServantItem extends Item {

    public ReviveServantItem(Properties properties) {
        super(properties);
    }

    public static void setSummon(Entity entity, ItemStack stack) {
    }

    public static Entity getSummon(ItemStack stack, Level level) {
        return null;
    }

    public static void setOwnerName(LivingEntity owner, ItemStack stack) {
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
    }
}
