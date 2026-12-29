package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.*;
import com.Polarice3.Goety.common.entities.projectiles.CorruptedBeam;
import com.mojang.blaze3d.vertex.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** 实体绘完再解算挂点。活动光束、碰撞和发散共用本帧的一条射线。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID,value=Dist.CLIENT)
public final class BeamSockets {
    private record Shot(CorruptedBeam beam,float partial,ResourceLocation texture,boolean green) {}
    private record Anchor(Vec3 offset,int tick) {}
    private static final Map<LivingEntity,Vector3f> sockets=new IdentityHashMap<>();
    private static final Map<LivingEntity,Anchor> recent=new WeakHashMap<>();
    private static final Map<CorruptedBeam,Shot> shots=new IdentityHashMap<>();
    private static final Map<CorruptedBeam,Light> live=new IdentityHashMap<>();
    private static final List<Light> fading=new ArrayList<>();
    private static final ResourceLocation GREEN=ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,"textures/entity/nameless_laser_beam.png");
    private static long clock;
    private static double lastFrame;

    // 不持有世界、施法者或攻击实体。收束冻结最后有效的空间位置，不重新追踪敌人。
    private static final class Light {
        final ResourceLocation texture;
        final boolean green;
        final LaserScatter scatter;
        final double born;
        double stopped=-1,contact=-1;
        Vec3 start,axis,normal;
        double length;
        float age,peak;
        Light(Shot s,double time){
            texture=s.texture;green=s.green;born=time;
            scatter=new LaserScatter(s.beam.getUUID(),green);
        }
        void update(Vec3 origin,Vec3 delta,double distance,Vec3 face,float tickAge,double time){
            start=origin;axis=delta.scale(1/distance);length=distance;age=tickAge;
            if(face==null)contact=-1;
            else if(normal==null)contact=time;
            normal=face;
            peak=LaserEnvelope.opening(time-born);
        }
        void draw(PoseStack ps,MultiBufferSource buffers,Vec3 camera,double time){
            double tail=stopped<0?0:Math.max(0,time-stopped);
            float amount=peak*LaserEnvelope.closing(tail);
            float outer=LaserEnvelope.outer(amount),core=LaserEnvelope.core(amount);
            if(amount>0){
                ps.pushPose();
                ps.translate(start.x-camera.x,start.y-camera.y,start.z-camera.z);
                ps.mulPose(com.mojang.math.Axis.YP.rotation((float)Math.atan2(axis.x,axis.z)));
                ps.mulPose(com.mojang.math.Axis.XP.rotation((float)-Math.atan2(axis.y,axis.horizontalDistance())));
                float scroll=(age+(float)tail)*0.45F;
                // 沿腐化射线的横截面分三层。亮芯使用白底纹理，不让绿色纹理反复乘色。
                var inner=buffers.getBuffer(RenderType.eyes(WHITE));
                tube(ps.last(),inner,length,0.11F*core,-scroll,green?0xCFFF85:0x8C8CFF,0.9F,core,green);
                var out=buffers.getBuffer(RenderType.eyes(texture));
                tube(ps.last(),out,length,0.2F*amount,scroll*0.5F,green?0xFFFFFF:0x3359FF,0.8F,amount,green);
                tube(ps.last(),out,length,0.34F*outer,scroll,green?0x8AFA36:0x8C1AFF,0.5F,outer,green);
                ps.popPose();
            }
            scatter.draw(ps,buffers,camera,start,axis,length,normal,time,contact,amount,stopped>=0);
        }
    }
    static void capture(LivingEntity caster,PoseStack pose){
        if(caster.level()==Minecraft.getInstance().level)sockets.put(caster,pose.last().pose().getTranslation(new Vector3f()));
    }
    static boolean queue(CorruptedBeam beam,float partial,ResourceLocation texture){
        var owner=beam.getOwner();
        boolean green=beam instanceof NamelessLaserBeam || owner instanceof NamelessWither;
        if(!green && !(owner instanceof AbstractGreenSmith))return owner==null;
        shots.put(beam,new Shot(beam,partial,green?GREEN:texture,green));return true;
    }
    static Vec3 last(CorruptedBeam beam){
        var owner=beam.getOwner();var anchor=recent.get(owner);
        if(owner==null || anchor==null || owner.tickCount-anchor.tick>1)return beam.position();
        return owner.position().add(anchor.offset);
    }
    @SubscribeEvent public static void unload(net.minecraftforge.event.level.LevelEvent.Unload e){
        if(e.getLevel().isClientSide()){
            shots.clear();sockets.clear();recent.clear();live.clear();fading.clear();clock=0;lastFrame=0;
        }
    }
    private static void stop(Light light){
        if(light==null || light.start==null)return;
        light.stopped=Math.max(clock,lastFrame);fading.add(light);
    }
    @SubscribeEvent public static void leave(EntityLeaveLevelEvent e){
        if(e.getLevel()==Minecraft.getInstance().level && e.getEntity() instanceof CorruptedBeam beam){
            shots.remove(beam);stop(live.remove(beam));
        }
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();if(mc.level==null || mc.isPaused())return;
        clock++;
        live.entrySet().removeIf(e->{
            if(e.getKey().level()!=mc.level)return true;
            if(!e.getKey().isRemoved())return false;
            stop(e.getValue());return true;
        });
        fading.removeIf(light->clock-light.stopped>=LaserEnvelope.OUT+LaserScatter.MAX_LIFE);
    }
    @SubscribeEvent public static void stage(RenderLevelStageEvent event){
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY){shots.clear();sockets.clear();return;}
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES)return;
        try {
            if(shots.isEmpty() && fading.isEmpty())return;
            var ps=event.getPoseStack();var mc=Minecraft.getInstance();
            if(mc.level==null)return;
            if(!mc.isPaused())lastFrame=clock+event.getPartialTick();
            double time=lastFrame;
            Matrix4f inv=new Matrix4f(ps.last().pose()).invert();
            Vec3 camera=event.getCamera().getPosition();var buffers=mc.renderBuffers().bufferSource();
            for(Shot s:shots.values()) {
                var beam=s.beam;var owner=beam.getOwner();
                if(beam.isRemoved() || beam.level()!=mc.level)continue;
                float partial=s.partial;var socket=sockets.get(owner);
                Vec3 start=beam.getWorldPosition(partial);
                var cached=recent.get(owner);
                if(owner!=null && socket==null && cached!=null && owner.tickCount-cached.tick<=1)
                    start=owner.getPosition(partial).add(cached.offset);
                if(owner!=null && socket!=null) {
                    Vec3 point=camera.add(new Vec3(inv.transformPosition(socket,new Vector3f())));
                    Vec3 delta=point.subtract(owner.getPosition(partial));
                    if(delta.lengthSqr()<owner.getBbHeight()*owner.getBbHeight()*4) {
                        start=point;recent.put(owner,new Anchor(delta,owner.tickCount));
                    }
                }
                // 与 Goety 服务端 AbstractBeam.tick 的射线一致：两种技能均不把流体表面当成实心墙。
                var hit=beam.beamTraceResult(64,partial,false);
                Vec3 direction=hit.getLocation().subtract(start);double length=direction.length();
                if(!(length>0.05) || !Double.isFinite(length)){live.remove(beam);continue;}
                Vec3 normal=hit instanceof BlockHitResult block && hit.getType()==HitResult.Type.BLOCK
                        ?Vec3.atLowerCornerOf(block.getDirection().getNormal()):null;
                Light light=live.computeIfAbsent(beam,key->new Light(s,time));
                light.update(start,direction,length,normal,beam.tickCount+partial,time);
                light.draw(ps,buffers,camera,time);
            }
            for(Light light:fading)light.draw(ps,buffers,camera,time);
        } finally {shots.clear();sockets.clear();}
    }
    private static final ResourceLocation WHITE=ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,"textures/entity/green_smith_laser_beam.png");
    static final double NECK=1.8;
    static double scale(double z){return 1-(1-0.11/0.34)*Math.max(0,1-z/NECK);}
    static double spread(double z,double length,boolean green){return green?1:scale(z);}
    private static void tube(PoseStack.Pose pose,VertexConsumer out,double length,float w,float scroll,int color,float alpha,float intensity,boolean green){
        int red=(int)((color>>16&255)*intensity),g=(int)((color>>8&255)*intensity),b=(int)((color&255)*intensity);
        for(double z=0;z<length;) {
            double end=!green && z==0?Math.min(length,NECK):length;
            for(int i=0;i<4;i++)for(int j=0;j<8;j++) {
                int k=j<4?j:7-j;
                int corner=(i+((k==1||k==2)?1:0))%4;
                double d=k<2?z:end;float half=(float)(w*spread(d,length,green));
                out.vertex(pose.pose(),corner==0||corner==3?-half:half,corner<2?-half:half,(float)d)
                        .color(red,g,b,(int)(255*alpha*intensity))
                        .uv(k==1||k==2?1:0,scroll+(float)(d/1.5)).overlayCoords(OverlayTexture.NO_OVERLAY)
                        .uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(),0,0,1).endVertex();
            }
            z=end;
        }
    }
}
