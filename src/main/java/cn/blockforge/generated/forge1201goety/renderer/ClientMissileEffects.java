package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.EnhancedWitherSkull;
import cn.blockforge.generated.goetysupreme.entity.NamelessBeam;
import cn.blockforge.generated.goetysupreme.entity.ServantWitherSkull;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 不扫描世界。跟踪候选弹体，在同步标记到达后才采样；离场后仅保存坐标。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID, value=Dist.CLIENT)
public final class ClientMissileEffects {
    private ClientMissileEffects() {}
    private static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,"textures/entity/missile_fx.png");
    private static final Map<Entity,Flight> active=new IdentityHashMap<>();
    private static final List<Flight> fading=new ArrayList<>();
    private static final List<Burst> bursts=new ArrayList<>();
    private static final List<AnnihilationWave> waves=new ArrayList<>();
    private static final Map<cn.blockforge.generated.goetysupreme.entity.WitherServant,Long> charging=new IdentityHashMap<>();
    private static final int VIOLET=0xA557FF, PALE=0xEFDAFF, INK=0x0B0617;
    private static final int STEPS=3;
    private static final Vec3[] path=new Vec3[MissilePath.LIMIT*STEPS];
    private static ClientLevel world;
    private static long clock;

    private static final class Flight {
        final MissilePath track=new MissilePath();
        final boolean bolt, strong;
        Flight(Entity e) { bolt=e instanceof NamelessBeam; strong=e instanceof EnhancedWitherSkull; }
    }
    private record Burst(Vec3 center,long start,float radius,Vec3[] rays) {}

    private static void bind(ClientLevel level) {
        if (world==level) return;
        active.clear(); fading.clear(); bursts.clear(); waves.clear(); charging.clear(); clock=0; world=level;
    }
    @SubscribeEvent public static void unload(LevelEvent.Unload e) {
        if(e.getLevel()==world) bind(null);
    }
    @SubscribeEvent public static void join(EntityJoinLevelEvent event) {
        Entity e=event.getEntity();
        if (!(event.getLevel() instanceof ClientLevel level) || !(e instanceof NamelessBeam || e instanceof ServantWitherSkull)) return;
        bind(level);
        active.put(e,new Flight(e));
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END) return;
        Minecraft mc=Minecraft.getInstance();
        bind(mc.level);
        if(world==null || mc.isPaused()) return;
        clock++;
        active.entrySet().removeIf(entry->{
            Entity e=entry.getKey(); Flight flight=entry.getValue();
            if(e.isRemoved() || e.level()!=world) {
                if(flight.track.size()>1 && e.level()==world) {
                    flight.track.stop(clock); fading.add(flight);
                }
                return true;
            }
            if(e instanceof ServantWitherSkull skull && !skull.isAstralSkull()) return false;
            if(e.isInvisible()) return true;
            flight.track.sample(e.getBoundingBox().getCenter());
            return false;
        });
        fading.removeIf(f->f.track.fade(clock,0)<=0);
        bursts.removeIf(b->clock-b.start>=MissilePath.LIMIT);
        waves.removeIf(w->clock-w.start>=AnnihilationWave.LIFE);
        charging.entrySet().removeIf(e->e.getKey().isRemoved() || !e.getKey().isAnnihilating() || clock>=e.getValue());
    }

    // 由原版 count=0 粒子包触发，只登记一次；没有额外的游戏实体、爆炸或伤害。
    public static Particle impact(SimpleParticleType type,ClientLevel level,double x,double y,double z,
                                  double power,double enhanced,double waveRadius) {
        if(level!=Minecraft.getInstance().level) return null;
        bind(level);
        if(waveRadius<0) {
            if(level.getEntity((int)enhanced) instanceof cn.blockforge.generated.goetysupreme.entity.WitherServant caster)
                charging.put(caster,clock+MissilePath.FADE);
            return null;
        }
        if(waveRadius>0 && Double.isFinite(waveRadius)) {
            Vec3 center=new Vec3(x,y,z);
            AnnihilationWave wave=new AnnihilationWave(center,clock,waveRadius,power);
            waves.add(wave);
            // 复用头骨的爆裂材质和时间轴，寂灭的核心采用实际爆炸威力和大招六簇放射方向。
            Vec3[] rays=new Vec3[6*12];
            for(int i=0;i<rays.length;i++){
                var shard=wave.shards[i*wave.shards.length/rays.length];
                double dy=(2*shard.offset()-1);
                rays[i]=shard.radial().scale(Math.sqrt(1-dy*dy)).add(0,dy,0).scale(shard.length());
            }
            bursts.add(new Burst(center,clock,(float)power,rays));
            return null;
        }
        boolean strong=enhanced>0;
        // 星屑每级 12、陨石碎屑 16；半径以实际威力为基准，上限为陨石的 3 格。
        Vec3[] rays=new Vec3[strong?16:12];
        for(int i=0;i<rays.length;i++) {
            double phi=(i+level.random.nextDouble())*2*Math.PI/rays.length;
            double dy=level.random.nextDouble()*2-1, horizontal=Math.sqrt(1-dy*dy);
            rays[i]=new Vec3(horizontal*Math.cos(phi),dy,horizontal*Math.sin(phi)).scale(0.5+level.random.nextDouble()*0.5);
        }
        bursts.add(new Burst(new Vec3(x,y,z),clock,(float)Mth.clamp(power,1,3),rays));
        return null;
    }

    @SubscribeEvent public static void render(RenderLevelStageEvent event) {
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES || world==null
                || world!=Minecraft.getInstance().level || active.isEmpty() && fading.isEmpty() && bursts.isEmpty() && waves.isEmpty() && charging.isEmpty()) return;
        var buffers=Minecraft.getInstance().renderBuffers().bufferSource();
        RenderType layer=RenderType.entityTranslucentEmissive(ATLAS,false);
        VertexConsumer out=buffers.getBuffer(layer);
        PoseStack.Pose matrix=event.getPoseStack().last();
        Vec3 camera=event.getCamera().getPosition();
        Vec3 right=new Vec3(event.getCamera().getLeftVector()).reverse();
        Vec3 up=new Vec3(event.getCamera().getUpVector());
        float partial=event.getPartialTick();
        float time=clock%1200+partial;
        for(var entry:charging.entrySet()) {
            var caster=entry.getKey();
            if(!caster.isAnnihilating() || caster.isInvisible()) continue;
            Vec3 core=caster.getPosition(partial).add(0,caster.getBbHeight()*0.5,0).subtract(camera);
            double left=(entry.getValue()-clock-partial)/MissilePath.FADE;
            for(int i=0;i<16;i++) {
                double a=i*Math.PI*2/16+left;
                Vec3 dir=new Vec3(Math.cos(a)*3.2,Math.sin(3*a)*2.4,Math.sin(a)*3.2);
                Vec3 side=MissilePath.side(dir.normalize(),core,right);
                strip(matrix,out,core.add(dir.scale(left)),core.add(dir.scale(left*0.5)),side,side,
                        0,0.12,0,0.88F,VIOLET,2,0,1);
            }
        }
        for(Flight f:active.values()) drawFlight(f,event,matrix,out,camera,right,up,partial,time);
        for(Flight f:fading) drawFlight(f,event,matrix,out,camera,right,up,partial,time);
        for(Burst b:bursts) {
            if(event.getFrustum().isVisible(new AABB(b.center,b.center).inflate(b.radius*2)))
                drawBurst(b,matrix,out,camera,right,up,(clock-b.start+partial)/MissilePath.LIMIT);
        }
        for(AnnihilationWave wave:waves) {
            drawAnnihilation(wave,event,matrix,out,camera,right,up,clock-wave.start+partial);
        }
        buffers.endBatch(layer);
    }

    private static void drawAnnihilation(AnnihilationWave wave, RenderLevelStageEvent event, PoseStack.Pose m,
                                         VertexConsumer out,Vec3 camera,Vec3 right,Vec3 up,float age) {
        float alpha=wave.alpha(age);
        if(alpha<=0) return;
        double front=wave.front(age);
        double span=Math.min(wave.power,front*2*Math.PI/AnnihilationWave.SECTORS);
        Vec3 origin=wave.center.subtract(camera);
        float progress=Math.min(1,age/AnnihilationWave.TRAVEL);
        for(var shard:wave.shards) {
            Vec3 delta=wave.tip(shard,age);
            Vec3 worldPoint=wave.center.add(delta);
            if(!event.getFrustum().isVisible(new AABB(worldPoint,worldPoint).inflate(wave.power*2))) continue;
            Vec3 end=origin.add(delta);
            double half=span*shard.length()*0.5;
            double height=shard.lift()*progress*0.5;
            Vec3 edge=shard.tangent().scale(half).add(0,height*0.12,0);
            Vec3 side=MissilePath.side(edge.normalize(),end,up);
            double width=half*(1-progress*0.55);
            // 独立破片而非闭合圆环。侧视也能读出波峰，灰烬随前沿衰减而下落。
            float energy=alpha*(1-progress*0.55F);
            strip(m,out,end.subtract(edge),end.add(edge),side,side,width,width*0.35,
                    energy,energy,VIOLET,2,0,1);
            if(shard.offset()<0.5) {
                Vec3 tail=end.subtract(shard.radial().scale(Math.min(front,wave.power)*shard.length())).add(0,-height,0);
                Vec3 axis=MissilePath.side(end.subtract(tail).normalize(),end,right);
                strip(m,out,tail,end,axis,axis,0,width*0.35,0,energy,PALE,2,0,1);
            }
            double size=shard.length()*0.5;
            sprite(m,out,end,right,up,size,size,INK,alpha,5);
            sprite(m,out,end.add(0,size*0.5,0),right,up,size,size*0.35,PALE,energy,5);
        }
    }

    private static void drawFlight(Flight f, RenderLevelStageEvent event, PoseStack.Pose matrix, VertexConsumer out,
                                   Vec3 camera, Vec3 right, Vec3 up, float partial,float time) {
        MissilePath history=f.track;
        if(history.size()<2) return;
        float fade=history.fade(clock,partial);
        if(fade<=0) return;
        Vec3 head=history.head();
        if(!event.getFrustum().isVisible(new AABB(head,head).inflate(4*history.size()))) return;
        // 无名束跟踪距离 4 区块，后半程降低曲线细分、略去远处细丝。
        boolean near=camera.distanceToSqr(head)<32*32;
        int n=history.interpolate(path,camera,partial,near?STEPS:1,fade);
        if(n<2) return;
        double width=f.bolt || f.strong?0.5:0.3;
        Vec3 prev=null,oldSide=null,oldThread=null;
        double oldWidth=0;
        float oldAlpha=0,oldV=0;
        for(int i=0;i<n;i++) {
            Vec3 p=path[i];
            Vec3 tangent=path[Math.min(i+1,n-1)].subtract(path[Math.max(0,i-1)]).normalize();
            Vec3 side=MissilePath.side(tangent,p,oldSide);
            float t=i/(float)(n-1), weight=(1-t)*fade;
            double w=width*weight;
            float alpha=fade*(1-t*t);
            float v=t-time*0.05F;
            Vec3 thread=null;
            if(!f.bolt && near) {
                double phase=2*Math.PI*(t+time*0.05);
                thread=side.scale(Math.sin(phase)).add(tangent.cross(side).scale(Math.cos(phase)))
                        .scale(width*Math.sin(Math.PI*t)*fade);
            }
            if(prev!=null) {
                // 横向纹理中合成外辉、白边、暗芯，避免透明面排序交换内外层。
                strip(matrix,out,prev,p,oldSide,side,oldWidth,w,oldAlpha,alpha,0xFFFFFF,f.bolt?1:0,oldV,v);
                if(thread!=null){
                    for(int sign=-1;sign<=1;sign+=2) {
                        strip(matrix,out,prev.add(oldThread.scale(sign)),p.add(thread.scale(sign)),oldSide,side,
                                oldWidth*0.12,w*0.12,oldAlpha,alpha,sign==1?PALE:VIOLET,2,oldV,v);
                    }
                }
            }
            prev=p; oldSide=side;oldThread=thread;oldWidth=w;oldAlpha=alpha;oldV=v;
        }
        if(!f.bolt && fade==1) {
            // 中心透明，保留原始头骨五官；强化弹仍有原来的护甲流光。
            sprite(matrix,out,path[0],right,up,width*2,width*2,VIOLET,0.88F,3);
        }
    }
    private static void drawBurst(Burst b,PoseStack.Pose m,VertexConsumer out,Vec3 camera,Vec3 right,Vec3 up,float t){
        if(t>=1) return;
        Vec3 origin=b.center.subtract(camera);
        float fade=1-t, flash=Math.max(0,1-t/0.35F);
        double r=b.radius, expansion=1-fade*fade*fade;
        // 不规则辐射碎片，暗色碎屑在亮芒之后落下。
        for(Vec3 ray:b.rays){
            Vec3 offset=ray.scale(r*expansion);
            Vec3 tip=origin.add(offset);
            Vec3 axis=MissilePath.side(ray,origin,right);
            if(t<0.5F) strip(m,out,origin.add(offset.scale(t*2)),tip,axis,axis,
                    0.12*r*fade,0,fade,0.5F*fade,PALE,2,0,1);
            double size=0.14*r*fade;
            tip=tip.add(0,-r*t*t,0);
            sprite(m,out,tip,right,up,size,size,INK,fade,5);
            sprite(m,out,tip.add(up.scale(size*0.5)),right,up,size,size*0.35,VIOLET,fade,5);
        }
        // 沿横向撕开的冲击前沿，不绘制圆环或符文。
        for(int sign=-1;sign<=1;sign+=2) {
            Vec3 front=origin.add(right.scale(sign*r*expansion));
            sprite(m,out,front,right,up,r*fade,r*0.12*fade,VIOLET,fade,4);
        }
        sprite(m,out,origin,right,up,r*fade,r*fade,VIOLET,fade,4);
        if(flash>0){
            sprite(m,out,origin,right,up,r*flash,r*flash,PALE,flash,4);
            sprite(m,out,origin,right,up,r*2*flash,r*0.12*flash,0xFFFFFF,flash,4);
        }
    }
    private static void strip(PoseStack.Pose m,VertexConsumer out,Vec3 a,Vec3 b,Vec3 u,Vec3 v,
                              double wa,double wb,float aa,float ab,int color,int tile,float va,float vb){
        float left=(tile+0.5F/64)/6, right=(tile+63.5F/64)/6;
        Vec3 da=u.scale(wa), db=v.scale(wb);
        vertex(m,out,a.subtract(da),left,va,color,aa);vertex(m,out,a.add(da),right,va,color,aa);
        vertex(m,out,b.add(db),right,vb,color,ab);vertex(m,out,b.subtract(db),left,vb,color,ab);
    }
    private static void sprite(PoseStack.Pose m,VertexConsumer out,Vec3 p,Vec3 right,Vec3 up,double x,double y,int color,float alpha,int tile){
        Vec3 dy=up.scale(y);
        strip(m,out,p.add(dy),p.subtract(dy),right,right,x,x,alpha,alpha,color,tile,0.5F/64,63.5F/64);
    }
    static void head(PoseStack pose,MultiBufferSource buffers,ResourceLocation texture,float r){
        var out=buffers.getBuffer(RenderType.entityTranslucentEmissive(texture,false));
        vertex(pose.last(),out,new Vec3(-r,-r,0),0,1,0xFFFFFF,1);
        vertex(pose.last(),out,new Vec3(-r,r,0),0,0,0xFFFFFF,1);
        vertex(pose.last(),out,new Vec3(r,r,0),1,0,0xFFFFFF,1);
        vertex(pose.last(),out,new Vec3(r,-r,0),1,1,0xFFFFFF,1);
    }
    private static void vertex(PoseStack.Pose m,VertexConsumer out,Vec3 v,float u,float w,int color,float alpha){
        out.vertex(m.pose(),(float)v.x,(float)v.y,(float)v.z).color(color>>16&255,color>>8&255,color&255,(int)(255*alpha))
                .uv(u,w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(m.normal(),0,1,0).endVertex();
    }
}
