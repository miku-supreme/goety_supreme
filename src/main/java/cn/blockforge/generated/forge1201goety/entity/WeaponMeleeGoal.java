package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.ai.PlayerMobMeleeAttackGoal;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

final class WeaponMeleeGoal extends MeleeAttackGoal {

    private final PrismarineSoldier soldier;

    WeaponMeleeGoal(PrismarineSoldier soldier, double speedModifier, boolean followingTargetEvenIfNotSeen) {
        super(soldier, speedModifier, followingTargetEvenIfNotSeen);
        this.soldier = soldier;
    }

    @Override
    public boolean canUse() {
        return !this.soldier.holdsBow() && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return !this.soldier.holdsBow() && super.canContinueToUse();
    }

    @Override
    public void start() {
        super.start();
        this.soldier.setCharging(true);
        this.soldier.setSprinting(false);
    }

    @Override
    public void stop() {
        super.stop();
        this.soldier.setCharging(false);
        this.soldier.setSprinting(false);
    }

    @Override
    public void tick() {
        super.tick();
        // 原版 MeleeAttackGoal 在贴身/被击退时并不总会刷新视线，这里照本工程其他近战 goal
        // （PlayerMobMeleeAttackGoal、SerponColonialSoldier 等）显式锁头。
        LivingEntity target = this.mob.getTarget();
        if (target != null && target.isAlive()) {
            this.soldier.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
    }

    @Override
    public void checkAndPerformAttack(LivingEntity target, double distToTargetSqr) {
        if (this.soldier.isAttackAnimating() || this.soldier.getMeleeCooldown() > 0) {
            return;
        }
        if (PlayerMobMeleeAttackGoal.gapDistanceSqr(this.soldier, target)
                <= this.soldier.meleeAnticipatedReachSqr(target) && this.isTimeToAttack()) {
            this.resetAttackCooldown();
            this.mob.swing(InteractionHand.MAIN_HAND);
            this.mob.doHurtTarget(target);
        }
    }
}
