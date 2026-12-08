package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.CoalGolem;
import cn.blockforge.generated.goetysupreme.model.CoalGolemModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * 煤炭傀儡渲染器。
 *
 * 除主贴图外，还挂了一层和 Goety 红石傀儡同款的 {@link EyesLayer}
 * （{@code RedstoneGolemRenderer.RedstoneGolemEyesLayer} 用的就是 {@code RenderType.eyes(...)}）。
 * 眼睛贴图 {@code coal_golem_eyes.png} 只保留了能用的那只眼，另一只在贴图上本来就是坏的，没画。
 */
public class CoalGolemRenderer<T extends CoalGolem> extends MobRenderer<T, CoalGolemModel<T>> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/coal_golem.png");

    /** 「pro coal golem」形态的专属贴图。 */
    private static final ResourceLocation PRO_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/coal_golem_pro.png");

    private static final ResourceLocation EYES =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/coal_golem_eyes.png");

    /** 燃烧状态用的 6 帧贴图（炉口跳动），照 FurnaceGolem 的 BURN_TEXTURES 写法。 */
    private static final ResourceLocation[] BURN_TEXTURES = new ResourceLocation[CoalGolem.BURN_FRAMES];

    /** 燃烧时额外发光的遮罩：只含背后高炉那 12 个炉口像素。 */
    private static final ResourceLocation HOT_GLOW =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/coal_golem_hot_glow.png");

    static {
        for (int i = 0; i < CoalGolem.BURN_FRAMES; ++i) {
            BURN_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(
                    GeneratedMod.MOD_ID, "textures/entity/coal_golem_hot_" + i + ".png");
        }
    }

    public CoalGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new CoalGolemModel<>(context.bakeLayer(CoalGolemModel.LAYER_LOCATION),
                context.bakeLayer(CoalGolemModel.PRO_LAYER_LOCATION)), 1.5F);
        // 仆从专属纹理层（照 Goety RedstoneGolemRenderer 里 Bands 层的顺序：在 Eyes 之前）。
        // 条件是 !isHostile()，所以敌对煤炭傀儡不会显示这层。
        this.addLayer(new cn.blockforge.generated.goetysupreme.renderer.CoalGolemBandsLayer<>(this));
        // 眼睛发光层：休眠（遗迹里没被激活）时不亮
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return RenderType.eyes(EYES);
            }

            @Override
            public void render(com.mojang.blaze3d.vertex.PoseStack poseStack,
                    net.minecraft.client.renderer.MultiBufferSource buffer,
                    int packedLight, T entity, float limbSwing, float limbSwingAmount,
                    float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
                if (entity.isDormant()) {
                    return;
                }
                super.render(poseStack, buffer, packedLight, entity, limbSwing, limbSwingAmount,
                        partialTick, ageInTicks, netHeadYaw, headPitch);
            }
        });
        // 燃烧状态：背后高炉那 12 个炉口像素发光（非燃烧 / 休眠时不亮）
        this.addLayer(new cn.blockforge.generated.goetysupreme.entity.EntityEmissiveMaskLayer<>(this,
                entity -> HOT_GLOW,
                entity -> !entity.isDormant() && entity.isBurning()));
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        // 「pro coal golem」：整套贴图换成专属那张（燃烧帧也一起换掉）
        if (CoalGolemModel.isProForm(entity)) {
            return PRO_TEXTURE;
        }
        if (entity.isBurning()) {
            int frame = (entity.tickCount / CoalGolem.BURN_FRAME_TICKS) % CoalGolem.BURN_FRAMES;
            if (frame < 0) {
                frame += CoalGolem.BURN_FRAMES;
            }
            return BURN_TEXTURES[frame];
        }
        return TEXTURE;
    }
}
