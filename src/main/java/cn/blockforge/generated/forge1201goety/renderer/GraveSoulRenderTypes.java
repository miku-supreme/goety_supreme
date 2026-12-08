package cn.blockforge.generated.goetysupreme.renderer;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** 保留原纹理半透明像素，并绘制皇冠与身体表面的正反两侧。 */
public final class GraveSoulRenderTypes {
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety_supreme", "textures/entity/haunt_necromancer.png");
    public static final RenderType BODY = RenderType.entityTranslucent(TEXTURE);

    private GraveSoulRenderTypes() {
    }
}
