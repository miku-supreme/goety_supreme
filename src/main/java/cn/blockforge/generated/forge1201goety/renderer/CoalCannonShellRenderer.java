package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.entity.CoalCannonShell;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.model.ScatterMineModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 煤炭傀儡手炮炮弹的渲染器 —— 照 Goety {@code ScatterBombRenderer} 1:1 抄，
 * 模型、贴图、亮度、半透明都用同一套，只是实体类型换成 {@link CoalCannonShell}。
 */
public class CoalCannonShellRenderer extends EntityRenderer<CoalCannonShell> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety", "textures/entity/projectiles/scatter_mine_glow.png");

    private final ScatterMineModel<CoalCannonShell> model;

    public CoalCannonShellRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ScatterMineModel<>(context.bakeLayer(ModModelLayer.SCATTER_MINE));
        this.shadowRadius = 0.5F;
    }

    @Override
    public void render(CoalCannonShell entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0F, -1.25F, 0.0F);
        poseStack.scale(1.0F, 1.0F, 1.0F);
        float yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        float pitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.eyes(this.getTextureLocation(entity)));
        this.model.setupAnim(yaw, pitch);
        this.model.renderToBuffer(poseStack, vertexConsumer, 15728640, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 0.5F);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(CoalCannonShell entity) {
        return TEXTURE;
    }
}
