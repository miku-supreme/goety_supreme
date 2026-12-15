package cn.blockforge.generated.goetysupreme.ai;

import java.util.function.Supplier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.phys.AABB;

/** A melee goal whose hit test follows the Jerotes Village bounding-box reach rule. */
public final class BoundingBoxMeleeAttackGoal extends MeleeAttackGoal {

    private final Supplier<AABB> attackBox;
    private final java.util.function.ToDoubleFunction<LivingEntity> chaseReachSqr;

    public BoundingBoxMeleeAttackGoal(PathfinderMob mob, double speed, boolean followingTargetEvenIfNotSeen,
            Supplier<AABB> attackBox,
            java.util.function.ToDoubleFunction<LivingEntity> chaseReachSqr) {
        super(mob, speed, followingTargetEvenIfNotSeen);
        this.attackBox = attackBox;
        this.chaseReachSqr = chaseReachSqr;
    }

    @Override
    public double getAttackReachSqr(LivingEntity target) {
        return this.chaseReachSqr.applyAsDouble(target);
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target, double distanceToTargetSqr) {
        if (this.isTimeToAttack()
                && this.mob.getSensing().hasLineOfSight(target)
                && this.attackBox.get().intersects(target.getBoundingBox())) {
            this.resetAttackCooldown();
            this.mob.swing(InteractionHand.MAIN_HAND);
            this.mob.doHurtTarget(target);
        }
    }
}
