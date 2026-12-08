package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.magic.ISpell;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

public class MagicFocus extends Item implements IFocus {
    public ISpell spell;
    public int soulCost;

    public MagicFocus(ISpell spell) {
        super(new Item.Properties().stacksTo(1));
        this.spell = spell;
        this.soulCost = spell.defaultSoulCost();
    }

    @Override
    public ISpell getSpell() { return spell; }

    @Override
    public boolean isEnchantable(ItemStack stack) { return stack.getCount() == 1; }

    @Override
    public int getEnchantmentValue(ItemStack stack) { return 1; }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return spell != null && spell.acceptedEnchantments().contains(enchantment);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
    }

    public void addInformationAfterShift(List<Component> tooltip) { }
}
