package cn.blockforge.generated.goetysupreme.util;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.ThrownPotion;

/**
 * 「魔法伤害」的统一判定。
 *
 * <p>口径对标女巫长袍：女巫长袍的减伤判据就是 {@link DamageTypeTags#WITCH_RESISTANT_TO}
 * 这一个 tag（Goety `RobeEvents#LivingHurtEvent`：`event.getSource().is(WITCH_RESISTANT_TO)`
 * → ×(1 - WitchRobeResistance/100)）。所以本工程所有「有魔法伤害抗性」的生物统一走这里，
 * 保证它们减的种类和女巫长袍完全一致。</p>
 *
 * <p>额外把药水 / 云雾 / 飞行弹体也算魔法 —— 这几类在原版本来就不带
 * {@code WITCH_RESISTANT_TO}，但语义上是魔法，本工程一直这么判，保持。</p>
 */
public final class MagicDamage {

    public static boolean isMagic(DamageSource source) {
        if (source.is(DamageTypeTags.WITCH_RESISTANT_TO)) {
            return true;
        }
        Entity direct = source.getDirectEntity();
        Entity causing = source.getEntity();
        return direct instanceof ThrownPotion || causing instanceof ThrownPotion
                || direct instanceof AreaEffectCloud || causing instanceof AreaEffectCloud
                || direct instanceof AbstractHurtingProjectile || causing instanceof AbstractHurtingProjectile;
    }

    private MagicDamage() {
    }
}
