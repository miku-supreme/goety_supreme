package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.Polarice3.Goety.client.render.block.ModBlockLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 青苹果宝箱的渲染器 —— Goety {@code LoftyChestRenderer} 的纯换色版。
 *
 * <p>1:1 照抄 {@code com.Polarice3.Goety.client.render.block.LoftyChestRenderer}（84 行），
 * 唯一改动是贴图换成 {@code goety_supreme:textures/entity/chest/green_smith_chest.png}；
 * 模型几何直接复用 Goety 已经注册好的 {@link ModBlockLayer#LOFTY_CHEST}，
 * 不新增任何模型层，所以外形和华丽宝箱完全一致，只有颜色不同。
 */
public class GreenSmithChestRenderer<T extends BlockEntity & LidBlockEntity> implements BlockEntityRenderer<T> {

    /** 唯一与 Goety 不同的地方：贴图。 */
    private static final ResourceLocation TEXTURES = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/chest/green_smith_chest.png");

    private final ModelPart lid;
    private final ModelPart bottom;
    private final ModelPart lock;

    public GreenSmithChestRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart modelpart = context.bakeLayer(ModBlockLayer.LOFTY_CHEST);
        this.bottom = modelpart.getChild("bottom");
        this.lid = modelpart.getChild("lid");
        this.lock = modelpart.getChild("lock");
    }

    @Override
    public void render(T blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
            int packedLight, int packedOverlay) {
        Level level = blockEntity.getLevel();
        boolean hasLevel = level != null;
        BlockState blockstate = hasLevel
                ? blockEntity.getBlockState()
                : Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
        Block block = blockstate.getBlock();
        if (block instanceof AbstractChestBlock<?> abstractChestBlock) {
            poseStack.pushPose();
            float facing = blockstate.getValue(ChestBlock.FACING).toYRot();
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> combineResult;
            if (hasLevel) {
                combineResult = abstractChestBlock.combine(blockstate, level, blockEntity.getBlockPos(), true);
            } else {
                combineResult = DoubleBlockCombiner.Combiner::acceptNone;
            }

            float openness = combineResult.apply(ChestBlock.opennessCombiner(blockEntity)).get(partialTick);
            openness = 1.0F - openness;
            openness = 1.0F - openness * openness * openness;
            int light = combineResult.apply(new BrightnessCombiner<>()).applyAsInt(packedLight);
            VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutout(TEXTURES));
            this.render(poseStack, vertexConsumer, this.lid, this.lock, this.bottom, openness, light, packedOverlay);
            poseStack.popPose();
        }
    }

    private void render(PoseStack poseStack, VertexConsumer vertexConsumer, ModelPart lid, ModelPart lock,
            ModelPart bottom, float openness, int packedLight, int packedOverlay) {
        lid.xRot = -(openness * ((float) Math.PI / 2F));
        lock.xRot = lid.xRot;
        lid.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        lock.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        bottom.render(poseStack, vertexConsumer, packedLight, packedOverlay);
    }
}
