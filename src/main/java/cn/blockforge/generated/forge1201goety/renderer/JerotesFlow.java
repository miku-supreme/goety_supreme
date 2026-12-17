package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.util.ScrollUvVertexConsumer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

/** 与 J 村 LittleFireballRenderer 使用同一 flow 材质；未装核心库时保留原 UV 实现。 */
final class JerotesFlow {
    private JerotesFlow() {}
    static RenderType ray(ResourceLocation texture){
        return ModList.get().isLoaded("jerotes")?Impl.ray(texture):RenderType.entityTranslucentEmissive(texture,false);
    }
    static VertexConsumer consumer(MultiBufferSource buffers,ResourceLocation texture,float offset) {
        if(ModList.get().isLoaded("jerotes"))return buffers.getBuffer(Impl.layer(texture,offset));
        return new ScrollUvVertexConsumer(buffers.getBuffer(RenderType.entityTranslucentEmissive(texture)),offset);
    }
    private static final class Impl {
        static RenderType ray(ResourceLocation texture){return com.jerotes.jerotes.init.JerotesRenderType.glowDoubleSided(texture);}
        static RenderType layer(ResourceLocation texture,float offset) {
            return com.jerotes.jerotes.init.JerotesRenderType.flow(texture,offset,0);
        }
    }
}
