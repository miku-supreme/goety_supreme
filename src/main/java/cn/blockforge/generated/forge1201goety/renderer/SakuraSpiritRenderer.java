package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import cn.blockforge.generated.goetysupreme.model.SakuraSpiritModel;
import cn.blockforge.generated.goetysupreme.renderer.SakuraSpiritRenderer;

public class SakuraSpiritRenderer<T extends Mob> extends HumanoidMobRenderer<T, HumanoidModel<T>> {
    private static final ResourceLocation ZOMBIE_TEXTURE =
            ResourceLocation.parse("textures/entity/zombie/zombie.png");

    @SuppressWarnings({"unchecked", "rawtypes"})
    public SakuraSpiritRenderer(EntityRendererProvider.Context context) {
        super(context, (HumanoidModel<T>) (HumanoidModel) new SakuraSpiritModel(context.bakeLayer(ModelLayers.ZOMBIE)),
                0.25F);
        // 樱之灵下半身也能穿盔甲，但只渲染上半身（用户 2026-11-23）。
        // 原版 HumanoidArmorLayer 的 renderArmorPiece / getArmorModel 都是 private，
        // 留给子类的接口是 protected 的 setPartVisibility——把腿和脚设成不可见即可。
        this.addLayer(new HumanoidArmorLayer<T, HumanoidModel<T>, HumanoidModel<T>>(this,
                new HumanoidModel(context.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
                new HumanoidModel(context.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)),
                context.getModelManager()) {
            @Override
            protected void setPartVisibility(HumanoidModel<T> model, EquipmentSlot slot) {
                model.setAllVisible(false);
                switch (slot) {
                    case HEAD -> {
                        model.head.visible = true;
                        model.hat.visible = true;
                    }
                    case CHEST -> {
                        model.body.visible = true;
                        model.rightArm.visible = true;
                        model.leftArm.visible = true;
                    }
                    default -> {
                        // LEGS / FEET 什么都不露：盔甲照样穿在身上加属性，但不画出来
                    }
                }
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return ZOMBIE_TEXTURE;
    }

    @Override
    public void scale(T entity, PoseStack poseStack, float partialTick) {
        float tick = entity.tickCount + partialTick;
        poseStack.translate(0.0F, Mth.sin(tick * 0.2F) * 0.15F, 0.0F);
    }
}
