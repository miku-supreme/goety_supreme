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
        if (stack.getItem() instanceof WitherWarlordHelmetItem) {
            // 只为盾卫聚晶放行 Goety 的基座返还；战盔自己提供保留耐久与附魔的副本。
            net.minecraft.world.item.crafting.Recipe<?> recipe = ((Ritual) (Object) this).getRecipe();
            return recipe != null && "goety_supreme:ritual_heartless_bulwark_guard_focus".equals(recipe.getId().toString())
                    && stack.hasCraftingRemainingItem();
        }
        if (stack.getItem() instanceof OvergrowthCoreItem
                || stack.getItem() instanceof HellfireSaberItem) {
            return false;
        }
        return stack.hasCraftingRemainingItem();
    }
}
