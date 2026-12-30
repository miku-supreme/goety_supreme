package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.model.GraveSoulNecromancerModel;
import com.Polarice3.Goety.client.render.model.GraveGolemModel;
import com.Polarice3.Goety.common.entities.ally.undead.GraveGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 绑定巨像：替换原骷髅，墓灵随头部骨骼运动，淡蓝流光复用Goety末影遣使附魔层。 */
public final class GraveSoulBoundLayer extends RenderLayer<GraveGolem, GraveGolemModel<GraveGolem>> {
    private static final ResourceLocation ENCHANTMENT = ResourceLocation.fromNamespaceAndPath(
            "goety_supreme", "textures/entity/grave_golem_bound_glint.png");
    private final GraveSoulNecromancerModel haunt;
    private final GraveGolemModel<GraveGolem> enchantedModel;

    private GraveSoulBoundLayer(RenderLayerParent<GraveGolem, GraveGolemModel<GraveGolem>> parent,
            net.minecraft.client.model.geom.EntityModelSet models) {
        super(parent);
        this.enchantedModel = new GraveGolemModel<>(models.bakeLayer(com.Polarice3.Goety.client.render.ModModelLayer.GRAVE_GOLEM));
        this.haunt = new GraveSoulNecromancerModel(models.bakeLayer(GraveSoulNecromancerModel.LAYER_LOCATION));
    }

    private static boolean bound(GraveGolem entity) {
        return entity.getPersistentData().getBoolean("GoetySupremeGraveSoulBound");
    }

