package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.api.RagingSkillHolder;
import cn.blockforge.generated.goetysupreme.entity.*;
import com.mojang.blaze3d.vertex.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 只观察实际冲刺状态；不接管原有动量穹顶。所有历史姿势按游戏刻采样。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID,value=Dist.CLIENT)
public final class AttackTrails {
    private AttackTrails() {}
    private static final Map<LivingEntity,Dash> running=new IdentityHashMap<>();
    private static final List<Dash> fading=new ArrayList<>();
    private static final List<Edge> blades=new ArrayList<>();
    private record SpinFrame(ReaperSpinRenderer renderer, org.joml.Matrix4f local, Vec3 position) {}
    private static final Map<ReaperSpinEntity,SpinFrame> spins=new IdentityHashMap<>();
    static void captureSpin(ClientLevel level,ReaperSpinEntity entity,ReaperSpinRenderer renderer,
                            org.joml.Matrix4f local,Vec3 position) {
        bind(level);
        spins.put(entity,new SpinFrame(renderer,local,position));
    }
    private record Petals(Vec3 point,float yaw,float pitch,int frame,float radius,float alpha,long born) {}
    private static final List<Petals> petals=new ArrayList<>();
    @SubscribeEvent public static void vanish(net.minecraftforge.event.entity.EntityLeaveLevelEvent event) {
        if(event.getLevel()==world && event.getEntity() instanceof SakuraSpiritSlashEntity slash && !slash.isInvisible()
                && slash.getRemovalReason()==Entity.RemovalReason.DISCARDED) {
            petals.add(new Petals(slash.position(),slash.getYRot(),slash.getXRot(),slash.tickCount,slash.getBbWidth()*0.5F,
                    slash.visualFade(1),clock));
        }
    }
    private record Sweep(Vec3 from,Vec3 end,boolean green,long born) {}
    private static final ArrayDeque<Sweep> sweeps=new ArrayDeque<>();
    private static final Set<WarlordHellfireSlash> slashes=Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Vec3[] samples=new Vec3[MissilePath.LIMIT*3];
    private static ClientLevel world;
    private static long clock;
    private record Edge(Vec3 point,float yaw,float pitch,float radius,long born,boolean reaper,float hand) {}
    private record Dash(MissilePath track,int color,float width) {}
    public static void shortDash(ClientLevel level,Vec3 from,Vec3 to,float width){
        bind(level);
        MissilePath path=new MissilePath(2*MissilePath.FADE);
        path.sample(from);path.sample(from.lerp(to,0.5));path.sample(to);path.stop(clock);
        fading.add(new Dash(path,0x57FFFF,width));
    }
    private static void bind(ClientLevel level) {
        if(world==level) return;
        SwingHistory.clear();spins.clear();running.clear();fading.clear();blades.clear();petals.clear();sweeps.clear();slashes.clear();world=level;clock=0;
    }
    @SubscribeEvent public static void leave(LevelEvent.Unload event){if(event.getLevel()==world) bind(null);}
    @SubscribeEvent public static void join(EntityJoinLevelEvent event){
        if(event.getLevel() instanceof ClientLevel level && event.getEntity() instanceof WarlordHellfireSlash s){bind(level);slashes.add(s);}
    }
    public static Particle sweep(SimpleParticleType type,ClientLevel level,double x,double y,double z,double yaw,double necroRadius,double hand){
        if(level!=Minecraft.getInstance().level)return null;
        // 兼容旧服务端的触发粒子；实际挥击只从本帧骨骼生成。
        return null;
    }
    private static int color(LivingEntity e) {
        if(e instanceof AbstractWitherServantBase w && w.isCharging())return w instanceof NamelessWither?0x65FF43:0x9B4DFF;
        if(e instanceof AbstractBulwarkGuard g && g.isCharging()){
            var id=net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
            return id!=null && id.getNamespace().equals("goety_storm") && id.getPath().equals("storm_vanguard")?0x8043AE:0xC14238;
        }
        if(e instanceof Scorchback s && s.isChargeDashing())return 0xFF8A00;
        if(e instanceof AbstractSoulReaper s && s.isDashVisible())return 0x57FFFF;
        if(e instanceof SoarWingServant s && s.getPhase()==SoarWingServant.Phase.DIVE)return 0x9E3838;
        if(e instanceof AbstractWitherWarlord w && w.getSkill()==AbstractWitherWarlord.SKILL_CHARGE)return 0xD02000;
        if(e instanceof RagingSkillHolder r && r.getRagingSkillId()==RagingSkillHolder.RAGING_SKILL_CHARGE
                && r.getRagingSkillTick()>=41 && r.getRagingSkillTick()<=87)return 0xFF2D00;
        return 0;
    }
    @SubscribeEvent public static void living(LivingEvent.LivingTickEvent event){
        var e=event.getEntity();
        if(!(e.level() instanceof ClientLevel level) || !e.isAlive() || e.isInvisible())return;
        int tint=color(e);
        if(tint==0)return;
        bind(level);
        running.computeIfAbsent(e,key->{
            var path=new MissilePath(2*MissilePath.FADE);
            path.sample(key.getPosition(0).add(0,key.getBbHeight()*0.5,0));
            return new Dash(path,tint,key.getBbWidth());
        });
    }
    static void beam(com.Polarice3.Goety.common.entities.projectiles.CorruptedBeam beam,Vec3 to,boolean green) {
        if(!(beam.level() instanceof ClientLevel level))return;
        bind(level);
        Vec3 from=BeamSockets.last(beam);
        if(beam.getViewVector(1).dot(beam.getViewVector(0))<1-1.0E-6)
            sweeps.addLast(new Sweep(from,to,green,clock));
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();bind(mc.level);
        if(world==null || mc.isPaused())return;
        clock++;
        while(!sweeps.isEmpty() && clock-sweeps.peekFirst().born>=MissilePath.FADE) sweeps.removeFirst();
        running.entrySet().removeIf(entry->{
            var e=entry.getKey();var d=entry.getValue();
            if(e.isRemoved() || !e.isAlive() || e.isInvisible() || color(e)==0){
                d.track.stop(clock);fading.add(d);return true;
            }
            d.track.sample(e.getBoundingBox().getCenter());return false;
        });
        fading.removeIf(d->d.track.fade(clock,0)<=0);
        slashes.removeIf(Entity::isRemoved);
        for(var s:slashes) if(!s.isInvisible())blades.add(new Edge(s.position(),s.getYRot(),-s.getXRot(),s.getRadius(),clock,false,0));
        blades.removeIf(e->clock-e.born>=MissilePath.FADE);
        petals.removeIf(e->clock-e.born>=MissilePath.FADE);
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY) spins.clear();
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES || world==null || world!=Minecraft.getInstance().level
                || running.isEmpty() && fading.isEmpty() && blades.isEmpty() && sweeps.isEmpty() && petals.isEmpty() && SwingHistory.empty() && spins.isEmpty())return;
        var ps=event.getPoseStack();var buffers=Minecraft.getInstance().renderBuffers().bufferSource();
        for(var p:petals){
            var at=p.point.subtract(event.getCamera().getPosition());float w=1-(clock-p.born+event.getPartialTick())/MissilePath.FADE;
            ps.pushPose();ps.translate(at.x,at.y,at.z);
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(p.yaw));ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees(180-p.pitch));
            SakuraSpiritSlashRenderer.residue(buffers,ps.last(),p.frame,p.radius*(0.8F+0.2F*w),w*p.alpha);
            ps.popPose();
        }
        var out=ClientMissileEffects.effects(buffers);var cam=event.getCamera().getPosition();float partial=event.getPartialTick();
        SwingHistory.draw(ps.last(),out,cam,partial);
        for (var entry:spins.entrySet()) {
            var entity=entry.getKey();
            if (entity.isRemoved() || entity.isInvisible() || entity.level()!=world) continue;
            var frame=entry.getValue();
            frame.renderer.drawEdges(ps.last(),out,frame.local,frame.position.subtract(cam),false);
        }
        for(var s:sweeps) {
            float weight=1-(clock-s.born+partial)/MissilePath.FADE;
            if(weight<=0 || !event.getFrustum().isVisible(new AABB(s.from,s.end).inflate(0.34)))continue;
            Vec3 a=s.from.subtract(cam),b=s.end.subtract(cam);
            Vec3 side=MissilePath.side(b.subtract(a).normalize(),a,CombatEdges.Y);
            ClientMissileEffects.strip(ps.last(),out,a,b,side,side,0.11*weight,0.34*weight,
                    0.15F*weight,0.35F*weight,s.green?0x83ED31:0x8655FF,2,0,1);
        }
        for(var edge:blades){
            float t=(clock-edge.born+partial)/MissilePath.FADE;
            if(t>=1 || !event.getFrustum().isVisible(new AABB(edge.point,edge.point).inflate(edge.radius*2)))continue;
            Vec3 at=edge.point.subtract(cam);ps.pushPose();ps.translate(at.x,at.y,at.z);
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(edge.yaw));ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees(edge.pitch));
            CombatEdges.arc(ps.last(),out,CombatEdges.Z.scale(-edge.radius*0.5),edge.radius,0,Math.PI,0,0x410416,0xE22018,(1-t)*0.15F);
            ps.popPose();
        }
        for(var dash:running.values()) drawDash(dash,ps.last(),out,cam,partial);
        for(var dash:fading) drawDash(dash,ps.last(),out,cam,partial);
        buffers.endBatch(ClientMissileEffects.layer());
        if (!spins.isEmpty()) {
            var layer=ReaperSpinRenderer.slashLayer();
            var slash=buffers.getBuffer(layer);
            for (var entry:spins.entrySet()) {
                var entity=entry.getKey();
                if (entity.isRemoved() || entity.isInvisible() || entity.level()!=world) continue;
                var frame=entry.getValue();
                frame.renderer.drawEdges(ps.last(),slash,frame.local,frame.position.subtract(cam),true);
            }
            buffers.endBatch(layer);
            spins.clear();
        }
    }
    private static void drawDash(Dash d,PoseStack.Pose pose,VertexConsumer out,Vec3 cam,float partial){
        float fade=d.track.fade(clock,partial);
        int n=d.track.interpolate(samples,cam,partial,1,fade);
        if(n<2)return;
        Vec3 previous=null;
        for(int i=1;i<n;i++) {
            Vec3 a=samples[i-1],b=samples[i];
            Vec3 side=MissilePath.side(b.subtract(a).normalize(),a,previous);
            if(previous==null)previous=side;
            float p=(i-1f)/(n-1),q=i/(float)(n-1);
            float start=fade*(1-p*p),end=fade*(1-q*q);
            ClientMissileEffects.strip(pose,out,a,b,previous,side,d.width*start,d.width*end,
                    start*0.65F,end*0.65F,d.color,2,0,1);
            previous=side;
        }
    }
}
