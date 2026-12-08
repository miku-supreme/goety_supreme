package cn.blockforge.generated.goetysupreme.entity.goal;

import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/**
 * 海晶石巨像的近战 goal（照 {@code PrisonGolem.PrisonMeleeGoal:238-267}）。
 *
 * <p>核心是三个「动画没播完就什么都不做」的闸门——否则 {@link MeleeAttackGoal}
 * 会在动画播放期间反复调 {@code doHurtTarget}，造成动作被自己打断。
 */
public class PrismarineGolemAttackGoal extends MeleeAttackGoal {

    private final PrismarineGolem golem;

    public PrismarineGolemAttackGoal(PrismarineGolem golem, double speedModifier,
            boolean followingTargetEvenIfNotSeen) {
        super(golem, speedModifier, followingTargetEvenIfNotSeen);
        this.golem = golem;
    }

    @Override
    public boolean canUse() {
        return !this.golem.isAttackAnimating() && !this.golem.isThundering() && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        // 雷暴读条期间不许被近战 goal 抢走（用户 2026-12-08 实测「被打断了」）。
        if (this.golem.isThundering()) {
            return false;
        }
        return this.golem.isAttackAnimating() || super.canContinueToUse();
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target, double distSqr) {
        if (this.golem.isThundering() || this.golem.isAttackAnimating()) {
            return;
        }
        super.checkAndPerformAttack(target, distSqr);
    }
}
