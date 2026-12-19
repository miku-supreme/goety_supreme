package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.Scorchback;
import cn.blockforge.generated.goetysupreme.model.ScorchbackModel;
import cn.blockforge.generated.goetysupreme.util.ScorchbackAnimator;
import cn.blockforge.generated.goetysupreme.util.ScorchbackCombatMath;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** 与前缘预览相同：保留吻部中线扫过的尾段，另补中线到挥动侧前缘的一段。 */
final class ScorchbackSweepBands {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID,"textures/entity/scorchback/sweep_velocity.png");
    private static final int FIRST=ScorchbackCombatMath.COMBO_HIT_1, SECOND=ScorchbackCombatMath.COMBO_HIT_2;
    private static final int START=FIRST-3, END=SECOND+5, RATE=4, FRAMES=END-START;
    private static final double HALF_HEAD=0.875, LENGTH=3.2, OUTWARD=0.35;
    private static final String[] CHAIN={"root","hip","body","neck","head"};
    private static GolemClip cachedClip;
    private static Mouth[] poses;
    private ScorchbackSweepBands() {}

    record Mouth(Vec3 center,Vec3 side) {}
    private record Section(Vec3 center,Vec3 half,float u) {}

    // 独立烘焙的采样模型，不改变正在渲染的实体。资源重载更换 clip 时同步重建。
    static Mouth[] bake(GolemClip clip){
        var model=new ScorchbackModel(ScorchbackModel.createBodyLayer().bakeRoot());
        Mouth[] table=new Mouth[(END-START)*RATE+2];
        for(int i=0;i<table.length;i++){
            var pose=new PoseStack();
            pose.mulPose(Axis.YP.rotationDegrees(180));
            pose.scale(-1,-1,1);
            pose.translate(0,-1.501,0);
            model.root().getAllParts().forEach(part->part.resetPose());
            clip.apply(model::part,START+i/(float)RATE);
            for(String bone:CHAIN)model.part(bone).translateAndRotate(pose);
            var matrix=pose.last().pose();
            table[i]=new Mouth(new Vec3(matrix.transformPosition(new Vector3f(0,0,-2.125F))),
                    new Vec3(matrix.transformDirection(new Vector3f((float)HALF_HEAD,0,0))));
        }
        return table;
    }

    private static Mouth at(Mouth[] table,double tick){
        double index=Math.max(0,Math.min(table.length-1,(tick-START)*RATE));
        int i=(int)index;
        if(index==i)return table[i];
        Mouth a=table[i],b=table[i+1];
        return new Mouth(a.center.lerp(b.center,index-i),a.side.lerp(b.side,index-i));
    }

    static void render(PoseStack.Pose pose,MultiBufferSource buffers,Scorchback beast,float partial){
        float tick=ScorchbackAnimator.comboTime(beast);
        int hit=tick<SECOND-2?FIRST:SECOND;
        if(tick<=hit-2 || tick>=hit+5)return;
        GolemClip clip=ScorchbackAnimator.comboClip();
        if(clip==null)return;
        if(cachedClip!=clip){poses=bake(clip);cachedClip=clip;}
        Vec3 view=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(beast.getPosition(partial));
        draw(pose,buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE,false)),poses,tick,hit,
                beast.getActionYaw(),beast.isBaby()?0.5:1,view.normalize());
    }

    private static Vec3 tangent(Mouth[] table,double tick){
        return at(table,tick+1.0/RATE).center.subtract(at(table,tick-1.0/RATE).center);
    }
    private static Vec3 raised(Vec3 center){
        return center.add(center.multiply(1,0,1).normalize().scale(OUTWARD));
    }
    private static Vec3 rotate(Vec3 p,float yaw){
        return ScorchbackCombatMath.localToWorld(p,Vec3.ZERO,yaw,1);
    }
    private static Vec3 across(Mouth[] table,double tick,float yaw,Vec3 view,Vec3 prior){
        return MissilePath.side(rotate(tangent(table,tick),yaw).normalize(),view,prior);
    }
    private static Vec3 half(Vec3 side,double u,double fade){
        double width=(0.525+0.575*Math.abs(side.y))*Math.pow(Math.max(0,Math.sin(Math.PI*u)),0.55);
        return side.scale(width*fade);
    }
    static void draw(PoseStack.Pose pose,VertexConsumer out,Mouth[] table,float tick,int hit,float yaw,double scale,Vec3 view){
        double fade=Math.min(1,Math.min((tick-hit+2)/2.0,(hit+5-tick)/3.0));
        if(fade<=0)return;
        int frame=(int)(tick-START);
        Mouth mouth=at(table,tick);
        double sign=mouth.side.dot(tangent(table,hit))>=0?1:-1;
        Vec3 lead=rotate(mouth.side.scale(sign),yaw);
        Vec3 center=rotate(raised(mouth.center),yaw);
        Vec3 side=across(table,tick,yaw,view,null);
        if(hit==FIRST)side=side.reverse();
        double pad=HALF_HEAD/(LENGTH*fade+HALF_HEAD);
        Vec3 radius=half(side,pad,fade);
        Section prev=new Section(center.add(lead),Vec3.ZERO,0);
        for(int j=1;j<=8;j++){
            double s=j/8.0;
            Section next=new Section(center.add(lead.scale(1-s)),radius.scale(Math.sqrt(s)),(float)(pad*s));
            quad(pose,out,prev,next,frame,scale,(float)fade);
            prev=next;
        }
        double distance=0,tail=Math.max(hit-2,tick-5);
        Vec3 from=mouth.center;
        for(double t=tick;t>tail && distance<1;){
            t=Math.max(tail,t-1.0/RATE);
            Vec3 back=at(table,t).center;
            distance=Math.min(1,distance+from.distanceTo(back)/(LENGTH*fade));
            double u=pad+(1-pad)*distance;
            side=across(table,t,yaw,view,side);
            Section next=new Section(rotate(raised(back),yaw),half(side,u,fade),(float)u);
            quad(pose,out,prev,next,frame,scale,(float)fade);
            prev=next;from=back;
        }
    }
    private static void quad(PoseStack.Pose pose,VertexConsumer out,Section a,Section b,int frame,double scale,float alpha){
        float top=frame/(float)FRAMES,bottom=(frame+1F)/FRAMES;
        ClientMissileEffects.vertex(pose,out,a.center.subtract(a.half).scale(scale),a.u,top,0xFFFFFF,alpha);
        ClientMissileEffects.vertex(pose,out,a.center.add(a.half).scale(scale),a.u,bottom,0xFFFFFF,alpha);
        ClientMissileEffects.vertex(pose,out,b.center.add(b.half).scale(scale),b.u,bottom,0xFFFFFF,alpha);
        ClientMissileEffects.vertex(pose,out,b.center.subtract(b.half).scale(scale),b.u,top,0xFFFFFF,alpha);
    }
}
