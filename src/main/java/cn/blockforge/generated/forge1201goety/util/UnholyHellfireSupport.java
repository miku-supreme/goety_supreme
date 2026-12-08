package cn.blockforge.generated.goetysupreme.util;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.projectiles.Hellfire;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** 不洁套火焰联动：复用Goety狱火与仆从原有吸收能力。 */
public final class UnholyHellfireSupport {
    private UnholyHellfireSupport() {
    }

    public static boolean hasUnholySet(@Nullable Entity source) {
        if (!(source instanceof LivingEntity servant) || !(servant instanceof IOwned)) {
            return false;
        }
        LivingEntity master = ServantRobeFireDamage.masterOf(servant);
        return master != null && CuriosFinder.hasUnholySet(master);
    }

    public static void spawn(Level level, BlockPos pos, @Nullable Entity source) {
        if (!level.isClientSide && source instanceof LivingEntity living && hasUnholySet(source)) {
            level.addFreshEntity(new Hellfire(level, pos, living));
        }
    }

    public static boolean isFriendlyHellfire(LivingEntity target, DamageSource source) {
        if (!ModDamageSource.hellfireAttacks(source)) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (source.getDirectEntity() instanceof Hellfire hellfire && hellfire.getOwner() != null) {
            attacker = hellfire.getOwner();
        }
        return areAllies(target, attacker);
    }

    public static boolean areAllies(LivingEntity target, @Nullable Entity attacker) {
        if (attacker == null) {
            return false;
        }
        if (MobUtil.areAllies(target, attacker)) {
            return true;
        }
        return attacker instanceof IOwned owned && owned.getTrueOwner() != null
                && MobUtil.areAllies(owned.getTrueOwner(), target);
    }

    public static boolean isAbsorptionFireDamage(LivingEntity target, DamageSource source) {
        // 先分流狱火，避免其它数据包把敌方狱火加入IS_FIRE后错误回血。
        if (ModDamageSource.hellfireAttacks(source)) {
            return isFriendlyHellfire(target, source);
        }
        return source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)
                || source.is(net.minecraft.world.damagesource.DamageTypes.LAVA)
                || source.is(net.minecraft.world.damagesource.DamageTypes.ON_FIRE);
    }
}
