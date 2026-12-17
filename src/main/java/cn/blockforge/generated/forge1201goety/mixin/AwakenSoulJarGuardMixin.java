package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.GreenSmithSoulJarGuard;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 觉醒两种仆从会在写入召唤数据前消耗空罐，必须拦截各自覆写的入口。 */
@Pseudo
@Mixin(targets={"com.k1sak1.goetyawaken.common.entities.ally.undead.necromancer.ParchedNecromancerServant",
        "com.k1sak1.goetyawaken.common.entities.ally.undead.necromancer.WraithNecromancerServant"},remap=false)
public abstract class AwakenSoulJarGuardMixin {
    @Inject(method="soulJar()V",at=@At("HEAD"),cancellable=true,require=0)
    private void supreme$blockTemporaryJar(CallbackInfo ci){
        if(GreenSmithSoulJarGuard.isGreenSmithSummoned((Entity)(Object)this))ci.cancel();
    }
}
