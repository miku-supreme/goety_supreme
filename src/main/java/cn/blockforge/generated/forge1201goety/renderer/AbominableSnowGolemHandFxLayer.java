package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import cn.blockforge.generated.goetysupreme.entity.AbominableSnowGolemServant;
import cn.blockforge.generated.goetysupreme.model.AbominableSnowGolemModel;

/**
 * 把左右手的骨骼位置换算成世界坐标写进实体，实体每 tick 用这个坐标喷雪花。
 *
 * <p>坐标系算法照 {@code GreenSmithStaffFxLayer:79-90} 的现成做法：
 * 取部位矩阵的平移分量，X/Z 取反（MC 的 poseStack 是相机相对坐标），再叠加相机世界坐标。
 * 这样粒子始终跟着手走。
 */
public final class AbominableSnowGolemHandFxLayer
        extends RenderLayer<AbominableSnowGolemServant, AbominableSnowGolemModel> {

    /**
     * 手掌在手臂 pivot 下方的距离（像素）。
     *
     * <p>right_arm 的 cube 是 {@code addBox(-3, -2.5, -3, 4, 30, 6)}，从 y=-2.5 往 +Y 延伸 30 像素，
     * 而 MC 模型坐标 Y 轴朝下为正，所以手掌在 pivot 的 +27.5 方向。
     * 之前写成负值会把粒子放到 pivot 上方，正好落在肩关节这个旋转轴心上 ——
     * 表现就是「手臂晃它一点不带动、位置卡在肘关节」。
     */
    private static final float HAND_Y_PX = 27.5F;

    public AbominableSnowGolemHandFxLayer(
            RenderLayerParent<AbominableSnowGolemServant, AbominableSnowGolemModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
            AbominableSnowGolemServant entity, float limbSwing, float limbSwingAmount,
            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!entity.isChargingSnowThrow()) {
            entity.handFxReady = false;
            return;
        }
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 cameraPos = camera.getPosition();

        poseStack.pushPose();
        this.getParentModel().applyLeftHandTransform(poseStack);
        poseStack.translate(0.0F, HAND_Y_PX / 16.0F, 0.0F);
        Vector3f left = worldOffset(poseStack.last().pose(), camera);
        entity.handFxLX = cameraPos.x + left.x;
        entity.handFxLY = cameraPos.y + left.y;
        entity.handFxLZ = cameraPos.z + left.z;
        poseStack.popPose();

        poseStack.pushPose();
        this.getParentModel().applyRightHandTransform(poseStack);
        poseStack.translate(0.0F, HAND_Y_PX / 16.0F, 0.0F);
        Vector3f right = worldOffset(poseStack.last().pose(), camera);
        entity.handFxRX = cameraPos.x + right.x;
        entity.handFxRY = cameraPos.y + right.y;
        entity.handFxRZ = cameraPos.z + right.z;
        poseStack.popPose();

        entity.handFxReady = true;
    }

    private static Vector3f worldOffset(Matrix4f matrix, Camera camera) {
        Vector3f offset = new Vector3f(-matrix.m30(), matrix.m31(), -matrix.m32());
        camera.rotation().transform(offset);
        return offset;
    }
}
