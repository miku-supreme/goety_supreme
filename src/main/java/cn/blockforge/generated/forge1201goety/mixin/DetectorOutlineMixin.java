package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.api.DetectorOutline;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 仅影响原版同步位，不修改永久 Glowing 标签或药水表。 */
@Mixin(value=LivingEntity.class, remap=false)
public abstract class DetectorOutlineMixin implements DetectorOutline {
    @Unique private int goetySupreme$observers;
    @Invoker(value="m_147239_",remap=false) public abstract void goetySupreme$refreshOutline();

    @Override public void goetySupreme$watch(boolean watching) {
        int old = goetySupreme$observers;
        goetySupreme$observers = watching ? old+1 : Math.max(0,old-1);
        if ((old==0)!=(goetySupreme$observers==0)) goetySupreme$refreshOutline();
    }

    @Inject(method="m_142038_()Z",at=@At("RETURN"),cancellable=true,remap=false)
    private void goetySupreme$outline(CallbackInfoReturnable<Boolean> cir) {
        if (goetySupreme$observers>0) cir.setReturnValue(true);
    }
}
