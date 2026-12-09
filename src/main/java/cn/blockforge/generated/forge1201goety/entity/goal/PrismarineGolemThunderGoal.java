package cn.blockforge.generated.goetysupreme.entity.goal;

import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * 海晶石巨像的雷暴攻击 goal（用户 2026-12-08 口径）。
 *
 * <p>触发：**只有雷电强化后**解锁；冷却 10 秒（{@link PrismarineGolem#THUNDER_COOLDOWN_TICKS}）；
 * 每 tick 1/120 概率（{@link PrismarineGolem#THUNDER_CHANCE}）。
 *
 * <p>互斥方式照 {@code SoarWingServant} 的技能 goal：**不设 MOVE/LOOK/JUMP flags**，
 * 而是靠 {@link PrismarineGolem#isCasting()} 这个 synched 标志做全局互斥
 * （近战 / 咆哮 / 雷暴三个 goal 的 canUse 都检查它）。
 * 之前试着用 flags 抢占，结果被 priority 1 的近战 goal 长期占住、连 canUse 都评估不到。
 */
public class PrismarineGolemThunderGoal extends Goal {

    private final PrismarineGolem golem;

    public PrismarineGolemThunderGoal(PrismarineGolem golem) {
        this.golem = golem;
    }

    @Override
    public boolean canUse() {
        // 这个 goal 只负责「抽签」：每 tick 1/120 抽中就把雷暴排进队列，
        // 真正起手由 PrismarineGolem.aiStep 在平A 动画放完之后执行
        // （照 AbstractWildMage.flushQueuedCast:807-817 的排队思路）。
        if (!this.golem.isLightningEmpowered() || this.golem.thunderQueued
                || this.golem.thunderCooldown > 0 || this.golem.isThundering()) {
            return false;
        }
        if (this.golem.getRandom().nextInt(PrismarineGolem.THUNDER_CHANCE) == 0) {
            this.golem.queueThunder();
        }
        return false;
    }

    @Override
    public void start() {
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }
}
