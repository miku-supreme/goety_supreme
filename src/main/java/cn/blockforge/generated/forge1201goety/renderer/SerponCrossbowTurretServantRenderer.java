package cn.blockforge.generated.goetysupreme.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

import cn.blockforge.generated.goetysupreme.entity.SerponCrossbowTurretServant;
import cn.blockforge.generated.goetysupreme.model.SerponCrossbowTurretModel;

/**
 * 蛇龙弩台渲染器：照 J 村 {@code SerponCrossbowTurretRenderer}。
 *
 * <p>本体用透明贴图（{@code jerotesvillage:textures/entity/null.png}），
 * 可见模型全部由 {@link SerponCrossbowTurretServantLayer} 画出来——
 * 这样才能做到「玩家驾驶时切换成展开态 + 发光弦」。
 */
public final class SerponCrossbowTurretServantRenderer
        extends MobRenderer<SerponCrossbowTurretServant, SerponCrossbowTurretModel<SerponCrossbowTurretServant>> {

    private static final ResourceLocation NULL_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "jerotesvillage", "textures/entity/null.png");

    public SerponCrossbowTurretServantRenderer(EntityRendererProvider.Context context) {
        super(context, new SerponCrossbowTurretModel<>(context.bakeLayer(SerponCrossbowTurretModel.LAYER)), 0.0F);
        this.addLayer(new SerponCrossbowTurretServantLayer(this,
                new SerponCrossbowTurretModel<>(context.bakeLayer(SerponCrossbowTurretModel.LAYER))));
    }

    /**
     * 照 J 村 {@code SerponCrossbowTurretRenderer#render}（:24-31）：
     * 每帧把 {@code attackAnimProgress} 往 {@code getLoadTick()} 平滑，
     * 模型上的 CHARGE 关键帧就是按这个值定帧的——不写这段就永远没有拉弓动画。
     */
    @Override
    public void render(SerponCrossbowTurretServant entity, float entityYaw, float partialTicks,
            com.mojang.blaze3d.vertex.PoseStack poseStack,
            net.minecraft.client.renderer.MultiBufferSource buffer, int packedLight) {
        entity.thisTickRenderTime += 1.0F;
        float loadAnim = entity.getLoadTick();
        float frames = entity.lastTickRenderTime + 1.0F;
        float smoothFactor = 1.0F / frames;
        entity.attackAnimProgress = net.minecraft.util.Mth.lerp(smoothFactor, entity.attackAnimProgress, loadAnim);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    protected int getBlockLightLevel(SerponCrossbowTurretServant entity, BlockPos pos) {
        return 6;
    }

    @Override
    protected float getFlipDegrees(SerponCrossbowTurretServant entity) {
        return 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(SerponCrossbowTurretServant entity) {
        return NULL_TEXTURE;
    }
}
