package cn.blockforge.generated.goetysupreme.entity;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 不沿固定圆轨道盘旋。只约束朝敌人方向的分量，保留迷你恶魂的随机飞行空间。 */
final class DetectorDrift {
    private DetectorDrift() {}
    private static double outside(double p,double lo,double hi){return p-Math.max(lo,Math.min(hi,p));}

    static Vec3 outward(Vec3 p,AABB box){
        return new Vec3(outside(p.x,box.minX,box.maxX),outside(p.y,box.minY,box.maxY),outside(p.z,box.minZ,box.maxZ));
    }

    static boolean safe(Vec3 here,Vec3 point,Vec3 normal,double gap){
        // 只检查终点半径会让飞行路线从敌人身上穿过，因此整段都须留在近侧切平面外。
        double radial=point.subtract(here).dot(normal);
        return gap<10 ? radial>0 : gap+radial>=10 && (gap<=16 || radial<0);
    }

    static Vec3 pick(Vec3 here,Vec3 normal,double gap,double a,double b,double c){
        Vec3 side=normal.cross(Math.abs(normal.y)<0.9?new Vec3(0,1,0):new Vec3(1,0,0)).normalize();
        Vec3 up=side.cross(normal);
        // 从原巡航的水平 8 格、垂直 4 格随机范围内选下一段，远处追近，近处可以任意侧漂。
        double radial=10+(16-10)*a-gap;
        if(gap<6)radial=16-gap;
        return here.add(normal.scale(radial)).add(side.scale((b*2-1)*8)).add(up.scale((c*2-1)*4));
    }

    static Vec3 steer(Vec3 v,Vec3 heading,Vec3 normal,double gap){
        Vec3 next=v.add(heading.scale(0.05));
        double inward=-next.dot(normal);
        if(inward<=0 || gap-inward>=10)return next;
        return next.add(normal.scale(inward));
    }
}
