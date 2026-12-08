package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import cn.blockforge.generated.goetysupreme.entity.GraveSoulNecromancerServant;
import cn.blockforge.generated.goetysupreme.model.GraveSoulNecromancerModel;

public class GraveSoulNecromancerRenderer extends MobRenderer<GraveSoulNecromancerServant, GraveSoulNecromancerModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety_supreme", "textures/entity/haunt_necromancer.png");

    public GraveSoulNecromancerRenderer(EntityRendererProvider.Context context) {
        super(context, new GraveSoulNecromancerModel(context.bakeLayer(GraveSoulNecromancerModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new EyesLayer<GraveSoulNecromancerServant, GraveSoulNecromancerModel>(this) {
            @Override
            public RenderType renderType() {
                return RenderType.eyes(TEXTURE);
            }
        });
    }

    @Override
    protected RenderType getRenderType(GraveSoulNecromancerServant entity,
            boolean visible, boolean translucent, boolean glowing) {
        return visible ? GraveSoulRenderTypes.BODY : super.getRenderType(entity, visible, translucent, glowing);
    }

    @Override
    public void scale(GraveSoulNecromancerServant entity, PoseStack poseStack, float partialTickTime) {
        float scale = entity.modelScale();
        poseStack.scale(scale, scale, scale);
        // LivingEntityRenderer随后还会translate(0,-1.501,0)：抵消该偏移并把原模型
        // 静止外框底部Y=13.891435置于实体Y=0，水平中心(-1.8,1.6528226)置于实体轴。
        poseStack.translate(1.8F / 16.0F,
                1.501F - GraveSoulNecromancerServant.MODEL_BOTTOM_PX / 16.0F,
                -1.6528226F / 16.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(GraveSoulNecromancerServant entity) {
        return TEXTURE;
    }
}
