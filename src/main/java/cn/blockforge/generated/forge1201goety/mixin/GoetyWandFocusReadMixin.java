package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.PlayerMobWandFocusContext;
import com.Polarice3.Goety.api.items.magic.IWand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 仅在玩家生物仆从施法栈内把 Goety 的焦点读取转到已选中的外置聚晶。 */
@Mixin(value = IWand.class, remap = false)
public interface GoetyWandFocusReadMixin {
    @Inject(
            method = "resolveFocus(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0)
    private static void goetySupreme$resolveServantFocus(ItemStack wand,
            net.minecraft.world.entity.LivingEntity holder,
            CallbackInfoReturnable<ItemStack> callback) {
        ItemStack focus = PlayerMobWandFocusContext.resolve(wand);
        if (focus != null) {
            callback.setReturnValue(focus);
        }
    }

    @Inject(
            method = "getFocus(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private static void goetySupreme$readServantFocus(ItemStack wand,
            CallbackInfoReturnable<ItemStack> callback) {
        ItemStack focus = PlayerMobWandFocusContext.resolve(wand);
        if (focus != null) {
            callback.setReturnValue(focus);
        }
    }
}
