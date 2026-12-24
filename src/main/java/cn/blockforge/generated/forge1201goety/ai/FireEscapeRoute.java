package cn.blockforge.generated.goetysupreme.ai;

import java.util.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 仅供紧急撤离使用。按穿火风险、拥挤程度、路长依次择路，不修改常规寻路代价。 */
final class FireEscapeRoute {
    record Pillar(AABB damage, int warmUp) {}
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
        this.fire = fire;
        this.width = width;
        this.radius = radius;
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

    // 只要有一条通往外面的无火射线就不判作包围；检查整段，不能停在双圈之间。
    boolean outside(Vec3 p) {
        if (near(p)) return false;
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
        if (fire.isEmpty() || speed <= 0 || outside(start)) return null;
        PriorityQueue<Step> todo = new PriorityQueue<>();
        Map<Cell,Step> best = new HashMap<>();
        Step first = new Step(new Cell(0,0),start,null,0,0,0);
        todo.add(first); best.put(first.cell,first);
        Step refuge=null;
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
                double angle = ((seed+n)&7)*Math.PI/4;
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
