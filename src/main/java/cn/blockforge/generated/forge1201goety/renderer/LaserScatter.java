package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.SplittableRandom;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** 独立光束的像素星屑池。只在诞生时采样角度，脱离后不再跟着射线旋转。 */
final class LaserScatter {
    static final int MAX_LIFE=10;
    private static final int STAR=0, DIAMOND=1, PIXEL=2, HALO=3;
    private static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,"textures/particle/laser_motes.png");
    private static final RenderType LIGHT=RenderType.eyes(ATLAS);
    // 沿用旧火花密度上限和命中散射数量；容量按最长寿命预留，不向全局粒子引擎塞对象。
    private static final int LIMIT=16, SPLASH=3+2;
    private final Mote[] motes=new Mote[(LIMIT+SPLASH)*(MAX_LIFE+1)];
    private final SplittableRandom rng;
    private final int bright,mid;
    private int next;
    private long emitted=Long.MIN_VALUE;
    private Vec3 side;
    private boolean fullWidth;
    LaserScatter(UUID id,boolean green){
        this(id,green?0xCFFF85:0xCAAFFF,green?0x8AFA36:0x8655FF);
        fullWidth=green;
    }
    LaserScatter(UUID id,int bright,int mid){
        rng=new SplittableRandom(id.getMostSignificantBits()^id.getLeastSignificantBits());
        this.bright=bright;
        this.mid=mid;
    }
    private final class Mote {
        double born,life,along,cos,sin,speed,drift,size,x,y,z,dx,dy,dz;
        int sprite,color;
        boolean attached;
        void anchor(Vec3 start,Vec3 axis,Vec3 side,Vec3 up,double length,float strength){
            double at=along*length;
            double radius=0.34*BeamSockets.spread(at,length,fullWidth)*strength;
            double rx=side.x*cos+up.x*sin,ry=side.y*cos+up.y*sin,rz=side.z*cos+up.z*sin;
            x=start.x+axis.x*at+rx*radius;
            y=start.y+axis.y*at+ry*radius;
            z=start.z+axis.z*at+rz*radius;
            dx=rx*speed+axis.x*drift;dy=ry*speed+axis.y*drift;dz=rz*speed+axis.z*drift;
        }
    }
    private Mote spawn(double time){
        Mote m=motes[next];if(m==null)m=motes[next]=new Mote();next=(next+1)%motes.length;
        m.born=time;m.life=rng.nextInt(5,MAX_LIFE+1);
        double pick=rng.nextDouble();m.sprite=pick<0.2?STAR:pick<0.5?DIAMOND:PIXEL;
        m.size=switch(m.sprite){case STAR->0.18;case DIAMOND->0.105;default->0.055;};
        m.size*=0.8+rng.nextDouble()*0.4;
        m.color=m.sprite==STAR?0xFFFFFF:rng.nextBoolean()?bright:mid;
        return m;
    }
    private void emit(Vec3 start,Vec3 axis,Vec3 up,double len,Vec3 end,Vec3 face,long tick,float strength,boolean ending){
        int count=Math.min(LIMIT,Math.max(1,(int)Math.round(len/3)));
        if(ending)count=(int)(count*LaserEnvelope.outer(strength));
        for(int i=0;i<count;i++){
            Mote m=spawn(tick);m.attached=!ending;
            m.along=rng.nextDouble();double angle=rng.nextDouble()*Math.PI*2;
            m.cos=Math.cos(angle);m.sin=Math.sin(angle);
            m.speed=0.14*(0.5+rng.nextDouble());
            m.drift=Math.min(0.16*rng.nextDouble(),len*(1-m.along)/m.life);
            m.anchor(start,axis,side,up,len,strength);
        }
        if(face==null || ending || tick%2!=0)return;
        for(int i=0;i<SPLASH;i++){
            Mote m=spawn(tick);m.attached=false;
            m.x=end.x;m.y=end.y;m.z=end.z;
            double outward=0.14*(0.5+rng.nextDouble());
            m.dx=face.x==0?(rng.nextDouble()-0.5)*0.16:face.x*outward;
            m.dy=face.y==0?(rng.nextDouble()-0.5)*0.16:face.y*outward;
            m.dz=face.z==0?(rng.nextDouble()-0.5)*0.16:face.z*outward;
        }
    }
    void draw(PoseStack ps,MultiBufferSource buffers,Vec3 camera,Vec3 start,Vec3 axis,double length,
              Vec3 face,double time,double contact,float strength,boolean ending){
        // 平行运输上一帧的横轴，扫过垂直方向时不突然翻面。
        if(side!=null)side=side.subtract(axis.scale(side.dot(axis)));
        if(side==null || side.lengthSqr()<1.0E-6)side=axis.cross(Math.abs(axis.y)>0.9?CombatEdges.X:CombatEdges.Y);
        side=side.normalize();Vec3 up=side.cross(axis).normalize();
        Vec3 end=start.add(axis.scale(length));
        if(face!=null)end=end.add(face.scale(0.05));
        long now=(long)Math.floor(time);
        if(now>emitted && strength>0){
            // 低帧率补齐仍存活的批次；同刻多次渲染、暂停和光影额外通道不重复发射。
            long first=emitted==Long.MIN_VALUE?now:Math.max(emitted+1,now-MAX_LIFE+1);
            for(long tick=first;tick<=now;tick++)emit(start,axis,up,length,end,face,tick,strength,ending);
            emitted=now;
        }
        var view=Minecraft.getInstance().gameRenderer.getMainCamera();
        var batch=new Batch(ps.last(),buffers.getBuffer(LIGHT),camera,view.getLeftVector(),view.getUpVector());
        if(strength>0){
            batch.sprite(start.x,start.y,start.z,0.34*strength,bright,strength,HALO);
            if(face!=null){
                // 接触点仅保留贴近光束宽度的柔光，不能按首次接触次数放大白色星片。
                float glow=strength*LaserEnvelope.smooth((time-contact)/LaserEnvelope.IN);
                double size=0.34*BeamSockets.spread(length,length,fullWidth)*LaserEnvelope.core(glow);
                batch.sprite(end.x,end.y,end.z,size*2,mid,glow,HALO);
                batch.sprite(end.x,end.y,end.z,size,bright,glow,HALO);
            }
        }
        for(Mote m:motes){
            if(m==null)break;
            double age=time-m.born;
            if(age<0 || age>=m.life)continue;
            if(m.attached){
                if(age<1 && !ending)m.anchor(start,axis,side,up,length,strength);
                if(age>=1 || ending)m.attached=false;
            }
            double t=age/m.life,travel=age*(1-t*0.5);
            float fade=1-LaserEnvelope.smooth(t);
            batch.sprite(m.x+m.dx*travel,m.y+m.dy*travel,m.z+m.dz*travel,m.size*(1-t),m.color,fade,m.sprite);
        }
    }
    private record Batch(PoseStack.Pose pose,VertexConsumer out,Vec3 camera,Vector3f left,Vector3f up){
        void sprite(double x,double y,double z,double half,int color,float alpha,int tile){
            if(alpha<=0 || half<=0)return;
            float cx=(float)(x-camera.x),cy=(float)(y-camera.y),cz=(float)(z-camera.z);
            int red=(int)((color>>16&255)*alpha),green=(int)((color>>8&255)*alpha),blue=(int)((color&255)*alpha);
            for(int i=0;i<4;i++){
                float u=i==0||i==3?0:1,v=i<2?1:0;
                float sx=(float)((1-2*u)*half),sy=(float)((1-2*v)*half);
                out.vertex(pose.pose(),cx+left.x*sx+up.x*sy,cy+left.y*sx+up.y*sy,cz+left.z*sx+up.z*sy)
                        .color(red,green,blue,(int)(255*alpha)).uv((tile+u)/4,v)
                        .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                        .normal(pose.normal(),0,0,1).endVertex();
            }
        }
    }
}
