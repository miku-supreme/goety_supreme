package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import cn.blockforge.generated.goetysupreme.entity.SerponCrossbowTurretServant;
import cn.blockforge.generated.goetysupreme.model.SerponCrossbowTurretModel;

/**
 * 蛇龙弩台的视觉层。
 *
 * <p>照抄 J 村 {@code SerponCrossbowTurretLayer}：本体渲染器返回的是透明贴图，
 * <b>真正可见的模型全在这一层里画</b>。
 * <ul>
 *   <li>玩家自己驾驶时 → 用 {@code serpon_crossbow_turret_string.png}（发光弦，alpha 0.15）
 *       + {@code serpon_crossbow_turret_use.png}（展开态，alpha 0.15）；</li>
 *   <li>其他人 / 无人驾驶 → 用 {@code serpon_crossbow_turret.png}；</li>
 *   <li>带附魔时叠一层 {@code RenderType.glint()}。</li>
 * </ul>
 */
public final class SerponCrossbowTurretServantLayer
        extends RenderLayer<SerponCrossbowTurretServant, SerponCrossbowTurretModel<SerponCrossbowTurretServant>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "jerotesvillage", "textures/entity/serpon_crossbow_turret.png");
    private static final ResourceLocation USE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "jerotesvillage", "textures/entity/serpon_crossbow_turret_use.png");
    private static final ResourceLocation STRING_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "jerotesvillage", "textures/entity/serpon_crossbow_turret_string.png");

    private final SerponCrossbowTurretModel<SerponCrossbowTurretServant> model;

    public SerponCrossbowTurretServantLayer(
            RenderLayerParent<SerponCrossbowTurretServant, SerponCrossbowTurretModel<SerponCrossbowTurretServant>> parent,
            SerponCrossbowTurretModel<SerponCrossbowTurretServant> model) {
        super(parent);
        this.model = model;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
            SerponCrossbowTurretServant entity, float limbSwing, float limbSwingAmount, float partialTicks,
            float ageInTicks, float netHeadYaw, float headPitch) {
        boolean glowingWithInvisibility = Minecraft.getInstance().shouldEntityAppearGlowing(entity)
                && entity.isInvisible();
        if (entity.isInvisible() && !glowingWithInvisibility) {
            return;
        }
        this.getParentModel().copyPropertiesTo(this.model);
        this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
        this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
        if (Minecraft.getInstance().player == entity.getControllingPassenger()) {
            renderLayer(poseStack, buffer, packedLight, overlay, RenderType.energySwirl(STRING_TEXTURE, 0.0F, 0.0F),
                    0.15F);
            renderLayer(poseStack, buffer, packedLight, overlay, RenderType.entityCutoutNoCull(USE_TEXTURE), 0.15F);
        } else {
            renderLayer(poseStack, buffer, packedLight, overlay, RenderType.entityCutoutNoCull(TEXTURE), 0.15F);
        }
        if (entity.getMultishotLevel() > 0 || entity.getQuickChargeLevel() > 0 || entity.getPiercingLevel() > 0) {
            renderLayer(poseStack, buffer, packedLight, overlay, RenderType.glint(), 0.15F);
        }
    }

    private void renderLayer(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay,
            RenderType renderType, float alpha) {
        VertexConsumer consumer = buffer.getBuffer(renderType);
        this.model.renderToBuffer(poseStack, consumer, packedLight, overlay, 1.0F, 1.0F, 1.0F, alpha);
    }
}
