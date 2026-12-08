package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.entity.CoalGolem;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * 煤炭傀儡的「仆从专属纹理层」—— 照 Goety {@code RedstoneGolemRenderer.RedstoneGolemBandsLayer} 1:1 抄。
 *
 * <p>Goety 的红石傀儡仆从比敌对版多这一层（{@code redstone_golem_bands.png}）：条件是
 * {@code !isHostile() && MobsConfig.RedstoneGolemTexture.get()}，然后把整个模型用
 * {@code renderColoredCutoutModel} 再叠画一遍。
 *
 * <p>我们的煤炭傀儡模型 UV 和红石傀儡一样，所以直接引用 Goety 这张贴图即可对齐，
 * 不需要另做资源；{@link CoalGolemRenderer} 同时给仆从与敌对两种实体用，
 * 靠这里的 {@code isHostile()} 判断区分，敌对版不会显示这层。
 */
public class CoalGolemBandsLayer<T extends CoalGolem, M extends EntityModel<T>> extends RenderLayer<T, M> {

    /** 与 Goety 完全同一个资源路径（直接套用，不复制贴图）。 */
    private static final ResourceLocation TEXTURES = ResourceLocation.fromNamespaceAndPath(
            "goety", "textures/entity/servants/redstone_golem/redstone_golem_bands.png");

    public CoalGolemBandsLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
            float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
            float netHeadYaw, float headPitch) {
        if (!entity.isHostile() && MobsConfig.RedstoneGolemTexture.get()) {
            renderColoredCutoutModel(this.getParentModel(), TEXTURES, poseStack, buffer, packedLight,
                    entity, 1.0F, 1.0F, 1.0F);
        }
    }
}
