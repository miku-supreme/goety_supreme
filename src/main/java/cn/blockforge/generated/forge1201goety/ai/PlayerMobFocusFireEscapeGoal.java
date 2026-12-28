package cn.blockforge.generated.goetysupreme.ai;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.util.ServantMineAvoidance;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobWandSpellGoal;

public final class PlayerMobFocusFireEscapeGoal extends Goal {

    private static final double THREAT_RADIUS = 12.0D;

    private static final int MAX_FLEE_TICKS = 60;

    private static final int FLEE_REPATH_TICKS = 20;

    /** 「1 秒」的窗口（刻），菈喵口径：每 20 刻判定一次要不要续瞬移。 */
    private static final int SECOND_WINDOW_TICKS = 20;

    /** 续瞬移的门槛：最近 20 刻内至少挨打这么多次。 */
    private static final int MIN_HURTS_PER_SECOND = 2;

    /** 施法距离内（贴脸）的瞬移距离下限 / 上限。 */
    private static final double NEAR_TRAVEL_MIN = 14.0D;
    private static final double NEAR_TRAVEL_MAX = 24.0D;

    /** 施法距离外（已经安全）的瞬移距离下限 / 上限。 */
    private static final double FAR_TRAVEL_MIN = 4.0D;
    private static final double FAR_TRAVEL_MAX = 14.0D;

    private final PlayerMobServant mob;

    private boolean awaitingPearl;
    private int fleeTicks;
    private int fleeRepath;
    private int displacementDelay;

    /** 某一秒挨打不够次数时置位，让 {@link #canContinueToUse()} 结束整条 goal。 */
    private boolean expired;

    private boolean yieldForPartingShot;

    private boolean panicEscape;
    @Nullable
    private Vec3 fleePos;

