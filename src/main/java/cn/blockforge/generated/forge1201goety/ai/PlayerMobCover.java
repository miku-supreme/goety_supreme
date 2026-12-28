package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper;
import cn.blockforge.generated.goetysupreme.entity.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import java.util.*;

/** 只评价能够阻挡普通弹道的地形；掩体不代表解除仇恨，也不替代真实弹体和地面预警。 */
final class PlayerMobCover {
    private int source=-1,review;
    private BlockPos goal;
    private boolean recovering;
    private static boolean ray(PlayerMobServant p,Vec3 eye,Vec3 point,AABB body){
        var hit=p.level().clip(new ClipContext(eye,point,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        // 沿用凋零飞弹等的爆炸半径，排除贴墙溅射。
        return hit.getType()==HitResult.Type.BLOCK && body.distanceToSqr(hit.getLocation())>1;
    }
    private static boolean blocked(PlayerMobServant p,LivingEntity enemy,Vec3 feet){
        Vec3 eye=enemy instanceof net.minecraft.world.entity.boss.wither.WitherBoss?enemy.position().add(0,3,0):enemy.getEyePosition(),head=feet.add(0,p.getEyeHeight(),0);
        BlockPos a=BlockPos.containing(eye),b=BlockPos.containing(head);
        if(!p.level().hasChunksAt(new BlockPos(Math.min(a.getX(),b.getX()),Math.min(a.getY(),b.getY()),Math.min(a.getZ(),b.getZ())),
                new BlockPos(Math.max(a.getX(),b.getX()),Math.max(a.getY(),b.getY()),Math.max(a.getZ(),b.getZ()))))return false;
        var box=p.getBoundingBox().move(feet.subtract(p.position()));
        if(!ray(p,eye,head,box) || !ray(p,eye,box.getCenter(),box))return false;
        if(enemy instanceof net.minecraft.world.entity.boss.wither.WitherBoss w){
            for(int i=1;i<=2;i++)if(w.getAlternativeTarget(i)==p.getId()){
                float angle=(w.yBodyRot+180*(i-1))*net.minecraft.util.Mth.DEG_TO_RAD;
                Vec3 side=w.position().add(net.minecraft.util.Mth.cos(angle)*1.3,2.2,net.minecraft.util.Mth.sin(angle)*1.3);
                if(!ray(p,side,head,box) || !ray(p,side,box.getCenter(),box))return false;
            }
        }
        return true;
    }
    boolean active(LivingEntity threat,BlockPos pos){return goal!=null && source==threat.getId() && goal.equals(pos);}
    void release(LivingEntity threat){if(threat!=null && source==threat.getId()){goal=null;source=-1;review=0;}}
    static boolean viable(PlayerMobServant p,PlayerMobHazards nav,BlockPos pos){
        if(!p.level().hasChunkAt(pos) || !p.isWithinRestriction(pos) || !p.level().getWorldBorder().isWithinBounds(pos)
                || !p.level().loadedAndEntityCanStandOn(pos.below(),p))return false;
        Vec3 feet=Vec3.atBottomCenterOf(pos);var box=p.getBoundingBox().move(feet.subtract(p.position()));
        return !nav.unsafe(box) && p.level().noCollision(p,box) && !ServantTeleportHelper.isDangerousBlockLanding(p.level(),p,feet.x,feet.y,feet.z);
    }
    boolean use(PlayerMobServant p,PlayerMobHazards nav,LivingEntity enemy,Vec3 preferred,double pace,boolean recovery){
        if(enemy==null || !enemy.isAlive() || enemy.level()!=p.level() || p.isPassenger() || p.isStaying() || p.pearlFlying()
                || p.isCommanded() || !p.onGround() || nav.trapped() || nav.escapingFire())return false;
        if(p.distanceToSqr(enemy)>Math.pow(p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE),2))return false;
        if(source!=enemy.getId() || recovering!=recovery){source=enemy.getId();recovering=recovery;review=0;goal=null;}
        if(goal!=null && !nav.isDone() && goal.equals(nav.getPath().getTarget()) && viable(p,nav,goal) && blocked(p,enemy,Vec3.atBottomCenterOf(goal))
                && !nav.crosses(nav.getPath().getNextEntityPos(p).subtract(p.position()))){nav.setSpeedModifier(pace);return true;}
        if(p.tickCount<review){
            if(goal==null)return false;
            if(!nav.isDone() && goal.equals(nav.getPath().getTarget())){
                nav.stop();goal=null;return false;
            }
            if(recovery && goal.equals(p.blockPosition()) && !p.closePursuit(enemy) && blocked(p,enemy,p.position())){nav.stop();return true;}
            return false;
        }
        review=p.tickCount+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;goal=null;
        if(recovery && !p.closePursuit(enemy) && blocked(p,enemy,p.position())){
            goal=p.blockPosition();nav.stop();nav.trace("留在遮挡后恢复");return true;
        }
        Vec3 dir=preferred.multiply(1,0,1).normalize();if(dir.lengthSqr()==0)return false;
        Set<BlockPos> candidates=new LinkedHashSet<>(),temporary=new LinkedHashSet<>();
        double stride=PlayerMobServant.HAZARD_ESCAPE_MIN_RADIUS;
        for(double r=stride;r<=PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS;r+=stride){
            for(int turn:new int[]{0,1,-1,2,-2,3,-3,4,-4}){
                Vec3 step=dir.yRot((float)(turn*Math.PI/8)).scale(r);
                BlockPos base=BlockPos.containing(p.position().add(step));
                for(int dy:new int[]{0,1,-1}){
                    var pos=base.offset(0,dy,0);Vec3 at=Vec3.atBottomCenterOf(pos);
                    if(!viable(p,nav,pos) || !blocked(p,enemy,at))continue;
                    if(at.distanceToSqr(enemy.position())<stride*stride)continue;
                    if(!recovery && at.distanceTo(p.tactics.center())>PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS+stride)continue;
                    int exits=0;
                    for(var side:net.minecraft.core.Direction.Plane.HORIZONTAL)if(viable(p,nav,pos.relative(side)))exits++;
                    if(exits==0)continue;
                    if(PlayerMobBattlefield.around((net.minecraft.server.level.ServerLevel)p.level(),p,PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS).stream().anyMatch(other->other!=p && other.isAlive() && p.isAlliedTo(other)
                            && PlayerMobBattlefield.inLine(enemy.getEyePosition(),at.add(0,p.getEyeHeight(),0),other.getBoundingBox().getCenter(),other.getBbWidth())))continue;
                    if(exits>=2 && (!recovery || at.distanceToSqr(enemy.position())>=p.distanceToSqr(enemy)))candidates.add(pos);
                    else if(recovery && !p.closePursuit(enemy))temporary.add(pos);
                    break;
                }
            }
        }
        routes:for(var group:List.of(candidates,temporary)){
            if(group.isEmpty())continue;
            var path=nav.createPath(group,0);
            if(path==null || !path.canReach() || path.isDone() || !group.contains(path.getTarget()))continue;
            for(int i=path.getNextNodeIndex();i<path.getNodeCount();i++){
                var pos=path.getNodePos(i);
                if(!viable(p,nav,pos) || recovery && Vec3.atBottomCenterOf(pos).distanceToSqr(enemy.position())<stride*stride)continue routes;
            }
            if(!nav.moveTo(path,pace))continue;
            goal=path.getTarget();if(BattleTrace.enabled(p))BattleTrace.event(p,"掩体路线",source,recovery,goal.toShortString(),group.size(),group==temporary?"临时遮挡":"双出口");
            return true;
        }
        if(BattleTrace.enabled(p))BattleTrace.note(p,"掩体",source,recovery,candidates.size(),"开放地形或路径失效",temporary.size());return false;
    }
}