    private static ModelPart[] headChain(GraveGolemModel<?> model) {
        ModelPart root = model.root();
        ModelPart golem = root.getChild("golem");
        ModelPart upper = golem.getChild("upper");
        ModelPart body = upper.getChild("body");
        ModelPart upperBody = body.getChild("upper_body");
        ModelPart head = upperBody.getChild("head");
        return new ModelPart[] {root, golem, upper, body, upperBody, head, head.getChild("rotated_head")};
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, GraveGolem entity,
            float swing, float swingAmount, float partial, float age, float yaw, float pitch) {
        if (!bound(entity) || entity.isInvisible()) {
            return;
        }
        // 完整沿用EndersentRenderer.EnchantedLayer：独立模型、prepare/copy/setup、余弦横移及纵移。
        if (!entity.isDeadOrDying()) {
            float time = entity.tickCount + partial;
            enchantedModel.prepareMobModel(entity, swing, swingAmount, partial);
            getParentModel().copyPropertiesTo(enchantedModel);
            enchantedModel.setupAnim(entity, swing, swingAmount, age, yaw, pitch);
            ModelPart[] enchantedHead = headChain(enchantedModel);
            enchantedHead[enchantedHead.length - 1].visible = false;
            var swirl = buffers.getBuffer(DecalSwirl.layer(
                    ENCHANTMENT, net.minecraft.util.Mth.cos(time * 0.02F) * 3.0F % 1.0F,
                    time * 0.01F % 1.0F));
            enchantedModel.renderToBuffer(pose, MaskedSwirl.wrap(swirl, getTextureLocation(entity)), light, OverlayTexture.NO_OVERLAY,
                    0.5F, 0.5F, 0.5F, 1.0F);
        }
        pose.pushPose();
        for (ModelPart part : headChain(getParentModel())) {
            part.translateAndRotate(pose);
        }
        // 原骷髅上半块中心(0,-1.75,0)，墓灵身体中心(-2,5,3)，均来自原模型。
        pose.translate(2.0F / 16.0F, -6.75F / 16.0F, -3.0F / 16.0F);
        haunt.root().getAllParts().forEach(ModelPart::resetPose);
        haunt.renderToBuffer(pose, buffers.getBuffer(GraveSoulRenderTypes.BODY), light, LivingEntityRenderer.getOverlayCoords(entity, 0.0F),
                1.0F, 1.0F, 1.0F, 1.0F);
        haunt.renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(GraveSoulRenderTypes.TEXTURE)), light,
                OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        pose.popPose();
    }

    private static final class Colossus extends RenderLayer<net.minecraft.world.entity.LivingEntity,net.minecraft.client.model.EntityModel<net.minecraft.world.entity.LivingEntity>> {
        private final GraveSoulNecromancerModel child;
        private static final ResourceLocation CHILD=ResourceLocation.fromNamespaceAndPath("goety_supreme","textures/entity/haunt_necromancer_colossus.png");
        private static final ResourceLocation GREEN=ResourceLocation.fromNamespaceAndPath("goety_supreme","textures/entity/colossus_bound_glint.png");
        @SuppressWarnings({"unchecked","rawtypes"})
        Colossus(RenderLayerParent parent,net.minecraft.client.model.geom.EntityModelSet models){
            super(parent);child=new GraveSoulNecromancerModel(models.bakeLayer(GraveSoulNecromancerModel.LAYER_LOCATION));
        }
        @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,net.minecraft.world.entity.LivingEntity mob,
                float swing,float amount,float partial,float age,float yaw,float pitch){
            if(!mob.getPersistentData().getBoolean("GoetySupremeGraveSoulBound") || mob.isInvisible() || mob.isDeadOrDying())return;
            if(!(getParentModel() instanceof net.minecraft.client.model.HierarchicalModel<?> model))return;
            float time=mob.tickCount+partial;
            var swirl=buffers.getBuffer(DecalSwirl.layer(GREEN,net.minecraft.util.Mth.cos(time*0.02F)*3F%1F,time*0.01F%1F));
            model.renderToBuffer(pose,MaskedSwirl.wrap(swirl,getTextureLocation(mob)),light,OverlayTexture.NO_OVERLAY,302/2040F,689/2040F,167/2040F,1);
            pose.pushPose();var part=model.root();part.translateAndRotate(pose);
            for(String bone:CHAIN){if(!part.hasChild(bone)){pose.popPose();return;}part=part.getChild(bone);part.translateAndRotate(pose);}
            // 上颌顶 y=-15，深度中心 -7.5，孩子王身体底面 y=9，中心 x=-2,z=3。
            pose.translate(2D/16D,-24D/16D,-10.5D/16D);
            child.root().getAllParts().forEach(ModelPart::resetPose);
            child.renderToBuffer(pose,buffers.getBuffer(RenderType.entityTranslucent(CHILD)),light,LivingEntityRenderer.getOverlayCoords(mob,0),1,1,1,1);
            child.renderToBuffer(pose,buffers.getBuffer(RenderType.eyes(CHILD)),light,OverlayTexture.NO_OVERLAY,1,1,1,1);
            pose.popPose();
        }
        private static final String[] CHAIN={"golem","upper","head","top"};
    }
    @Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registration {
        @SubscribeEvent
        @SuppressWarnings({"rawtypes", "unchecked"})
        public static void addLayers(EntityRenderersEvent.AddLayers event) {
            var renderer = event.getRenderer(com.Polarice3.Goety.common.entities.ModEntityType.GRAVE_GOLEM.get());
            if (renderer != null && renderer.getModel() instanceof GraveGolemModel) {
                livingRenderer(renderer).addLayer(new GraveSoulBoundLayer(livingRenderer(renderer), event.getEntityModels()));
            }
            if(!net.minecraftforge.fml.ModList.get().isLoaded("goetyominous"))return;
            var registry=net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES;
            var id=ResourceLocation.fromNamespaceAndPath("goetyominous","grave_colossus");
            if(registry.containsKey(id)){
                var host=event.getRenderer((net.minecraft.world.entity.EntityType)registry.getValue(id));
                if(host!=null)livingRenderer(host).addLayer(new Colossus(host,event.getEntityModels()));
            }
        }

        @SuppressWarnings("rawtypes")
        private static LivingEntityRenderer livingRenderer(LivingEntityRenderer<?, ?> renderer) {
            return renderer;
        }
    }

    @Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT)
    public static final class Visibility {
        @SubscribeEvent
        public static void before(RenderLivingEvent.Pre<?, ?> event) {
            if (event.getEntity() instanceof GraveGolem golem
                    && event.getRenderer().getModel() instanceof GraveGolemModel<?> model) {
                // 只隐藏原骷髅，不隐藏作为替换模型锚点的父骨骼。
                ModelPart[] parts = headChain(model);
                parts[parts.length - 1].visible = !bound(golem);
            }
        }

        @SubscribeEvent
        public static void after(RenderLivingEvent.Post<?, ?> event) {
            if (event.getEntity() instanceof GraveGolem
                    && event.getRenderer().getModel() instanceof GraveGolemModel<?> model) {
                ModelPart[] parts = headChain(model);
                parts[parts.length - 1].visible = true;
            }
        }
    }
}
