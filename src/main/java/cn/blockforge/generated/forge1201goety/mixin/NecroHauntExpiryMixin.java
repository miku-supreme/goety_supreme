package cn.blockforge.generated.goetysupreme.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="com.Polarice3.Goety.common.entities.ally.undead.Haunt",remap=false)
abstract class NecroHauntExpiryMixin {
    // 原生寿命耗尽会 dismiss/discard 而不触发 die，战死仍交给原生及死亡事件。
    @Inject(method="lifeSpanDamage",at=@At("HEAD"),require=0)
    private void supreme$expire(CallbackInfo ci){
        cn.blockforge.generated.goetysupreme.event.GraveSoulBindingEvents.expire((LivingEntity)(Object)this);
    }
}
