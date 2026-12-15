package cn.blockforge.generated.goetysupreme.entity;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * 持弓海晶石士兵的接近 goal：发现敌人后以 1.2 倍速度冲过去，进入射程且有视线后再停下开弓。
 * 与近战共用 {@link PrismarineSoldier#setCharging(boolean)}，因此会播放冲刺动作。
 */
final class PrismarineBowApproachGoal extends Goal {

    private final PrismarineSoldier soldier;

    @Nullable
    private LivingEntity target;

    PrismarineBowApproachGoal(PrismarineSoldier soldier) {
        this.soldier = soldier;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.soldier.holdsBow() || this.soldier.isUsingItem() || this.soldier.isAttackAnimating()) {
            return false;
        }
        LivingEntity candidate = this.soldier.getTarget();
        if (candidate == null || !candidate.isAlive()) {
            return false;
        }
        double range = PrismarineSoldier.BOW_ATTACK_RADIUS;
        // 射程外，或者射程内但没有视线（被墙挡住）时，都要先跑过去。
        if (this.soldier.distanceToSqr(candidate) <= range * range
                && this.soldier.getSensing().hasLineOfSight(candidate)) {
            return false;
        }
        this.target = candidate;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.soldier.holdsBow() && !this.soldier.isUsingItem() && !this.soldier.isAttackAnimating()
                && this.target != null && this.target.isAlive()
                && this.canUse();
    }

    @Override
    public void start() {
        this.soldier.setCharging(true);
    }

    @Override
    public void tick() {
        LivingEntity current = this.target;
        if (current == null) {
            return;
        }
        this.soldier.getLookControl().setLookAt(current, 30.0F, 30.0F);
        this.soldier.getNavigation().moveTo(current, PrismarineSoldier.BOW_APPROACH_SPEED);
    }

    @Override
    public void stop() {
        this.soldier.setCharging(false);
        this.soldier.getNavigation().stop();
        this.target = null;
    }
}
