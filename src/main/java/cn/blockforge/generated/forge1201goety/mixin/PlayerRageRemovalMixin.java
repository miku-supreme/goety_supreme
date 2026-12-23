package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.events.PotionEvents;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=PotionEvents.class,remap=false)
abstract class PlayerRageRemovalMixin {
    // 取消本监听器的清仇恨操作，不取消 Forge 的移除事件。
    @Inject(method="PotionRemoveEvents",at=@At("HEAD"),cancellable=true,require=1)
    private static void supreme$keepTarget(MobEffectEvent.Remove event,CallbackInfo ci){
        if(event.getEntity() instanceof PlayerMobServant && event.getEffect()==GoetyEffects.WILD_RAGE.get())ci.cancel();
    }
}
