package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 阶梯原判定只排除了友方玩家，不能把同主仆从拉进重力减益。 */
@Pseudo
@Mixin(targets="com.mc_xiaoming.GoetyLadder.common.magic.spell.void_spell.VoidGravitySpell",remap=false)
abstract class LadderGravityTargetsMixin {
    @Inject(method="lambda$SpellResult$0(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)Z",at=@At("HEAD"),cancellable=true,require=0)
    private static void supreme$excludeAllies(LivingEntity caster,LivingEntity target,CallbackInfoReturnable<Boolean> result){
        if(caster instanceof PlayerMobServant mob && net.minecraftforge.fml.ModList.get().isLoaded("goety_ladder")
                && PlayerMobWandCasting.isHealAlly(mob,target))result.setReturnValue(false);
    }
}
