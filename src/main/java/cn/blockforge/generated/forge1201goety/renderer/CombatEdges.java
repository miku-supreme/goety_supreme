package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import static cn.blockforge.generated.goetysupreme.renderer.ClientMissileEffects.*;

/** 以真实弹轴或近战朝向为局部坐标；沿用激光、飞镰和军刀自身的半径。 */
public final class CombatEdges {
    private CombatEdges() {}
    static final Vec3 X=new Vec3(1,0,0), Y=new Vec3(0,1,0), Z=new Vec3(0,0,1);
    /** 近战月牙：中段半径为 0.8R 至 1.2R，两端自然收尖。 */
    static void melee(PoseStack.Pose pose,VertexConsumer out,double radius,double angle,int body,int rim,float opacity){
        crescent(pose,out,radius,angle,body,rim,opacity,false,1);
    }
    static void crescent(PoseStack.Pose pose,VertexConsumer out,double radius,double angle,int body,int rim,float opacity,boolean pixel,double hand){
        Vec3 previous=null,oldRadial=null;
        double lastWidth=0;
        for(int i=0;i<=32;i++){
            double t=i/32.0,a=angle+(pixel?2*Math.acos(0.5):1.8)*(t-0.5);
            Vec3 radial=new Vec3(Math.sin(a),0,Math.cos(a));
            Vec3 center=radial.scale(radius).add(0,hand*0.8*(t-0.5),0);
            if(pixel)center=new Vec3(Math.round(center.x*16)/16D,Math.round(center.y*16)/16D,Math.round(center.z*16)/16D);
            double width=i==32?0:radius*0.2*Math.sin(Math.PI*t);
            if(previous!=null){
                // 使用图集白点，填充区不再采到中空纹理。仅内侧尾缘渐隐。
                Vec3 l=previous.subtract(oldRadial.scale(lastWidth)),r=center.subtract(radial.scale(width));
                Vec3 l1=previous.subtract(oldRadial.scale(lastWidth*0.5)),r1=center.subtract(radial.scale(width*0.5));
                Vec3 l2=previous.add(oldRadial.scale(lastWidth*0.5)),r2=center.add(radial.scale(width*0.5));
                band(pose,out,l,r,l1,r1,body,body,0,opacity);
                band(pose,out,l1,r1,l2,r2,body,body,opacity,opacity);
                band(pose,out,l2,r2,previous.add(oldRadial.scale(lastWidth)),center.add(radial.scale(width)),rim,body,opacity,opacity);
                strip(pose,out,l2,r2,Y,Y,lastWidth*0.35,width*0.35,opacity,opacity,rim,2,0,1);
            }
            previous=center;oldRadial=radial;lastWidth=width;
        }
    }
    static void band(PoseStack.Pose pose,VertexConsumer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,
                             int inner,int outer,float alpha,float beta){
        vertex(pose,out,a,0.75F,0.5F,inner,alpha);vertex(pose,out,c,0.75F,0.5F,outer,beta);
        vertex(pose,out,d,0.75F,0.5F,outer,beta);vertex(pose,out,b,0.75F,0.5F,inner,alpha);
    }
    public static void arc(PoseStack.Pose m,VertexConsumer out,Vec3 base,double radius,double angle,
                           double sweep,double slope,int body,int rim,float opacity) {
        Vec3 last=null, normal=null;
        double before=0;
        for(int i=0;i<=32;i++) {
            double t=i/32.0, a=angle+sweep*(t-0.5);
            Vec3 radial=new Vec3(Math.sin(a),0,Math.cos(a));
            double k=Math.sin(Math.PI*t);
            Vec3 current=base.add(radial.scale(radius)).add(0,slope*(t-0.5),0);
            if(last!=null) {
                double w=radius*0.2;
                strip(m,out,last,current,normal,radial,before*w,k*w,opacity,opacity,body,2,0,1);
                strip(m,out,last,current,Y,Y,before*w*0.35,k*w*0.35,opacity,opacity,rim,2,0,1);
                strip(m,out,last.add(normal.scale(before*w*0.5)),current.add(radial.scale(k*w*0.5)),normal,radial,
                        before*w*0.15,k*w*0.15,opacity,opacity,rim,2,0,1);
            }
            last=current; normal=radial; before=k;
        }
    }
    static void laser(PoseStack pose,MultiBufferSource buffers,double length,float age,boolean green,boolean hit) {
        laser(pose,buffers,length,age,green,hit,false);
    }
    static void laser(PoseStack pose,MultiBufferSource buffers,double length,float age,boolean green,boolean hit,boolean cone) {
        var m=pose.last();var out=effects(buffers);
        int light=green?0xCFFF85:0xCAAFFF, mid=green?0x8AFA36:0x8655FF;
        float phase=age*0.30F;
        double muzzle=cone?0.11:0.68;
        sprite(m,out,Vec3.ZERO,X,Y,muzzle,muzzle,light,0.9F,4);
        if(hit) {
            Vec3 end=Z.scale(Math.max(0,length-0.05));
            sprite(m,out,end,X,Y,0.68,0.68,light,0.95F,4);
            for(int i=0;i<6;i++) {
                double a=phase+i*Math.PI/3;
                Vec3 axis=X.scale(Math.cos(a)).add(Y.scale(Math.sin(a)));
                Vec3 tip=end.add(axis.scale(0.44+0.24*Math.sin(phase+i))).subtract(Z.scale(Math.min(length,0.44)));
                strip(m,out,end,tip,Z,Z,0.11,0,0.9F,0,mid,2,0,1);
            }
        }
        for(double z=(age*ClientCorruptedLaserParticles.VOID_SHOCK_FORWARD)%4;z<length;z+=4) {
            if(cone && z<BeamSockets.NECK)continue;
            double factor=cone?BeamSockets.spread(z,length,green):1;
            double pulse=(0.34+0.12*Math.sin(phase+z))*factor;
            Vec3 cap=Z.scale(z), tail=Z.scale(Math.max(0,z-1.6));
            for(int j=0;j<2;j++) {
                double theta=phase+z*1.05+j*Math.PI;
                Vec3 axis=X.scale(Math.cos(theta)).add(Y.scale(Math.sin(theta)));
                Vec3 side=axis.cross(Z);
                strip(m,out,tail.add(axis.scale(0.2*factor)),cap.add(axis.scale(pulse)),side,side,0,0.16*factor,0,0.9F,light,2,0,1);
            }
        }
        for(Vec3 axis:new Vec3[]{X,Y}) {
            for(double z=0;z<length;) {
                double end=cone && z==0?Math.min(length,BeamSockets.NECK):length;
                double a=cone?BeamSockets.spread(z,length,green):1,b=cone?BeamSockets.spread(end,length,green):1;
                strip(m,out,Z.scale(z),Z.scale(end),axis,axis,0.2*a,0.2*b,0.8F,0.8F,light,2,0,1);
                if(green) strip(m,out,Z.scale(z),Z.scale(end),axis,axis,0.11*a,0.11*b,0.9F,0.9F,0x081608,2,0,1);
                z=end;
            }
        }
    }
    public static void thunder(PoseStack pose,MultiBufferSource buffers,float age){
        var m=pose.last();var out=effects(buffers);
        for(int i=0;i<6;i++) {
            double phase=age*0.30+i*Math.PI/3;
            Vec3 dir=new Vec3(Math.sin(phase),Math.cos(phase*2),Math.cos(phase)).normalize();
            Vec3 side=MissilePath.side(dir,Y,null);
            Vec3 old=Vec3.ZERO;
            for(int j=1;j<=6;j++) {
                double f=j/6.0;
                Vec3 next=dir.scale(f*0.8).add(side.scale(0.12*Math.sin(i+14*j+Math.floor(age)*2)*Math.sin(Math.PI*f)));
                strip(m,out,old,next,side,side,0.035,0.035,(float)(1-f*.8),(float)(1-f),0xB7FFF6,2,0,1);
                old=next;
            }
        }
        sprite(m,out,Vec3.ZERO,X,Y,0.44,0.44,0x6AB9AE,0.9F,4);
        sprite(m,out,Vec3.ZERO,Z,Y,0.44,0.44,0xDFFFFF,0.9F,4);
    }
}
