package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.AxeItem;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.PrismarineSoldier;
import cn.blockforge.generated.goetysupreme.model.PrismarineSoldierModel;

public final class PrismarineSoldierRenderer extends MobRenderer<PrismarineSoldier, PrismarineSoldierModel> {
    /** 原雷电外壳膨胀系数；在本体基础上略外扩 3%，避免两层完全共面。 */
    private static final float ENERGY_INFLATE = 1.03F;

    /**
     * 本体缩放按“头颅顶部”对齐碰撞箱顶部（用户口径）：
     * 脚底 y=24px，头/主头盔顶 y=-8.25px，头顶高 32.25px=2.015625 格；
     * 按碰撞箱高 3.11 反推 = 3.11 / 2.015625 ≈ 1.54295。
     * 头顶以上的冠饰/宝石不在对齐基准内，因此会自然探出碰撞箱约 0.34 格。
     */
    private static final float BASE_MODEL_SCALE = 3.11F / 2.015625F;

    public static final float MODEL_SCALE = BASE_MODEL_SCALE;

    /**
     * 能量层相对本体再外扩 3%（避免与本体共面闪烁）；碰撞箱保持不变。
     */
    private static final float SHELL_SCALE = ENERGY_INFLATE;

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/prismarine_soldier.png");
    private static final ResourceLocation EYES_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/prismarine_soldier_eyes.png");

    public PrismarineSoldierRenderer(EntityRendererProvider.Context context) {
        super(context, new PrismarineSoldierModel(context.bakeLayer(PrismarineSoldierModel.LAYER)), 0.6F);
        this.addLayer(new PrismarineEyesLayer(this));
        this.addLayer(new PrismarineHeldItemLayer(this, context.getItemInHandRenderer()));
        this.addLayer(new PrismarineEmpoweredLayer(this));
    }

    @Override public void render(PrismarineSoldier entity,float yaw,float partial,PoseStack ps,MultiBufferSource buffers,int light){
        SwingHistory.begin(entity,ps,partial);
        super.render(entity,yaw,partial,ps,buffers,light);
    }

    @Override
    public ResourceLocation getTextureLocation(PrismarineSoldier entity) {
        return TEXTURE;
    }

