package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import cn.blockforge.generated.goetysupreme.model.AbominableSnowGolemModel;
import cn.blockforge.generated.goetysupreme.entity.AbominableSnowGolemServant;
import cn.blockforge.generated.goetysupreme.renderer.AbominableSnowGolemServantRenderer;
import cn.blockforge.generated.goetysupreme.entity.FrostGolemPumpkinLayer;
import cn.blockforge.generated.goetysupreme.GeneratedMod;

public final class AbominableSnowGolemServantRenderer
        extends MobRenderer<AbominableSnowGolemServant,
                AbominableSnowGolemModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/abominable_snowman.png");

    private static final float SCALE = 2.0F;

    public AbominableSnowGolemServantRenderer(EntityRendererProvider.Context context) {
        super(context, new AbominableSnowGolemModel(context.bakeLayer(AbominableSnowGolemModel.LAYER)),
                1.75F);
        addLayer(new FrostGolemPumpkinLayer<>(this, context));
        // 抬手蓄力时，由渲染层把左右手掌的骨骼位置换算成世界坐标写进实体，
        // 实体再在世界坐标喷雪花 —— 这样粒子跟手走，不会飘在腋窝。
        addLayer(new AbominableSnowGolemHandFxLayer(this));
    }

    @Override
    public void scale(AbominableSnowGolemServant entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(SCALE, SCALE, SCALE);
        super.scale(entity, poseStack, partialTickTime);
    }

    @Override
    public ResourceLocation getTextureLocation(AbominableSnowGolemServant servant) {
        return TEXTURE;
    }
}
