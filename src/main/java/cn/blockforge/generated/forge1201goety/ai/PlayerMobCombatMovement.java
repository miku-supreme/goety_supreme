package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.entity.BattleTrace;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobCombatProfile;
import cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/** 战斗移动建议只在 MoveControl 合并一次，不改速度向量、击退或攻击计时。 */
final class PlayerMobCombatMovement {
    private int side, turnAfter;
    private Vec3 previous=Vec3.ZERO;
    private final PlayerMobProjectileAvoidance dodge=new PlayerMobProjectileAvoidance();

    static Vec3 blend(Vec3 old, Vec3 wanted, float turn) {
        if(old.lengthSqr()==0 || wanted.lengthSqr()==0)return wanted;
        double diff=net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(Math.atan2(wanted.z,wanted.x)-Math.atan2(old.z,old.x)));
        return old.normalize().yRot((float)-Math.toRadians(net.minecraft.util.Mth.clamp(diff,-turn,turn)));
    }

    Vec3 choose(PlayerMobServant mob,PlayerMobHazards nav,boolean peripheral) {
        if(!mob.isEffectiveAi() || mob.isPassenger() || !mob.onGround() || mob.meleeTiming.waiting() || nav.trapped()
                || mob.eatingBite || mob.tactics.onCircuit() || mob.tactics.retreating() || mob.recoveryActive() && (mob.isUsingItem() || mob.isCastingWand())) {
            previous=Vec3.ZERO;return Vec3.ZERO;
        }
        LivingEntity target=mob.getTarget();
        boolean locked=target!=null && (mob.tactics.locked(target) || mob.tactics.kiting());
        boolean orbit=target!=null && target.isAlive() && !mob.repositionGuard && !mob.tactics.profile().caster() && !mob.isCrouchGuarding()
                && !mob.isCastingWand() && !mob.fleeEatActive && !mob.isStaying() && (!mob.isCommanded() || mob.getPriorityTarget()==target)
                && mob.hasLineOfSight(target) && (locked || peripheral);
        double step=mob.getBbWidth()+mob.getDeltaMovement().horizontalDistance()+mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
        Vec3 desired=Vec3.ZERO;
        boolean boundary=orbit && nav.needsStance(target);
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"环绕",locked,orbit,boundary,peripheral);
        // 近战未接敌（包括受击飞离）时让导航先收距离；保留实际弹道、冲撞和地面警告。
        if(orbit && !boundary && !peripheral && !mob.tactics.recovering()
                && (!PlayerMobCombatProfile.ranged(mob.getMainHandItem()) || mob.tactics.front())
                && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,target)>mob.meleeAttackReachSqr())orbit=false;
        // 已经选到可达的安全攻击位时，优先把这条路线走完。
        if(boundary && nav.approachingEdge()) orbit=boundary=false;
        if(boundary) {
            if(side==0)side=(mob.getId()&1)==0?1:-1;
            desired=nav.contour(target,previous,side,step);
            if(desired.lengthSqr()==0 && mob.tickCount>=turnAfter){
                desired=nav.contour(target,Vec3.ZERO,-side,step);
                if(desired.lengthSqr()>0){side=-side;turnAfter=mob.tickCount+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;}
            }
            mob.setCombatChaseSprint(locked && !mob.isUsingItem() && !mob.eatingBite);
            nav.trace("沿危险区外缘机动");
        } else if(orbit){
            if(side==0)side=(mob.getId()&1)==0?1:-1;
            Vec3 forward=target.position().subtract(mob.position()).multiply(1,0,1).normalize();
            Vec3 tangent=new Vec3(-forward.z,0,forward.x).scale(side);
            boolean ranged=PlayerMobCombatProfile.ranged(mob.getMainHandItem()) && !mob.tactics.front();
            double gap=PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,target);
            double outer=Math.min(Math.sqrt(mob.meleeAttackReachSqr()),PlayerMobServantConfig.MELEE_KEEP_DISTANCE_MAX.get());
            if(outer<=0)outer=Math.sqrt(mob.meleeAttackReachSqr());
            double inner=Math.min(outer,PlayerMobServantConfig.MELEE_KEEP_DISTANCE_MIN.get());
            boolean advance=!peripheral && (ranged ? mob.distanceToSqr(target)>PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS*PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS
                    : gap>outer*outer);
            boolean back=mob.tactics.recovering() && mob.distanceToSqr(target)<36 || (ranged ? mob.distanceToSqr(target)<36 : gap<inner*inner);
            if(mob.tactics.recovering())advance=false;
            Vec3 radial=back?forward.reverse():advance?forward:Vec3.ZERO;
            if(!ranged && !advance && !back && !peripheral && gap>0) {
                // 弦线近似：补偿直线切向一步产生的半径增量。
                double stride=mob.getDeltaMovement().horizontalDistance();
                radial=forward.scale(stride/(2*Math.max(step,mob.distanceTo(target))));
            }
            desired=tangent.add(radial).normalize();
            if(!nav.safeStep(desired.scale(step))) {
                desired=Vec3.ZERO;
                if(nav.safeStep(tangent.scale(step))) desired=tangent;
                else if(radial.lengthSqr()>0 && nav.safeStep(radial.normalize().scale(step)))desired=radial.normalize();
                else if(nav.safeStep(forward.reverse().scale(step)))desired=forward.reverse();
                else if(mob.tickCount>=turnAfter && nav.safeStep(tangent.reverse().scale(step))) {
                    side=-side;turnAfter=mob.tickCount+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;desired=tangent.reverse();
                }
            }
            mob.setCombatChaseSprint(locked && !mob.isUsingItem() && !mob.eatingBite);
        }
        if(!orbit && !mob.repositionGuard && target!=null && !mob.isCastingWand() && !mob.isUsingShield() && !mob.isStaying()
                && !nav.approachingEdge() && (nav.isDone() || PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,target)<=mob.meleeAttackReachSqr())){
            Vec3 lane=cn.blockforge.generated.goetysupreme.entity.PlayerMobBattlefield.evadeLane(mob,target);
            if(lane.lengthSqr()>0 && nav.safeStep(lane.scale(step)))desired=lane;
        }
        if(!mob.isCastingWand() && !mob.isCrouchGuarding() && !boundary){
            Vec3 impact=cn.blockforge.generated.goetysupreme.entity.PlayerMobBattlefield.avoidImpact(mob,target);
            if(impact.lengthSqr()>0 && nav.safeStep(impact.scale(step)))desired=impact;
        }
        Vec3 correction=dodge.movement(mob,nav);
        if(correction.lengthSqr()>0)desired=correction;
        desired=PlayerMobSpellWarnings.steer(mob,nav,desired,previous,step);
        if(desired.lengthSqr()==0){previous=Vec3.ZERO;return Vec3.ZERO;}
        Vec3 old=previous.lengthSqr()>0?previous:mob.getDeltaMovement().multiply(1,0,1);
        Vec3 result=blend(old,desired,30F);
        if(!nav.safeStep(result.scale(step)))result=boundary && nav.safeStep(desired.scale(step)) ? desired : Vec3.ZERO;
        previous=result;
        return result;
    }
}
