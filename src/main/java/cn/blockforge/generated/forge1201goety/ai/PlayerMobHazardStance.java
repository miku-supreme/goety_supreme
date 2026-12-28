package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.util.ServantMineAvoidance;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.*;

/** 同一战局保持安全攻击位，不在追击和撤退之间按刻切换。 */
final class PlayerMobHazardStance {
    enum Mode { NORMAL, HOLD, APPROACH, RANGED }
    private final PlayerMobHazards nav;
    private int enemy;
    private BlockPos enemyBlock;
    private List<AABB> barriers = List.of();
    private BlockPos destination;
    private Path approach;
    private Mode mode = Mode.NORMAL;
    private int retryAt;
    private int approachUntil;
    private int progressNode;
    private boolean blocked;

    void obstructed() { if (mode == Mode.APPROACH) blocked = true; }

    boolean approachingEdge() {
        return mode == Mode.APPROACH && !blocked && destination!=null && !nav.isDone()
                && destination.equals(nav.getPath().getTarget());
    }

    void circle(PlayerMobServant mob, LivingEntity target) {
        if (mob.getMoveControl() instanceof PlayerMobStrafeMoveControl control) control.perimeter();
    }

    PlayerMobHazardStance(PlayerMobHazards nav) { this.nav = nav; }

    Mode plan(PlayerMobServant mob, LivingEntity target, List<AABB> zones) {
        if (target == null || !target.isAlive() || nav.unsafe(mob.getBoundingBox()) || !nav.needsStance(target)) return clear();
        boolean same = enemy == target.getId() && target.blockPosition().equals(enemyBlock);
        if (PlayerMobMeleeAttackGoal.gapDistanceSqr(mob, target) <= mob.meleeAttackReachSqr()
                && !mob.repositionGuard && PlayerMobMeleeAttackGoal.visible(mob,target)) {
            remember(target, zones, Mode.HOLD);
            return mode;
        }
        if(same && approachingEdge() && nav.getPath().getNextNodeIndex()>progressNode){
            progressNode=nav.getPath().getNextNodeIndex();
            approachUntil=mob.tickCount+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;
        }
        if (same && mode == Mode.APPROACH && (blocked || mob.tickCount >= approachUntil)) {
            remember(target, zones, Mode.RANGED);
            retryAt = mob.tickCount + PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;
            return mode;
        }
        if (same && barriers.equals(zones)) {
            if (mode == Mode.RANGED && mob.tickCount < retryAt) return mode;
            if (mode == Mode.APPROACH && destination != null && !mob.blockPosition().equals(destination)
                    && (approach != null || !nav.isDone() && destination.equals(nav.getPath().getTarget()))) return mode;
        }
        remember(target, zones, Mode.RANGED);
        retryAt = mob.tickCount + PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;
        Path path=attackPath(mob,target);
        if(path!=null){
            approach=path;destination=path.getTarget();progressNode=path.getNextNodeIndex();
            approachUntil=mob.tickCount+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;
            mode=Mode.APPROACH;
        }
        return mode;
    }

    Path attackPath(PlayerMobServant mob,LivingEntity target){
        // 从敌人碰撞箱向外扩展真实近战距离，搜索能站立、有视线且避开伤害的格子。
        double reach = Math.min(ServantMineAvoidance.SCAN_RADIUS, Math.sqrt(mob.meleeAttackReachSqr()));
        AABB hitBox=PlayerMobMeleeAttackGoal.nearestBox(mob,target);
        AABB ring = hitBox.inflate(reach + mob.getBbWidth()/2, reach, reach + mob.getBbWidth()/2);
        Set<BlockPos> goals = new HashSet<>();
        for (BlockPos pos : BlockPos.betweenClosed(net.minecraft.util.Mth.floor(ring.minX), net.minecraft.util.Mth.floor(ring.minY),
                net.minecraft.util.Mth.floor(ring.minZ), net.minecraft.util.Mth.floor(ring.maxX),
                net.minecraft.util.Mth.floor(ring.maxY), net.minecraft.util.Mth.floor(ring.maxZ))) {
            if (pos.equals(mob.blockPosition()) || !mob.isWithinRestriction(pos) || !mob.level().getWorldBorder().isWithinBounds(pos)
                    || !mob.level().loadedAndEntityCanStandOn(pos.below(), mob)) continue;
            Vec3 feet = Vec3.atBottomCenterOf(pos);
            AABB body = mob.getBoundingBox().move(feet.subtract(mob.position()));
            if (nav.unsafe(body) || cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper.isDangerousBlockLanding(mob.level(),mob,feet.x,feet.y,feet.z)
                    || PlayerMobMeleeAttackGoal.gapDistanceSqr(body, hitBox) > reach*reach
                    || !mob.level().noCollision(mob, body)) continue;
            Vec3 eye=feet.add(0,mob.getEyeHeight(),0);
            if (mob.level().clip(new ClipContext(eye, PlayerMobMeleeAttackGoal.contact(eye,hitBox),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob)).getType() == HitResult.Type.MISS) goals.add(pos.immutable());
        }
        if (!goals.isEmpty()) {
            Path path = nav.createPath(goals, 0);
            if (path != null && path.canReach() && !path.isDone() && goals.contains(path.getTarget())) {
                return path;
            }
        }
        return null;
    }

    boolean position(PlayerMobServant mob, LivingEntity target, List<AABB> zones, double speed) {
        Mode current = plan(mob, target, zones);
        if(current==Mode.RANGED && mob.tactics.limited(target)){
            mob.tactics.waitForOpening(target);
            if(!nav.isDone())nav.stop();
            circle(mob,target);
            if(!mob.tactics.guardingShot())mob.faceCombat(PlayerMobMeleeAttackGoal.nearest(mob,target));
            nav.trace("外围寻找进攻位置");return true;
        }
        mob.tactics.clearOpening(target);
        if (current == Mode.NORMAL) return false;
        if (current == Mode.APPROACH) {
            if (approach != null) {
                if (!nav.moveTo(approach, speed)) mode = Mode.RANGED;
                approach = null;
            }
            nav.trace("绕到安全攻击位");
        } else {
            nav.stop();
            if (current == Mode.HOLD) {mob.getMoveControl().strafe(0, 0);mob.setCombatChaseSprint(false);}
            else circle(mob, target);
            nav.trace(current == Mode.HOLD ? "柱外攻击" : "柱外防御机动");
        }
        return true;
    }

    private void remember(LivingEntity target, List<AABB> zones, Mode next) {
        enemy = target.getId();
        blocked = false;
        enemyBlock = target.blockPosition();
        barriers = zones;
        destination = null;
        approach = null;
        mode = next;
    }

    private Mode clear() {
        enemyBlock = destination = null;
        approach = null;
        barriers = List.of();
        return mode = Mode.NORMAL;
    }
}
