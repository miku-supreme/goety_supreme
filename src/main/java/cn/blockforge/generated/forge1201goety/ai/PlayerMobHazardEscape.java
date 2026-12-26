package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.entity.BattleTrace;
import cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import com.Polarice3.Goety.common.entities.util.FirePillar;
import com.Polarice3.Goety.common.entities.util.CastSpellTrap;
import com.Polarice3.Goety.common.entities.projectiles.ScatterMine;
import com.Polarice3.Goety.common.entities.projectiles.GroundProjectile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 火圈撤离与正常追击互斥。缓存出口而非只发一次移动指令，直到整个身体越过外圈。 */
final class PlayerMobHazardEscape implements FireEscapeRoute.Terrain {
    // 上游双环半径 3/6，另外一种环阵最外层为 9；搜索范围沿用现有逃生上限。
    private static final double RADIUS = 20;
    private final PlayerMobServant mob;
    private final PlayerMobHazards nav;
    private final ArrayDeque<Vec3> path = new ArrayDeque<>();
    private List<AABB> other = List.of(), allies = List.of();
    private Set<Integer> previous = Set.of();
    private Set<Integer> activeFire=Set.of();
    private boolean requiresLeap;
    private int checked = Integer.MIN_VALUE;
    private int retry;
    private Vec3 last;
    private Vec3 heading=Vec3.ZERO;
    private int stalled;

    PlayerMobHazardEscape(PlayerMobServant mob, PlayerMobHazards nav) {
        this.mob=mob;this.nav=nav;
    }

