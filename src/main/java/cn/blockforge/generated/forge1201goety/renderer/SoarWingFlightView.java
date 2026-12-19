package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.entity.SoarWingServant;
import net.minecraft.util.Mth;

import java.util.WeakHashMap;

import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 只平滑绘制位置。按客户端刻采样，不依赖帧率、可见性或同一帧的绘制次数。 */
@Mod.EventBusSubscriber(modid="goety_supreme",value=Dist.CLIENT)
public final class SoarWingFlightView {
    private static final WeakHashMap<SoarWingServant,Flight> PATHS=new WeakHashMap<>();
    private SoarWingFlightView(){}
    static final class Path {
        Vec3 a,b,c,d;
        int count;
        void sample(Vec3 v){
            if(d==null || d.distanceToSqr(v)>64*64){a=b=c=d=v;count=1;return;}
            a=b;b=c;c=d;d=v;
            if(count<4)count++;
        }
        Vec3 at(float t){
            if(count==1)return d;
            if(count<4)return a.add(b).add(c).scale(1.0/3).lerp(b.add(c).add(d).scale(1.0/3),t);
            // 与三刻同步周期相配，滑动均值的前后端切线由相邻速度共同决定。
            Vec3 start=a.add(b).add(c).scale(1.0/3),end=b.add(c).add(d).scale(1.0/3);
            return curve(start,end,c.subtract(a).scale(.5),d.subtract(b).scale(.5),t);
        }
    }
    static Vec3 curve(Vec3 a,Vec3 b,Vec3 v,Vec3 w,double t){
        return new Vec3(axis(a.x,b.x,v.x,w.x,t),axis(a.y,b.y,v.y,w.y,t),axis(a.z,b.z,v.z,w.z,t));
    }
    private static double axis(double a,double b,double v,double w,double t){
        double delta=b-a;
        if(delta==0)return a;
        double m=Math.max(0,Math.min(3,v/delta)),n=Math.max(0,Math.min(3,w/delta));
        return a+delta*t*(m+t*(3-2*m-n+t*(m+n-2)));
    }
    static final class Flight {
        final Path location=new Path(), angles=new Path();
        void sample(SoarWingServant wing){
            Vec3 at=wing.position();
            if(!eligible(wing)) {location.d=null;angles.d=null;return;}
            location.sample(at);
            if(location.count==1)angles.d=null;
            double yaw=angles.d==null?wing.yBodyRot:angles.d.x+Mth.wrapDegrees(wing.yBodyRot-angles.d.x);
            angles.sample(new Vec3(yaw,wing.getXRot(),0));
        }
    }
    static boolean eligible(SoarWingServant wing){
        return wing.isAlive() && !wing.isBannerActive() && !wing.isPassenger() && !wing.isVehicle()
                && (wing.getPhase()==SoarWingServant.Phase.FLY || wing.getPhase()==SoarWingServant.Phase.GLIDE);
    }
    @SubscribeEvent public static void enter(EntityJoinLevelEvent e){
        if(e.getLevel().isClientSide() && e.getEntity() instanceof SoarWingServant wing)PATHS.put(wing,new Flight());
    }
    @SubscribeEvent public static void leave(EntityLeaveLevelEvent e){if(e.getLevel().isClientSide())PATHS.remove(e.getEntity());}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END || net.minecraft.client.Minecraft.getInstance().isPaused())return;
        PATHS.forEach((wing,flight)->flight.sample(wing));
    }
    private static Flight current(SoarWingServant e){
        Flight f=PATHS.get(e);
        return f!=null && f.location.d!=null && eligible(e) && f.location.d.equals(e.position())?f:null;
    }
    static Vec3 offset(SoarWingServant wing,float partial){
        Flight f=current(wing);
        return f==null?Vec3.ZERO:f.location.at(partial).subtract(wing.getPosition(partial));
    }
    static float pitch(SoarWingServant wing,float partial){
        Flight f=current(wing);
        return f==null?Mth.lerp(partial,wing.xRotO,wing.getXRot()):(float)f.angles.at(partial).y;
    }
    static float yaw(SoarWingServant wing,float partial,float raw){
        Flight f=current(wing);
        return f==null?raw:(float)Mth.wrapDegrees(f.angles.at(partial).x);
    }
}
