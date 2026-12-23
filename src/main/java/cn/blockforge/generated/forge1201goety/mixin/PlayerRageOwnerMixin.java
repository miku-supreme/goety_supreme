package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import net.minecraft.world.effect.MobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value=Owned.class,remap=false)
abstract class PlayerRageOwnerMixin {
    @Redirect(method="getTrueOwner",at=@At(value="INVOKE",target="Lcom/Polarice3/Goety/common/entities/neutral/Owned;m_21023_(Lnet/minecraft/world/effect/MobEffect;)Z"),require=1)
    private boolean supreme$keepOwner(Owned mob,MobEffect effect){
        return (!(mob instanceof PlayerMobServant) || effect!=GoetyEffects.WILD_RAGE.get()) && mob.hasEffect(effect);
    }
}