    private FireEscapeRoute formation;
    boolean hasFormation(){return formation!=null;}
    boolean enters(Vec3 point){return formation!=null && formation.interior(point) && !formation.interior(mob.position());}
    boolean update() {
        if (checked == mob.tickCount) return !path.isEmpty();
        checked=mob.tickCount;
        if (mob.level().isClientSide || mob.isPassenger() || !mob.isAlive() || mob.isNoAi()) return reset();
        var body=mob.getBoundingBox();
        formation=null;
        var nearby=cn.blockforge.generated.goetysupreme.entity.PlayerMobBattlefield.traps(mob.level(),body.inflate(RADIUS,8,RADIUS));
        if (nearby.isEmpty()) return reset();
        List<FireEscapeRoute.Pillar> fire=new ArrayList<>();
        Set<Integer> ids=new HashSet<>();
        Set<Integer> live=new HashSet<>();
        List<FireEscapeRoute.Pillar> groups=new ArrayList<>();
        for (var e:nearby) {
            if(e instanceof net.minecraft.world.entity.AreaEffectCloud)continue;
            var owner=e instanceof CastSpellTrap t?t.getOwner():e instanceof ScatterMine mine?mine.getOwner():((GroundProjectile)e).getOwner();
            if(PlayerMobHazards.friendly(mob,owner))continue;
            if(!(e instanceof FirePillar pillar)){
                AABB area=PlayerMobHazards.danger(mob,e);
                if(owner==null || area==null || body.maxY<=area.minY || body.minY>=area.maxY)continue;
                // 普通阵列只参与外沿判定；原有地雷等仍由非火障碍检查，不允许穿越。
                groups.add(new FireEscapeRoute.Pillar(area,0,owner.getId(),Objects.hash(e.getType(),e.tickCount)));
                ids.add(e.getId());continue;
            }
            var area=pillar.getBoundingBox().inflate(0,8,0);
            if (body.maxY<=area.minY || body.minY>=area.maxY) continue;
            ids.add(pillar.getId());
            if (pillar.warmUp<=0) live.add(pillar.getId());
            fire.add(new FireEscapeRoute.Pillar(area,pillar.warmUp,owner==null?0:owner.getId(),
                    Objects.hash(pillar.getType(),pillar.tickCount)));
        }
        Vec3 here=mob.position();
        if(fire.isEmpty() && groups.size()<8)return reset();
        groups.addAll(fire);
        var field=new FireEscapeRoute(fire,mob.getBbWidth(),RADIUS,groups);
        formation=field;
        if (field.outside(here)) return reset();
        boolean changed=!previous.equals(ids) || !live.equals(activeFire);
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"火阵",ids.size(),live.size(),changed,field.near(here),path.size(),String.valueOf(path.peekLast()),retry-mob.tickCount,stalled,heading.toString());if(changed)if(BattleTrace.enabled(mob))BattleTrace.event(mob,"火柱改变",fire.toString());
        if(changed){
            retry=0;previous=ids;activeFire=live;
            other=PlayerMobHazards.nonFire(mob,body.inflate(RADIUS));
        }
        // 只按水平进度消化节点，跨台阶和被击退时不能回头追脚下已越过的点。
        while(!path.isEmpty()){
            Vec3 delta=path.peek().subtract(here);
            if(Math.abs(delta.y)>1 || delta.horizontalDistanceSqr()>mob.getBbWidth()*mob.getBbWidth()/4)break;
            path.remove();
        }
        if(!path.isEmpty() && changed && !validExit(field,here))path.clear();
        if(!path.isEmpty() && heading.horizontalDistanceSqr()>0 && path.peek().subtract(here).dot(heading)<0
                && last!=null && here.subtract(last).dot(heading)>0){
            // 越过出口附近的小节点时，优先续接同一出口而不是在两个等价方向间反复重算。
            while(!path.isEmpty() && path.peek().subtract(here).dot(heading)<0)path.remove();
            if(!path.isEmpty() && (!nav.safeStep(path.peek().subtract(here)) || !validExit(field,here)))path.clear();
            retry=0;
        }
        if (!path.isEmpty()) {
            if (last!=null && here.distanceToSqr(last)<1.0E-4D) stalled++; else stalled=0;
            last=here;
            if(!mob.onGround() && !nav.crossesOther(path.peek().subtract(here))
                    && (requiresLeap || !field.exposed(here,path.peek(),here.distanceTo(path.peek())/speed())))return true;
            if(stalled < Math.ceil(mob.getBbWidth()/Math.max(0.05D,speed())) && (here.distanceToSqr(path.peek())>mob.getBbWidth()*mob.getBbWidth()*2 && !requiresLeap
                    ? nav.safeStep(path.peek().subtract(here)) : pass(here,path.peek()))
                    && !nav.crossesOther(path.peek().subtract(here)) && (requiresLeap || !field.exposed(here,path.peek(),here.distanceTo(path.peek())/speed())))return true;
            path.clear();retry=0;stalled=0;
        }
        if (mob.tickCount<retry && !field.near(here)){
            if(requiresLeap && !canShoot())retry=0;
            else return false;
        }
        var search=body.inflate(RADIUS);
        other=PlayerMobHazards.nonFire(mob,search);
        allies=mob.level().getEntitiesOfClass(PlayerMobServant.class,search,e->e!=mob && e.isAlive() && mob.isAlliedTo(e))
                .stream().map(PlayerMobServant::getBoundingBox).toList();
        requiresLeap=false;
        var route=field.find(here,speed(),mob.getId(),this,heading);
        if(BattleTrace.enabled(mob))BattleTrace.event(mob,"重算撤离",String.valueOf(route));
        if (route==null) {
            retry=mob.tickCount+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;
            return false;
        }
        requiresLeap=route.exposure()>0;
        // 已完全封闭但脚下安全、能从圈内还击时，不为换位主动蹚火。
        if (requiresLeap && !field.near(here) && canShoot()) {
            retry=mob.tickCount+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;
            return false;
        }
        path.addAll(route.points());last=here;
        nav.trace(requiresLeap?"火圈最低暴露突围":"火圈预热或边缘撤离");
        return true;
    }

    private boolean validExit(FireEscapeRoute field,Vec3 from){
        if(speed()<=0 || !field.outside(path.peekLast()))return false;
        double length=0;
        for(Vec3 point:path){
            length+=from.distanceTo(point);
            if(field.exposed(from,point,length/speed()) || PlayerMobHazards.blocked(other,body(from),point.subtract(from)))return false;
            from=point;
        }
        requiresLeap=false;
        return true;
    }

    private boolean canShoot() {
        var target=mob.getTarget();
        if(target==null || !target.isAlive() || !mob.getSensing().hasLineOfSight(target))return false;
        var hand=mob.getMainHandItem();
        return hand.getItem() instanceof BowItem || hand.getItem() instanceof CrossbowItem
                || PlayerMobServant.isTridentLike(hand) || mob.isCastingWand();
    }

    private boolean reset() {
        previous=activeFire=Set.of();path.clear();retry=0;stalled=0;last=null;requiresLeap=false;heading=Vec3.ZERO;
        other=allies=List.of();return false;
    }

    double speed() { return mob.getAttributeValue(Attributes.MOVEMENT_SPEED); }
    Vec3 landing() { return requiresLeap ? path.peekLast() : null; }
    Vec3 direction() {
        if (path.isEmpty()) return Vec3.ZERO;
        Vec3 here=mob.position(),next=path.peek();
        // 视线和运动使用同一个安全前视点。不能抄近道穿过激活的火柱或非火障碍。
        if(!requiresLeap && mob.onGround() && speed()>0){
            for(Vec3 candidate:path){
                if(candidate==next)continue;
                double dist=here.distanceTo(candidate);
                if(dist>PlayerMobServant.HAZARD_ESCAPE_MIN_RADIUS || Math.abs(candidate.y-here.y)>mob.maxUpStep()
                        || formation.exposed(here,candidate,dist/speed()) || !nav.safeStep(candidate.subtract(here)))break;
                next=candidate;
            }
            // 仅跳过已验证可以直达的中间点，不删除前视点本身。
            if(next!=path.peek())while(path.peek()!=next)path.remove();
        }
        Vec3 delta=next.subtract(here);
        if(delta.dot(heading)<0)if(BattleTrace.enabled(mob))BattleTrace.flag(mob,"FIRE_EXIT_SWITCH",heading.toString(),delta.toString());if(BattleTrace.enabled(mob))BattleTrace.note(mob,"撤离方向",delta.toString(),String.valueOf(path.peekLast()));
        if(delta.horizontalDistanceSqr()>1.0E-6){
            Vec3 wanted=delta.multiply(1,0,1).normalize();
            if(!requiresLeap && heading.dot(wanted)>0 && mob.onGround() && Math.abs(delta.y)<=mob.maxUpStep()){
                Vec3 smooth=PlayerMobCombatMovement.blend(heading,wanted,30F).scale(delta.horizontalDistance());
                if(nav.safeStep(smooth) && !formation.exposed(here,here.add(smooth),smooth.length()/speed()))delta=smooth;
            }
            heading=delta.multiply(1,0,1).normalize();
        }
        return delta;
    }
    @Override public Vec3 landing(Vec3 from,Vec3 to) {
        if(pass(from,to))return to;
        if(pass(from,to.add(0,1,0)))return to.add(0,1,0);
        return pass(from,to.add(0,-1,0))?to.add(0,-1,0):null;
    }
    private AABB body(Vec3 pos) {return mob.getBoundingBox().move(pos.subtract(mob.position()));}
    @Override public boolean pass(Vec3 from, Vec3 to) {
        var start=body(from);
        Vec3 delta=to.subtract(from);
        if (PlayerMobHazards.blocked(other,start,delta)) return false;
        var level=mob.level();
        double top=Math.max(from.y,to.y);
        AABB sweep=start.move(0,top-from.y,0).expandTowards(delta.x,0,delta.z);
        return level.getWorldBorder().isWithinBounds(body(to))
                && level.loadedAndEntityCanStandOn(BlockPos.containing(to.x,to.y-0.5D,to.z),mob)
                && level.noCollision(mob,sweep) && level.noCollision(mob,body(to))
                && !ServantTeleportHelper.isDangerousBlockLanding(level,mob,to.x,to.y,to.z);
    }
    @Override public int occupied(Vec3 pos) {
        int n=0;var box=body(pos);
        for (AABB ally:allies) if (box.intersects(ally)) n++;
        return n;
    }
}
