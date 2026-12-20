package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.compat.JerotesBreakRules;
import cn.blockforge.generated.goetysupreme.compat.JvillageGuard;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** 沿用 Goety 命中时的唯一一次损耗，仅为三个 J 村分支接入近战损耗规则。 */
@Mixin(value=Summoned.class,remap=false)
public abstract class JvillageMeleeWearMixin {
    @ModifyArg(method={"m_7327_(Lnet/minecraft/world/entity/Entity;)Z", "doHurtTarget(Lnet/minecraft/world/entity/Entity;)Z"},
            at=@At(value="INVOKE",target="Lcom/Polarice3/Goety/utils/ItemHelper;hurtAndBreak(Lnet/minecraft/world/item/ItemStack;ILnet/minecraft/world/entity/LivingEntity;)V"),
            index=1, require=0)
    private int goetySupreme$meleeWear(int amount) {
        Summoned mob=(Summoned)(Object)this;
        return mob instanceof JvillageGuard.Member && !JerotesBreakRules.meleeCanBreak(mob.level()) ? 0 : amount;
    }
}
