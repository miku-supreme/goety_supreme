package cn.blockforge.generated.goetysupreme.renderer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WitherSkullRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.WitherSkull;
import com.mojang.blaze3d.vertex.PoseStack;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.config.NamelessWitherConfig;
import cn.blockforge.generated.goetysupreme.entity.NamelessWither;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.entity.ServantWitherSkull;
import cn.blockforge.generated.goetysupreme.renderer.ServantWitherSkullRenderer;

public final class ServantWitherSkullRenderer extends WitherSkullRenderer {
    private final net.minecraft.client.model.SkullModel spirit;
    private static final ResourceLocation EYES=ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,"textures/entity/nameless_skull_eyes.png");

    public static final ResourceLocation ASTRAL_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/astral_wither_skull.png");

    public static boolean usesAstralTexture(WitherSkull skull) {
        return skull instanceof ServantWitherSkull servant && servant.isAstralSkull();
    }

    public ServantWitherSkullRenderer(EntityRendererProvider.Context context) {
        super(context);
        spirit=new net.minecraft.client.model.SkullModel(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.WITHER_SKULL));
    }

    @Override
    public void render(WitherSkull skull, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource bufferSource, int packedLight) {
        boolean nameless=skull.getOwner() instanceof NamelessWither || cn.blockforge.generated.goetysupreme.network.ShotStyle.is(skull,3);
        if (nameless) {
            // 头骨渲染缩放接配置（默认 1.2）
            float scale = NamelessWitherConfig.SKULL_SCALE.get().floatValue();
            poseStack.scale(scale, scale, scale);
        }
        super.render(skull, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        if(nameless) {
            poseStack.pushPose();
            poseStack.scale(-1.06F,-1.06F,1.06F);
            spirit.setupAnim(0,net.minecraft.util.Mth.rotLerp(partialTick,skull.yRotO,skull.getYRot()),
                    net.minecraft.util.Mth.lerp(partialTick,skull.xRotO,skull.getXRot()));
            spirit.renderToBuffer(poseStack,bufferSource.getBuffer(net.minecraft.client.renderer.RenderType.eyes(EYES)),
                    net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
                    0.35F,1,0.22F,1);
            poseStack.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(WitherSkull skull) {
        return usesAstralTexture(skull) ? ASTRAL_TEXTURE : super.getTextureLocation(skull);
    }
}
