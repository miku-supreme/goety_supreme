package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.entity.*;
import cn.blockforge.generated.goetysupreme.model.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.*;

/** 和黑大帅、储君一样，先去除实体基矩阵，再把刃根与刃尖留在世界坐标中。 */
final class SwingHistory {
    private SwingHistory() {}
    private static final Map<LivingEntity,Frame> frames=new WeakHashMap<>();
    private static final double LIFE=0.36*20;
    private record Sample(Vec3 root,Vec3 tip,double time,int stroke) {}
    private static final class Track {
        final ArrayDeque<Sample> points=new ArrayDeque<>();
        Vec3 previous;
        double time=-1;
        boolean moving;
        int stroke;
        int serial;
        long lastMillis=-1;
    }
    private static final class Frame {
        final Matrix4f inverse=new Matrix4f();
        final Track[] tracks={new Track(),new Track()};
        float partial;
    }
    static void begin(LivingEntity e,PoseStack ps,float partial){
        Frame f=frames.computeIfAbsent(e,k->new Frame());
        f.inverse.set(ps.last().pose()).invert();f.partial=partial;
    }
    static boolean empty(){return frames.isEmpty();}
    static void clear(){frames.clear();}
    static class Layer<T extends LivingEntity,M extends EntityModel<T>> extends RenderLayer<T,M>{
        Layer(RenderLayerParent<T,M> parent){super(parent);}
        @Override public void render(PoseStack ps,MultiBufferSource buffers,int light,T e,float swing,float amount,float partial,float age,float yaw,float pitch){
            if(e.isInvisible() || !e.isAlive())return;
            ps.pushPose();
            try {
                if(getParentModel() instanceof HierarchicalModel<?> model){
                    if (e instanceof AbstractBulwarkGuard guard) {
                        var state = guard.spinAnimation.isStarted() ? guard.spinAnimation : guard.spinStabAnimation;
                        long ms = state.getAccumulatedTime();
                        if (!state.isStarted() || ms * 24 < 24000 || ms * 24 > 31000) return;
                        var spear = model.root();
                        spear.translateAndRotate(ps);
                        for (String bone : new String[]{"凋零骷髅", "body", "right arm", "手部", "长矛"}) {
                            spear = spear.getChild(bone);
                            spear.translateAndRotate(ps);
                        }
                        sample(e, ps, 0, new Vector3f(0, 0, -8.1F/16), new Vector3f(0, 0, -28.1F/16));
                        return;
                    }
                    boolean active=e instanceof AbstractSoulReaper soul && soul.visualCast()==AbstractSoulReaper.CAST_ATTACK
                            || e instanceof AbstractReaperNecromancer necro && necro.getCastAnimation()==AbstractReaperNecromancer.CAST_ATTACK;
                    if(!active)return;
                    long millis=e instanceof AbstractSoulReaper soul?soul.attackAnimationState.getAccumulatedTime():
                            ((AbstractReaperNecromancer)e).castAnimationState.getAccumulatedTime();
                    // 两份原稿在 0.375 秒结束蓄势、0.5 秒完成挥击。提前保留前一帧，收招不再画反向弧。
                    if(millis<250 || millis>500)return;
                    var part=model.root();
                    for(String bone:new String[]{"skeleton","上半身","除了头","右手","右手2","镰刀","group","镰刀头"}){
                        if(!part.hasChild(bone))return;
                        part=part.getChild(bone);part.translateAndRotate(ps);
                    }
                    sample(e,ps,0,new Vector3f(0,-3.71429F/16,11.92857F/16),new Vector3f(0,4.28571F/16,-8.07143F/16));
                }
            }finally{ps.popPose();}
        }
    }
    static void sample(LivingEntity e,PoseStack ps,int slot,Vector3f hilt,Vector3f tip){
        Frame f=frames.get(e);if(f==null || e.isInvisible() || !e.isAlive())return;
        Matrix4f relative=new Matrix4f(f.inverse).mul(ps.last().pose());
        Vec3 start=new Vec3(relative.transformPosition(hilt)),end=new Vec3(relative.transformPosition(tip));
        Vec3 origin=e.getPosition(f.partial);
        double now=e.tickCount+(double)f.partial;
        if(e instanceof AbstractSoulReaper soul){
            recordScythe(f.tracks[slot],start.add(origin),end.add(origin),now,
                    soul.animationSerial(),soul.attackAnimationState.getAccumulatedTime());
        }else record(f.tracks[slot],start.add(origin),end.add(origin),end,now);
    }

    // 以真实挥击序号断带，不因挥击中途减速断开。保留原始端点，在绘制时沿刃轴延长。
    private static void recordScythe(Track path,Vec3 root,Vec3 tip,double now,int serial,long millis){
        Sample last=path.points.peekLast();
        double dt=(now-path.time)/20;
        if(last!=null && (dt<0 || dt>0.4 || last.tip.distanceToSqr(tip)>64 || last.root.distanceToSqr(root)>64)){
            path.points.clear();last=null;
        }
        if(last==null || serial!=path.serial || millis<path.lastMillis)path.stroke++;
        else if(dt==0)return;
        path.time=now;path.serial=serial;path.lastMillis=millis;
        path.points.addLast(new Sample(root,tip,now,path.stroke));
        while(path.points.size()>56)path.points.removeFirst();
    }

    // 旋转时刃根可能向内折返。取刃上横向速度为零的位置作为内包络，避免四边形自交。
    private static Vec3 innerRail(Vec3 root,Vec3 tip,Vec3 rootMotion,Vec3 tipMotion){
        Vec3 axis=tip.subtract(root);
        double a=axis.cross(rootMotion).y,b=axis.cross(tipMotion).y;
        if(a*b>=0)return root;
        return root.lerp(tip,a/(a-b));
    }

