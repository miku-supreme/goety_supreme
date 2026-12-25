package cn.blockforge.generated.goetysupreme.ai;

import java.util.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 仅供紧急撤离使用。按穿火风险、拥挤程度、路长依次择路，不修改常规寻路代价。 */
final class FireEscapeRoute {
    record Pillar(AABB damage, int warmUp, int source, int born) {
        Pillar(AABB box,int delay){this(box,delay,0,0);}
    }
    private record Formation(int source,int born) {}
    private final List<List<Vec3>> rims=new ArrayList<>();
    record Route(List<Vec3> points, double exposure) {}
    interface Terrain {
        boolean pass(Vec3 from, Vec3 to);
        default Vec3 landing(Vec3 from,Vec3 to) { return pass(from,to)?to:null; }
        int occupied(Vec3 at);
    }
    private record Cell(int x, int z) {}
    private record Step(Cell cell, Vec3 pos, Step previous, double exposure, int crowd, double distance)
            implements Comparable<Step> {
        public int compareTo(Step other) {
            int c = Double.compare(exposure, other.exposure);
            if (c == 0) c = Integer.compare(crowd, other.crowd);
            return c == 0 ? Double.compare(distance, other.distance) : c;
        }
    }

    private final List<Pillar> fire;
    private final double width;
    private final double radius;

    FireEscapeRoute(List<Pillar> fire, double width, double radius) {
        this(fire,width,radius,fire);
    }
    FireEscapeRoute(List<Pillar> fire, double width, double radius,List<Pillar> formations) {
        this.fire = fire;
        this.width = width;
        this.radius = radius;
        Map<Formation,List<Vec3>> groups=new HashMap<>();
        for(var f:formations) if(f.source!=0)groups.computeIfAbsent(new Formation(f.source,f.born),k->new ArrayList<>()).add(f.damage.getCenter());
        for(var points:groups.values()) {
            // 同一施法者同一批次，至少八向，排除孤立陷阱和直线火墙。
            if(points.size()<8)continue;
            var sorted=points.stream().sorted(Comparator.comparingDouble((Vec3 p)->p.x).thenComparingDouble(p->p.z)).toList();
            List<Vec3> hull=new ArrayList<>();
            for(int pass=0;pass<2;pass++){
                int start=hull.size();
                for(int i=0;i<sorted.size();i++){
                    Vec3 p=sorted.get(pass==0?i:sorted.size()-1-i);
                    while(hull.size()>=start+2 && cross(hull.get(hull.size()-2),hull.get(hull.size()-1),p)<=0)hull.remove(hull.size()-1);
                    hull.add(p);
                }
                hull.remove(hull.size()-1);
            }
            if(hull.size()>=8)rims.add(hull);
        }
    }

    private static double cross(Vec3 a,Vec3 b,Vec3 p){return (b.x-a.x)*(p.z-a.z)-(b.z-a.z)*(p.x-a.x);}
    boolean interior(Vec3 p){
        outer:for(var rim:rims){
            Vec3 a=rim.get(rim.size()-1);
            for(Vec3 b:rim){
                if(cross(a,b,p)<-width*Math.hypot(b.x-a.x,b.z-a.z))continue outer;
                a=b;
            }
            return true;
        }
        return false;
    }

    private static boolean inside(AABB box, Vec3 p, double margin) {
        return p.x > box.minX-margin && p.x < box.maxX+margin && p.z > box.minZ-margin && p.z < box.maxZ+margin;
    }

    boolean near(Vec3 p) {
        for (Pillar f : fire) if (inside(f.damage, p, width/2 + width)) return true;
        return false;
    }

    boolean burning(Vec3 p) {
        for (Pillar f : fire) if (f.warmUp <= 0 && inside(f.damage,p,width/2)) return true;
        return false;
    }

