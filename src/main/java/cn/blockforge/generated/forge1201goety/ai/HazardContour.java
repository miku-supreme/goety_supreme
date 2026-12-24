package cn.blockforge.generated.goetysupreme.ai;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 以危险区并集的最近外缘为参照，目标只用于选择阻路区域，不作为圆心。 */
final class HazardContour {
    private HazardContour() {}

    static Vec3 steer(List<AABB> zones, AABB body, Vec3 goal, Vec3 previous, int side,
                      double step, Predicate<Vec3> safe) {
        Vec3 here=body.getCenter();
        Vec3 outward=null;
        double nearest=Double.POSITIVE_INFINITY;
        double width=body.getXsize()/2;
        Vec3 end=new Vec3(goal.x,here.y,goal.z);
        for(AABB area:zones) {
            if(area.minY>=body.maxY || area.maxY<=body.minY)continue;
            double dx=gap(here.x,area.minX-width,area.maxX+width);
            double dz=gap(here.z,area.minZ-width,area.maxZ+width);
            double d=Math.hypot(dx,dz);
            if(d==0 || d>=nearest)continue;
            AABB expanded=area.inflate(width,body.getYsize()/2,width);
            if(!expanded.contains(end) && expanded.clip(here,end).isEmpty())continue;
            nearest=d;
            outward=new Vec3(dx/d,0,dz/d);
        }
        if(outward==null)return Vec3.ZERO;
        // 接近相连的下一段时以最近表面修正法线，不能隔着拐角贴向远处的目标。
        for(AABB area:zones) {
            if(area.minY>=body.maxY || area.maxY<=body.minY)continue;
            double dx=gap(here.x,area.minX-width,area.maxX+width);
            double dz=gap(here.z,area.minZ-width,area.maxZ+width);
            double d=Math.hypot(dx,dz);
            if(d>0 && d<nearest && d<=step+width && dx*outward.x+dz*outward.z>=0) {
                nearest=d;outward=new Vec3(dx/d,0,dz/d);
            }
        }
        Vec3 tangent=new Vec3(outward.z,0,-outward.x).scale(side);
        double correction=Math.max(-1,Math.min(1,(step-nearest)/step));
        Vec3 desired=tangent.add(outward.scale(correction)).normalize();
        Vec3 best=Vec3.ZERO;
        double score=Double.POSITIVE_INFINITY;
        // 复用脱险的十六向采样，沿边、离边或转角，始终检查完整身体下一步。
        for(int i=0;i<16;i++) {
            Vec3 dir=desired.yRot((float)(i*Math.PI/8));
            if(dir.dot(tangent)<-1.0E-4 || previous.dot(dir)<-1.0E-4)continue;
            Vec3 delta=dir.scale(step);
            double clearance=Double.POSITIVE_INFINITY;
            for(AABB z:zones) {
                if(z.minY>=body.maxY || z.maxY<=body.minY)continue;
                double x=gap(here.x+delta.x,z.minX-width,z.maxX+width);
                double y=gap(here.z+delta.z,z.minZ-width,z.maxZ+width);
                clearance=Math.min(clearance,Math.hypot(x,y));
            }
            if(clearance==0)continue;
            double cost=Math.abs(clearance-step)/step + (1-dir.dot(tangent)) + (1-dir.dot(desired));
            if(cost<score && safe.test(delta)){score=cost;best=dir;}
        }
        return best;
    }

    private static double gap(double p,double min,double max) {
        return p-Math.max(min,Math.min(max,p));
    }
}
