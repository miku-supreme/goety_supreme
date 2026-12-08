package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.WitherWarlordHelmetEffects;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import cn.blockforge.generated.goetysupreme.mixin.CuriosFinderForgeRingMixin;

@Mixin(value = CuriosFinder.class, remap = false)
public abstract class CuriosFinderNetherCrownMixin {

    @Inject(
            method = "hasNetherCrown(Lnet/minecraft/world/entity/LivingEntity;)Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 1)
    private static void goetySupreme$helmCountsAsNetherCrown(LivingEntity entity,
            CallbackInfoReturnable<Boolean> callback) {
        if (WitherWarlordHelmetEffects.countsAsNetherCrown(entity)) {
            callback.setReturnValue(true);
        }
    }

    /**
     * 凋灵战盔同时算作「不死王冠」（goety:necro_crown 那条线）。
     *
     * <p>Goety 的仆从永续寿命判定是 {@code IServant#healServant()}：
     * <pre>
     * (ServantUtil.isNetherHeal(self) &amp;&amp; CuriosFinder.hasNetherCrown(owner))
     * || (ServantUtil.isNecroHeal(self) &amp;&amp; CuriosFinder.hasUndeadCrown(owner))
     * </pre>
     * 凋灵系仆从是 {@code MobType.UNDEAD}，只会命中第二条；只让它算下界王冠时，
     * 戴战盔的凋灵仆从仍然会掉寿命。这里补上不死王冠的入口。
     */
    @Inject(
            method = "hasUndeadCrown(Lnet/minecraft/world/entity/LivingEntity;)Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 1)
    private static void goetySupreme$helmCountsAsUndeadCrown(LivingEntity entity,
            CallbackInfoReturnable<Boolean> callback) {
        if (WitherWarlordHelmetEffects.countsAsNetherCrown(entity)) {
            callback.setReturnValue(true);
        }
    }
}
