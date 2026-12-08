package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * 黑大帅 / 凋灵督军的「天光柱」。
 * <p>
 * 方法体复制自 MC 1.20.1 的 {@code BeaconRenderer.renderBeaconBeam}
 * （反编译 {@code joined-1.20.1-...-srg.jar} 得到的 {@code m_112184_} / {@code m_112155_} /
 * {@code m_112119_} / {@code m_253258_} 四个方法）。
 * <p>
 * <b>与原版的差异只有两处</b>：
 * <ol>
 *   <li>{@code RenderType.beaconBeam(...)} → {@link RenderType#entityTranslucentEmissive}：
 *       Embaddium 改造了信标渲染管线，原版 RenderType 会抛 {@code IllegalArgumentException} 崩客户端；</li>
 *   <li>多了 {@code visibleHeight} / {@code alpha} 两个参数：几何高度可随时间从 0 向上长出来，
 *       整体透明度可做淡出。纹理 UV 仍按 {@code height} 计算，所以生长时是「被裁切」而不是「被拉伸」。</li>
 * </ol>
 */
public final class WarlordSkyBeamRenderer {

    private WarlordSkyBeamRenderer() {
    }

    /**
     * @param height        光柱的完整高度（决定纹理 V 方向的总长度，不随生长变化）
     * @param visibleHeight 当前实际画出来的高度（0 → 从头顶射出）
     * @param alpha         整体透明度（1 = 满，0 = 全透明）
     */
    public static void render(PoseStack poseStack, MultiBufferSource buffer, ResourceLocation location,
                              float partialTick, float textureScale, long gameTime,
                              int yOffset, int height, float[] colors,
                              float radiusScale, float beamRadius,
                              float visibleHeight, float alpha) {
        if (visibleHeight <= 0.0F || alpha <= 0.0F) {
            return;
        }
        float top = yOffset + visibleHeight;
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        float f = (float) Math.floorMod(gameTime, 40) + partialTick;
        float f1 = height < 0 ? f : -f;
        float f2 = Mth.frac(f1 * 0.2F - (float) Mth.floor(f1 * 0.1F));
        float f3 = colors[0];
        float f4 = colors[1];
        float f5 = colors[2];
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(f * 2.25F - 45.0F));
        float f6 = 0.0F;
        float f7 = radiusScale;
        float f8 = radiusScale;
        float f9 = 0.0F;
        float f10 = -radiusScale;
        float f11 = 0.0F;
        float f12 = 0.0F;
        float f13 = -radiusScale;
        float f14 = 0.0F;
        float f15 = 1.0F;
        float f16 = -1.0F + f2;
        // 纹理 V 用完整高度算，生长阶段只裁几何，不压缩纹理
        float f17 = (float) height * textureScale * (0.5F / radiusScale) + f16;
        renderPart(poseStack, beamRenderType(buffer, location), f3, f4, f5, alpha, yOffset, top,
                f6, f7, f8, f9, f10, f11, f12, f13, f14, f15, f17, f16, height, textureScale);
        poseStack.popPose();
        float f18 = -beamRadius;
        float f19 = -beamRadius;
        float f20 = beamRadius;
        float f21 = -beamRadius;
        float f22 = -beamRadius;
        float f23 = beamRadius;
        float f24 = beamRadius;
        float f25 = beamRadius;
        float f26 = 0.0F;
        float f27 = 1.0F;
        float f28 = -1.0F + f2;
        float f29 = (float) height * textureScale + f28;
        renderPart(poseStack, beamRenderType(buffer, location), f3, f4, f5, 0.125F * alpha, yOffset, top,
                f18, f19, f20, f21, f22, f23, f24, f25, f26, f27, f29, f28, height, textureScale);
        poseStack.popPose();
    }

    /** 与原版唯一的 RenderType 差异点。 */
    private static VertexConsumer beamRenderType(MultiBufferSource buffer, ResourceLocation location) {
        return buffer.getBuffer(RenderType.entityTranslucentEmissive(location));
    }

    private static void renderPart(PoseStack poseStack, VertexConsumer consumer,
                                   float red, float green, float blue, float alpha, float yMin, float yMax,
                                   float x1, float y1, float x2, float y2,
                                   float x3, float y3, float x4, float y4,
                                   float u1, float v1, float u2, float v2,
                                   float totalHeight, float textureScale) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        Matrix3f normal = pose.normal();
        renderQuad(matrix, normal, consumer, red, green, blue, alpha, yMin, yMax, x1, y1, x2, y2, u1, v1, u2, v2);
        renderQuad(matrix, normal, consumer, red, green, blue, alpha, yMin, yMax, x4, y4, x3, y3, u1, v1, u2, v2);
        renderQuad(matrix, normal, consumer, red, green, blue, alpha, yMin, yMax, x2, y2, x4, y4, u1, v1, u2, v2);
        renderQuad(matrix, normal, consumer, red, green, blue, alpha, yMin, yMax, x3, y3, x1, y1, u1, v1, u2, v2);
    }

    private static void renderQuad(Matrix4f matrix, Matrix3f normal, VertexConsumer consumer,
                                   float red, float green, float blue, float alpha, float yMin, float yMax,
                                   float x1, float y1, float x2, float y2,
                                   float u1, float v1, float u2, float v2) {
        vertex(matrix, normal, consumer, red, green, blue, alpha, yMax, x1, y1, u2, v1);
        vertex(matrix, normal, consumer, red, green, blue, alpha, yMin, x1, y1, u2, v2);
        vertex(matrix, normal, consumer, red, green, blue, alpha, yMin, x2, y2, u1, v2);
        vertex(matrix, normal, consumer, red, green, blue, alpha, yMax, x2, y2, u1, v1);
    }

    private static void vertex(Matrix4f matrix, Matrix3f normal, VertexConsumer consumer,
                               float red, float green, float blue, float alpha,
                               float y, float x, float z, float u, float v) {
        consumer.vertex(matrix, x, y, z)
                .color(red, green, blue, alpha)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(0xF000F0)
                .normal(normal, 0.0F, 1.0F, 0.0F)
                .endVertex();
    }
}
