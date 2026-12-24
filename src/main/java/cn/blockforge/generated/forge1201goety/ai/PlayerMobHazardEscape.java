package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import com.Polarice3.Goety.common.entities.util.FirePillar;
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
    private int stalled;

    PlayerMobHazardEscape(PlayerMobServant mob, PlayerMobHazards nav) {
        this.mob=mob;this.nav=nav;
    }

    boolean update() {
        if (checked == mob.tickCount) return !path.isEmpty();
        checked=mob.tickCount;
        if (mob.level().isClientSide || mob.isPassenger() || !mob.isAlive() || mob.isNoAi()) return reset();
        var body=mob.getBoundingBox();
        var nearby=mob.level().getEntitiesOfClass(FirePillar.class,body.inflate(9,8,9),
                p->p.isAlive() && !PlayerMobHazards.friendly(mob,p.getOwner()));
        if (nearby.isEmpty()) return reset();
        List<FireEscapeRoute.Pillar> fire=new ArrayList<>();
        Set<Integer> ids=new HashSet<>();
        Set<Integer> live=new HashSet<>();
        for (var pillar:nearby) {
            var area=pillar.getBoundingBox().inflate(0,8,0);
            if (body.maxY<=area.minY || body.minY>=area.maxY) continue;
            ids.add(pillar.getId());
            if (pillar.warmUp<=0) live.add(pillar.getId());
            fire.add(new FireEscapeRoute.Pillar(area,pillar.warmUp));
        }
        Vec3 here=mob.position();
        var field=new FireEscapeRoute(fire,mob.getBbWidth(),RADIUS);
        if (fire.isEmpty() || field.outside(here)) return reset();
        if (!previous.equals(ids) || !live.equals(activeFire)) {
            path.clear(); retry=0; previous=ids;activeFire=live;
        }
        while (!path.isEmpty() && here.distanceToSqr(path.peek()) <= mob.getBbWidth()*mob.getBbWidth()/4) path.remove();
        if (!path.isEmpty()) {
            if (last!=null && here.distanceToSqr(last)<1.0E-4D) stalled++; else stalled=0;
            last=here;
            if ((!mob.onGround() || stalled < Math.ceil(mob.getBbWidth()/Math.max(0.05D,speed()))) && pass(here,path.peek())
                    && !nav.crossesOther(path.peek().subtract(here))) return true;
            path.clear();retry=0;stalled=0;
        }
        if (mob.tickCount<retry && !field.near(here)) return false;
        var search=body.inflate(RADIUS);
        other=PlayerMobHazards.nonFire(mob,search);
        allies=mob.level().getEntitiesOfClass(PlayerMobServant.class,search,e->e!=mob && e.isAlive() && mob.isAlliedTo(e))
                .stream().map(PlayerMobServant::getBoundingBox).toList();
        var route=field.find(here,speed(),mob.getId(),this);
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

    private boolean canShoot() {
        var target=mob.getTarget();
        if(target==null || !target.isAlive() || !mob.getSensing().hasLineOfSight(target))return false;
        var hand=mob.getMainHandItem();
        return hand.getItem() instanceof BowItem || hand.getItem() instanceof CrossbowItem
                || PlayerMobServant.isTridentLike(hand) || mob.isCastingWand();
    }

    private boolean reset() {
        previous=activeFire=Set.of();path.clear();retry=0;stalled=0;last=null;requiresLeap=false;
        other=allies=List.of();return false;
    }

    double speed() { return mob.getAttributeValue(Attributes.MOVEMENT_SPEED); }
    Vec3 landing() { return requiresLeap ? path.peekLast() : null; }
    Vec3 direction() {
        if (path.isEmpty()) return Vec3.ZERO;
        return path.peek().subtract(mob.position());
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