    // 缺口可以走，但穿过最外层并留出一身宽才算已经撤离。
    boolean outside(Vec3 p) {
        if (near(p) || interior(p)) return false;
        for (int i=0;i<16;i++) {
            double angle = i * Math.PI / 8;
            Vec3 end = p.add(radius*Math.cos(angle),0,radius*Math.sin(angle));
            boolean open = true;
            for (Pillar f : fire) {
                if (f.damage.inflate(width/2,0,width/2).clip(p,end).isPresent()) { open=false; break; }
            }
            if (open) return true;
        }
        return false;
    }

    Route find(Vec3 start, double speed, int seed, Terrain terrain) {
        return find(start,speed,seed,terrain,Vec3.ZERO);
    }

    boolean exposed(Vec3 from,Vec3 to,double arrival){
        for(Pillar f:fire)if(f.warmUp<=Math.ceil(arrival) && (inside(f.damage,from,width/2)
                || inside(f.damage,to,width/2) || f.damage.inflate(width/2,0,width/2).clip(from,to).isPresent()))return true;
        return false;
    }

    Route find(Vec3 start,double speed,int seed,Terrain terrain,Vec3 previous) {
        if (speed <= 0 || outside(start)) return null;
        PriorityQueue<Step> todo = new PriorityQueue<>();
        Map<Cell,Step> best = new HashMap<>();
        Step first = new Step(new Cell(0,0),start,null,0,0,0);
        todo.add(first); best.put(first.cell,first);
        Step refuge=null;
        int[] turns={0,1,-1,2,-2,3,-3,4};
        boolean continuing=previous.horizontalDistanceSqr()>1.0E-6;
        int bearing=(int)Math.round(Math.atan2(previous.z,previous.x)*4/Math.PI);
        while (!todo.isEmpty()) {
            Step prev = todo.remove();
            if (best.get(prev.cell)!=prev) continue;
            if (prev!=first && !near(prev.pos)) {
                if (outside(prev.pos)) return route(prev);
                // 实体被墙困住时，至少先脱离脚下的火，不能因找不到外圈出口继续挨烧。
                if (refuge==null && near(start)) refuge=prev;
            }
            for (int n=0;n<8;n++) {
                // 同主多名仆从不必从同一侧挤出去。
                double angle = ((continuing?bearing+turns[n]:seed+n)&7)*Math.PI/4;
                Cell key = new Cell(prev.cell.x+(int)Math.round(Math.cos(angle)),prev.cell.z+(int)Math.round(Math.sin(angle)));
                Vec3 pos = new Vec3(start.x+key.x*width,prev.pos.y,start.z+key.z*width);
                if (pos.distanceToSqr(start)>radius*radius) continue;
                double length = prev.pos.distanceTo(pos), distance = prev.distance+length;
                Step known=best.get(key);
                if (known!=null && known.exposure<=prev.exposure && known.crowd<=prev.crowd && known.distance<=distance) continue;
                pos=terrain.landing(prev.pos,pos);
                if(pos==null)continue;
                length=prev.pos.distanceTo(pos);distance=prev.distance+length;
                double risk=prev.exposure;
                for (Pillar f : fire) {
                    if (f.warmUp>Math.ceil(distance/speed)) continue;
                    if (inside(f.damage,pos,width/2) || inside(f.damage,prev.pos,width/2)
                            || f.damage.inflate(width/2,0,width/2).clip(prev.pos,pos).isPresent()) risk+=length;
                }
                Step next=new Step(key,pos,prev,risk,prev.crowd+terrain.occupied(pos),distance);
                if (known!=null && known.compareTo(next)<=0) continue;
                best.put(key,next);todo.add(next);
            }
        }
        return refuge==null ? null : route(refuge);
    }

    private static Route route(Step end) {
        var points = new ArrayList<Vec3>();
        for (Step s=end;s.previous!=null;s=s.previous) points.add(s.pos);
        Collections.reverse(points);
        return new Route(points,end.exposure);
    }
}
