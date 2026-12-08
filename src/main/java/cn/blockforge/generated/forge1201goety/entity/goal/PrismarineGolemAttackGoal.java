package cn.blockforge.generated.goetysupreme.entity.goal;

import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/**
 * 海晶石巨像的近战 goal。
 *
 * <p>只是 {@link MeleeAttackGoal} 的壳：实际的攻击/践踏判定与动画全在
 * {@link PrismarineGolem#doHurtTarget} 和 {@link PrismarineGolem#tickPrismarineAttack} 里，
 * 所以不会出现「加了 MeleeAttackGoal 就没动作」的问题——父类负责追人，命中时机由动画驱动。
 */
public class PrismarineGolemAttackGoal extends MeleeAttackGoal {

    public PrismarineGolemAttackGoal(PrismarineGolem golem, double speedModifier, boolean followingTargetEvenIfNotSeen) {
        super(golem, speedModifier, followingTargetEvenIfNotSeen);
    }
}
