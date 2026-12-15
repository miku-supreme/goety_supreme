package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.client.model.PrismarineGolemModel;
import cn.blockforge.generated.goetysupreme.entity.EntityEmissiveMaskLayer;
import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * 海晶石巨像渲染器。
 *
 * <p>三张纹理：常态（无眉毛）/ 战斗态（有眉毛，有目标时切）/ 发光层。
 * 体型按监狱傀儡的方式：碰撞箱由 {@code ModEntityTypes} 的 {@code sized} 拉到 5.5 格，
 * 渲染端再按 {@link #SCALE} 把模型（像素高约 3.44 格）放大到同一高度。
 */
public final class PrismarineGolemRenderer
        extends MobRenderer<PrismarineGolem, PrismarineGolemModel<PrismarineGolem>> {

    /** 模型原始高度约 3.44 格，放大到 6.5 格。 */
    public static final float SCALE = 1.89F;

    private static final ResourceLocation NORMAL = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/prismarine_golem_normal.png");
    private static final ResourceLocation COMBAT = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/prismarine_golem_combat.png");
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/prismarine_golem_glow.png");

    public PrismarineGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new PrismarineGolemModel<>(context.bakeLayer(PrismarineGolemModel.LAYER_LOCATION)), 1.2F);
        this.addLayer(new EntityEmissiveMaskLayer<>(this, entity -> GLOW));
        this.addLayer(new PrismarineEmpoweredLayer(this));
        this.addLayer(new PrismarineGolemHandFxLayer(this));
    }

    @Override
    public void scale(PrismarineGolem entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(SCALE, SCALE, SCALE);
        super.scale(entity, poseStack, partialTickTime);
    }

    @Override
    protected float getFlipDegrees(PrismarineGolem entity) {
        // 倒地已包含在用户死亡关键帧中。
        return 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(PrismarineGolem entity) {
        return entity.isCombatTexture() ? COMBAT : NORMAL;
    }

    /**
     * 雷电强化纹路：整段照抄海晶石士兵的 {@code PrismarineSoldierRenderer.PrismaticEmpoweredLayer}
     * （`renderToBuffer` + {@code RenderType.energySwirl} 的 creeper_armor 贴图 + 同一条 {@code auraPulse} 呼吸曲线）。
     */
    private static final class PrismarineEmpoweredLayer
            extends net.minecraft.client.renderer.entity.layers.RenderLayer<PrismarineGolem,
            PrismarineGolemModel<PrismarineGolem>> {

        private static final ResourceLocation ENERGY_SWIRL =
                ResourceLocation.parse("textures/entity/creeper/creeper_armor.png");

        private static final float SHELL_INFLATE = 1.03F;

        private static final float SCROLL_SPEED = 0.01F;

        private PrismarineEmpoweredLayer(
                net.minecraft.client.renderer.entity.RenderLayerParent<PrismarineGolem,
                        PrismarineGolemModel<PrismarineGolem>> renderer) {
            super(renderer);
        }

        @Override
        public void render(PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffer, int light,
                PrismarineGolem entity, float limbSwing, float limbSwingAmount, float partialTicks,
                float ageInTicks, float netHeadYaw, float headPitch) {
            if (!entity.isLightningEmpowered()) {
                return;
            }
            float pulse = cn.blockforge.generated.goetysupreme.entity.PrismarineSoldier.auraPulse(ageInTicks);
            if (pulse <= 0.02F) {
                return;
            }
            float scroll = ageInTicks * SCROLL_SPEED;
            com.mojang.blaze3d.vertex.VertexConsumer consumer = buffer.getBuffer(
                    net.minecraft.client.renderer.RenderType.energySwirl(ENERGY_SWIRL,
                            scroll % 1.0F, scroll % 1.0F));
            pose.pushPose();
            pose.translate(0.0F, 0.01F, 0.0F);
            pose.scale(SHELL_INFLATE, SHELL_INFLATE, SHELL_INFLATE);
            this.getParentModel().renderToBuffer(pose, consumer, light,
                    net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
                    pulse, pulse, pulse, 1.0F);
            pose.popPose();
        }
    }
}
