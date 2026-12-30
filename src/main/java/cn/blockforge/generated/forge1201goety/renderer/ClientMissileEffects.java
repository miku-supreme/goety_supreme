package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.block.AbominableSnowGolemSnowBlock;
import cn.blockforge.generated.goetysupreme.entity.EnhancedWitherSkull;
import cn.blockforge.generated.goetysupreme.entity.NamelessBeam;
import cn.blockforge.generated.goetysupreme.entity.ServantWitherSkull;
import cn.blockforge.generated.goetysupreme.entity.AbstractGreenSmith;
import cn.blockforge.generated.goetysupreme.network.ShotStyle;
import cn.blockforge.generated.goetysupreme.entity.NamelessWither;
import cn.blockforge.generated.goetysupreme.util.GraveSoulBoundEnhancements;
import com.Polarice3.Goety.common.entities.projectiles.NecroBolt;
import com.Polarice3.Goety.common.entities.projectiles.HauntedSkullProjectile;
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
    private static final Vec3[] path=new Vec3[MissilePath.ENHANCED_LIMIT*STEPS];
    private static ClientLevel world;
    private static long clock;

    private static final class Flight {
        final ArrayDeque<Echo> echoes=new ArrayDeque<>();
        final MissilePath track;
        final boolean bolt, strong, snow;
        boolean spirit, grave;
        int special;
        Entity arrow;
        Flight(Entity e) {
            bolt=e instanceof NecroBolt; strong=e instanceof EnhancedWitherSkull;
            snow=e instanceof AbominableSnowGolemSnowBlock;
            track=strong?new MissilePath(MissilePath.ENHANCED_LIMIT):snow?new MissilePath(MissilePath.FADE):new MissilePath();
        }
    }
    private record Echo(Vec3 pos,float yaw,float pitch,ResourceLocation texture) {}
    private static net.minecraft.client.model.SkullModel ghost;
    private static final float[] SIZES={0.85F,0.65F,0.45F,0.25F};
    private record Burst(Vec3 center,long start,float radius,Vec3[] rays,int style,Vec3 end,float initial) {
        Burst(Vec3 center,long start,float radius,Vec3[] rays,int style){this(center,start,radius,rays,style,center,0);}
    }
    public static void ram(ClientLevel level,Vec3 from,Vec3 to,float initial){
        bind(level);
        bursts.add(new Burst(from,clock,cn.blockforge.generated.goetysupreme.entity.NamelessShockwave.RADIUS,
                rays(level,16),5,to,initial));
    }
    public static void thunder(ClientLevel level,Vec3 center,float radius){
        bind(level);
        bursts.add(new Burst(center,clock,radius,rays(level,16),6));
    }

    private static void bind(ClientLevel level) {
        if (world==level) return;
        active.clear(); fading.clear(); bursts.clear(); waves.clear(); charging.clear(); ghost=null; clock=0; world=level;
    }
    @SubscribeEvent public static void unload(LevelEvent.Unload e) {
        if(e.getLevel()==world) bind(null);
    }
    @SubscribeEvent public static void join(EntityJoinLevelEvent event) {
        Entity e=event.getEntity();
        if (!(event.getLevel() instanceof ClientLevel level) || !(e instanceof NamelessBeam || e.getClass()==NecroBolt.class
                || e instanceof HauntedSkullProjectile || e instanceof ServantWitherSkull || e instanceof AbominableSnowGolemSnowBlock)) return;
        bind(level);
        active.put(e,new Flight(e));
    }
    public static void special(Entity entity,int style){
        if(!(entity.level() instanceof ClientLevel level) || level!=Minecraft.getInstance().level)return;
        bind(level);
        Flight flight=active.computeIfAbsent(entity,Flight::new);
        flight.special=style;
        if(style==5)flight.arrow=entity;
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
            if(flight.special==9)flight.grave=true;
            else if(flight.special!=8 && e instanceof ServantWitherSkull skull && !skull.isAstralSkull()) {
                if(!(skull.getOwner() instanceof NamelessWither) && !ShotStyle.is(e,3)) return false;
                flight.spirit=true;
                if(!flight.echoes.isEmpty() && flight.echoes.getFirst().pos.distanceToSqr(e.position())>=16) flight.echoes.clear();
                flight.echoes.addFirst(new Echo(e.position(),e.getYRot(),e.getXRot(),
                        Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(skull).getTextureLocation(skull)));
                while(flight.echoes.size()>SIZES.length+2) flight.echoes.removeLast();
            } else if(e instanceof HauntedSkullProjectile haunted) {
                if(!ShotStyle.is(e,2) && (!(haunted.getOwner() instanceof com.Polarice3.Goety.common.entities.ally.undead.GraveGolem golem)
                        || GraveSoulBoundEnhancements.stages(golem)==0)) return false;
                flight.grave=true;
            } else if(e.getClass()==NecroBolt.class && !ShotStyle.is(e,1) && !(((NecroBolt)e).getOwner() instanceof AbstractGreenSmith)) return false;
            if(e.isInvisible()) return true;
            flight.track.sample(flight.arrow==null?e.getBoundingBox().getCenter():arrowCenter(e,1));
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
            bursts.add(new Burst(center,clock,(float)power,rays,0));
            return null;
        }
        skullBurst(level,x,y,z,enhanced>0?2:1,(float)power);
        return null;
    }
    public static Particle snowImpact(SimpleParticleType type,ClientLevel level,double x,double y,double z,double nx,double ny,double nz) {
        if(level!=Minecraft.getInstance().level)return null;
        bind(level);
        Vec3 axis=new Vec3(nx,ny,nz).normalize();
        if(axis.lengthSqr()<1E-8)axis=CombatEdges.Y;
        Vec3 u=MissilePath.side(axis,CombatEdges.Y,null),v=axis.cross(u).normalize();
        Vec3[] rays=new Vec3[AbominableSnowGolemSnowBlock.SPLASH_SNOWFLAKE_COUNT];
        for(int i=0;i<rays.length;i++) {
            double theta=i*Math.PI*2/rays.length;
            Vec3 radial=u.scale(Math.cos(theta)).add(v.scale(Math.sin(theta)));
            rays[i]=radial.scale(0.82+level.random.nextDouble()*0.18).add(axis.scale(0.12+level.random.nextDouble()*0.24));
        }
        bursts.add(new Burst(new Vec3(x,y,z),clock,(float)AbominableSnowGolemSnowBlock.SPLASH_RADIUS,rays,4));
        return null;
    }
    public static void skullBurst(ClientLevel level,double x,double y,double z,int style,float power) {
        if(!(power>0) || !Float.isFinite(power))return;
        bind(level);
        boolean strong=style==2 || style==8;
        Vec3[] rays=rays(level,strong?32:16);
        finishBurst(level,x,y,z,style,power,rays);
    }
    private static Vec3[] rays(ClientLevel level,int count){
        Vec3[] rays=new Vec3[count];
        for(int i=0;i<rays.length;i++) {
            double phi=(i+level.random.nextDouble())*2*Math.PI/rays.length;
            double dy=level.random.nextDouble()*2-1, horizontal=Math.sqrt(1-dy*dy);
            rays[i]=new Vec3(horizontal*Math.cos(phi),dy,horizontal*Math.sin(phi)).scale(0.5+level.random.nextDouble()*0.5);
        }
        return rays;
    }
    private static void finishBurst(ClientLevel level,double x,double y,double z,int style,float power,Vec3[] rays){
        bursts.add(new Burst(new Vec3(x,y,z),clock,2*power,rays,style));
        if(style==3) for(Vec3 ray:rays) {
            Vec3 dir=new Vec3(ray.x,Math.abs(ray.y)+0.12,ray.z).normalize();
            Vec3 p=new Vec3(x,y,z).add(dir.scale(power));
            var soul=Minecraft.getInstance().particleEngine.createParticle(GeneratedMod.NAMELESS_SOUL.get(),
                    p.x,p.y,p.z,dir.x*0.05,dir.y*0.05,dir.z*0.05);
            if(soul!=null)soul.setColor(0.15F,0.50F,0.12F);
        }
    }

    @SubscribeEvent public static void render(RenderLevelStageEvent event) {
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES || world==null
                || world!=Minecraft.getInstance().level || active.isEmpty() && fading.isEmpty() && bursts.isEmpty() && waves.isEmpty() && charging.isEmpty()) return;
        var buffers=Minecraft.getInstance().renderBuffers().bufferSource();
        for(Flight f:active.values()) if(f.spirit) drawEchoes(event,buffers,f,false);
        for(Flight f:fading) if(f.spirit) drawEchoes(event,buffers,f,true);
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

    private static void drawEchoes(RenderLevelStageEvent event,MultiBufferSource.BufferSource buffers,Flight flight,boolean stopped) {
        if(ghost==null) ghost=new net.minecraft.client.model.SkullModel(Minecraft.getInstance().getEntityModels()
                .bakeLayer(net.minecraft.client.model.geom.ModelLayers.WITHER_SKULL));
        float partial=event.getPartialTick(), fade=flight.track.fade(clock,partial);
        float scale=cn.blockforge.generated.goetysupreme.config.NamelessWitherConfig.SKULL_SCALE.get().floatValue();
        PoseStack ps=event.getPoseStack();
        Echo newer=null;
        int index=0;
        for(Echo sample:flight.echoes){
            if(newer==null){newer=sample;continue;}
            if(index>0){
                Vec3 local=sample.pos.lerp(newer.pos,stopped?1:partial).subtract(event.getCamera().getPosition());
                float alpha=SIZES[index-1]*fade;
                float size=scale*alpha;
                ps.pushPose();
                ps.translate(local.x,local.y,local.z);
                ps.scale(-size,-size,size);
                ghost.setupAnim(0,Mth.rotLerp(partial,sample.yaw,newer.yaw),Mth.rotLerp(partial,sample.pitch,newer.pitch));
                RenderType rt=RenderType.entityTranslucentEmissive(sample.texture,false);
                ghost.renderToBuffer(ps,buffers.getBuffer(rt),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,0.35F,1,0.22F,alpha);
                ps.popPose();
                if(index==flight.echoes.size()-2) buffers.endBatch(rt);
            }
            newer=sample;index++;
        }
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

    // MutantArrowRenderer 首支箭的平移、YP/XP 旋转、缩放和模型根部 24 像素偏移。
    static Vec3 arrowCenter(Entity arrow,float partial){
        float yaw=Mth.lerp(partial,arrow.yRotO,arrow.getYRot())*Mth.DEG_TO_RAD;
        float pitch=Mth.lerp(partial,arrow.xRotO,arrow.getXRot())*Mth.DEG_TO_RAD;
        var pivot=new org.joml.Vector3f(0,24F/16*1.2F,0).rotateX(pitch).rotateY(yaw);
        return arrow.getPosition(partial).add(0,-2.35F,0.5).add(pivot.x,pivot.y,pivot.z);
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
        if(f.special==7 || f.special==8){
            Vec3 prior=null;
            int color=f.special==7?0:0xCFD3DE;
            double width=f.special==7?0.65:0.5;
            for(int i=1;i<n;i++){
                Vec3 a=path[i-1],b=path[i];
                var side=MissilePath.side(b.subtract(a).normalize(),a,prior);
                float start=fade*(1-(i-1F)/(n-1)),end=fade*(1-i/(float)(n-1));
                strip(matrix,out,a,b,prior==null?side:prior,side,width*start,width*end,start,end,color,2,0.5F,0.5F);
                prior=side;
            }
            return;
        }
        if(f.special!=0 && f.special!=9) {
            if(f.arrow!=null && !f.arrow.isRemoved())path[0]=arrowCenter(f.arrow,partial).subtract(camera);
            boolean ice=f.special==4;
            Vec3 prev=null;
            for(int i=1;i<n;i++) {
                Vec3 a=path[i-1],b=path[i];
                Vec3 side=MissilePath.side(b.subtract(a).normalize(),a,prev);
                if(prev==null)prev=side;
                float w=(1-i/(float)n)*fade;
                double half=(ice?0.5:0.11)*w;
                if(ice)strip(matrix,out,a,b,prev,side,half,half,w,w*0.8F,0x96DFFF,2,0,1);
                else soulStrip(matrix,out,a,b,prev,side,half,half,w);
                if(ice && near && i%STEPS==0){
                    Vec3 shard=b.add(side.scale(Math.sin(i*2.4)*0.5));
                    sprite(matrix,out,shard,right,up,half*0.25,half*0.5,0xDBFAFF,w,5);
                }
                prev=side;
            }
            return;
        }
        if(f.snow) {
            Vec3 oldSide=null;
            for(int i=1;i<n;i++) {
                Vec3 a=path[i-1],b=path[i];
                Vec3 side=MissilePath.side(b.subtract(a).normalize(),a,oldSide);
                if(oldSide==null)oldSide=side;
                float weight=(1-i/(float)n)*fade;
                for(int sign=-1;sign<=1;sign+=2) {
                    double drift=sign*(0.5+0.25*(1-weight));
                    strip(matrix,out,a.add(oldSide.scale(drift)),b.add(side.scale(drift)),oldSide,side,
                            0.25*weight,0.25*weight,weight*0.65F,weight*0.5F,0xD6F6FF,2,0,1);
                }
                if(i%STEPS==0)sprite(matrix,out,b,right,up,0.5,0.5,0xEFFFFF,weight*0.5F,4);
                oldSide=side;
            }
            return;
        }
        if(f.spirit || f.grave) {
            int tint=f.special==9?0x36DC0B:f.spirit?0x65FF43:0x57FFFF;
            for(int i=0;i<n;i+=near?STEPS:1) {
                float age=i/(float)n;
                double size=(1-age)*fade*0.35;
                Vec3 pos=path[i].add(0,age*0.5,0);
                sprite(matrix,out,pos,right,up,size,size,INK,fade*(1-age),4);
                sprite(matrix,out,pos,right,up,size,size*2,tint,fade*(1-age),3);
                if(i>0 && f.grave)strip(matrix,out,path[Math.max(0,i-STEPS)],pos,right,right,size,0,fade,0,tint,2,0,1);
            }
            return;
        }
        double width=f.bolt?0.65:f.strong?0.5:0.3;
        Vec3 prev=null,oldSide=null,oldThread=null,oldArc=null;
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
            if(f.strong && thread!=null) {
                Vec3 arc=tangent.cross(thread).scale(1+0.5*Math.sin(i*16+Math.floor(time)*3));
                if(oldArc!=null) for(int sign=-1;sign<=1;sign+=2) {
                    strip(matrix,out,prev.add(oldArc.scale(sign)),p.add(arc.scale(sign)),oldSide,side,
                            oldWidth*0.15,w*0.15,oldAlpha,alpha,0xFFFFFF,2,oldV,v);
                }
                oldArc=arc;
            }
            prev=p; oldSide=side;oldThread=thread;oldWidth=w;oldAlpha=alpha;oldV=v;
        }
        if(!f.bolt && fade==1) {
            // 中心透明，保留原始头骨五官；强化弹仍有原来的护甲流光。
            sprite(matrix,out,path[0],right,up,width*2,width*2,VIOLET,0.88F,3);
            if(f.strong) sprite(matrix,out,path[0],right,up,width*1.5,width*1.5,PALE,0.9F,3);
        }
    }
    private static void drawBurst(Burst b,PoseStack.Pose m,VertexConsumer out,Vec3 camera,Vec3 right,Vec3 up,float t){
        if(t>=1) return;
        Vec3 origin=b.center.subtract(camera);
        float fade=1-t, flash=Math.max(0,1-t/0.35F);
        double r=b.radius, expansion=1-fade*fade*fade;
        boolean large=b.style==0 || b.style==6;
        int shell=b.style==6?0x6AB9AE:VIOLET,core=b.style==6?0xB7FFF6:PALE;
        if(b.style==4) {
            if(flash>0)sprite(m,out,origin,right,up,r*flash,r*flash,0xF0FBFF,flash,4);
            for(Vec3 ray:b.rays) {
                Vec3 delta=ray.scale(r*expansion);
                Vec3 tip=origin.add(delta.x,Mth.clamp(delta.y-0.5*t*t,-AbominableSnowGolemSnowBlock.SPLASH_HEIGHT,AbominableSnowGolemSnowBlock.SPLASH_HEIGHT),delta.z);
                double size=r*0.18*fade;
                sprite(m,out,tip,right,up,size,size,0xC4E9FF,fade,4);
                sprite(m,out,tip,right,up,size*0.25,size*0.25,0xFFFFFF,fade,5);
            }
            return;
        }
        if(b.style==5){
            origin=b.center.lerp(b.end,expansion).subtract(camera);
            BlastCore.render(m,out,origin,r,t,b.style,b.initial);
            r=b.initial+(r-b.initial)*expansion;
            expansion=1;
        } else BlastCore.render(m,out,origin,r,t,b.style);
        if(b.style==7 || b.style==8){
            int color=b.style==7?0:0xCFD3DE;
            for(var ray:b.rays){
                var tip=origin.add(ray.scale(r*expansion));
                var side=MissilePath.side(ray,origin,right);
                strip(m,out,origin.lerp(tip,t),tip,side,side,r*0.12*fade,0,fade,0,color,2,0,1);
                sprite(m,out,tip,right,up,r*0.07*fade,r*0.07*fade,color,fade,5);
            }
            return;
        }
        if(b.style==3 || b.style==5) {
            sprite(m,out,origin,right,up,r*fade,r*fade,0x65FF43,fade,4);
            if(flash>0) sprite(m,out,origin,right,up,r*flash,r*flash,0xE4FFD9,flash,4);
            for(Vec3 ray:b.rays) {
                double s=r*0.14*fade;
                Vec3 tip=origin.add(new Vec3(ray.x,Math.abs(ray.y)+t,ray.z).normalize().scale((r-Math.sqrt(5)*s)*expansion));
                sprite(m,out,tip,right,up,s,s*2,0x39DA35,fade,3);
            }
            return;
        }
        if(b.style==2) {
            for(Vec3 ray:b.rays) {
                Vec3 radial=ray.multiply(1,0,1).normalize();
                Vec3 front=origin.add(radial.add(0,ray.y*0.12,0).normalize().scale(r*expansion*0.85));
                Vec3 edge=new Vec3(radial.z,0,-radial.x).scale(r*0.12);
                strip(m,out,front.subtract(edge),front.add(edge),up,up,r*0.12*fade,0,fade,0,PALE,2,0,1);
            }
        }
        // 不规则辐射碎片，暗色碎屑在亮芒之后落下。
        for(Vec3 ray:b.rays){
            Vec3 offset=ray.scale(r*expansion);
            Vec3 tip=origin.add(offset);
            Vec3 axis=MissilePath.side(ray,origin,right);
            if(t<0.5F) strip(m,out,origin.add(offset.scale(t*2)),tip,axis,axis,
                    0.12*r*fade,0,fade,0.5F*fade,core,2,0,1);
            double size=(large?0.14:0.07)*r*fade;
            Vec3 fall=offset.add(0,-r*t*t,0);
            if(!large && fall.length()>r-2*size) fall=fall.normalize().scale(r-2*size);
            tip=origin.add(fall);
            sprite(m,out,tip,right,up,size,size,INK,fade,5);
            sprite(m,out,tip.add(up.scale(size*0.5)),right,up,size,size*0.35,shell,fade,5);
        }
        // 沿横向撕开的冲击前沿，不绘制圆环或符文。
        for(int sign=-1;sign<=1;sign+=2) {
            Vec3 front=origin.add(right.scale(sign*r*expansion));
            double span=large?r*fade:r*(1-expansion);
            sprite(m,out,front,right,up,span,span*0.12,shell,fade,4);
        }
        sprite(m,out,origin,right,up,r*fade,r*fade,shell,fade,4);
        if(flash>0){
            sprite(m,out,origin,right,up,r*flash,r*flash,core,flash,4);
            sprite(m,out,origin,right,up,r*(large?2:1)*flash,r*0.12*flash,0xFFFFFF,flash,4);
        }
    }
    static void soulStrip(PoseStack.Pose m,VertexConsumer out,Vec3 a,Vec3 b,Vec3 u,Vec3 v,double wa,double wb,float strength){
        strip(m,out,a,b,u,v,wa,wb,strength,strength*0.8F,0x57FFFF,2,0,1);
    }
    static void strip(PoseStack.Pose m,VertexConsumer out,Vec3 a,Vec3 b,Vec3 u,Vec3 v,
                              double wa,double wb,float aa,float ab,int color,int tile,float va,float vb){
        float left=(tile+0.5F/64)/6, right=(tile+63.5F/64)/6;
        Vec3 da=u.scale(wa), db=v.scale(wb);
        vertex(m,out,a.subtract(da),left,va,color,aa);vertex(m,out,a.add(da),right,va,color,aa);
        vertex(m,out,b.add(db),right,vb,color,ab);vertex(m,out,b.subtract(db),left,vb,color,ab);
    }
    static RenderType layer(){return RenderType.entityTranslucentEmissive(ATLAS,false);}
    static VertexConsumer effects(MultiBufferSource buffers) {return buffers.getBuffer(layer());}
    static void sprite(PoseStack.Pose m,VertexConsumer out,Vec3 p,Vec3 right,Vec3 up,double x,double y,int color,float alpha,int tile){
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
    static void vertex(PoseStack.Pose m,VertexConsumer out,Vec3 v,float u,float w,int color,float alpha){
        out.vertex(m.pose(),(float)v.x,(float)v.y,(float)v.z).color(color>>16&255,color>>8&255,color&255,(int)(255*alpha))
                .uv(u,w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(m.normal(),0,1,0).endVertex();
    }
}
