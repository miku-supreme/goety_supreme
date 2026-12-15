package com.Polarice3.Goety.api.items.magic;

import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.api.magic.SpellType;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public interface IWand {
    static ItemStack getFocus(ItemStack stack) {
        return ItemStack.EMPTY;
    }

    static IFocus getMagicFocus(ItemStack stack) {
        return null;
    }

    default ISpell getSpell(ItemStack stack) {
        IFocus focus = getMagicFocus(stack);
        return focus == null ? null : focus.getSpell();
    }

    default List<SpellType> getSpellTypes() {
        return java.util.Collections.emptyList();
    }
}
