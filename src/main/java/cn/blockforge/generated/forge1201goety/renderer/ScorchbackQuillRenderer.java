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
        this.renderTrail(entity, partialTick, poseStack, buffer);
        poseStack.pushPose();
        float yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        float pitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
        if (entity.isEmbedded()) {
            float elapsed = ScorchbackQuill.FUSE_TICKS - entity.getFuse() + partialTick;
            float wobble = Math.max(0.0F, 5.0F - elapsed) * Mth.sin(elapsed * 2.8F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(wobble));
        }
        poseStack.scale(0.85F, 0.85F, 0.85F);
        if(entity.isEmbedded()) poseStack.translate(0,0,-0.85);
        float age=ScorchbackQuill.FUSE_TICKS-entity.getFuse()+partialTick;
        float heat=entity.isEmbedded()?0.15F+0.65F*(0.5F+0.5F*Mth.sin(age*(0.35F+age*0.055F))):0.65F;
        drawSpike(poseStack.last(),buffer,heat);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    // 原创棱锥：局部 +Z 指向速度，暗岩外壳包住炽热的纵向裂缝。
    private static void drawSpike(PoseStack.Pose pose, MultiBufferSource buffers,float heat) {
        var out=ClientMissileEffects.effects(buffers);
        for(int i=0;i<6;i++) {
            double a=i*Math.PI/3;
            Vec3 axis=new Vec3(Math.cos(a),Math.sin(a),0);
            Vec3 side=new Vec3(-Math.sin(a),Math.cos(a),0);
            Vec3 base=axis.scale(0.15).add(0,0,-0.35);
            Vec3 tip=new Vec3(0,0,1);
            int color=(i&1)==0?0x8F3520:0x431C22;
            ClientMissileEffects.strip(pose,out,base,tip,side,side,0.11,0,1,1,color,5,0.15F,0.85F);
            ClientMissileEffects.strip(pose,out,base,new Vec3(0,0,-0.85),side,side,0.11,0,1,1,0x321522,5,0.15F,0.85F);
            ClientMissileEffects.strip(pose,out,base.add(axis.scale(0.02)),tip,side,side,0.035,0,heat,1,0xFF8A00,2,0,1);
            if((i&1)==0) ClientMissileEffects.strip(pose,out,base,axis.scale(0.35).add(0,0,-0.68),side,side,
                    0.11,0,1,1,0xE0561B,5,0.15F,0.85F);
        }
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
        TrailEffect trail = new TrailEffect(0.22F, 3.5F);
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
