package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import cn.blockforge.generated.goetysupreme.entity.EntityEmissiveMaskLayer;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.PrisonGolem;
import cn.blockforge.generated.goetysupreme.model.PrisonGolemModel;
import cn.blockforge.generated.goetysupreme.renderer.PrisonGolemRenderer;

public final class PrisonGolemRenderer extends MobRenderer<PrisonGolem, PrisonGolemModel> {
    private static final ResourceLocation RED =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/prison_golem_red.png");
    private static final ResourceLocation PINK =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/prison_golem_pink.png");

    private static final ResourceLocation RED_GLOW =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/prison_golem_red_glow.png");
    private static final ResourceLocation PINK_GLOW =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/prison_golem_pink_glow.png");

    /** 彩蛋形态「pro prison golem」的贴图：红版 / 粉版（用户 2026-11-24 提供）。 */
    private static final ResourceLocation PRO_RED =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/prison_golem_pro_red.png");
    private static final ResourceLocation PRO_PINK =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/prison_golem_pro_pink.png");

    private static final double RISE_HEIGHT = 3.2D;
    private final net.minecraft.client.model.geom.ModelPart circle;

    public PrisonGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new PrisonGolemModel(context.bakeLayer(PrisonGolemModel.LAYER)), 0.7F);
        circle=context.bakeLayer(com.Polarice3.Goety.client.render.ModModelLayer.SUMMON_CIRCLE).getChild("summon");
        this.addLayer(new SummonProjectionLayer(this));
        // 彩蛋贴图保留了原贴图的全部发光点（104 个点一个没改），只是多盖了板甲，
        // 所以发光掩膜照用原来的那两张（用户 2026-11-24）。
        this.addLayer(new EntityEmissiveMaskLayer<>(this,
                entity -> entity.isPink() ? PINK_GLOW : RED_GLOW));
        this.addLayer(new DeploymentLayer());
    }

    private final class DeploymentLayer extends RenderLayer<PrisonGolem,PrisonGolemModel> {
        private final java.util.Map<PrisonGolem,Integer> last=new java.util.WeakHashMap<>();
        DeploymentLayer(){super(PrisonGolemRenderer.this);}
        @Override public void render(PoseStack ps, MultiBufferSource buffers,int light,PrisonGolem mob,
                float swing,float amount,float partial,float age,float yaw,float pitch){
            if(mob.prisonAction()<=0 || mob.isInvisible())return;
            float t=mob.actionAge(age);
            float glow=t<27?LaserEnvelope.smooth(t/27):LaserEnvelope.closing(t-27);
            if(glow>0)getParentModel().renderToBuffer(ps,buffers.getBuffer(RenderType.eyes(mob.isPink()?PINK_GLOW:RED_GLOW)),
                    net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,glow,glow,glow,glow);
            if(t>=27 || last.getOrDefault(mob,-1)==mob.tickCount || net.minecraft.client.Minecraft.getInstance().isPaused())return;
            last.put(mob,mob.tickCount);
            var model=getParentModel();
            ps.pushPose();model.root.translateAndRotate(ps);model.upperBody.translateAndRotate(ps);
            hand(ps,mob,model.rightArm,-2);hand(ps,mob,model.leftArm,2);
            ps.popPose();
        }
        private void hand(PoseStack ps, PrisonGolem mob,net.minecraft.client.model.geom.ModelPart arm,int x){
            // 手臂长 30 像素，按已混合的上身和双臂姿态取实际末端，避免镜头帧数影响粒子数。
            ps.pushPose();arm.translateAndRotate(ps);ps.translate(x/16D,27.5/16D,0);
            var matrix=ps.last().pose();
            var camera=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera();
            var point=new org.joml.Vector3f(-matrix.m30(),matrix.m31(),-matrix.m32());
            camera.rotation().transform(point);ps.popPose();
            var tip=camera.getPosition().add(point.x,point.y,point.z);
            if(tip.distanceToSqr(mob.position())>4*mob.getBbHeight()*mob.getBbHeight())return;
            var fx=new com.Polarice3.Goety.client.particles.GatherTrailParticleOption(
                    new com.Polarice3.Goety.utils.ColorUtil(mob.deploymentColor()),tip);
            mob.level().addParticle(fx,mob.getRandomX(1.5),mob.getRandomY(),mob.getRandomZ(1.5),0,0,0);
        }
    }

    @Override
    public void scale(PrisonGolem entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(PrisonGolem.SCALE, PrisonGolem.SCALE, PrisonGolem.SCALE);
        super.scale(entity, poseStack, partialTickTime);
    }

    @Override
    public void render(PrisonGolem entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        float rise = entity.summonProgress(partialTicks);
        if(entity.prisonAction()>0 && !entity.isInvisible()){
            float elapsed=PrisonGolem.DEPLOY_TICKS-entity.prisonAction()+partialTicks;
            for(int due=28;due<=PrisonGolem.DEPLOY_TICKS;due+=4){
                var point=entity.circleAt(due);
                if(point!=null)PrisonDetectorRenderer.drawBirth(circle,point.subtract(entity.getPosition(partialTicks)),
                        entity.deploymentColor(),elapsed+PrisonGolem.WINDUP-due,poseStack,buffer);
            }
        }
        if (rise < 1.0F) {
            poseStack.pushPose();
            poseStack.translate(0.0D, -(1.0D - rise) * RISE_HEIGHT, 0.0D);
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
            poseStack.popPose();
        } else {
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(PrisonGolem entity) {
        // 名字叫「pro prison golem」时换彩蛋皮肤，颜色跟着当前红/粉走（用户 2026-11-24）。
        if (PrisonGolemModel.isProForm(entity)) {
            return entity.isPink() ? PRO_PINK : PRO_RED;
        }
        return entity.isPink() ? PINK : RED;
    }

    private final class SummonProjectionLayer extends RenderLayer<PrisonGolem, PrisonGolemModel> {
        private SummonProjectionLayer(PrisonGolemRenderer renderer) {
            super(renderer);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                PrisonGolem entity, float limbSwing, float limbSwingAmount, float partialTick,
                float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) {
            return;
        }
        float rise = entity.summonProgress(partialTick);
            if (rise >= 1.0F) {
                return;
            }
            float alpha = 0.1F + 0.8F * (1.0F - rise);
            VertexConsumer consumer = buffer.getBuffer(
                    RenderType.entityTranslucent(PrisonGolemRenderer.this.getTextureLocation(entity)));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight,
                    OverlayTexture.NO_OVERLAY, 0.35F, 0.8F, 1.0F, alpha);
        }
    }
}
