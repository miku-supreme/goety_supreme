package mezz.jei.api.registration;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public interface IRecipeRegistration {
    default void addItemStackInfo(ItemStack stack, Component... components) {
    }
}
