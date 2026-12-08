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

    private static final int DISPLACEMENT_DELAY_TICKS = 40;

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

    private int settleTicks;

    private boolean displaced;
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
        if (mob.level().isClientSide || !mob.isEffectiveAi()) {
            return false;
        }
        if (mob.isUnderPanicEscape()) {
            return true;
        }
        if (mob.isCastingPartingShot()) {
            return false;
        }
        if (mob.escapePartingShotTarget() != null) {
            return false;
        }
        return mob.isFocusFireEscapeReady() && mob.isUnderFocusFire();
    }

    @Override
    public boolean canContinueToUse() {
        if (yieldForPartingShot || expired) {
            return false;
        }
        return settleTicks > 0 || (fleeTicks < MAX_FLEE_TICKS && !displaced);
    }

    @Override
    public void start() {
        panicEscape = mob.isUnderPanicEscape();
        mob.setAggressive(true);
        mob.markFocusFireEscaped();
        settleTicks = 0;
        displaced = false;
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
        settleTicks = 0;
        displaced = false;
        fleeTicks = 0;
        fleePos = null;
        yieldForPartingShot = false;
        expired = false;
        panicEscape = false;
        mob.setCombatChaseSprint(false);
        mob.getNavigation().stop();
        mob.getMoveControl().strafe(0.0F, 0.0F);
    }

    @Override
    public void tick() {
        if (settleTicks > 0) {
            settleTicks--;
            mob.getNavigation().stop();
            mob.getMoveControl().strafe(0.0F, 0.0F);
            return;
        }
        fleeTicks++;
        // 按秒计费（菈喵 2026-11-29 口径）：第 1 秒（0~20 刻）进来就跑，无条件给这一秒的两次瞬移；
        // 之后每满 20 刻判定一次「最近 20 刻内受伤 ≥ 2 次」，不够就整条 goal 结束；
        // 够就继续下一秒的两次。上限仍是 MAX_FLEE_TICKS(60) → 3 秒 6 次。
        if (fleeTicks > SECOND_WINDOW_TICKS && fleeTicks % SECOND_WINDOW_TICKS == 0
                && mob.recentHurtCount(SECOND_WINDOW_TICKS) < MIN_HURTS_PER_SECOND) {
            expired = true;
            return;
        }
        LivingEntity threat = mob.nearestThreat(mob.getTarget(), THREAT_RADIUS);
        if (threat != null) {
            mob.getLookControl().setLookAt(threat, 30.0F, 30.0F);
        }
        if (--displacementDelay <= 0) {
            boolean panic = panicEscape || mob.isUnderPanicEscape();
            if (threat != null && PlayerMobWandSpellGoal.hasPartingShotTarget(mob, threat, panic)) {
                mob.requestEscapePartingShot(threat, panic);
                yieldForPartingShot = true;
                return;
            }
            if (PlayerMobWandSpellGoal.canBurstDisplacement(mob)) {
                double distance = threat == null ? Double.MAX_VALUE : mob.distanceTo(threat);
                String band = distance > PlayerMobWandSpellGoal.ENGAGE_MAX_DISTANCE
                        ? "远/侧面" : "近/侧后";
                int settle = PlayerMobWandSpellGoal.burstDisplacement(mob,
                        displacementDir(threat, distance), displacementTravel(distance),
                        "FocusFireEscape(着火闪避/" + band + ")");
                if (settle > 0) {
                    displaced = true;
                    settleTicks = settle;
                    displacementDelay = DISPLACEMENT_DELAY_TICKS;
                    mob.setCombatChaseSprint(true);
                    return;
                }
            }
            displacementDelay = 10;
        }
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
