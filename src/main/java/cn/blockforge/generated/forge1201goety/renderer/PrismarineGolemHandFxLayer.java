package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.client.model.PrismarineGolemModel;
import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 把「右臂手心的世界坐标」算出来写回实体（照 {@code GreenSmithStaffFxLayer:65-90} 的同款做法）。
 *
 * <p>渲染层逐级 {@code translateAndRotate} 到 {@code Right Arm} 后，从 {@code poseStack.last().pose()}
 * 取出矩阵的平移分量，经相机旋转变换回世界偏移，再加上相机位置——这就是骨骼在世界里的坐标。
 * 实体拿 {@link PrismarineGolem#handFxX}/{@code handFxY}/{@code handFxZ} 生成粒子，
 * 于是粒子会跟着雷暴攻击动画里举起的手一起动。
 */
public class PrismarineGolemHandFxLayer extends RenderLayer<PrismarineGolem,
        PrismarineGolemModel<PrismarineGolem>> {

    /**
     * 手臂根部到「手心上方」的偏移（像素）。手臂模型长 20px，
     * 用户口径（2026-12-09）：蓄力粒子要在**手上面**，不是嵌在手里面。
     */
    private static final float HAND_OFFSET_Y = 20.0F / 16.0F;

    public PrismarineGolemHandFxLayer(
            RenderLayerParent<PrismarineGolem, PrismarineGolemModel<PrismarineGolem>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
            PrismarineGolem entity, float limbSwing, float limbSwingAmount, float partialTick,
            float ageInTicks, float netHeadYaw, float headPitch) {
        if (!entity.isThundering()) {
            entity.handFxReady = false;
            return;
        }
        ModelPart root = this.getParentModel().root();
        ModelPart waist = root.getChild("Waist");
        ModelPart rightArm = waist.getChild("Right Arm");

        poseStack.pushPose();
        root.translateAndRotate(poseStack);
        waist.translateAndRotate(poseStack);
        rightArm.translateAndRotate(poseStack);
        poseStack.translate(0.0F, HAND_OFFSET_Y, 0.0F);

        Matrix4f matrix = poseStack.last().pose();
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vector3f offset = new Vector3f(-matrix.m30(), matrix.m31(), -matrix.m32());
        camera.rotation().transform(offset);
        Vec3 cameraPos = camera.getPosition();
        entity.handFxX = cameraPos.x + offset.x;
        entity.handFxY = cameraPos.y + offset.y;
        entity.handFxZ = cameraPos.z + offset.z;
        entity.handFxReady = true;
        if (entity.isChargingThunder()) {
            CombatEdges.thunder(poseStack,bufferSource,ageInTicks);
        }
        poseStack.popPose();
        if (entity.isChargingThunder()) {
            poseStack.pushPose();
            root.translateAndRotate(poseStack);
            waist.translateAndRotate(poseStack);
            waist.getChild("Left Arm").translateAndRotate(poseStack);
            poseStack.translate(0,HAND_OFFSET_Y,0);
            CombatEdges.thunder(poseStack,bufferSource,ageInTicks);
            poseStack.popPose();
        }
    }
}
