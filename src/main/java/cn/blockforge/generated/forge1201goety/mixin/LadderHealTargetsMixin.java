package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 仅扩展仆从的群体治疗筛选，治疗量、增益和消耗仍由阶梯执行。 */
@Pseudo
@Mixin(targets="com.mc_xiaoming.GoetyLadder.common.magic.spell.magic.SoulHealProSpell",remap=false)
abstract class LadderHealTargetsMixin {
    @Inject(method="lambda$SpellResult$0(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)Z",at=@At("HEAD"),cancellable=true,require=0)
    private static void supreme$allies(LivingEntity caster,LivingEntity target,CallbackInfoReturnable<Boolean> result){
        if(caster instanceof PlayerMobServant mob && net.minecraftforge.fml.ModList.get().isLoaded("goety_ladder"))
            result.setReturnValue(target!=caster && PlayerMobWandCasting.isHealAlly(mob,target));
    }
}
