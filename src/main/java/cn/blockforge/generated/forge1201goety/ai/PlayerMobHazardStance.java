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
    private int side;
    private int retryAt;
    private int approachUntil;
    private boolean blocked;

    void obstructed() { if (mode == Mode.APPROACH) blocked = true; }

    void circle(PlayerMobServant mob, LivingEntity target) {
        if (side == 0) side = mob.getId() % 2 == 0 ? 1 : -1;
        Vec3 away = mob.position().subtract(target.position()).multiply(1,0,1).normalize();
        Vec3 lateral = new Vec3(-away.z, 0, away.x).scale(side);
        double step = mob.getBbWidth() + mob.getDeltaMovement().horizontalDistance()
                + mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if (!nav.safeStep(lateral.scale(step))) {
            if (nav.safeStep(lateral.reverse().scale(step))) { side = -side; lateral = lateral.reverse(); }
            else if (nav.safeStep(away.scale(step))) lateral = away;
            else { mob.getMoveControl().strafe(0,0); return; }
        }
        Vec3 local = lateral.yRot(mob.getYRot()*net.minecraft.util.Mth.DEG_TO_RAD);
        mob.getMoveControl().strafe((float)local.z,(float)local.x);
    }

    PlayerMobHazardStance(PlayerMobHazards nav) { this.nav = nav; }

    Mode plan(PlayerMobServant mob, LivingEntity target, List<AABB> zones) {
        if (target == null || !target.isAlive() || zones.isEmpty() || nav.unsafe(mob.getBoundingBox())) return clear();
        // 只把挡住当前攻击路线的区域算进来，身后的雷不影响正面的敌人。
        Vec3 line = target.position().subtract(mob.position());
        if (!nav.unsafe(target.getBoundingBox()) && !nav.crosses(line)) return clear();
        boolean same = enemy == target.getId() && target.blockPosition().equals(enemyBlock);
        if (PlayerMobMeleeAttackGoal.gapDistanceSqr(mob, target) <= mob.meleeAttackReachSqr()
                && mob.getSensing().hasLineOfSight(target)) {
            remember(target, zones, Mode.HOLD);
            return mode;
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
        // 从敌人碰撞箱向外扩展真实近战距离，搜索能站立、有视线且避开伤害的格子。
        double reach = Math.min(ServantMineAvoidance.SCAN_RADIUS, Math.sqrt(mob.meleeAttackReachSqr()));
        AABB ring = target.getBoundingBox().inflate(reach + mob.getBbWidth()/2, reach, reach + mob.getBbWidth()/2);
        Set<BlockPos> goals = new HashSet<>();
        for (BlockPos pos : BlockPos.betweenClosed(net.minecraft.util.Mth.floor(ring.minX), net.minecraft.util.Mth.floor(ring.minY),
                net.minecraft.util.Mth.floor(ring.minZ), net.minecraft.util.Mth.floor(ring.maxX),
                net.minecraft.util.Mth.floor(ring.maxY), net.minecraft.util.Mth.floor(ring.maxZ))) {
            if (pos.equals(mob.blockPosition()) || !mob.level().loadedAndEntityCanStandOn(pos.below(), mob)) continue;
            Vec3 feet = Vec3.atBottomCenterOf(pos);
            AABB body = mob.getBoundingBox().move(feet.subtract(mob.position()));
            if (nav.unsafe(body) || PlayerMobMeleeAttackGoal.gapDistanceSqr(body, target.getBoundingBox()) > reach*reach
                    || !mob.level().noCollision(mob, body)) continue;
            if (mob.level().clip(new ClipContext(feet.add(0, mob.getEyeHeight(), 0), target.getEyePosition(),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob)).getType() == HitResult.Type.MISS) goals.add(pos.immutable());
        }
        if (!goals.isEmpty()) {
            Path path = nav.createPath(goals, 0);
            if (path != null && path.canReach() && !path.isDone() && goals.contains(path.getTarget())) {
                approach = path;
                destination = path.getTarget();
                approachUntil = mob.tickCount + PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;
                mode = Mode.APPROACH;
            }
        }
        return mode;
    }

    boolean position(PlayerMobServant mob, LivingEntity target, List<AABB> zones, double speed) {
        Mode current = plan(mob, target, zones);
        if (current == Mode.NORMAL) return false;
        if (current == Mode.APPROACH) {
            if (approach != null) {
                if (!nav.moveTo(approach, speed)) mode = Mode.RANGED;
                approach = null;
            }
            nav.trace("绕到安全攻击位");
        } else {
            nav.stop();
            if (current == Mode.HOLD) mob.getMoveControl().strafe(0, 0);
            else circle(mob, target);
            mob.setCombatChaseSprint(false);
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
