package cn.blockforge.generated.goetysupreme.entity.goal;

import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * 海晶石巨像的雷暴攻击 goal（用户 2026-12-08 口径）。
 *
 * <p>触发规则：**只有雷电强化后**才解锁；冷却 10 秒（{@link PrismarineGolem#THUNDER_COOLDOWN_TICKS}）；
 * 每 tick 有 1/120 概率发动（{@link PrismarineGolem#THUNDER_CHANCE}）。
 */
public class PrismarineGolemThunderGoal extends Goal {

    private final PrismarineGolem golem;

    public PrismarineGolemThunderGoal(PrismarineGolem golem) {
        this.golem = golem;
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
        return false;
    }
}
