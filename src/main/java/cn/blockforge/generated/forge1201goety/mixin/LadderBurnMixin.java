package cn.blockforge.generated.goetysupreme.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="com.mc_xiaoming.GoetyLadder.common.magic.spell.void_spell.data.ExtinctionData",remap=false)
abstract class LadderBurnMixin {
    @Inject(method="applyRecoil",at=@At("HEAD"),require=0)
    private static void supreme$burn(@Coerce Object burn,CallbackInfo ci){
        cn.blockforge.generated.goetysupreme.compat.LadderAnnihilation.recoil(burn);
    }
}
