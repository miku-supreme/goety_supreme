package cn.blockforge.generated.goetysupreme.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import cn.blockforge.generated.goetysupreme.entity.SoarWingServant;
import cn.blockforge.generated.goetysupreme.model.SoarWingModel;

/**
 * 凌翅渲染器。贴图路径 {@code goety_supreme:textures/entity/soar_wing.png}，
 * 模型由 {@link SoarWingModel} 烘焙（Layer 名 "soar_wing"）。
 */
public class SoarWingRenderer<T extends SoarWingServant> extends MobRenderer<T, SoarWingModel<T>> {

    private static final ResourceLocation TEXTURE_HOSTILE =
            ResourceLocation.fromNamespaceAndPath("goety_supreme", "textures/entity/soar_wing.png");
    private static final ResourceLocation TEXTURE_SERVANT =
            ResourceLocation.fromNamespaceAndPath("goety_supreme", "textures/entity/soar_wing_servant.png");

    public SoarWingRenderer(EntityRendererProvider.Context context) {
        super(context, new SoarWingModel<>(context.bakeLayer(SoarWingModel.LAYER_LOCATION)), 1.0F);
    }

    /**
     * 身体随俯仰角倾斜，照原版 PhantomRenderer.setupRotations：
     * 先做 yBodyRot 的水平旋转（MobRenderer 默认），再绕 X 轴补上 getXRot()。
     * 不加这一下，飞行时身体永远是水平的，看起来像平移。
     *
     * <p><b>必须插值</b>：{@code SoarWingMoveControl} 每 tick 用
     * {@code Mth.approach(getXRot(), f4, 3.0F)} 改俯仰角，直接读 {@code getXRot()}
     * 得到的是「当前 tick 的值」，渲染时每 tick 阶梯跳最多 3°、一秒 20 次，
     * 画面里整只凌翅就像在抽搐。{@code xRotO} 是上一 tick 的值，
     * 用 {@code partialTicks} 插值才是平滑的。</p>
     */
    @Override
    protected void setupRotations(T entity, com.mojang.blaze3d.vertex.PoseStack poseStack, float ageInTicks,
            float rotationYaw, float partialTicks) {
        super.setupRotations(entity, poseStack, ageInTicks, SoarWingFlightView.yaw(entity,partialTicks,rotationYaw), partialTicks);
        poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(pitch(entity, partialTicks)));
    }

    /** 插值后的俯仰角（度）：{@code xRotO} → {@code getXRot()}。 */
    private static float pitch(SoarWingServant entity, float partialTicks) {
        return SoarWingFlightView.pitch(entity,partialTicks);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return entity instanceof cn.blockforge.generated.goetysupreme.entity.SoarWing
                ? TEXTURE_HOSTILE : TEXTURE_SERVANT;
    }

    /**
     * 俯冲冲刺时的动量穹顶，走工程统一的 SupremeChargeAuraRenderer
     * （炽背兽 / 强化红石巨兽同一套，Goety 原版 ChargeAuraRenderer + shader）。
     *
     * <p><b>方向</b>：{@code ChargeAuraRenderer} 里是 {@code Matrix4f pose = poseStack.last().pose()}
     * 直接拿当前累积矩阵，而且穹顶中心 {@code ChargeAura.localCenter} 的 Y 就是
     * {@code entity.getBbHeight() * settings.up}。所以这里绕「球心」那个点补一个和
     * {@link #setupRotations} 同符号的 X 轴旋转，斜着俯冲时穹顶就跟着身体一起压下去；
     * 不补的话它永远是水平球罩。</p>
     *
     * <p><b>球心高度</b>：0.35 必须和 {@code SupremeChargeAura.Theme.SOAR_WING /
     * SOAR_WING_SERVANT} 构造时传的 {@code up} 参数保持一致，否则旋转轴会偏。</p>
     */
    @Override
    public void render(T entity, float entityYaw, float partialTicks,
            com.mojang.blaze3d.vertex.PoseStack poseStack,
            net.minecraft.client.renderer.MultiBufferSource buffer, int packedLight) {
        var offset=SoarWingFlightView.offset(entity,partialTicks);
        poseStack.pushPose();
        try {
        poseStack.translate(offset.x,offset.y,offset.z);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        float auraCenterY = entity.getBbHeight() * 0.35F;
        poseStack.pushPose();
        poseStack.translate(0.0D, auraCenterY, 0.0D);
        poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(pitch(entity, partialTicks)));
        poseStack.translate(0.0D, -auraCenterY, 0.0D);
        SupremeChargeAuraRenderer.render(entity, entity.supremeChargeAura(),
                partialTicks, poseStack, buffer);
        poseStack.popPose();
        } finally {poseStack.popPose();}
    }
}
