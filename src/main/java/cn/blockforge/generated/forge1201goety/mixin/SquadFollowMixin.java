package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.data.Squads;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.ai.servant.ServantFollowOwnerGoal;
import com.Polarice3.Goety.common.entities.ai.servant.ServantFollowOwnerWaterGoal;
import net.minecraft.world.entity.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ServantFollowOwnerGoal.class,ServantFollowOwnerWaterGoal.class},remap=false)
abstract class SquadFollowMixin {
    @Unique private Mob supreme$member;
    @Unique private LivingEntity supreme$following;
    @Redirect(method={"canUse","m_8036_"},at=@At(value="INVOKE",target="Lcom/Polarice3/Goety/api/entities/IOwned;getTrueOwner()Lnet/minecraft/world/entity/LivingEntity;"),require=1)
    private LivingEntity supreme$follow(IOwned unit){
        supreme$member=(Mob)unit;
        return supreme$following=Squads.follow(supreme$member,unit.getTrueOwner());
    }
    @Inject(method={"canContinueToUse","m_8045_"},at=@At("HEAD"),cancellable=true,require=1)
    private void supreme$recheck(CallbackInfoReturnable<Boolean> cir){
        if(supreme$member instanceof IOwned unit && supreme$following!=Squads.follow(supreme$member,unit.getTrueOwner()))cir.setReturnValue(false);
    }
}
