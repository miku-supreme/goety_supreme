package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.AbstractGreenSmith;
import cn.blockforge.generated.goetysupreme.entity.NamelessBeam;
import com.Polarice3.Goety.common.entities.projectiles.NecroBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=NecroBolt.class,remap=false)
public abstract class SmithBoltSkinMixin {
    // 主体完全交还上游，仅在至高已经绘制轨迹时避免重复尾带。
    @Inject(method="hasTrail()Z",at=@At("HEAD"),cancellable=true,remap=false,require=0)
    private void supreme$smith(CallbackInfoReturnable<Boolean> ci) {
        NecroBolt bolt=(NecroBolt)(Object)this;
        if(bolt instanceof NamelessBeam || bolt.getClass()==NecroBolt.class && (bolt.getOwner() instanceof AbstractGreenSmith
                || cn.blockforge.generated.goetysupreme.network.ShotStyle.is(bolt,1))) {
            ci.setReturnValue(false);
        }
    }
}
