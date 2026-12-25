package cn.blockforge.generated.goetysupreme.compat;

import com.Polarice3.Goety.common.entities.ally.undead.skeleton.WitherSkeletonServant;
import com.jerotes.jerotes.goal.JerotesPikeUseGoal;
import com.jerotes.jerotes.goal.JerotesSpearUseGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import cn.blockforge.generated.goetysupreme.entity.AbstractSedimentServant;
import cn.blockforge.generated.goetysupreme.entity.AbstractSerpon;
import cn.blockforge.generated.goetysupreme.entity.GoetySkeletonServant;
import cn.blockforge.generated.goetysupreme.entity.GoetyZombieServant;
import cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat;
import cn.blockforge.generated.goetysupreme.compat.JvillageNativeGoals;
import cn.blockforge.generated.goetysupreme.compat.JvillageSpearGoals;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.entity.SecondRounderSkeletonServant;
import cn.blockforge.generated.goetysupreme.entity.SecondRounderZombieServant;
import cn.blockforge.generated.goetysupreme.entity.SedimentLordServant;
import cn.blockforge.generated.goetysupreme.entity.SerponCombatExecuter;

public final class JvillageSpearGoals {

    /**
     * J 村所有实体挂这两个 goal 都用 addGoal(1, ...)（见 JerotesVillage 源码里
     * SecondRounderEntity / CarvedVillagerEntity / SerponEntity 等 15 处），
     * 我们之前用 0，会压过仆从自己的近战 goal，导致举矛时没有任何别的 goal 接手，
     * 而 JerotesSpearUseGoal 停止（done 后 20 刻冷却）期间又不冲刺，整体就比普通仆从慢。
     */
    private static final int PRIORITY = 1;

    private JvillageSpearGoals() {
    }

    public static void attachIfEligible(GoalSelector goalSelector, PathfinderMob mob) {
        if (!canHoldJerotesWeapon(mob)) {
            return;
        }
        boolean yieldToThrow = mob instanceof PlayerMobServant;
        if (!hasGoalOfType(goalSelector, JerotesSpearUseGoal.class)) {
            // 速度必须对齐仆从自己的近战 goal：Goety 的 AbstractSkeletonServant 里
            // meleeGoal = new ModMeleeAttackGoal(this, 1.2D, false)，
            // 而 J 村给自家怪写的是 1.0D（它们的怪基础速度不同）。
            // 直接照抄 1.0D 会让拿矛的凋灵骷髅比不拿矛时慢 17%，看起来像"只会走路"。
            Goal spear = new JerotesSpearUseGoal<>(mob, 1.2D, 1.2D, 10.0F, 2.0F);
            goalSelector.addGoal(PRIORITY,
                    yieldToThrow ? new ThrowYieldGoal((PlayerMobServant) mob, spear) : spear);
        }
        if (!hasGoalOfType(goalSelector, JerotesPikeUseGoal.class)) {
            Goal pike = new JerotesPikeUseGoal(mob, 1.2D, true);
            goalSelector.addGoal(PRIORITY,
                    yieldToThrow ? new ThrowYieldGoal((PlayerMobServant) mob, pike) : pike);
        }
    }

    private static final class ThrowYieldGoal extends Goal {

        private final PlayerMobServant servant;
        private final Goal delegate;

        private ThrowYieldGoal(PlayerMobServant servant, Goal delegate) {
            this.servant = servant;
            this.delegate = delegate;
            setFlags(delegate.getFlags());
        }

        @Override
        public boolean canUse() {
            return !servant.isThrowEngagement() && !servant.isEnderPearlEngagement()
                    && delegate.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !servant.isThrowEngagement() && !servant.isEnderPearlEngagement()
                    && delegate.canContinueToUse();
        }

        @Override
        public boolean isInterruptable() {
            return delegate.isInterruptable();
        }

        @Override
        public void start() {
            delegate.start();
            servant.setCombatChaseSprint(servant.isSpearChasing());
        }

        @Override
        public void stop() {
            delegate.stop();
            servant.setCombatChaseSprint(false);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return delegate.requiresUpdateEveryTick();
        }

        @Override
        public void tick() {
            servant.setCombatChaseSprint(servant.isSpearChasing());
            delegate.tick();
            var foe=servant.getTarget();
            if(foe!=null && (foe.isMultipartEntity() || foe.getBbWidth()>servant.getBbWidth()))
                cn.blockforge.generated.goetysupreme.ai.PlayerMobMeleeAttackGoal.aim(servant,
                        cn.blockforge.generated.goetysupreme.ai.PlayerMobMeleeAttackGoal.nearest(servant,foe));
        }
    }

    private static boolean canHoldJerotesWeapon(PathfinderMob mob) {
        if (mob instanceof WitherSkeletonServant) {
            return true;
        }
        if (mob instanceof PlayerMobServant
                || mob instanceof SecondRounderZombieServant
                || mob instanceof SecondRounderSkeletonServant
                || mob instanceof GoetyZombieServant
                || mob instanceof GoetySkeletonServant) {
            return true;
        }
        if (mob instanceof AbstractSerpon && !(mob instanceof SerponCombatExecuter)) {
            return true;
        }
        return mob instanceof AbstractSedimentServant
                && !(mob instanceof SedimentLordServant);
    }

    private static boolean hasGoalOfType(GoalSelector goalSelector, Class<?> goalType) {
        for (WrappedGoal wrapped : goalSelector.getAvailableGoals()) {
            Goal goal = wrapped.getGoal();
            if (goalType.isInstance(goal)
                    || (goal instanceof ThrowYieldGoal guard && goalType.isInstance(guard.delegate))) {
                return true;
            }
        }
        return false;
    }
}
