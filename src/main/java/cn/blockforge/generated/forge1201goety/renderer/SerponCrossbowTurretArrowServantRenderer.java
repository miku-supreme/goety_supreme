package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import cn.blockforge.generated.goetysupreme.entity.SerponCrossbowTurretArrowServantEntity;
import cn.blockforge.generated.goetysupreme.model.SerponCrossbowTurretArrowModel;

/** 蛇龙弩台弩箭渲染器：朝向/缩放照抄 J 村 {@code SerponCrossbowTurretArrowRenderer}。 */
public final class SerponCrossbowTurretArrowServantRenderer
        extends EntityRenderer<SerponCrossbowTurretArrowServantEntity> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "jerotesvillage", "textures/entity/projectiles/serpon_crossbow_turret_arrow.png");

    private final SerponCrossbowTurretArrowModel<SerponCrossbowTurretArrowServantEntity> model;

    public SerponCrossbowTurretArrowServantRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SerponCrossbowTurretArrowModel<>(
                context.bakeLayer(SerponCrossbowTurretArrowModel.LAYER));
    }

    @Override
    public void render(SerponCrossbowTurretArrowServantEntity entity, float entityYaw, float partialTicks,
            PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        VertexConsumer vb = ItemRenderer.getFoilBufferDirect(buffer,
                this.model.renderType(this.getTextureLocation(entity)), false, true);
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.translate(0.25F, 0.0F, 0.0F);
        poseStack.scale(1.5F, 1.5F, 1.5F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F + Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
        this.model.renderToBuffer(poseStack, vb, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(SerponCrossbowTurretArrowServantEntity entity) {
        return TEXTURE;
    }
}
