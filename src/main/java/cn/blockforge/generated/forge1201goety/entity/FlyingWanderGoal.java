package cn.blockforge.generated.goetysupreme.entity;

import java.util.EnumSet;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/**
 * 飞行仆从的随机闲逛（3D 空间里挑一个点飞过去）。
 *
 * <p>原本只给 {@link AbstractSoulReaper} 写死；后续飞行仆从（墓灵死灵法师等）也要闲逛，
 * 这里泛化成任意 {@link Mob}，把各生物自己的「不许动」条件交给 {@code blocked} 判断：
 * 例如是否待命、是否施法、是否被战斗锁定。
 */
public final class FlyingWanderGoal extends Goal {

    private final Mob mob;
    private final BooleanSupplier blocked;
    private final double speed;
    private final double range;

    @Nullable
    private Vec3 targetPos;

    public FlyingWanderGoal(Mob mob, BooleanSupplier blocked) {
        this(mob, blocked, 0.8D, 16.0D);
    }

    public FlyingWanderGoal(Mob mob, BooleanSupplier blocked, double speed, double range) {
        this.mob = mob;
        this.blocked = blocked;
        this.speed = speed;
        this.range = range;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.mob.getTarget() != null || this.blocked.getAsBoolean()
                || this.mob.getNavigation().isInProgress()) {
            return false;
        }
        if (this.mob.getRandom().nextInt(60) != 0) {
            return false;
        }
        double x = this.mob.getX() + (this.mob.getRandom().nextDouble() * 2.0D - 1.0D) * this.range;
        double y = this.mob.getY() + (this.mob.getRandom().nextDouble() * 2.0D - 1.0D) * this.range;
        double z = this.mob.getZ() + (this.mob.getRandom().nextDouble() * 2.0D - 1.0D) * this.range;
        this.targetPos = new Vec3(x,
                Mth.clamp(y, this.mob.level().getMinBuildHeight() + 2.0D,
                        this.mob.level().getMaxBuildHeight() - 2.0D),
                z);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.targetPos != null && !this.blocked.getAsBoolean()
                && this.mob.getTarget() == null && !this.mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        if (this.targetPos != null) {
            this.mob.getNavigation()
                    .moveTo(this.targetPos.x, this.targetPos.y, this.targetPos.z, this.speed);
        }
    }

    @Override
    public void stop() {
        this.targetPos = null;
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (this.targetPos != null && this.mob.getNavigation().isDone()) {
            this.stop();
        }
    }
}
