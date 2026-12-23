package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import com.Polarice3.Goety.common.effects.GoetyBaseEffect;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=GoetyBaseEffect.class,remap=false)
abstract class PlayerRageTickMixin {
    // 仅跳过效果本次行为，MobEffectInstance 的时长、同步、粒子仍由原版处理。
    @Inject(method={"m_6742_","applyEffectTick"},at=@At("HEAD"),cancellable=true,require=1)
    private void supreme$skipRetarget(LivingEntity entity,int amplifier,CallbackInfo ci){
        if(entity instanceof PlayerMobServant && (Object)this==GoetyEffects.WILD_RAGE.get())ci.cancel();
    }
}
