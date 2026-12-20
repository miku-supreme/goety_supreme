package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** 原版 energySwirl 的共面覆盖版本：使用原版多边形偏移，保留深度测试，不改写底模深度。 */
final class DecalSwirl extends RenderStateShard {
    private DecalSwirl() { super("goety_supreme_decal", () -> {}, () -> {}); }

    static RenderType layer(ResourceLocation texture, float u, float v) {
        return RenderType.create("goety_supreme_decal_swirl", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS, 256, false, true, RenderType.CompositeState.builder()
                        .setShaderState(RENDERTYPE_ENERGY_SWIRL_SHADER)
                        .setTextureState(new TextureStateShard(texture, false, false))
                        .setTexturingState(new OffsetTexturingStateShard(u, v))
                        .setTransparencyState(ADDITIVE_TRANSPARENCY)
                        .setCullState(NO_CULL).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY)
                        .setLayeringState(POLYGON_OFFSET_LAYERING).setWriteMaskState(COLOR_WRITE)
                        .createCompositeState(false));
    }
}
