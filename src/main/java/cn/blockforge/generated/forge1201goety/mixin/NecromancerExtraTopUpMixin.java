package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.NecromancerSummonExtras;
import com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import cn.blockforge.generated.goetysupreme.mixin.GoetyNecromancerNativeCapMixin;
import cn.blockforge.generated.goetysupreme.mixin.GoetyOminousSunkenNecromancerNativeCapMixin;

/**
 * 「补充额外召唤」的统一实现：所有死法的召唤 spell 共用这一份。
 *
 * <p>原先每个死法各写一份 NativeCapMixin（Goety 一份、沉没一份、风暴一份），
 * 内容一模一样只是 targets 不同。这里合并成一份，targets 列出全部已知死法的内部召唤 spell，
 * 靠 {@code @Pseudo} + {@code require = 0} 自动跳过没装的模组 / 没有这些方法的类。</p>
 *
 * <p>猫灾的掉血死灵法师仍是单独一份（它没有 markExtraTopUp 那段），不动。</p>
 */
@Pseudo
@Mixin(targets = {
        // Goety 本体
        "com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer$SummonZombieSpell",
        "com.Polarice3.Goety.common.entities.neutral.AbstractMossyNecromancer$SummonServantSpell",
        "com.Polarice3.Goety.common.entities.neutral.AbstractCairnNecromancer$SummonServantSpell",
        "com.Polarice3.Goety.common.entities.neutral.AbstractWitherNecromancer$SummonServantSpell",
        "com.Polarice3.Goety.common.entities.neutral.DrownedNecromancer$SummonServantSpell",
        // 凶兆：沉没死灵法师
        "com.qiuyue.goetyominous.common.entities.ally.neutral.AbstractSunkenNecromancer$SummonServantSpell",
        "com.qiuyue.goetyominus.common.entities.ally.neutral.AbstractSunkenNecromancer$SummonServantSpell",
        "com.qiuyue.someillagerservants.common.entities.ally.neutral.AbstractSunkenNecromancer$SummonServantSpell",
        // 凶兆：风暴死灵法师
        "com.qiuyue.goetyominous.common.entities.ally.neutral.AbstractStormNecromancer$StormSummonServantSpell",
        "com.qiuyue.goetyominus.common.entities.ally.neutral.AbstractStormNecromancer$StormSummonServantSpell"
}, remap = false)
public abstract class NecromancerExtraTopUpMixin {

    @Unique
    private boolean goetySupreme$extraTopUpCast;

    @Redirect(method = "m_8036_", at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;m_6443_(Ljava/lang/Class;"
                            + "Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"),
            require = 0)
    private List<LivingEntity> goetySupreme$countNativeSummonsOnly(Level level, Class<LivingEntity> type,
            AABB area, Predicate<LivingEntity> predicate) {
        return NecromancerSummonExtras.excludeExtraSummonsKeepingNative(
                level.getEntitiesOfClass(type, area, predicate));
    }

    @Redirect(method = "castSpell", at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;m_6443_(Ljava/lang/Class;"
                            + "Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"),
            require = 0)
    private List<LivingEntity> goetySupreme$countNativeSummonsOnlyOnCast(Level level,
            Class<LivingEntity> type, AABB area, Predicate<LivingEntity> predicate) {
        return NecromancerSummonExtras.excludeExtraSummonsKeepingNative(
                level.getEntitiesOfClass(type, area, predicate));
    }

    @Inject(method = "m_8036_", at = @At("RETURN"), cancellable = true, require = 0)
    private void goetySupreme$keepSummoningForExtras(CallbackInfoReturnable<Boolean> callback) {
        if (Boolean.TRUE.equals(callback.getReturnValue())) {
            return;
        }
        AbstractNecromancer necro = NecromancerSummonExtras.outerNecromancer(this);
        if (NecromancerSummonExtras.canStartSummon(necro)
                && NecromancerSummonExtras.hasBelowCapExtra(necro)) {
            this.goetySupreme$extraTopUpCast = true;
            callback.setReturnValue(true);
        }
    }

    @Inject(method = "castSpell", at = @At("HEAD"), cancellable = true, require = 0)
    private void goetySupreme$skipNativeSpawnOnExtraTopUp(CallbackInfo callback) {
        if (this.goetySupreme$extraTopUpCast) {
            this.goetySupreme$extraTopUpCast = false;
            AbstractNecromancer necro = NecromancerSummonExtras.outerNecromancer(this);
            NecromancerSummonExtras.markExtraTopUp(necro);
            // cancel() 会直接返回，不经过本方法尾部挂在 RETURN 上的注入点。
            // 风暴死灵法师自己覆写了 tick，父类那层「castSpell 调用之后」的注入对它无效，
            // 所以只有它需要在这里手动把额外召唤跑掉；Goety / 沉没的那层注入不受 cancel 影响，
            // 在这再调一次会变成双召（用户 2026-11-24）。
            if (isStormSpell(this)
                    && necro != null && necro.level() instanceof net.minecraft.server.level.ServerLevel level) {
                NecromancerSummonExtras.afterCombatSummon(necro, level);
            }
            callback.cancel();
        }
    }

    @Unique
    private static boolean isStormSpell(Object spell) {
        return spell != null && spell.getClass().getName().contains("AbstractStormNecromancer");
    }
}
