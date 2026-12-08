package cn.blockforge.generated.goetysupreme.entity.goal;

import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * 海晶石巨像的雷暴攻击 goal（用户 2026-12-08 口径）。
 *
 * <p>触发规则：**只有雷电强化后**才解锁；冷却 10 秒（{@link PrismarineGolem#THUNDER_COOLDOWN_TICKS}）；
 * 每 tick 有 1/120 概率发动（{@link PrismarineGolem#THUNDER_CHANCE}）。
 *
 * <p><b>必须先占住 MOVE / LOOK / JUMP</b>：不占的话近战 goal 会在下一 tick 就把
 * moveControl 抢走，蓄力动作被读条打断（用户 2026-12-08 实测「有尝试，被打断了」）。
 * {@code canContinueToUse} 一直持有到雷暴结束，期间所有需要这三个 flag 的 goal 都抢不进来。
 */
public class PrismarineGolemThunderGoal extends Goal {

    private final PrismarineGolem golem;

    public PrismarineGolemThunderGoal(PrismarineGolem golem) {
        this.golem = golem;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (!this.golem.canStartThunder()) {
            return false;
        }
        // 每 tick 1/120 概率（用户口径）：一次判定通过就立刻起手。
        return this.golem.getRandom().nextInt(PrismarineGolem.THUNDER_CHANCE) == 0;
    }

    @Override
    public void start() {
        this.golem.startThunderAttack();
    }

    @Override
    public boolean canContinueToUse() {
        // 一直占到三段动画播完（thunderTick 归 -1），避免中途被近战/移动 goal 抢走。
        return this.golem.isThundering();
    }

    @Override
    public void tick() {
        // 蓄力期间原地不动：每 tick 再压一次导航，防止别处残留路径让巨像滑步。
        if (this.golem.getNavigation().isInProgress()) {
            this.golem.getNavigation().stop();
        }
    }
}
