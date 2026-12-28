package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.entity.BattleTrace;
import cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** 牵制是朝下一段路线正向疾跑，不是边看首领边横移。 */
public final class PlayerMobKiteGoal extends Goal {
    private final PlayerMobServant mob;
    private int side,retry,reverseAt;
    private LivingEntity boss;
    private Vec3 anchor,previous=Vec3.ZERO;
    private boolean boundary;

    public PlayerMobKiteGoal(PlayerMobServant mob){
        this.mob=mob;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public boolean canUse(){
        return !mob.isStaying() && mob.tactics.kiting() && !mob.readiness.movingShot() && !mob.isCastingWand() && !mob.isUsingFood()
                && mob.getNavigation() instanceof PlayerMobHazards && !mob.isTrappedInHazard();
    }
    @Override public boolean canContinueToUse(){return canUse() && boss==mob.tactics.kiteTarget();}
    @Override public void start(){
        boss=mob.tactics.kiteTarget();
        side=(mob.getId()&1)==0?1:-1;
        reverseAt=retry=0;anchor=null;previous=Vec3.ZERO;
        if(mob.getNavigation() instanceof PlayerMobHazards nav && (nav.retainEscape() || nav.keepCircuit(boss,1.25D))){
            anchor=boss.position();boundary=nav.needsStance(boss);
            previous=nav.getPath().getNextEntityPos(mob).subtract(mob.position()).multiply(1,0,1).normalize();
        }else mob.getNavigation().stop();
        mob.stopShieldGuard();
        mob.tactics.runningCircuit(true);
    }
    @Override public void stop(){
        mob.tactics.runningCircuit(false);
        if(!(mob.getNavigation() instanceof PlayerMobHazards nav && (nav.retainEscape() || !mob.recoveryActive() && nav.keepCircuit(boss,1.0D)))){
            mob.getNavigation().stop();mob.setCombatChaseSprint(false);
        }else if(!mob.recoveryActive())mob.setCombatChaseSprint(false);
        boss=null;
    }

    static Vec3 heading(Vec3 from,Vec3 center,int sign,double radius,double stride){
        Vec3 out=from.subtract(center).multiply(1,0,1);
        double distance=out.length();
        out=distance==0?new Vec3(1,0,0):out.normalize();
        Vec3 tangent=new Vec3(-out.z,0,out.x).scale(sign);
        double radial=(Math.sqrt(Math.max(0,radius*radius-stride*stride))-distance)/stride;
        return tangent.add(out.scale(Math.max(-1,Math.min(1,radial)))).normalize();
    }

    @Override public void tick(){
        if(boss==null || !canContinueToUse())return;
        PlayerMobHazards nav=(PlayerMobHazards)mob.getNavigation();
        mob.stopShieldGuard();mob.setCombatChaseSprint(true);
        if(mob.recoveryActive() && nav.escapePursuit(boss,1.25D))return;
        boolean edge=nav.needsStance(boss);
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"牵制",edge,side,retry-mob.tickCount,previous.toString(),String.valueOf(anchor));
        double stride=PlayerMobServant.HAZARD_ESCAPE_MIN_RADIUS;
        Vec3 warning=PlayerMobSpellWarnings.steer(mob,nav,Vec3.ZERO,previous,mob.getBbWidth()+mob.getDeltaMovement().horizontalDistance());
        if(warning.lengthSqr()>0 && warning.dot(previous)<=0 && !nav.isDone())nav.stop();
        if(anchor==null || boundary!=edge || boss.position().distanceToSqr(anchor)>stride*stride) {
            if(anchor==null || boundary!=edge || !nav.isDone() && nav.crosses(nav.getPath().getNextEntityPos(mob).subtract(mob.position())))nav.stop();
            anchor=boss.position();boundary=edge;
        }
        Path current=nav.getPath();
        double launchDistance=mob.getDeltaMovement().horizontalDistance()*PlayerMobStride.flight(mob.stridePower(),
                mob.getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_GRAVITY.get()),0);
        double lead=Math.min(stride/2,Math.max(mob.getBbWidth(),launchDistance));
        boolean finishing=mob.onGround() && current!=null && !current.isDone() && current.getEndNode()!=null
                && Vec3.atBottomCenterOf(current.getEndNode().asBlockPos()).subtract(mob.position()).horizontalDistanceSqr()<=lead*lead;
        if((nav.isDone() || finishing) && mob.onGround() && mob.tickCount>=retry){
            anchor=boss.position();boundary=edge;
            Vec3 dir=edge?nav.contour(boss,previous,-side,stride,true):Vec3.ZERO;
            if(dir.lengthSqr()==0){
                Vec3 team=mob.tactics.center();
                double radius=PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS;
                Vec3 gap=team.subtract(anchor).multiply(1,0,1);
                Vec3 center=anchor.add(gap.normalize().scale(Math.min(radius-stride,gap.length()/2)));
                double orbit=Math.max(stride,radius-center.distanceTo(anchor));
                dir=heading(mob.position(),center,side,orbit,stride);
                if(mob.position().distanceTo(team)>radius+stride) {
                    Vec3 home=team.subtract(mob.position()).multiply(1,0,1).normalize();
                    dir=dir.add(home.scale(2)).normalize();
                }
            }
            if(warning.lengthSqr()>0 && warning.dot(dir)>=0)dir=dir.add(warning).normalize();
            if(warning.lengthSqr()==0 && nav.seekCover(boss,dir,1.25D,false))previous=dir.normalize();
            else if(!route(nav,dir,stride) && (finishing || !route(nav,dir,stride/2))) {
                if(finishing && !nav.isDone()){
                    retry=mob.tickCount+Math.max(1,(int)Math.ceil(lead/Math.max(mob.getBbWidth(),mob.getDeltaMovement().horizontalDistance())));
                    nav.circuitIntent(boss,previous);return;
                }
                retry=mob.tickCount+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;
        if(BattleTrace.enabled(mob))BattleTrace.event(mob,"牵制路径失败",dir.toString());
                if(mob.tickCount>=reverseAt && (route(nav,dir.reverse(),stride) || route(nav,dir.reverse(),stride/2))) {
                    side=-side;reverseAt=mob.tickCount+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;retry=0;
                }
            }
        }
        if(!mob.onGround()){
            Vec3 glide=warning.lengthSqr()>0?warning:previous.lengthSqr()>0?previous:mob.getDeltaMovement();
            nav.circuitIntent(boss,glide);return;
        }
        if(nav.isDone()){
            // 完整路径搜索限频不等于停步。只按脚下安全检查补短步，不在冷却内反复创建路径。
            Vec3 dir=warning.lengthSqr()>0?warning:previous.lengthSqr()>0?previous:
                    heading(mob.position(),boss.position(),side,PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS,stride);
            double step=mob.getBbWidth()+mob.getDeltaMovement().horizontalDistance();
            for(int turn:new int[]{0,1,-1,2,-2,3,-3,4,-4}){
                Vec3 delta=dir.normalize().yRot((float)(turn*Math.PI/8)).scale(step);
                Vec3 end=mob.position().add(delta);
                if(!mob.isWithinRestriction(BlockPos.containing(end)) || !nav.safeStep(delta))continue;
                mob.getMoveControl().setWantedPosition(end.x,end.y,end.z,1.25D);
                mob.getLookControl().setLookAt(end.x,mob.getEyeY(),end.z,30,30);
                previous=delta.normalize();break;
            }
        }else {
            Path path=nav.getPath();
            Vec3 next=path.getNextEntityPos(mob);
            for(int i=path.getNextNodeIndex()+1;i<path.getNodeCount() && next.subtract(mob.position()).dot(previous)<=0;i++)
                next=path.getEntityPosAtNode(mob,i);
            mob.getLookControl().setLookAt(next.x,mob.getEyeY(),next.z,30,30);
            Vec3 forward=next.subtract(mob.position()).multiply(1,0,1);
            if(forward.lengthSqr()>0)previous=forward.normalize();
        }
        nav.circuitIntent(boss,previous);
    }

    private boolean route(PlayerMobHazards nav,Vec3 dir,double stride){
        for(int i=0;i<8;i++) {
            int turn=(i%2==0?1:-1)*((i+1)/2);
            Vec3 delta=dir.yRot((float)(turn*Math.PI/8)).scale(stride);
            if(nav.crosses(delta))continue;
            BlockPos base=BlockPos.containing(mob.position().add(delta));
            for(int dy:new int[]{0,1,-1}) {
                BlockPos pos=base.offset(0,dy,0);
                if(!mob.level().loadedAndEntityCanStandOn(pos.below(),mob) || !mob.isWithinRestriction(pos))continue;
                Vec3 end=Vec3.atBottomCenterOf(pos);
                if(!mob.level().getWorldBorder().isWithinBounds(pos) || nav.unsafe(mob.getBoundingBox().move(end.subtract(mob.position())))
                        || ServantTeleportHelper.isDangerousBlockLanding(mob.level(),mob,end.x,end.y,end.z))continue;
                Path path=nav.createPath(pos,0);
                if(path==null || path.isDone() || !path.canReach() || !safe(nav,path,dir))continue;
                if(nav.moveTo(path,1.25D)){previous=delta.normalize();return true;}
            }
        }
        return false;
    }

    private boolean safe(PlayerMobHazards nav,Path path,Vec3 dir){
        Vec3 prev=mob.position();
        for(int i=path.getNextNodeIndex();i<path.getNodeCount();i++){
            Vec3 at=path.getEntityPosAtNode(mob,i);
            if(Math.abs(at.y-prev.y)>1 || at.subtract(mob.position()).dot(dir)<-mob.getBbWidth()
                    || nav.unsafe(mob.getBoundingBox().move(at.subtract(mob.position())))
                    || ServantTeleportHelper.isDangerousBlockLanding(mob.level(),mob,at.x,at.y,at.z))return false;
            prev=at;
        }
        return true;
    }
}
