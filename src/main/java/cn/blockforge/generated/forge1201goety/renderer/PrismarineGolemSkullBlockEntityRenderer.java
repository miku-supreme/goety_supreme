package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.block.PrismarineGolemSkullBlock;
import cn.blockforge.generated.goetysupreme.block.WallPrismarineGolemSkullBlock;
import cn.blockforge.generated.goetysupreme.block.entity.PrismarineGolemSkullBlockEntity;

import cn.blockforge.generated.goetysupreme.client.model.PrismarineGolemSkullModel;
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

/** 原巨像 Head 子树使用独立休眠破损贴图，摆放与物品矩阵沿用现有头骨。 */
public class PrismarineGolemSkullBlockEntityRenderer implements BlockEntityRenderer<PrismarineGolemSkullBlockEntity> {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/prismarine_golem_skull.png");

    /**
     * 和 {@code PrismarineGolemRenderer.SCALE} 保持一致：方块里的头骨要跟游戏内巨像的脑袋一样大
     * （用户 2026-12-10：「看看让这个东西能放大点和巨像脑袋游戏内一样大」）。
     */
    public static final float SKULL_SCALE = 1.89F;

    public PrismarineGolemSkullBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PrismarineGolemSkullBlockEntity blockEntity, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState blockstate = blockEntity.getBlockState();
        boolean wall = blockstate.getBlock() instanceof WallPrismarineGolemSkullBlock;
        Direction direction = wall ? blockstate.getValue(WallPrismarineGolemSkullBlock.FACING) : null;
        float yRot = 22.5F * (float) (wall ? (2 + direction.get2DDataValue()) * 4
                : blockstate.getValue(PrismarineGolemSkullBlock.ROTATION));
        renderSkull(direction, yRot, poseStack, buffer, packedLight);
    }

    public static void renderSkull(@Nullable Direction direction, float yRot, PoseStack poseStack,
                                   MultiBufferSource buffer, int packedLight) {
        PrismarineGolemSkullModel model = new PrismarineGolemSkullModel(
                Minecraft.getInstance().getEntityModels().bakeLayer(PrismarineGolemSkullModel.LAYER_LOCATION));
        poseStack.pushPose();
        if (direction == null) {
            poseStack.translate(0.5D, 0.0D, 0.5D);
        } else {
            float f = 0.25F;
            poseStack.translate((double) (0.5F - (float) direction.getStepX() * f), (double) f,
                    (double) (0.5F - (float) direction.getStepZ() * f));
        }
        poseStack.scale(-SKULL_SCALE, -SKULL_SCALE, SKULL_SCALE);
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCullZOffset(TEXTURE));
        model.setupAnim(0.0F, yRot, 0.0F);
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }

    public static void renderItemSkull(ItemStack stack, @Nullable Direction direction, float yRot,
                                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        PrismarineGolemSkullModel model = new PrismarineGolemSkullModel(
                Minecraft.getInstance().getEntityModels().bakeLayer(PrismarineGolemSkullModel.LAYER_LOCATION));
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
