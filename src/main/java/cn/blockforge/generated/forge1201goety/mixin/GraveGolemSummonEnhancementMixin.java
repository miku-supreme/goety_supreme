package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.GraveGolemSummonLimits;
import com.Polarice3.Goety.common.entities.ally.undead.GraveGolem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GraveGolem.class, remap = false)
public abstract class GraveGolemSummonEnhancementMixin {
    @Unique
    private int goetySupreme$batchBudget = -1;

    @Inject(method = {"tick()V", "m_8119_()V"}, at = @At("HEAD"), require = 1)
    private void goetySupreme$resetBatchBudget(CallbackInfo callback) {
        this.goetySupreme$batchBudget = -1;
    }

    // 2.5.60.0 的六只循环在巨像 tick 中，SummonGoal 没有 tick 方法。
    @ModifyConstant(method = {"tick()V", "m_8119_()V"},
            constant = @Constant(intValue = 6), require = 1, expect = 1, allow = 1)
    private int goetySupreme$limitBatch(int vanilla) {
        if (this.goetySupreme$batchBudget < 0) {
            // 同一循环只算一次，防止新法阵占位后把本批预算再次缩小。
            this.goetySupreme$batchBudget = GraveGolemSummonLimits.batchBudget(
                    (GraveGolem) (Object) this, vanilla);
        }
        return this.goetySupreme$batchBudget;
    }
}
