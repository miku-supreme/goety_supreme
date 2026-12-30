package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.util.PlayerMobSoulAccount;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 只在阶梯原效果实际脉冲时回馈；每只仆从独立生效，真实玩家仍完全走原方法。 */
@Pseudo
@Mixin(targets="com.mc_xiaoming.GoetyLadder.common.effects.magic.SoulRegeneration",remap=false)
abstract class LadderSoulRegenerationMixin {
    @Inject(method={"m_6742_(Lnet/minecraft/world/entity/LivingEntity;I)V","applyEffectTick(Lnet/minecraft/world/entity/LivingEntity;I)V"},at=@At("TAIL"),require=0)
    private void supreme$restore(LivingEntity entity,int amplifier,CallbackInfo ci){
        if(entity instanceof PlayerMobServant mob && !mob.level().isClientSide && net.minecraftforge.fml.ModList.get().isLoaded("goety_ladder"))
            PlayerMobSoulAccount.restore(mob,2+amplifier*5);
    }
}
