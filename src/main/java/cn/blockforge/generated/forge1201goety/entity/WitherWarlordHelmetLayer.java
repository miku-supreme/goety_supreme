package cn.blockforge.generated.goetysupreme.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;

/**
 * 黑大帅头盔的渲染层。
 *
 * <p>**用 JSON 模型（BakedModel）而不是 Java 实体模型**——用户 2026-12-09 指出：
 * 物品模型和方块模型都是 JSON，原来的头盔也是这么做的。
 * 模型文件：{@code assets/goety_supreme/models/armor/wither_warlord_helmet.json}
 * （由 {@code 黑大帅头盔 (2) - Converted.json} 直接转来，自带 {@code display.head} 变换）。
 *
 * <p>渲染方式照 {@code FrostGolemPumpkinLayer}：取 BakedModel → 推到头顶 →
 * {@code handleCameraTransforms(HEAD)} → {@code ItemRenderer.render}。
 */
public class WitherWarlordHelmetLayer<T extends net.minecraft.world.entity.Entity,
        M extends net.minecraft.client.model.EntityModel<T>> extends RenderLayer<T, M> {

    private static final ModelResourceLocation HELMET_MODEL = new ModelResourceLocation(
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "armor/wither_warlord_helmet"),
            "standalone");

    public WitherWarlordHelmetLayer(RenderLayerParent<T, M> parent,
            net.minecraft.client.model.geom.EntityModelSet modelSet) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
            float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
            float netHeadYaw, float headPitch) {
        if (entity.isInvisible() || !wearsHelmet(entity)) {
            return;
        }
        BakedModel model = Minecraft.getInstance().getModelManager().getModel(HELMET_MODEL);
        poseStack.pushPose();
        if (this.getParentModel() instanceof cn.blockforge.generated.goetysupreme.model.WitherWarlordModel<?> warlord) {
            warlord.applyHeadTransform(poseStack);
        }
        poseStack.translate(0.0D, 2.0D / 16.0D, 0.0D);
        ForgeHooksClient.handleCameraTransforms(poseStack, model, ItemDisplayContext.HEAD, false);
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        Minecraft.getInstance().getItemRenderer().render(
                new ItemStack(GeneratedMod.WITHER_WARLORD_HELMET.get()),
                ItemDisplayContext.HEAD, false, poseStack, buffer,
                packedLight, OverlayTexture.NO_OVERLAY, model);
        poseStack.popPose();
    }

    /** 头槽或 Curios 头饰槽任一处戴着战盔都要显示（用户 2026-12-08）。 */
    private static boolean wearsHelmet(net.minecraft.world.entity.Entity entity) {
        if (!(entity instanceof LivingEntity living)) {
            return false;
        }
        if (living.getItemBySlot(EquipmentSlot.HEAD).is(GeneratedMod.WITHER_WARLORD_HELMET.get())) {
            return true;
        }
        return top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(living)
                .map(handler -> handler.findFirstCurio(
                        stack -> stack.is(GeneratedMod.WITHER_WARLORD_HELMET.get())).isPresent())
                .orElse(false);
    }
}
