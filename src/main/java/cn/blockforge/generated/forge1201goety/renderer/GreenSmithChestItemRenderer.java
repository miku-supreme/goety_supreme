package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.block.entity.GreenSmithChestBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * 青苹果宝箱的物品渲染器（ISTER）。
 *
 * <p>照 Goety {@code ModISTER#renderByItem} 里对 {@code LoftyChestBlock} 的分支（第 133-134 行）：
 * 直接拿方块实体渲染器画一个假实体，所以物品栏里看到的就是华丽宝箱那套几何，
 * 只是贴图换成了青苹果。
 */
public final class GreenSmithChestItemRenderer extends BlockEntityWithoutLevelRenderer {

    private static GreenSmithChestItemRenderer instance;

    private GreenSmithChestItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static GreenSmithChestItemRenderer get() {
        if (instance == null) {
            instance = new GreenSmithChestItemRenderer();
        }
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Block block = Block.byItem(stack.getItem());
        Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(
                new GreenSmithChestBlockEntity(BlockPos.ZERO, block.defaultBlockState()),
                poseStack, buffer, packedLight, packedOverlay);
    }
}
