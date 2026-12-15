package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 海晶石巨像头骨的物品渲染器（手里的 3D 头骨）。
 * <p>
 * Goety 的 {@code ModISTER} 只认它自己的方块，会把海晶石头骨按红石贴图渲染，
 * 所以这里挂一个独立的 {@link BlockEntityWithoutLevelRenderer}，走我们自己的贴图。
 * <p>
 * GUI（物品栏）里的旋转/平移和 Goety {@code ModISTER} 的红石头骨分支完全一致：
 * 不这么做的话，物品栏里海晶石头骨是正的、红石头骨是斜 30°/-45° 的，两者看着不是一个东西。
 */
public class PrismarineGolemSkullItemRenderer extends BlockEntityWithoutLevelRenderer {

    public PrismarineGolemSkullItemRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet) {
        super(dispatcher, modelSet);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (context == ItemDisplayContext.GUI) {
            poseStack.pushPose();
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(Axis.XP.rotationDegrees(30));
            poseStack.mulPose(Axis.YN.rotationDegrees(-45));
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            poseStack.translate(0.0F, 0.25F, 0.0F);
            PrismarineGolemSkullBlockEntityRenderer.renderItemSkull(stack, null, 180.0F, poseStack, buffer, packedLight);
            poseStack.popPose();
        } else {
            PrismarineGolemSkullBlockEntityRenderer.renderItemSkull(stack, null, 180.0F, poseStack, buffer, packedLight);
        }
    }
}
