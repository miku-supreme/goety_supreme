package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.block.CoalGolemSkullBlock;
import cn.blockforge.generated.goetysupreme.block.WallCoalGolemSkullBlock;
import cn.blockforge.generated.goetysupreme.block.entity.CoalGolemSkullBlockEntity;
import com.Polarice3.Goety.client.render.block.ModBlockLayer;
import com.Polarice3.Goety.client.render.model.RedstoneGolemSkullModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * 煤炭傀儡头骨的方块渲染器。
 * <p>
 * 结构照 Goety 的 {@code RedstoneGolemSkullBlockEntityRenderer} 1:1 复制（模型、layer、摆放矩阵、
 * 旋转角度、RenderType 全部一致），只有 {@link #TEXTURE} 换成我们自己的
 * {@code textures/entity/coal_golem_skull.png}。
 */
public class CoalGolemSkullBlockEntityRenderer implements BlockEntityRenderer<CoalGolemSkullBlockEntity> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/coal_golem_skull.png");

    public CoalGolemSkullBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CoalGolemSkullBlockEntity blockEntity, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState blockstate = blockEntity.getBlockState();
        boolean wall = blockstate.getBlock() instanceof WallCoalGolemSkullBlock;
        Direction direction = wall ? blockstate.getValue(WallCoalGolemSkullBlock.FACING) : null;
        float yRot = 22.5F * (float) (wall ? (2 + direction.get2DDataValue()) * 4
                : blockstate.getValue(CoalGolemSkullBlock.ROTATION));
        renderSkull(direction, yRot, poseStack, buffer, packedLight);
    }

    public static void renderSkull(@Nullable Direction direction, float yRot, PoseStack poseStack,
                                   MultiBufferSource buffer, int packedLight) {
        RedstoneGolemSkullModel model = new RedstoneGolemSkullModel(
                Minecraft.getInstance().getEntityModels().bakeLayer(ModBlockLayer.REDSTONE_GOLEM_SKULL));
        poseStack.pushPose();
        if (direction == null) {
            poseStack.translate(0.5D, 0.0D, 0.5D);
        } else {
            float f = 0.25F;
            poseStack.translate((double) (0.5F - (float) direction.getStepX() * f), (double) f,
                    (double) (0.5F - (float) direction.getStepZ() * f));
        }
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCullZOffset(TEXTURE));
        model.setupAnim(0.0F, yRot, 0.0F);
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }

    public static void renderItemSkull(ItemStack stack, @Nullable Direction direction, float yRot,
                                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        RedstoneGolemSkullModel model = new RedstoneGolemSkullModel(
                Minecraft.getInstance().getEntityModels().bakeLayer(ModBlockLayer.REDSTONE_GOLEM_SKULL));
        poseStack.pushPose();
        if (direction == null) {
            poseStack.translate(0.5D, 0.0D, 0.5D);
        } else {
            float f = 0.25F;
            poseStack.translate((double) (0.5F - (float) direction.getStepX() * f), (double) f,
                    (double) (0.5F - (float) direction.getStepZ() * f));
        }
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.scale(0.5F, 0.5F, 0.5F);
        VertexConsumer vertexConsumer = ItemRenderer.getFoilBufferDirect(buffer,
                RenderType.entityTranslucent(TEXTURE), true, stack.hasFoil());
        model.setupAnim(0.0F, yRot, 0.0F);
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
