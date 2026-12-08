package cn.blockforge.generated.goetysupreme.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import cn.blockforge.generated.goetysupreme.entity.EntityEmissiveMaskLayer;
import cn.blockforge.generated.goetysupreme.entity.FurnaceGolem;
import cn.blockforge.generated.goetysupreme.model.FurnaceGolemModel;
import cn.blockforge.generated.goetysupreme.renderer.FurnaceGolemRenderer;
import cn.blockforge.generated.goetysupreme.GeneratedMod;

public final class FurnaceGolemRenderer extends MobRenderer<FurnaceGolem, FurnaceGolemModel> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/furnace_golem.png");

    private static final ResourceLocation BLINK_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/furnace_golem_blink.png");

    private static final int BLINK_PERIOD = 160;
    private static final int BLINK_LENGTH = 8;
    private static final ResourceLocation[] BURN_TEXTURES = new ResourceLocation[FurnaceGolem.BURN_FRAMES];

    /** 非燃烧：只有眼睛 + 胸口炉口发光。 */
    private static final ResourceLocation GLOW =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/furnace_golem_glow.png");

    /**
     * 燃烧发光层，逐帧 —— 胸口那团跳动的火焰每帧位置/颜色都不同，
     * 用单张静态 hot_glow 的话发光是「死」的，只有贴图在动、光不动。
     */
    private static final ResourceLocation[] HOT_GLOW_FRAMES = new ResourceLocation[FurnaceGolem.BURN_FRAMES];

    static {
        for (int i = 0; i < FurnaceGolem.BURN_FRAMES; ++i) {
            HOT_GLOW_FRAMES[i] = ResourceLocation.fromNamespaceAndPath(
                    GeneratedMod.MOD_ID, "textures/entity/furnace_golem_hot_glow_" + i + ".png");
            BURN_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(
                    GeneratedMod.MOD_ID, "textures/entity/furnace_golem_hot_" + i + ".png");
        }
    }

    public FurnaceGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new FurnaceGolemModel(context.bakeLayer(FurnaceGolemModel.LAYER)), 0.7F);
        // 发光层：非燃烧只亮眼睛 + 炉口；燃烧时每帧跟着火焰一起换。
        // 渲染类型用 RenderType.eyes（和 Goety 红石傀儡的 RedstoneGolemEyesLayer 完全一致）：
        //   - shader 是 rendertype_entity_translucent_emissive，输出 texture * vertexColor，保留贴图原色
        //   - 混合是普通 alpha 混合
        // 不要换成 GeneratedRenderTypes.wraith：它的透明度是 ADDITIVE(ONE,ONE)，颜色相加必然发白。
        this.addLayer(new EntityEmissiveMaskLayer<>(this,
                entity -> entity.isBurning() ? hotGlowFrame(entity) : GLOW,
                entity -> true,
                net.minecraft.client.renderer.RenderType::eyes));
    }

    /** 当前燃烧帧对应的发光贴图（和主贴图同一套帧号，保证火焰与光同步）。 */
    private static ResourceLocation hotGlowFrame(FurnaceGolem entity) {
        int frame = (int) (entity.tickCount / FurnaceGolem.BURN_FRAME_TICKS) % FurnaceGolem.BURN_FRAMES;
        if (frame < 0) {
            frame += FurnaceGolem.BURN_FRAMES;
        }
        return HOT_GLOW_FRAMES[frame];
    }

    @Override
    public ResourceLocation getTextureLocation(FurnaceGolem entity) {
        if (entity.isBurning()) {
            int frame = (int) (entity.tickCount / FurnaceGolem.BURN_FRAME_TICKS) % FurnaceGolem.BURN_FRAMES;
            if (frame < 0) {
                frame += FurnaceGolem.BURN_FRAMES;
            }
            return BURN_TEXTURES[frame];
        }
        long phase = (entity.tickCount + entity.getId() * 37L) % BLINK_PERIOD;
        return phase < BLINK_LENGTH ? BLINK_TEXTURE : TEXTURE;
    }
}