    public PlayerMobFocusFireEscapeGoal(PlayerMobServant mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public boolean canUse() {
        if (mob.isStaying() || mob.level().isClientSide || !mob.isEffectiveAi()) {
            return false;
        }
        if(mob.isTrappedInHazard() || mob.getNavigation() instanceof PlayerMobHazards nav && nav.escapingFire())return false;
        if (mob.isUnderPanicEscape()) {
            return true;
        }
        if (mob.healingCast() || mob.isCastingPartingShot() || mob.eatingBite || mob.isUsingItem() && mob.getUseItem().is(net.minecraft.world.item.Items.POTION)) {
            return false;
        }
        if (mob.escapePartingShotTarget() != null) {
            return false;
        }
        return mob.isFocusFireEscapeReady() && mob.isUnderFocusFire();
    }

    @Override
    public boolean canContinueToUse() {
        if (mob.isStaying() || yieldForPartingShot || expired || mob.isTrappedInHazard() || mob.getNavigation() instanceof PlayerMobHazards nav && nav.escapingFire()) {
            return false;
        }
        return fleeTicks < MAX_FLEE_TICKS && (!awaitingPearl || mob.pearlFlying()
                || mob.recentHurtCount(SECOND_WINDOW_TICKS)>=MIN_HURTS_PER_SECOND);
    }

    @Override
    public void start() {
        panicEscape = mob.isUnderPanicEscape();
        mob.setAggressive(true);
        mob.markFocusFireEscaped();
        mob.tactics.setRetreating(true);
        if(!mob.closePursuit(mob.getTarget()))mob.stopShieldGuard();
        awaitingPearl = false;
        fleeTicks = 0;
        fleeRepath = 0;
        displacementDelay = 0;
        expired = false;
        yieldForPartingShot = false;
        fleePos = null;
        if (panicEscape) {
            mob.clearForcedPartingShot();
        }
        mob.setCombatChaseSprint(true);
    }

    @Override
    public void stop() {
        boolean handoff=!yieldForPartingShot && !mob.healingCast() && mob.getNavigation() instanceof PlayerMobHazards nav && nav.retainEscape();
        mob.tactics.setRetreating(false);
        awaitingPearl = false;
        fleeTicks = 0;
        fleePos = null;
        yieldForPartingShot = false;
        expired = false;
        panicEscape = false;
        if(!handoff){
            mob.setCombatChaseSprint(false);
            mob.getNavigation().stop();
            mob.getMoveControl().strafe(0.0F, 0.0F);
        }
    }

    @Override
    public void tick() {
        fleeTicks++;
        // 首次立即撤离；前一秒内仍连续挨打才补位移。珍珠飞行期间只走路。
        var hunter=mob.tactics.pursuingBoss();
        boolean released=hunter==null && mob.tactics.formerHunter()!=null;
        LivingEntity threat = mob.nearestThreat(hunter!=null?hunter:released?null:mob.getTarget(), THREAT_RADIUS);
        if(!released && mob.closePursuit(mob.getTarget()))threat=mob.getTarget();
        if(released && threat==null && !mob.pearlFlying() && !mob.isUnderPanicEscape()){
            expired=true;return;
        }
        if (!mob.pearlFlying() && fleeTicks>=SECOND_WINDOW_TICKS && !mob.isUnderFocusFire()
                && !(mob.recoveryActive() && (mob.closePursuit(threat) || hunter!=null && hunter.hasLineOfSight(mob) && !mob.hasFleeEatFood() && !mob.canRescueSelf() && !mob.hasCastableHeal()))) {
            expired = true;
            return;
        }
        if (!mob.pearlFlying() && (mob.isUnderPanicEscape() || --displacementDelay <= 0 && (fleeTicks==1 || mob.isUnderFocusFire()))) {
            boolean panic = panicEscape || mob.isUnderPanicEscape();
            double distance = threat == null ? Double.MAX_VALUE : mob.distanceTo(threat);
            Vec3 dir=displacementDir(threat,distance);
            boolean escaped=(fleeTicks==1 && panicEscape || mob.isUnderPanicEscape() || fleeTicks>1 && mob.dangerLevel()>=2)
                    ? mob.tryRetreat(dir,displacementTravel(distance),threat,"集火逃生")
                    : PlayerMobWandSpellGoal.tryBurst(mob,dir,displacementTravel(distance),"战术撤离");
            awaitingPearl=mob.pearlFlying();
            if (escaped) {fleePos=null;mob.getNavigation().stop();}
            if(mob.isUnderFocusFire())mob.markFocusFireEscaped();
            if (!escaped && threat != null && PlayerMobWandSpellGoal.hasPartingShotTarget(mob, threat, panic)) {
                mob.requestEscapePartingShot(threat, panic);
                yieldForPartingShot = true;
                return;
            }
            displacementDelay = 10;
        }
        mob.retreatGuard(threat);
        LivingEntity shooter=hunter!=null?hunter:threat;
        if(hunter!=null && mob.getNavigation() instanceof PlayerMobHazards nav && nav.escapePursuit(hunter,1.25D))return;
        if(shooter!=null && mob.getNavigation() instanceof PlayerMobHazards nav && nav.seekCover(shooter,mob.position().subtract(shooter.position()),1.25D,true))return;
        if (fleePos == null || --fleeRepath <= 0) {
            fleePos = LandRandomPos.getPosAway(mob, 16, 7,
                    threat != null ? threat.position() : mob.position());
            fleeRepath = FLEE_REPATH_TICKS;
        }
        Vec3 dest = ServantMineAvoidance.safeDestination(mob, fleePos, 8.0D);
        if (dest == null) {
            Vec3 dir = awayFrom(threat).scale(8.0D);
            dest = ServantMineAvoidance.safeDestination(mob,
                    new Vec3(mob.getX() + dir.x, mob.getY(), mob.getZ() + dir.z), 8.0D);
        }
        if (dest != null) {
            mob.getLookControl().setLookAt(dest.x,mob.getEyeY(),dest.z,30,30);
            mob.setCombatChaseSprint(true);
            mob.getNavigation().moveTo(dest.x, dest.y, dest.z, 1.25D);
        }
    }

    private Vec3 awayFrom(@Nullable LivingEntity threat) {
        return PlayerMobWandSpellGoal.sideBackAway(mob, threat);
    }

    /**
     * 挨打闪避的方向，按「是否在施法距离内」分档（菈喵 2026-11-29 口径）：
     * 距离内（贴脸）用侧后方 35~60°；距离外（已经安全）直接纯侧面 90°。
     */
    private Vec3 displacementDir(@Nullable LivingEntity threat, double distance) {
        if (threat != null && distance > PlayerMobWandSpellGoal.ENGAGE_MAX_DISTANCE) {
            return PlayerMobWandSpellGoal.sideStepAway(mob, threat);
        }
        return PlayerMobWandSpellGoal.sideBackAway(mob, threat);
    }

    /**
     * 挨打闪避的距离，同样按距离分档：
     * 施法距离内 = {@code clamp(28 - dist, 14, 24)}（越贴脸退越远）；
     * 施法距离外 = {@code clamp(dist - 28, 4, 14)}（越远只轻挪）。
     */
    private double displacementTravel(double distance) {
        double engage = PlayerMobWandSpellGoal.ENGAGE_MAX_DISTANCE;
        if (distance > engage) {
            return net.minecraft.util.Mth.clamp(distance - engage, FAR_TRAVEL_MIN, FAR_TRAVEL_MAX);
        }
        return net.minecraft.util.Mth.clamp(engage - distance, NEAR_TRAVEL_MIN, NEAR_TRAVEL_MAX);
    }
}
