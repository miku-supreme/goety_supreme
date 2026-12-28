package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.data.SerponDiplomacy;
import net.minecraft.world.entity.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets="com.jerotes.jerotesvillage.entity.Humanoid.Serpon.SerponEntity",remap=false)
abstract class JvSerponFactionMixin {
    @Inject(method="isFriendFaction",at=@At("HEAD"),cancellable=true,remap=false)
    private void supreme$friend(Entity other,CallbackInfoReturnable<Boolean> ci){
        int result=SerponDiplomacy.attitude((Mob)(Object)this,other);
        if(result!=0)ci.setReturnValue(result>0);
    }
}
