package cn.blockforge.generated.goetysupreme.ai;

import java.util.*;
import java.util.function.Predicate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 只计算预期的相对运动；不修改投射物或实体速度。 */
final class ProjectileForecast {
    record Flight(Vec3[] points, boolean impact) {}
    static Flight travel(Vec3 pos, Vec3 v, Vec3 power, double drag, double gravity, int horizon,
                         java.util.function.BiFunction<Vec3,Vec3,Vec3> obstruction) {
        Vec3[] path=new Vec3[horizon+1];
        path[0]=pos;
        for (int i=1;i<=horizon;i++) {
            Vec3 next=pos.add(v);
            Vec3 hit=obstruction.apply(pos,next);
            if (hit!=null) {
                path[i]=hit;
                return new Flight(Arrays.copyOf(path,i+1),true);
            }
            path[i]=pos=next;
            v=v.add(power).scale(drag).subtract(0,gravity,0);
        }
        return new Flight(path,false);
    }
    record Shot(int id, Vec3[] points, double margin, double splash, double damage, boolean guarded) {
        int hit(AABB body, Vec3 velocity, int steps) {
            AABB box = body.inflate(margin);
            Vec3 from = points[0];
            for (int i=1;i<points.length;i++) {
                Vec3 to = points[i].subtract(velocity.scale(Math.min(i,steps)));
                if (box.contains(from) || box.contains(to) || box.clip(from,to).isPresent()) return i;
                if (i == points.length-1 && splash > 0 && body.distanceToSqr(to) <= splash*splash) return i;
                from = to;
            }
            return 0;
        }
    }

    record Risk(double loss, int hits, Shot worst) {}
    static Risk risk(List<Shot> shots,AABB body,Vec3 velocity,int steps) {
        int hits=0;
        double loss=0, worstUrgency=0;
        Shot worst=null;
        for (Shot shot:shots) {
            int time=shot.hit(body,velocity,steps);
            if (time==0 || shot.guarded || shot.damage<=0) continue;
            hits++;
            loss+=shot.damage;
            if (shot.damage/time>worstUrgency) { worstUrgency=shot.damage/time; worst=shot; }
        }
        return new Risk(loss,hits,worst);
    }

    private int until;
    private long ready;
    private boolean emergencyUsed;
    private Vec3 direction=Vec3.ZERO;
    private final Set<Integer> reacted=new HashSet<>();
    private String reason="无碰撞";
    String reason(){return reason;}

    // 已规避弹体还没通过时，先模拟恢复原线路。延续同一次规避不重置冷却，也不豁免新弹体。
    Vec3 guardReturn(List<Shot> shots,AABB body,Vec3 intended,double speed,int duration,Predicate<Vec3> safe){
        if(reacted.isEmpty() || shots.isEmpty() || speed<=0 || direction.lengthSqr()==0)return Vec3.ZERO;
        Vec3 route=intended.normalize().scale(speed);
        Shot crossing=null;
        for(Shot s:shots)if(!s.guarded && reacted.contains(s.id) && s.hit(body,route,s.points.length)>0){crossing=s;break;}
        if(crossing==null)return Vec3.ZERO;
        Vec3 line=crossing.points[crossing.points.length-1].subtract(crossing.points[0]);
        Vec3 normal=new Vec3(-line.z,0,line.x).normalize();
        double best=risk(shots,body,route,crossing.points.length).loss;
        Vec3 keep=Vec3.ZERO;
        for(Vec3 dir:List.of(direction,normal,normal.reverse())){
            if(dir.lengthSqr()==0)continue;
            Vec3 move=dir.scale(speed);
            double loss=risk(shots,body,move,crossing.points.length).loss;
            if(loss>=best || !safe.test(move.scale(duration)))continue;
            keep=dir;best=loss;
        }
        if(keep.lengthSqr()>0){direction=keep;reason="回原路会重入弹道";}
        return keep;
    }

    Vec3 choose(int now, List<Shot> shots, AABB body, Vec3 motion, Vec3 advance, double speed,
                double health, int duration, int cooldown, int threshold, boolean emergency,
                Predicate<Vec3> safe) {
        reason="无碰撞";
        if (now<until) {
            if (!shots.isEmpty() && risk(shots,body,Vec3.ZERO,duration).hits()>0
                    && safe.test(direction.scale(speed*(until-now)))) {reason="持续侧闪";return direction;}
            until=now;
        }
        reacted.removeIf(id -> shots.stream().noneMatch(s -> s.id==id));
        if (shots.isEmpty() || speed<=0) return Vec3.ZERO;
        Risk base=risk(shots,body,motion,duration);
        boolean lethal=base.loss>=health;
        if(base.worst==null)return Vec3.ZERO;
        if(now<ready && (!emergency || emergencyUsed || !lethal)){reason="新闪避冷却";return Vec3.ZERO;}
        if(shots.stream().noneMatch(s -> !s.guarded && !reacted.contains(s.id) && s.hit(body,motion,duration)>0)
                || now<ready && reacted.contains(base.worst.id)){reason="已响应，复核返程";return Vec3.ZERO;}
        Vec3[] points=base.worst.points;
        Vec3 line=points[points.length-1].subtract(points[0]);
        Vec3 side=new Vec3(-line.z,0,line.x).normalize();
        if (side.lengthSqr()==0) side=advance.lengthSqr()>0 ? advance : new Vec3(1,0,0);
        boolean barrage=base.hits>=threshold && advance.lengthSqr()>0;
        Vec3 best=Vec3.ZERO;
        double bestLoss=base.loss;
        // 弹幕中只考虑仍在推进的方向。无可行解时交回原来的攻击移动，不停下等弹幕结束。
        for(Vec3 turn:List.of(side, side.reverse(),advance)) {
            Vec3 dir=barrage ? turn.add(advance).normalize() : turn;
            if (dir.lengthSqr()==0 || barrage && dir.dot(advance)<=0) continue;
            Vec3 move=dir.scale(speed);
            double loss=risk(shots,body,move,duration).loss;
            if (loss>=bestLoss || !safe.test(move.scale(duration))) continue;
            bestLoss=loss;
            best=dir;
        }
        if (best.lengthSqr()==0){reason="无安全减伤方向";return Vec3.ZERO;}
        for (Shot s:shots) if (s.hit(body,motion,duration)>0) reacted.add(s.id);
        emergencyUsed=now<ready;
        until=now+duration;
        ready=(long)until+cooldown;
        direction=best;
        reason="新弹道侧闪";
        return best;
    }
}
