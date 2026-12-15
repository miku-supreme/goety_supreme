package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.AbstractWitherWarlord;
import cn.blockforge.generated.goetysupreme.model.WitherWarlordHelmetModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** 原始头盔模型的显式烘焙注册，以及 Curios 头饰入口。 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD)
public final class WitherWarlordHelmetRenderer implements ICurioRenderer {
    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(WitherWarlordHelmetModel.MODEL);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> CuriosRendererRegistry.register(
                GeneratedMod.WITHER_WARLORD_HELMET.get(), WitherWarlordHelmetRenderer::new));
    }

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack,
            SlotContext context, PoseStack poses, RenderLayerParent<T, M> parent,
            MultiBufferSource buffer, int light, float limbSwing, float limbSwingAmount,
            float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        LivingEntity entity = context.entity();
        // 黑大帅的专用层负责其非人形骨骼；盔甲槽已戴同款时只画一次。
        if (entity instanceof AbstractWitherWarlord || entity.isInvisible()
                || entity.getItemBySlot(EquipmentSlot.HEAD).is(GeneratedMod.WITHER_WARLORD_HELMET.get())
                || !(parent.getModel() instanceof HeadedModel headed)) return;
        poses.pushPose();
        if (parent.getModel() instanceof HumanoidModel<?> humanoid && humanoid.young) {
            poses.scale(0.75F, 0.75F, 0.75F);
            poses.translate(0.0D, 1.0D, 0.0D);
        }
        headed.getHead().translateAndRotate(poses);
        WitherWarlordHelmetModel.renderAtHead(poses,
                buffer.getBuffer(RenderType.entityCutoutNoCull(WitherWarlordHelmetModel.TEXTURE)),
                light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        poses.popPose();
    }
}
