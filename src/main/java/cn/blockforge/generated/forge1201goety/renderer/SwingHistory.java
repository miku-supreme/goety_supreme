package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.entity.*;
import cn.blockforge.generated.goetysupreme.model.*;
import cn.blockforge.generated.goetysupreme.util.ScorchbackCombatMath;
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
                if(e instanceof Scorchback beast && getParentModel() instanceof ScorchbackModel model){
                    if(!"combo".equals(beast.currentClipKey()))return;
                    float tick=beast.getActionTick()-1+partial;
                    int slot=tick<=ScorchbackCombatMath.COMBO_HIT_1+5?0:1;
                    float phase=tick-(slot==0?ScorchbackCombatMath.COMBO_HIT_1:ScorchbackCombatMath.COMBO_HIT_2);
                    if(phase< -2 || phase>5)return;
                    var part=model.root();if(part.hasChild("root"))part=part.getChild("root");
                    part.translateAndRotate(ps);
                    for(String bone:new String[]{"hip","body","neck","head"}){
                        part=part.getChild(bone);part.translateAndRotate(ps);
                    }
                    sample(e,ps,slot,new Vector3f(0,-0.8125F,-2.125F),new Vector3f(0,0.8125F,-2.125F));
                } else if(getParentModel() instanceof HierarchicalModel<?> model){
                    boolean active=e instanceof AbstractSoulReaper soul && soul.getCastAnimation()==AbstractSoulReaper.CAST_ATTACK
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
        record(f.tracks[slot],start.add(origin),end.add(origin),end,e.tickCount+(double)f.partial);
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
            boolean beast=e instanceof Scorchback, soldier=e instanceof PrismarineSoldier;
            int body=beast?0xFF8A00:soldier?0x6AB9AE:e instanceof AbstractSoulReaper?0x57FFFF:0x106E83;
            int rim=beast?0xFFAE65:soldier?0xB7FFF6:e instanceof AbstractSoulReaper?0xFFFFFF:0xBBFFFF;
            double now=e.tickCount+(double)partial;
            for(Track track:entry.getValue().tracks){
                while(!track.points.isEmpty() && now-track.points.getFirst().time>LIFE)track.points.removeFirst();
                Sample prev=null;
                for(Sample point:track.points){
                    if(prev!=null && prev.stroke==point.stroke){
                        float a=(float)Math.min(1,1-(now-prev.time)/LIFE),b=(float)Math.min(1,1-(now-point.time)/LIFE);
                        Vec3 h=prev.root.subtract(camera),t=prev.tip.subtract(camera),h2=point.root.subtract(camera),t2=point.tip.subtract(camera);
                        if(beast){
                            var center=h.lerp(t,0.5);var next=h2.lerp(t2,0.5);
                            quad(pose,out,h,center,h2,next,body,rim,0,a,0,b);
                            quad(pose,out,center,t,next,t2,rim,body,a,0,b,0);
                            var side=MissilePath.side(next.subtract(center).normalize(),center,null);
                            ClientMissileEffects.strip(pose,out,center,next,side,side,h.distanceTo(t)*0.35,h2.distanceTo(t2)*0.35,a,b,body,2,0.5F,0.5F);
                        }else{
                            var mid=h.lerp(t,0.8);var next=h2.lerp(t2,0.8);
                            quad(pose,out,h,mid,h2,next,body,body,a*0.65F,a,b*0.65F,b);
                            quad(pose,out,mid,t,next,t2,body,rim,a,a,b,b);
                        }
                    }
                    prev=point;
                }
            }
        }
    }
    private static void quad(PoseStack.Pose m,VertexConsumer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int inner,int outer,float aa,float ab,float ac,float ad){
        ClientMissileEffects.vertex(m,out,a,0.75F,0.5F,inner,aa);ClientMissileEffects.vertex(m,out,b,0.75F,0.5F,outer,ab);
        ClientMissileEffects.vertex(m,out,d,0.75F,0.5F,outer,ad);ClientMissileEffects.vertex(m,out,c,0.75F,0.5F,inner,ac);
    }
}
