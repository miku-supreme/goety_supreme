package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandFocusContext;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WandUtil.class, remap = false)
public abstract class ServantCastingFocusMixin {
    @Inject(method = "findFocus(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void supreme$selectedFocus(LivingEntity caster, CallbackInfoReturnable<ItemStack> result) {
        if (!(caster instanceof PlayerMobServant)) return;
        ItemStack focus = PlayerMobWandFocusContext.forCaster(caster);
        if (focus != null) result.setReturnValue(focus);
    }
}
