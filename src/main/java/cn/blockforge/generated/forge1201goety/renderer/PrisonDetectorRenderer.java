package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.*;
import cn.blockforge.generated.goetysupreme.model.PrisonDetectorModel;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class PrisonDetectorRenderer extends MobRenderer<PrisonDetector,PrisonDetectorModel> {
    private static final ResourceLocation CIRCLE=texture("prison_detector_circle");
    private final net.minecraft.client.model.geom.ModelPart circle;
    private final java.util.Map<PrisonDetector,LaserScatter> particles=new java.util.WeakHashMap<>();
    private static ResourceLocation texture(String name){
        return ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,"textures/entity/"+name+".png");
    }
    private static final ResourceLocation RED=texture("prison_detector_red"), PINK=texture("prison_detector_pink"),
            RED_GLOW=texture("prison_detector_red_glow"), PINK_GLOW=texture("prison_detector_pink_glow"),
            BEAM=texture("green_smith_laser_beam");
    public PrisonDetectorRenderer(EntityRendererProvider.Context ctx){
        super(ctx,new PrisonDetectorModel(ctx.bakeLayer(PrisonDetectorModel.LAYER)),0);
        circle=ctx.bakeLayer(com.Polarice3.Goety.client.render.ModModelLayer.SUMMON_CIRCLE).getChild("summon");
        addLayer(new EntityEmissiveMaskLayer<>(this,e->e.pink()?PINK_GLOW:RED_GLOW));
    }
    @Override public ResourceLocation getTextureLocation(PrisonDetector e){return e.pink()?PINK:RED;}

    private void drawBirth(PrisonDetector e,float partial,PoseStack ps,MultiBufferSource buffers){
        if(e.birth()<0)return;
        float age=(e.level().getGameTime()-e.birth())+partial;
        int duration=cn.blockforge.generated.goetysupreme.util.ExtraSummonWindup.TICKS;
        if(age<0 || age>=duration)return;
        Vec3 local=e.circleCenter().subtract(e.getPosition(partial));
        int rgb=e.energyColor();
        // 复用 Goety 灵魂小阵原始底面与立边，按实体年龄反向旋转，避免渲染次数影响转速。
        circle.getChild("base").yRot=age/10F*0.5F;
        circle.getChild("sides").yRot=-circle.getChild("base").yRot;
        ps.pushPose();ps.translate(local.x,local.y,local.z);
        ps.scale(1.5F,1.5F,1.5F);ps.translate(0,1.6,0);ps.mulPose(Axis.ZP.rotationDegrees(180));
        circle.render(ps,buffers.getBuffer(RenderType.entityTranslucentEmissive(CIRCLE,false)),LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,(rgb>>16&255)/255F,(rgb>>8&255)/255F,(rgb&255)/255F,
                LaserEnvelope.closing(age-(duration-LaserEnvelope.OUT)));
        ps.popPose();
    }

    @Override public void render(PrisonDetector e,float yaw,float partial,PoseStack ps,MultiBufferSource buffers,int light){
        super.render(e,yaw,partial,ps,buffers,light);
        if(e.isInvisible())return;
        drawBirth(e,partial,ps,buffers);
        Vec3 from,ray;
        boolean aiming=e.lock()>=0;
        float power=1;
        if(aiming){
            if(!(e.level().getEntity(e.lock()) instanceof LivingEntity target) || !target.isAlive())return;
            from=e.getEyePosition(partial);
            Vec3 center=target.getPosition(partial).add(0,target.getBbHeight()*0.5,0);
            ray=e.trace(from,center).getLocation().subtract(from);
        }else{
            if(e.shot()<0)return;
            float elapsed=(e.level().getGameTime()-e.shot())+partial;
            if(elapsed<0 || elapsed>=PrisonDetector.INTERVAL)return;
            power=LaserEnvelope.opening(elapsed)*LaserEnvelope.closing(elapsed-LaserEnvelope.IN);
            from=e.shotOrigin();ray=e.ray();
        }
        double len=ray.length();
        if(len<=0)return;
        Vec3 offset=from.subtract(e.getPosition(partial));
        ps.pushPose();ps.translate(offset.x,offset.y,offset.z);
        ps.mulPose(Axis.YP.rotation((float)Math.atan2(ray.x,ray.z)));
        ps.mulPose(Axis.XP.rotation((float)-Math.atan2(ray.y,ray.horizontalDistance())));
        var out=buffers.getBuffer(RenderType.eyes(BEAM));
        float width=3F/16F;
        if(aiming)tube(ps.last(),out,len,1F/64F,e.energyColor(),1);
        else {
            tube(ps.last(),out,len,width*LaserEnvelope.outer(power),e.rimColor(),0.5F*power);
            tube(ps.last(),out,len,width*0.7F*power,e.energyColor(),0.8F*power);
            tube(ps.last(),out,len,width*0.34F*LaserEnvelope.core(power),0xFFFFFF,power);
        }
        ps.popPose();
        if(!aiming) {
            double time=e.level().getGameTime()+(double)partial;
            particles.computeIfAbsent(e,key->new LaserScatter(key.getUUID(),0xFFFFFF,key.energyColor()))
                    .draw(ps,buffers,e.getPosition(partial),from,ray.normalize(),len,e.impactNormal(),time,
                            e.shot(),power,time-e.shot()>=LaserEnvelope.IN);
        }
    }
    private static void tube(PoseStack.Pose pose,VertexConsumer out,double len,float width,int tint,float alpha){
        // 截取白底纹理中心，不让预瞄细线因边缘透明像素而断裂。
        for(int face=0;face<4;face++)for(int k=0;k<4;k++){
            int corner=(face+(k==1||k==2?1:0))%4;
            float z=k<2?0:(float)len;
            out.vertex(pose.pose(),corner==0||corner==3?-width:width,corner<2?-width:width,z)
                    .color(tint>>16&255,tint>>8&255,tint&255,(int)(255*alpha)).uv(0.5F,z/1.5F)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                    .normal(pose.normal(),0,0,1).endVertex();
        }
    }
}
