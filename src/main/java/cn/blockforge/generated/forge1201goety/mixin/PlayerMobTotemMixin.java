package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 原版先检查双手，原版未触发时才交给对应模组的适配器。 */
@Mixin(value = LivingEntity.class, remap = false)
abstract class PlayerMobTotemMixin {
    @Inject(method = {"m_21262_", "checkTotemDeathProtection"}, at = @At("HEAD"), require = 1)
    private void supreme$borrowTotem(DamageSource source, CallbackInfoReturnable<Boolean> result) {
        if ((Object) this instanceof PlayerMobServant servant) servant.totems.begin(source);
    }

    @Inject(method = {"m_21262_", "checkTotemDeathProtection"}, at = @At("RETURN"), cancellable = true, require = 1)
    private void supreme$returnOffhand(DamageSource source, CallbackInfoReturnable<Boolean> result) {
        if ((Object) this instanceof PlayerMobServant servant && servant.totems.finish(source, result.getReturnValueZ())) {
            result.setReturnValue(true);
        }
    }
}
