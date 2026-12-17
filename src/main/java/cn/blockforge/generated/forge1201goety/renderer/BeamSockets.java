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
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.*;
import java.lang.Math;

/** 实体绘完再解算挂点，消除光束先于主人渲染造成的一帧延迟。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID,value=Dist.CLIENT)
public final class BeamSockets {
    private record Shot(CorruptedBeam beam,float partial,ResourceLocation texture,boolean green) {}
    private record Anchor(Vec3 offset,int tick) {}
    private static final Map<LivingEntity,Vector3f> sockets=new IdentityHashMap<>();
    private static final Map<LivingEntity,Anchor> recent=new WeakHashMap<>();
    private static final Map<CorruptedBeam,Shot> shots=new IdentityHashMap<>();
    private static final ResourceLocation GREEN=ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,"textures/entity/nameless_laser_beam.png");
    static void capture(LivingEntity caster,PoseStack pose){
        if(caster.level()==Minecraft.getInstance().level)sockets.put(caster,pose.last().pose().getTranslation(new Vector3f()));
    }
    static boolean queue(CorruptedBeam beam,float partial,ResourceLocation texture){
        var owner=beam.getOwner();
        if(!(owner instanceof AbstractGreenSmith || owner instanceof NamelessWither))return false;
        boolean green=owner instanceof NamelessWither;
        shots.put(beam,new Shot(beam,partial,green?GREEN:texture,green));return true;
    }
    static Vec3 last(CorruptedBeam beam){
        var owner=beam.getOwner();var anchor=recent.get(owner);
        if(owner==null || anchor==null || owner.tickCount-anchor.tick>1)return beam.position();
        return owner.position().add(anchor.offset);
    }
    @SubscribeEvent public static void unload(net.minecraftforge.event.level.LevelEvent.Unload e){
        if(e.getLevel().isClientSide()){shots.clear();sockets.clear();recent.clear();}
    }
    @SubscribeEvent public static void stage(RenderLevelStageEvent event){
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY){shots.clear();sockets.clear();return;}
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES)return;
        try {
            if(shots.isEmpty())return;
            var ps=event.getPoseStack();var mc=Minecraft.getInstance();
            Matrix4f inv=new Matrix4f(ps.last().pose()).invert();
            Vec3 camera=event.getCamera().getPosition();var buffers=mc.renderBuffers().bufferSource();
            for(Shot s:shots.values()) {
                var beam=s.beam;var owner=beam.getOwner();
                if(owner==null || beam.isRemoved() || beam.level()!=mc.level)continue;
                float partial=s.partial;var socket=sockets.get(owner);
                Vec3 start=beam.getWorldPosition(partial);
                var cached=recent.get(owner);
                if(!s.green && socket==null && cached!=null && owner.tickCount-cached.tick<=1)
                    start=owner.getPosition(partial).add(cached.offset);
                if(socket!=null) {
                    Vec3 point=camera.add(new Vec3(inv.transformPosition(socket,new Vector3f())));
                    Vec3 delta=point.subtract(owner.getPosition(partial));
                    if(delta.lengthSqr()<owner.getBbHeight()*owner.getBbHeight()*4) {
                        start=point;recent.put(owner,new Anchor(delta,owner.tickCount));
                    }
                }
                var hit=beam.beamTraceResult(64,partial,s.green);
                Vec3 direction=hit.getLocation().subtract(start);double length=direction.length();
                if(length<=0.05)continue;
                Vec3 local=start.subtract(camera);ps.pushPose();
                ps.translate(local.x,local.y,local.z);
                ps.pushPose();
                ps.mulPose(com.mojang.math.Axis.YP.rotation((float)Math.atan2(direction.x,direction.z)));
                ps.mulPose(com.mojang.math.Axis.XP.rotation((float)-Math.atan2(direction.y,direction.horizontalDistance())));
                float age=beam.tickCount+partial;
                var out=buffers.getBuffer(RenderType.eyes(s.texture));
                tube(ps.last(),out,length,0.34F,age*0.45F,s.green?0xFFFFFF:0x8C1AFF,0.5F,s.green);
                tube(ps.last(),out,length,0.2F,age*0.225F,s.green?0xFFFFFF:0x3359FF,0.8F,s.green);
                if(!s.green)tube(ps.last(),out,length,0.11F,-age*0.45F,0x8C8CFF,0.9F,false);
                CombatEdges.laser(ps,buffers,length,age,s.green,hit.getType()==HitResult.Type.BLOCK,true);
                ps.popPose();
                CorruptedLaserTrailRenderer.render(beam,partial,ps,buffers,length,start,direction.normalize());
                ps.popPose();
            }
        } finally {shots.clear();sockets.clear();}
    }
    static final double NECK=1.8;
    static double scale(double z){return 1-(1-0.11/0.34)*Math.max(0,1-z/NECK);}
    static double spread(double z,double length,boolean green){
        return scale(z);
    }
    private static void tube(PoseStack.Pose pose,VertexConsumer out,double length,float w,float scroll,int color,float alpha,boolean green){
        for(double z=0;z<length;) {
            double end=z==0?Math.min(length,NECK):length;
            for(int i=0;i<4;i++)for(int j=0;j<8;j++) {
                int k=j<4?j:7-j;
                int corner=(i+((k==1||k==2)?1:0))%4;
                double d=k<2?z:end;float half=(float)(w*spread(d,length,green));
                out.vertex(pose.pose(),corner==0||corner==3?-half:half,corner<2?-half:half,(float)d)
                        .color(color>>16&255,color>>8&255,color&255,(int)(255*alpha))
                        .uv(k==1||k==2?1:0,scroll+(float)(d/1.5)).overlayCoords(OverlayTexture.NO_OVERLAY)
                        .uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(),0,0,1).endVertex();
            }
            z=end;
        }
    }
}
