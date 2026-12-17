package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.item.HellfireSaberItem;
import cn.blockforge.generated.goetysupreme.item.OvergrowthCoreItem;
import cn.blockforge.generated.goetysupreme.item.WitherWarlordHelmetItem;
import com.Polarice3.Goety.common.ritual.Ritual;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = Ritual.class, remap = false)
public abstract class GoetyRitualOvergrowthCoreMixin {

    @Redirect(
            method = "consumeAdditionalIngredientFromPedestal",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;hasCraftingRemainingItem()Z"),
            remap = false,
            require = 0)
    private boolean goetySupreme$consumeRitualIngredient(ItemStack stack) {
        if (stack.getItem() instanceof OvergrowthCoreItem) return false;
        if (stack.getItem() instanceof WitherWarlordHelmetItem || stack.getItem() instanceof HellfireSaberItem) {
            // 战盔与军刀只在召唤黑大帅仆从时献祭；其他仪式统一交回物品本身的返还规则。
            net.minecraft.world.item.crafting.Recipe<?> recipe = ((Ritual) (Object) this).getRecipe();
            if (recipe != null && "goety_supreme:ritual_summon_wither_warlord_servant".equals(recipe.getId().toString())) {
                return false;
            }
        }
        return stack.hasCraftingRemainingItem();
    }
}
