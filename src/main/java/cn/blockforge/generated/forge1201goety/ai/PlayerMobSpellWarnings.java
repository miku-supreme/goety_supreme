package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import com.Polarice3.Goety.common.entities.projectiles.AbstractBeam;
import com.Polarice3.Goety.common.entities.projectiles.CorruptedBeam;
import com.Polarice3.Goety.common.entities.util.MagicLightningTrap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 雷击有倒计时、光束会转动；只调整本次移动，不把短时预警写进地面禁区。 */
final class PlayerMobSpellWarnings {
    private PlayerMobSpellWarnings() {}
    static AABB lightning(Vec3 center, double radius) {
        double r=radius*2;
        return new AABB(center.x-r,center.y-r,center.z-r,center.x+r,center.y+6+r,center.z+r);
    }

    static void beam(List<AABB> boxes,Vec3 start,Vec3 ray,double length,double width,AABB near) {
        for(int i=0;i<=length;i++) {
            Vec3 p=start.add(ray.scale(i));
            AABB sample=new AABB(p,p).inflate(width);
            if(sample.intersects(near))boxes.add(sample);
        }
    }

    static Vec3 steer(PlayerMobServant mob,PlayerMobHazards nav,Vec3 desired,Vec3 previous,double step) {
        if(mob.getTarget()==null || mob.isStaying() || mob.isCommanded() || mob.isCastingWand() || mob.fleeEatActive)return desired;
        var body=mob.getBoundingBox();
        List<AABB> threats=new ArrayList<>();
        // 绿豆实际落雷判定为半径的两倍，预警期间选择能降低暴露的下一步。
        for(var trap:mob.level().getEntitiesOfClass(MagicLightningTrap.class,body.inflate(PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS))) {
            if(!trap.isAlive() || PlayerMobHazards.friendly(mob,trap.getOwner()))continue;
            AABB strike=lightning(trap.position(),trap.radius());
            if(strike.intersects(body.inflate(step)))threats.add(strike);
        }
        // 光束碰撞箱只在杖尖；跟踪在场光束，避免逐仆从扫描整个射程。
        for(var beam:ActiveBeams.near(mob)) {
            var owner=beam.getOwner();
            if(owner==null || !owner.isAlive() || PlayerMobHazards.friendly(mob,owner))continue;
            Vec3 start=beam.position(), ray=beam.getViewVector(1);
            AABB near=body.inflate(step+beam.getBeamWidth());
            if(!near.contains(start) && near.clip(start,start.add(ray.scale(AbstractBeam.MAX_RAYTRACE_DISTANCE))).isEmpty())continue;
            if(!beam.canHitEntity(owner).test(mob))continue;
            double length=Math.min(AbstractBeam.MAX_RAYTRACE_DISTANCE,beam.beamTraceDistance(AbstractBeam.MAX_RAYTRACE_DISTANCE,1,false));
            beam(threats,start,ray,length,beam.getBeamWidth(),body.inflate(step));
        }
        if(threats.isEmpty())return desired;
        Vec3 base=desired.lengthSqr()>0?desired:previous;
        if(base.lengthSqr()==0)base=new Vec3(1,0,0);
        double best=exposure(threats,body.move(desired.scale(step)));
        if(best==0)return desired;
        Vec3 choice=desired;
        for(int i=1;i<=16;i++) {
            Vec3 dir=base.yRot((float)((i%2==1?1:-1)*((i+1)/2)*Math.PI/8));
            double risk=exposure(threats,body.move(dir.scale(step)));
            if(risk<best && nav.safeStep(dir.scale(step))) { choice=dir;best=risk;if(best==0)break; }
        }
        if(choice!=desired)nav.trace("避开落雷或光束");
        return choice;
    }

    static double exposure(List<AABB> threats,AABB body) {
        double cost=0;
        for(AABB z:threats)if(z.intersects(body))cost+=Math.min(Math.min(body.maxX-z.minX,z.maxX-body.minX),
                Math.min(body.maxZ-z.minZ,z.maxZ-body.minZ));
        return cost;
    }

    /** 按世界保存弱引用；已卸载或结束的光束不参与下次选路。 */
    @net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid="goety_supreme")
    public static final class ActiveBeams {
        private static final java.util.Set<CorruptedBeam> ACTIVE=java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void join(net.minecraftforge.event.entity.EntityJoinLevelEvent event) {
            if(!event.getLevel().isClientSide && event.getEntity() instanceof CorruptedBeam b)ACTIVE.add(b);
        }
        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void leave(net.minecraftforge.event.entity.EntityLeaveLevelEvent event) {
            if(!event.getLevel().isClientSide && event.getEntity() instanceof CorruptedBeam b)ACTIVE.remove(b);
        }
        static List<CorruptedBeam> near(PlayerMobServant m) {
            if(ACTIVE.isEmpty())return List.of();
            return ACTIVE.stream().filter(b->b.level()==m.level() && b.isAlive() && b.distanceTo(m)<=AbstractBeam.MAX_RAYTRACE_DISTANCE+m.getBbWidth()).toList();
        }
    }
}