    private static void drawScythe(Track track,PoseStack.Pose pose,VertexConsumer out,Vec3 camera,double now){
        if(track.points.size()<2)return;
        Sample[] s=track.points.toArray(Sample[]::new);
        for(int i=1;i<s.length;i++){
            Sample a=s[i-1],b=s[i];
            if(a.stroke!=b.stroke)continue;
            Sample prev=i>1 && s[i-2].stroke==a.stroke?s[i-2]:a;
            Sample next=i+1<s.length && s[i+1].stroke==b.stroke?s[i+1]:b;
            Vec3 root=innerRail(a.root,a.tip,b.root.subtract(prev.root),b.tip.subtract(prev.tip));
            Vec3 startOffset=root.subtract(a.root);
            Vec3 endRoot=innerRail(b.root,b.tip,next.root.subtract(a.root),next.tip.subtract(a.tip));
            Vec3 edge=a.root.lerp(a.tip,1.2);
            float alpha=(float)Math.min(1,1-(now-a.time)/LIFE);
            // 按实际帧间隔补到现有高帧率采样密度；相邻段严格共享端点。
            int steps=Math.max(1,(int)Math.ceil((b.time-a.time)*56/LIFE));
            for(int j=1;j<=steps;j++){
                double t=j/(double)steps;
                Vec3 r=MissilePath.curve(prev.root,a.root,b.root,next.root,t);
                Vec3 tip=MissilePath.curve(prev.tip,a.tip,b.tip,next.tip,t);
                Vec3 e=r.lerp(tip,1.2);
                r=j==steps?endRoot:r.add(startOffset.lerp(endRoot.subtract(b.root),t));
                float f=(float)Math.min(1,1-(now-(a.time+(b.time-a.time)*t))/LIFE);
                Vec3 h=root.subtract(camera),k=r.subtract(camera),l=edge.subtract(camera),m=e.subtract(camera);
                soulBlade(pose,out,h,l,k,m,alpha,f);
                root=r;edge=e;alpha=f;
            }
        }
    }
    // 渡魂之镰与旋转飞镰共用同一材质、内缘透明度和最后 20% 的青白过渡。
    static void soulBlade(PoseStack.Pose pose,VertexConsumer out,Vec3 h,Vec3 l,Vec3 k,Vec3 m,float alpha,float f) {
        int body=0x57FFFF, rim=0xFFFFFF;
        Vec3 p=h.lerp(l,0.8),q=k.lerp(m,0.8);
        quad(pose,out,h,p,k,q,body,body,alpha*0.65F,alpha,f*0.65F,f);
        quad(pose,out,p,l,q,m,body,rim,alpha,alpha,f,f);
    }

    private static void record(Track path,Vec3 root,Vec3 tip,Vec3 relative,double now){
        double dt=(now-path.time)/20;
        if(dt==0)return;
        double speed=path.previous==null || dt<=0?0:relative.distanceTo(path.previous)/dt;
        Sample last=path.points.peekLast();
        boolean jump=dt<0 || dt>0.4 || speed>280 || last!=null && last.tip.distanceToSqr(tip)>64;
        if(jump)path.points.clear();
        boolean moving=!jump && speed>=5.5;
        if(moving){
            if(!path.moving || jump)path.stroke++;
            if(last==null || jump || last.tip.distanceToSqr(tip)>1E-4){
                path.points.addLast(new Sample(root,tip,now,path.stroke));
                while(path.points.size()>56)path.points.removeFirst();
            }
        }
        path.moving=moving;path.previous=relative;path.time=now;
    }
    static void draw(PoseStack.Pose pose,VertexConsumer out,Vec3 camera,float partial){
        for(var entry:frames.entrySet()){
            LivingEntity e=entry.getKey();if(e==null || e.isRemoved() || e.isInvisible() || e.level()!=Minecraft.getInstance().level)continue;
            boolean soldier=e instanceof PrismarineSoldier;
            int body=e instanceof AbstractBulwarkGuard?0xC14238:soldier?0x6AB9AE:0x106E83;
            int rim=e instanceof AbstractBulwarkGuard?0xC14238:soldier?0xB7FFF6:0xBBFFFF;
            double now=e.tickCount+(double)partial;
            for(Track track:entry.getValue().tracks){
                while(!track.points.isEmpty() && now-track.points.getFirst().time>LIFE)track.points.removeFirst();
                if(e instanceof AbstractSoulReaper){
                    drawScythe(track,pose,out,camera,now);
                    continue;
                }
                Sample prev=null;
                for(Sample point:track.points){
                    if(prev!=null && prev.stroke==point.stroke){
                        float a=(float)Math.min(1,1-(now-prev.time)/LIFE),b=(float)Math.min(1,1-(now-point.time)/LIFE);
                        Vec3 h=prev.root.subtract(camera),t=prev.tip.subtract(camera),h2=point.root.subtract(camera),t2=point.tip.subtract(camera);
                        var mid=h.lerp(t,0.8);var next=h2.lerp(t2,0.8);
                        quad(pose,out,h,mid,h2,next,body,body,a*0.65F,a,b*0.65F,b);
                        quad(pose,out,mid,t,next,t2,body,rim,a,a,b,b);
                    }
                    prev=point;
                }
            }
        }
    }
    static void quad(PoseStack.Pose m,VertexConsumer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int inner,int outer,float aa,float ab,float ac,float ad){
        ClientMissileEffects.vertex(m,out,a,0.75F,0.5F,inner,aa);ClientMissileEffects.vertex(m,out,b,0.75F,0.5F,outer,ab);
        ClientMissileEffects.vertex(m,out,d,0.75F,0.5F,outer,ad);ClientMissileEffects.vertex(m,out,c,0.75F,0.5F,inner,ac);
    }
}
