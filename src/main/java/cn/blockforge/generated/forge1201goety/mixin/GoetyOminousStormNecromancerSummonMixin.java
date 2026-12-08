package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.NecromancerSummonExtras;
import com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 凶兆风暴死灵法师的召唤点：照 GoetyWitherNecromancerSummoningSpellMixin 的写法，
 * 在 StormSummonServantSpell.castSpell() 返回后接额外召唤。
 * 之前只接了聚晶授予，没接召唤点，所以额外召唤从不触发（用户 2026-11-24 反馈）。
 */
@Pseudo
@Mixin(targets = {"com.qiuyue.goetyominous.common.entities.ally.neutral.AbstractStormNecromancer$StormSummonServantSpell",
        "com.qiuyue.goetyominus.common.entities.ally.neutral.AbstractStormNecromancer$StormSummonServantSpell"},
        remap = false)
public abstract class GoetyOminousStormNecromancerSummonMixin {

    @Inject(method = "castSpell", at = @At("RETURN"), require = 0)
    private void goetySupreme$extraStormCombatSummon(CallbackInfo callback) {
        AbstractNecromancer necro = NecromancerSummonExtras.outerNecromancer(this);
        if (necro != null && necro.level() instanceof ServerLevel level) {
            NecromancerSummonExtras.afterCombatSummon(necro, level);
        }
    }
}
