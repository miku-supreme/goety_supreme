package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.model.WitherWarlordHelmetModel;
import cn.blockforge.generated.goetysupreme.model.WitherWarlordModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;

/** 黑大帅与仆从共用的头盔层，复用护甲和 Curios 的原始 JSON 烘焙模型。 */
public final class WitherWarlordHelmetLayer<T extends AbstractWitherWarlord,
        M extends WitherWarlordModel<T>> extends RenderLayer<T, M> {
    public WitherWarlordHelmetLayer(RenderLayerParent<T, M> parent, EntityModelSet modelSet) {
        super(parent);
    }

    @Override
    public void render(PoseStack poses, MultiBufferSource buffer, int light, T entity,
            float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
            float netHeadYaw, float headPitch) {
        if (entity.isInvisible() || !wearsHelmet(entity)) return;
        poses.pushPose();
        this.getParentModel().applyHeadTransform(poses);
        // 作者实体 head 底面 y=2；玩家 head 底面 y=0，保留这 2 像素的原点差。
        poses.translate(0.0D, 2.0D / 16.0D, 0.0D);
        WitherWarlordHelmetModel.renderAtHead(poses,
                buffer.getBuffer(RenderType.entityCutoutNoCull(WitherWarlordHelmetModel.TEXTURE)),
                light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        poses.popPose();
    }

    private static boolean wearsHelmet(AbstractWitherWarlord entity) {
        if (entity.getItemBySlot(EquipmentSlot.HEAD).is(GeneratedMod.WITHER_WARLORD_HELMET.get())) return true;
        return top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(entity)
                .map(handler -> handler.findFirstCurio(
                        stack -> stack.is(GeneratedMod.WITHER_WARLORD_HELMET.get())).isPresent())
                .orElse(false);
    }
}
