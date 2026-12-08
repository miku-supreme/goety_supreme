package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.GraveGolemSummonLimits;
import cn.blockforge.generated.goetysupreme.util.GraveSoulBoundEnhancements;
import com.Polarice3.Goety.common.entities.ally.undead.GraveGolem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.Polarice3.Goety.common.entities.ally.undead.GraveGolem$SummonGoal", remap = false)
public abstract class GraveGolemSummonGoalEnhancementMixin {
    @Unique
    private GraveGolem goetySupreme$golem;

    @Inject(method = "<init>", at = @At("RETURN"), require = 1)
    private void goetySupreme$rememberGolem(GraveGolem golem, CallbackInfo callback) {
        this.goetySupreme$golem = golem;
    }

    @ModifyConstant(method = {"canUse()Z", "m_8036_()Z"},
            constant = @Constant(intValue = 3), require = 1, expect = 1, allow = 1)
    private int goetySupreme$summonThreshold(int vanilla) {
        return vanilla + GraveSoulBoundEnhancements.stages(this.goetySupreme$golem);
    }

    @Inject(method = {"canUse()Z", "m_8036_()Z"}, at = @At("RETURN"), cancellable = true, require = 1)
    private void goetySupreme$countPending(CallbackInfoReturnable<Boolean> callback) {
        int stages = GraveSoulBoundEnhancements.stages(this.goetySupreme$golem);
        if (stages > 0 && callback.getReturnValueZ()
                && GraveGolemSummonLimits.countIncludingPending(this.goetySupreme$golem) >= 3 + stages) {
            callback.setReturnValue(false);
        }
    }
}
