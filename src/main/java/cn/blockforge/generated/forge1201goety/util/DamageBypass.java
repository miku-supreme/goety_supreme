package cn.blockforge.generated.goetysupreme.util;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;

/**
 * 「/kill 与出界必须真的能杀死」的统一判断。
 * 自定义减伤/伤害帽一律先问这里，避免把管理指令也挡掉。
 */
public final class DamageBypass {

    private DamageBypass() {
    }

    public static boolean ignoresReduction(DamageSource source) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || source.is(DamageTypes.GENERIC_KILL)
                || source.is(DamageTypes.FELL_OUT_OF_WORLD);
    }
}
