package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.NamelessWither;
import cn.blockforge.generated.goetysupreme.model.NamelessWitherModel;
import cn.blockforge.generated.goetysupreme.renderer.SupremeChargeAuraRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class NamelessWitherRenderer extends MobRenderer<NamelessWither, NamelessWitherModel> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/nameless_wither.png");

    private static final ResourceLocation GLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/nameless_wither_glow.png");

    private static final ResourceLocation INVULNERABLE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/nameless_wither_invulnerable.png");

    public NamelessWitherRenderer(EntityRendererProvider.Context context) {
        super(context, new NamelessWitherModel(context.bakeLayer(NamelessWitherModel.LAYER)), 1.0F);
        this.addLayer(new NamelessWitherShellLayer(this, GLOW_TEXTURE));
    }

    @Override
    public void render(NamelessWither entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        float auraCenterY = entity.getBbHeight() * 0.5F;
        poseStack.pushPose();
        poseStack.translate(0.0D, auraCenterY, 0.0D);
        poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(entity.getXRot()));
        poseStack.translate(0.0D, -auraCenterY, 0.0D);
        SupremeChargeAuraRenderer.render(entity, entity.supremeChargeAura(), partialTicks, poseStack, buffer);
        poseStack.popPose();
    }

    @Override
    public void scale(NamelessWither entity, PoseStack poseStack, float partialTick) {
        float scale = 2.0F * entity.getScale();
        int invuln = entity.getInvulnerableTicks();
        if (invuln > 0) {
            scale -= ((float) invuln - partialTick) / 220.0F * 0.5F;
        }
        poseStack.scale(scale, scale, scale);
    }

    @Override
    public ResourceLocation getTextureLocation(NamelessWither entity) {
        int invuln = entity.getInvulnerableTicks();
        if (invuln > 0 && (invuln > 80 || invuln / 5 % 2 != 1)) {
            return INVULNERABLE_TEXTURE;
        }
        return TEXTURE;
    }

    @Override
    protected RenderType getRenderType(NamelessWither entity, boolean showBody, boolean translucent,
            boolean showOutline) {
        // 照原版 LivingEntityRenderer 的契约：半透明只给"仅旁观者可见"的情况，
        // 正常身体走 cutout，隐身/不可见时返回 null 才真的不画。
        // 外壳的那层半透明由 NamelessWitherShellLayer（addLayer 里已注册）单独负责。
        ResourceLocation texture = this.getTextureLocation(entity);
        if (translucent) {
            return RenderType.itemEntityTranslucentCull(texture);
        }
        if (showBody) {
            return RenderType.entityCutoutNoCull(texture);
        }
        return showOutline ? RenderType.outline(texture) : null;
    }

    @Override
    public int getBlockLightLevel(NamelessWither entity, net.minecraft.core.BlockPos pos) {
        return 15;
    }
}
