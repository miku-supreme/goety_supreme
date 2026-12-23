package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 只在原版已判定需要检查死亡保护时借用图腾，效果与消耗完全由原版处理。 */
@Mixin(value = LivingEntity.class, remap = false)
abstract class PlayerMobTotemMixin {
    @Inject(method = {"m_21262_", "checkTotemDeathProtection"}, at = @At("HEAD"), require = 1)
    private void supreme$borrowTotem(DamageSource source, CallbackInfoReturnable<Boolean> result) {
        if ((Object) this instanceof PlayerMobServant servant) servant.tryEquipEmergencyTotem(source);
    }

    @Inject(method = {"m_21262_", "checkTotemDeathProtection"}, at = @At("RETURN"), require = 1)
    private void supreme$returnOffhand(DamageSource source, CallbackInfoReturnable<Boolean> result) {
        if ((Object) this instanceof PlayerMobServant servant) servant.restoreEmergencyTotem();
    }
}
