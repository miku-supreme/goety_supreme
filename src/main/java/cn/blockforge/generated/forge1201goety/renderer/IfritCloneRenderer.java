package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import cn.blockforge.generated.goetysupreme.entity.EntityEmissiveMaskLayer;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.renderer.GeneratedRenderTypes;
import cn.blockforge.generated.goetysupreme.entity.IfritClone;
import cn.blockforge.generated.goetysupreme.model.IfritCloneModel;
import cn.blockforge.generated.goetysupreme.renderer.IfritCloneRenderer;

public class IfritCloneRenderer extends MobRenderer<IfritClone, IfritCloneModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/ifrit/ifrit.png");
    private static final ResourceLocation GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/ifrit/ifrit_glow.png");

    /** 残影用的第二份模型（和本体错开，避免姿态互相污染）。 */
    private static IfritCloneModel SHADOW_MODEL;
    private final IfritCloneModel shadowModel;

    /** 供全局残影渲染使用。 */
    public static IfritCloneModel getShadowModel() { return SHADOW_MODEL; }

    public IfritCloneRenderer(EntityRendererProvider.Context context) {
        super(context, new IfritCloneModel(context.bakeLayer(IfritCloneModel.LAYER)), 0.9F);
        this.shadowModel = new IfritCloneModel(context.bakeLayer(IfritCloneModel.LAYER));
        SHADOW_MODEL = this.shadowModel;
        this.addLayer(new EntityEmissiveMaskLayer<>(this, entity -> GLOW_TEXTURE,
                entity -> true, GeneratedRenderTypes::wraith));
    }

    @Override
    public void render(IfritClone entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        // 出现 / 消失 / 闪避时画残影，和本体的 ClientIfritAfterimage 同一套逻辑
        ClientIfritCloneAfterimage.render(entity, this.getModel(), this.shadowModel, poseStack, buffer,
                packedLight, partialTicks);
    }

    @Override
    public ResourceLocation getTextureLocation(IfritClone entity) {
        return TEXTURE;
    }
}
