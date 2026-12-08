package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.AbstractJerotesServant;
import cn.blockforge.generated.goetysupreme.util.UnholyHellfireSupport;
import com.Polarice3.Goety.common.entities.projectiles.Hellfire;
import com.Polarice3.Goety.utils.ModDamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Goety会跳过友军伤害，在过滤之前让有吸收能力的仆从复用原回血方法。 */
@Mixin(value = Hellfire.class, remap = false)
public abstract class HellfireServantAbsorptionMixin {
    @Inject(method = "dealDamageTo", at = @At("HEAD"), cancellable = true, require = 1)
    private void goetySupreme$absorbFriendlyFire(LivingEntity target, CallbackInfo callback) {
        Hellfire fire = (Hellfire) (Object) this;
        if (!fire.level().isClientSide && target.isAlive() && !target.isInvulnerable()
                && target instanceof AbstractJerotesServant servant
                && UnholyHellfireSupport.areAllies(target, fire.getOwner())
                && servant.absorbFriendlyHellfire(ModDamageSource.hellfire(fire, fire.getOwner()),
                        2.0F + fire.getExtraDamage())) {
            callback.cancel();
        }
    }
}
