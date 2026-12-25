package cn.blockforge.generated.goetysupreme.ai;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;

public final class PlayerMobTrappedEscapeGoal extends Goal {

    private final PlayerMobServant mob;

    private int settleTicks;

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    private boolean escapingFire() {
        return mob.getNavigation() instanceof PlayerMobHazards nav && nav.escape.update();
    }

    public PlayerMobTrappedEscapeGoal(PlayerMobServant mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return escapingFire() || mob.isTrappedInHazard() && mob.isHazardEscapeReady();
    }

    @Override
    public boolean canContinueToUse() {
        return settleTicks > 0 || canUse();
    }

    @Override
    public void start() {
        mob.setAggressive(true);
    }

    @Override
    public void stop() {
        settleTicks = 0;
        mob.setCombatChaseSprint(false);
        if (mob.getMoveControl() instanceof PlayerMobStrafeMoveControl control) control.fireEscape(null);
    }

    @Override
    public void tick() {
        if (mob.getMoveControl() instanceof PlayerMobStrafeMoveControl control) control.fireEscape(null);
        if(settleTicks>0 && escapingFire() && !mob.pearlFlying())settleTicks=0;
        if (settleTicks > 0) {
            settleTicks--;
            mob.getNavigation().stop();
            mob.getMoveControl().strafe(0.0F, 0.0F);
            return;
        }
        if (escapingFire() && mob.getNavigation() instanceof PlayerMobHazards nav
                && mob.getMoveControl() instanceof PlayerMobStrafeMoveControl control) {
            nav.stop();
            mob.stopShieldGuard();
            if (mob.isUsingItem() && cn.blockforge.generated.goetysupreme.entity.PlayerMobCombatProfile.ranged(mob.getUseItem())) {
                mob.stopUsingItem();
                mob.setChargingCrossbow(false);
            }
            mob.updateCombatCrouch(null);
            mob.setCombatChaseSprint(true);
            if (nav.escape.landing()!=null && mob.isHazardEscapeReady()) {
                if (mob.tryEscapeDisplacement(nav.escape.landing())>0 && !mob.pearlFlying()) return;
            }
            control.fireEscape(nav.escape.direction());
            return;
        }
        if (mob.isTrappedInHazard() && mob.isHazardEscapeReady()) settleTicks = mob.tryEscapeHazard();
    }
}
