package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.utils.ServantUtil;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value=ServantUtil.class,remap=false)
abstract class PlayerRageTargetMixin {
    @Redirect(method="nullifyTarget",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/Mob;m_21023_(Lnet/minecraft/world/effect/MobEffect;)Z"),require=1)
    private static boolean supreme$keepAllies(Mob mob,MobEffect effect){
        return (!(mob instanceof PlayerMobServant) || effect!=GoetyEffects.WILD_RAGE.get()) && mob.hasEffect(effect);
    }
}
