package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.block.AbominableSnowGolemSnowBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

/**
 * 巨型雪傀儡雪块的渲染器。
 *
 * <p>照搬 Mutant Monsters 的 {@code ThrowableBlockRenderer}（反编译见 cfr），去掉其中「非雪傀儡」的那条
 * 缩放分支（我们只走雪傀儡分支），其余旋转顺序、位移、方块渲染方式、阴影半径 0.6 全部保持原样。
 * 这样巨型雪傀儡这一整套就不再需要 mutantmonsters 的客户端类。
 */
public class AbominableSnowGolemSnowBlockRenderer extends EntityRenderer<AbominableSnowGolemSnowBlock> {

    private final BlockRenderDispatcher blockRenderer;

    public AbominableSnowGolemSnowBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blockRenderer = context.getBlockRenderDispatcher();
        this.shadowRadius = 0.6F;
    }

    @Override
    public void render(AbominableSnowGolemSnowBlock entity, float entityYaw, float partialTick,
            PoseStack pose, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTick, pose, buffer, packedLight);
        pose.pushPose();
        pose.translate(0.0D, 0.5D, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(entity.getYRot()));
        pose.mulPose(Axis.YP.rotationDegrees(45.0F));
        pose.mulPose(Axis.XP.rotationDegrees(((float) entity.tickCount + partialTick) * 20.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(((float) entity.tickCount + partialTick) * 12.0F));
        pose.translate(-0.5D, -0.5D, 0.5D);
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        this.blockRenderer.renderSingleBlock(entity.getBlockState(), pose, buffer, packedLight,
                OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(AbominableSnowGolemSnowBlock entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
