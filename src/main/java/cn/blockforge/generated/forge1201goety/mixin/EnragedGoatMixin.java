package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.item.EnragingHornItem;
import com.Polarice3.Goety.common.entities.ally.TwilightGoat;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.goat.Goat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class EnragedGoatMixin {
    // 原版山羊用 Brain，暮光山羊用 Goal；只在号角生效期间替换两者的寻敌、冲撞和导航。
    @Inject(method = {"m_6140_()V", "serverAiStep()V"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void supreme$ramCaller(CallbackInfo callback) {
        Mob mob = (Mob)(Object)this;
        if ((mob instanceof Goat || mob instanceof TwilightGoat) && EnragingHornItem.tickCharge(mob)) {
            callback.cancel();
        }
    }
}