    @Override
    public void scale(PrismarineSoldier entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE);
    }

    private static final class PrismarineEyesLayer extends EyesLayer<PrismarineSoldier, PrismarineSoldierModel> {
        private static final RenderType EYES_RENDER_TYPE = RenderType.eyes(EYES_TEXTURE);

        private PrismarineEyesLayer(RenderLayerParent<PrismarineSoldier, PrismarineSoldierModel> renderer) {
            super(renderer);
        }

        @Override
        public RenderType renderType() {
            return EYES_RENDER_TYPE;
        }
    }

    private static final class PrismarineEmpoweredLayer
            extends RenderLayer<PrismarineSoldier, PrismarineSoldierModel> {
        private static final ResourceLocation ENERGY_SWIRL = ResourceLocation.fromNamespaceAndPath(
                GeneratedMod.MOD_ID, "textures/entity/prismarine_soldier_energy.png");
        private static final float SCROLL_SPEED = 0.01F;

        private PrismarineEmpoweredLayer(RenderLayerParent<PrismarineSoldier, PrismarineSoldierModel> renderer) {
            super(renderer);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffer, int light, PrismarineSoldier entity,
                float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                float netHeadYaw, float headPitch) {
            if (!entity.isLightningEmpowered()) {
                return;
            }
            float pulse = PrismarineSoldier.auraPulse(ageInTicks);
            if (pulse <= 0.02F) {
                return;
            }
            float scroll = ageInTicks * SCROLL_SPEED;
            VertexConsumer consumer = buffer.getBuffer(RenderType.energySwirl(ENERGY_SWIRL,
                    scroll % 1.0F, scroll % 1.0F));
            pose.pushPose();
            pose.translate(0.0F, 0.01F, 0.0F);
            // 在本体基础上保留原有3%外扩，避免两层完全共面。
            pose.scale(SHELL_SCALE, SHELL_SCALE, SHELL_SCALE);
            this.getParentModel().renderToBuffer(pose, consumer, light, OverlayTexture.NO_OVERLAY,
                    pulse, pulse, pulse, 1.0F);
            pose.popPose();
        }
    }

    private static final class PrismarineHeldItemLayer
            extends ItemInHandLayer<PrismarineSoldier, PrismarineSoldierModel> {
        private static final float HAND_X = 2.0F / 16.0F;
        private static final float HAND_Z = -1.0F / 16.0F;
        private static final float ITEM_SCALE = 1.2F;
        /**
         * 士兵的 translateToHand 比原版多走了一步 +10/16（原版 HumanoidModel.translateToHand 只做骨骼变换）。
         * 原版 ItemInHandLayer 的 z=-0.625（= -10/16）正是用来抵消这一步的，所以斧子要先补回这 10 像素，
         * 再套原版偏移，净效果才等于「玩家第三人称持斧」的位置，不会浮在手上。
         */
        private static final float SOLDIER_HAND_OFFSET_Y = 10.0F / 16.0F;
        private static final float VANILLA_HAND_X = 1.0F / 16.0F;
        private static final float VANILLA_HAND_Y = 0.125F;
        private static final float VANILLA_HAND_Z = -0.625F;
        private final ItemInHandRenderer itemInHandRenderer;

        private PrismarineHeldItemLayer(RenderLayerParent<PrismarineSoldier, PrismarineSoldierModel> renderer,
                ItemInHandRenderer itemInHandRenderer) {
            super(renderer, itemInHandRenderer);
            this.itemInHandRenderer = itemInHandRenderer;
        }

        @Override
        public void renderArmWithItem(LivingEntity entity, ItemStack stack, ItemDisplayContext displayContext,
                HumanoidArm arm, PoseStack pose, MultiBufferSource buffer, int light) {
            if (stack.isEmpty()) {
                return;
            }
            boolean left = arm == HumanoidArm.LEFT;
            boolean axe = stack.getItem() instanceof AxeItem;
            // 弓 / 弩和斧一样，握持点由原版 ItemInHandRenderer 决定，必须走同一套原版偏移；
            // 否则会套用下面那组为通用物品调的 HAND_X/HAND_Z，弓就不在手掌中心。
            boolean vanillaPose = axe
                    || stack.getItem() instanceof net.minecraft.world.item.BowItem
                    || stack.getItem() instanceof net.minecraft.world.item.CrossbowItem;
            pose.pushPose();
            this.getParentModel().translateToHand(arm, pose);
            // 这行必须在两次旋转之前、仍在手臂局部坐标系里抵消，旋转之后轴就变了。
            if (vanillaPose) {
                pose.translate(0.0F, -SOLDIER_HAND_OFFSET_Y, 0.0F);
            }
            pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            if (vanillaPose) {
                // 抵消后与玩家第三人称持斧 / 持弓完全一致。
                pose.translate((left ? -VANILLA_HAND_X : VANILLA_HAND_X),
                        VANILLA_HAND_Y, VANILLA_HAND_Z);
            } else {
                pose.translate(left ? -HAND_X : HAND_X, HAND_Z, 0.0F);
            }
            pose.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
            if(entity instanceof PrismarineSoldier soldier && soldier.isAttackAnimating()
                    && !(stack.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem)
                    && !(stack.getItem() instanceof net.minecraft.world.item.ShieldItem)) {
                int attack=soldier.getAttackAnimation();
                boolean main=arm==soldier.getMainArm();
                if(attack==PrismarineSoldier.ATTACK_MELEE || main && (attack==PrismarineSoldier.ATTACK_SINGLE || attack==PrismarineSoldier.ATTACK_HEAVY)) {
                    pose.pushPose();
                    var baked=net.minecraft.client.Minecraft.getInstance().getItemRenderer().getModel(stack,entity.level(),entity,entity.getId());
                    baked.applyTransform(displayContext,pose,left);
                    SwingHistory.sample(entity,pose,left?1:0,new org.joml.Vector3f(-0.5F,-0.5F,0),new org.joml.Vector3f(0.5F,0.5F,0));
                    pose.popPose();
                }
            }
            this.itemInHandRenderer.renderItem(entity, stack, displayContext, left, pose, buffer, light);
            pose.popPose();
        }
    }
}
