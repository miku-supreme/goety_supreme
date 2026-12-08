package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.entity.HauntSoulBolt;
import cn.blockforge.generated.goetysupreme.model.HauntSoulBoltModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class HauntSoulBoltRenderer extends EntityRenderer<HauntSoulBolt> {
    private static final ResourceLocation TRAIL = ResourceLocation.fromNamespaceAndPath(
            "goety", "textures/entity/projectiles/trail.png");
    private final HauntSoulBoltModel model;

    public HauntSoulBoltRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new HauntSoulBoltModel(context.bakeLayer(HauntSoulBoltModel.LAYER));
    }

    @Override
    protected int getBlockLightLevel(HauntSoulBolt entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void render(HauntSoulBolt entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight) {
        poseStack.pushPose();
        poseStack.scale(-0.625F, -0.625F, 0.625F);
        float yaw = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
        float pitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        VertexConsumer vertex = buffers.getBuffer(RenderType.eyes(entity.getResourceLocation()));
        this.model.setupAnim(entity, 0.0F, 0.0F, 0.0F, yaw, pitch);
        this.model.renderToBuffer(poseStack, vertex, 15728640, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 0.5F);
        poseStack.popPose();
        if (entity.hasTrail()) {
            double x = Mth.lerp(partialTicks, entity.xOld, entity.getX());
            double y = Mth.lerp(partialTicks, entity.yOld, entity.getY());
            double z = Mth.lerp(partialTicks, entity.zOld, entity.getZ());
            poseStack.pushPose();
            poseStack.translate(-x, -y, -z);
            renderTrail(entity, partialTicks, poseStack, buffers, packedLight);
            poseStack.popPose();
        }
        super.render(entity, entityYaw, partialTicks, poseStack, buffers, packedLight);
    }

    private void renderTrail(HauntSoulBolt entity, float partialTicks, PoseStack poseStack,
                             MultiBufferSource buffers, int packedLight) {
        Vec3 top = new Vec3(0.0D, 0.125D, 0.0D);
        Vec3 bottom = new Vec3(0.0D, -0.125D, 0.0D);
        Vec3 from = entity.getTrailPosition(0, partialTicks);
        Vec3 sample = entity.getTrailPosition(8, partialTicks);
        VertexConsumer vertex = buffers.getBuffer(RenderType.entityTranslucent(TRAIL));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        Matrix3f normal = pose.normal();
        float uv = entity.tickCount % 8 / 8.0F;
        float nextUv = uv + 0.5F;
        vertex.vertex(matrix, (float) from.x + (float) bottom.x, (float) from.y + (float) bottom.y,
                        (float) from.z + (float) bottom.z).color(0.85F, 0.99F, 1.0F, 0.6F)
                .uv(uv, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight)
                .normal(normal, 0.0F, 1.0F, 0.0F).endVertex();
        vertex.vertex(matrix, (float) sample.x + (float) bottom.x, (float) sample.y + (float) bottom.y,
                        (float) sample.z + (float) bottom.z).color(0.85F, 0.99F, 1.0F, 0.6F)
                .uv(nextUv, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight)
                .normal(normal, 0.0F, 1.0F, 0.0F).endVertex();
        vertex.vertex(matrix, (float) sample.x + (float) top.x, (float) sample.y + (float) top.y,
                        (float) sample.z + (float) top.z).color(0.85F, 0.99F, 1.0F, 0.6F)
                .uv(nextUv, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight)
                .normal(normal, 0.0F, 1.0F, 0.0F).endVertex();
        vertex.vertex(matrix, (float) from.x + (float) top.x, (float) from.y + (float) top.y,
                        (float) from.z + (float) top.z).color(0.85F, 0.99F, 1.0F, 0.6F)
                .uv(uv, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight)
                .normal(normal, 0.0F, 1.0F, 0.0F).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(HauntSoulBolt entity) {
        return entity.getResourceLocation();
    }
}
