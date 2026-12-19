package cn.blockforge.generated.goetysupreme.renderer;

import com.Polarice3.Goety.client.render.visual.TrailRenderer;
import com.Polarice3.Goety.utils.TrailEffect;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.ScorchbackQuill;
import cn.blockforge.generated.goetysupreme.renderer.ScorchbackQuillRenderer;

@OnlyIn(Dist.CLIENT)
public class ScorchbackQuillRenderer extends EntityRenderer<ScorchbackQuill> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,
            "textures/entity/scorchback/rain_spike.png");
    private static final ResourceLocation TRAIL_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety", "textures/entity/projectiles/trail.png");

    public ScorchbackQuillRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(ScorchbackQuill entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        if(entity.isRemoved() || entity.getFuse()==0 || entity.expiredOnClient()) return;
        this.renderTrail(entity, partialTick, poseStack, buffer);
        poseStack.pushPose();
        float yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        float pitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
        if (entity.isEmbedded()) {
            float elapsed = ScorchbackQuill.FUSE_TICKS - entity.getFuse() + partialTick;
            float wobble = Math.max(0.0F, 5.0F - elapsed) * Mth.sin(elapsed * 2.8F);
            poseStack.mulPose(Axis.XP.rotationDegrees(wobble));
        }
        float scale=0.85F*0.65F*0.7F;
        poseStack.scale(scale,scale,scale);
        if(entity.isEmbedded()) poseStack.translate(0,0,-0.85);
        float age=ScorchbackQuill.FUSE_TICKS-entity.getFuse()+partialTick;
        float heat=entity.isEmbedded()?0.15F+0.65F*(0.5F+0.5F*Mth.sin(age*(0.35F+age*0.055F))):0.65F;
        drawSpike(poseStack.last(),buffer,heat);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    // 方截面像素刺，沿局部 +Z 逐阶收尖。外壳写深度，发光像素只覆盖岩缝。
    private static final ResourceLocation PIXELS=ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,
            "textures/entity/scorchback/quill_steps.png");
    private static void drawSpike(PoseStack.Pose pose, MultiBufferSource buffers,float heat) {
        var out=buffers.getBuffer(RenderType.entityCutoutNoCull(PIXELS));
        for(var step:STEPS) step.compile(pose,out,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,1,0.65F+heat*0.35F,1,1);
    }
    private static final java.util.List<net.minecraft.client.model.geom.ModelPart.Cube> STEPS=buildSpike();
    private static java.util.List<net.minecraft.client.model.geom.ModelPart.Cube> buildSpike(){
        var cubes=new java.util.ArrayList<net.minecraft.client.model.geom.ModelPart.Cube>();
        int[][] steps={{-14,4,4},{-10,6,6},{-4,5,5},{1,5,4},{6,5,3},{11,3,2},{14,2,1}};
        for(int[] s:steps){
            float half=s[2]*0.5F;
            cubes.add(new net.minecraft.client.model.geom.ModelPart.Cube(0,s[0]+14,-half,-half,s[0],s[2],s[2],s[1],
                    0,0,0,false,32,48,java.util.EnumSet.allOf(net.minecraft.core.Direction.class)));
        }
        return cubes;
    }

    private void renderTrail(ScorchbackQuill entity, float partialTick, PoseStack poses,
            MultiBufferSource buffer) {
        List<Vec3> history = entity.trailPositions();
        if (entity.isEmbedded() || history.size() < 2) {
            return;
        }
        Vec3 head = new Vec3(Mth.lerp(partialTick, entity.xo, entity.getX()),
                Mth.lerp(partialTick, entity.yo, entity.getY()),
                Mth.lerp(partialTick, entity.zo, entity.getZ()));
        TrailEffect trail = new TrailEffect(0.22F*0.65F*0.7F, 3.5F);
        for (Vec3 point : history) {
            trail.update(point);
        }
        trail.prepareRender(head, partialTick);
        poses.pushPose();
        poses.translate(-head.x, -head.y, -head.z);
        TrailRenderer.render(trail, buffer.getBuffer(RenderType.entityTranslucentEmissive(TRAIL_TEXTURE)),
                poses, TrailEffect.TrailOffsetFunction.FACE_CAMERA, false,
                1.0F, 0.24F, 0.055F, 0.95F, LightTexture.FULL_BRIGHT);
        poses.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(ScorchbackQuill entity) {
        return TEXTURE;
    }
}
