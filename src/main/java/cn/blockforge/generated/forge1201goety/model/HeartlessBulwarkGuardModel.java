package cn.blockforge.generated.goetysupreme.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.animation.AnimationDefinition;
import cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations;

/** 无心盾卫（heartless bulwark guard）模型，由用户提供的 Blockbench 导出转写。 */
public class HeartlessBulwarkGuardModel<T extends Entity> extends HierarchicalModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("goety_supreme", "heartless_bulwark_guard"), "main");
    private final ModelPart root,body,head,shield;

    public HeartlessBulwarkGuardModel(ModelPart baked) {
        // 保留外层烘焙根，以便按原始名称查找“凋零骷髅”本身的关键帧。
        root=baked;
        body=baked.getChild("凋零骷髅").getChild("body");
        head=body.getChild("head");
        shield=body.getChild("left arm").getChild("手部2").getChild("盾");
    }

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition 凋零骷髅 = partdefinition.addOrReplaceChild("凋零骷髅", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition body = 凋零骷髅.addOrReplaceChild("body", CubeListBuilder.create().texOffs(64, 64).addBox(-4.0F, -10.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
            .texOffs(70, 36).addBox(-4.0F, -10.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, -13.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition 铠甲 = body.addOrReplaceChild("铠甲", CubeListBuilder.create().texOffs(72, 21).addBox(-7.0F, -10.0F, -1.0F, 8.0F, 11.0F, 4.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(3.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition 裙甲 = 铠甲.addOrReplaceChild("裙甲", CubeListBuilder.create(), PartPose.offsetAndRotation(-3.0F, 0.0F, -1.25F, 0.0F, 0.0F, 0.0F));
        裙甲.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(92, 19).addBox(-5.0F, -6.0F, -1.0F, 6.0F, 6.0F, 0.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(2.0F, 6.0F, 0.0F, -0.1745329F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 62).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(92, 0).addBox(-4.5F, -1.5F, -4.5F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.5F, 0.1308997F, 0.0F, 0.0F));
        PartDefinition 头盔 = head.addOrReplaceChild("头盔", CubeListBuilder.create().texOffs(0, 40).addBox(-4.0F, -8.0F, -5.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.05F))
            .texOffs(88, 71).addBox(-1.0F, -9.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F));
        头盔.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(1, 1).addBox(-4.0F, -2.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, -1.75F, 3.0F, -0.3054326F, 0.0F, 0.0F));
        头盔.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(88, 74).addBox(-1.5F, -5.0F, 0.0F, 3.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -9.0F, -1.0F, 0.0F, 0.7853982F, 0.0F));
        头盔.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(88, 74).addBox(-1.5F, -5.0F, 0.0F, 3.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -9.0F, -1.0F, 0.0F, -0.7853982F, 0.0F));
        PartDefinition 面甲 = 头盔.addOrReplaceChild("面甲", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        面甲.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(32, 66).addBox(-7.0F, -6.0F, -1.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(3.0F, 4.25386F, -5.68573F, -0.0872665F, 0.0F, 0.0F));
        PartDefinition 披风 = head.addOrReplaceChild("披风", CubeListBuilder.create().texOffs(72, 0).addBox(-4.0F, -1.04552F, 1.4137F, 8.0F, 20.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, 2.0F, 0.0436332F, 0.0F, 0.0F));
        PartDefinition left_arm = body.addOrReplaceChild("left arm", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0F, -9.0F, 1.0F, -1.2207758F, -0.0842858F, -0.0226399F));
        PartDefinition 手部2 = left_arm.addOrReplaceChild("手部2", CubeListBuilder.create().texOffs(26, 80).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.05F)).mirror(false)
            .texOffs(72, 80).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
            .texOffs(42, 80).addBox(-2.0F, 4.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        手部2.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(70, 55).addBox(-3.0F, -4.0F, -1.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 13.0F, -1.5F, 0.0F, 0.0F, 0.567232F));
        PartDefinition 肩甲 = 手部2.addOrReplaceChild("肩甲", CubeListBuilder.create(), PartPose.offsetAndRotation(1.5F, 2.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        肩甲.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(6, 78).addBox(-4.0F, -6.0F, -1.0F, 5.0F, 6.0F, 5.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(1.5F, 2.0F, -1.5F, 0.0F, 0.0F, -0.3490659F));
        肩甲.addOrReplaceChild("cube_r18", CubeListBuilder.create().texOffs(7, 89).addBox(-3.0F, -4.0F, -1.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.5F, 5.0F, -1.5F, 0.0F, 0.0F, -0.1745329F));
        PartDefinition 盾 = 手部2.addOrReplaceChild("盾", CubeListBuilder.create().texOffs(40, 36).addBox(-6.83333F, -11.55556F, -0.55553F, 14.0F, 27.0F, 1.0F, new CubeDeformation(0.0F))
            .texOffs(58, 80).addBox(-7.83333F, -3.55556F, -1.55556F, 1.0F, 19.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(0, 78).addBox(7.16667F, -12.55556F, -1.55556F, 1.0F, 28.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(70, 52).addBox(-7.83333F, 15.44444F, -1.55556F, 16.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(80, 83).addBox(0.16667F, -12.55556F, -1.55556F, 7.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(88, 55).addBox(-0.83333F, -12.55556F, -1.55556F, 1.0F, 9.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(80, 80).addBox(-7.83333F, -4.55556F, -1.55556F, 7.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(92, 89).addBox(-2.83333F, -3.55556F, 0.44447F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
            .texOffs(98, 81).addBox(-0.83333F, -2.55556F, 0.44447F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.152F, 15.05654F, -1.68043F, 1.1820893F, -0.0215436F, 0.0007372F));
        PartDefinition right_arm = body.addOrReplaceChild("right arm", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, -8.6F, 1.3F, 0.0F, 0.0F, 0.1308997F));
        PartDefinition 手部 = right_arm.addOrReplaceChild("手部", CubeListBuilder.create().texOffs(26, 80).addBox(-2.0F, -2.0F, -2.24269F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.05F))
            .texOffs(7, 89).mirror().addBox(-2.44779F, 1.81029F, -2.68629F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false)
            .texOffs(72, 80).addBox(-1.0F, -1.34314F, -1.24264F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.05221F, 1.28971F, 0.38629F, 0.1339282F, 0.049971F, -0.0098632F));
        手部.addOrReplaceChild("cube_r31", CubeListBuilder.create().texOffs(70, 55).mirror().addBox(-2.0F, -2.0F, -2.5F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-0.44779F, -0.68971F, -0.18629F, 0.0F, 0.0F, 1.0035643F));
        PartDefinition 长矛 = 手部.addOrReplaceChild("长矛", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -0.50001F, -13.1F, 1.0F, 1.0F, 35.0F, new CubeDeformation(0.0F))
            .texOffs(45, 86).addBox(-0.5F, -0.50001F, -13.1F, 1.0F, 1.0F, 35.0F, new CubeDeformation(0.1F))
            .texOffs(88, 67).addBox(-1.0F, -0.99998F, 21.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(6, 89).addBox(-1.0F, -0.99998F, -14.1F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
            .texOffs(0, 36).addBox(0.0F, -2.99998F, -28.1F, 0.0F, 6.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.13323F, 8.77548F, -0.23561F, 0.0F, 0.0F, 0.0F));
        PartDefinition left_leg = 凋零骷髅.addOrReplaceChild("left leg", CubeListBuilder.create().texOffs(64, 80).mirror().addBox(-0.91284F, -0.00381F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
            .texOffs(26, 93).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.0872665F));
        PartDefinition right_leg = 凋零骷髅.addOrReplaceChild("right leg", CubeListBuilder.create().texOffs(64, 80).addBox(-1.08716F, -0.00381F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(26, 93).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(2.0F, -12.0F, 0.0F, 0.0F, 0.0F, -0.0872665F));
		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	/** 头盔层用：暴露 head 部件。 */
	public ModelPart head() {
		return this.head;
	}

	public void translateHead(PoseStack poseStack) {
		this.root.translateAndRotate(poseStack);
		this.root.getChild("凋零骷髅").translateAndRotate(poseStack);
		this.body.translateAndRotate(poseStack);
		this.head.translateAndRotate(poseStack);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (entity instanceof cn.blockforge.generated.goetysupreme.entity.AbstractBulwarkGuard guard) {
            guard.syncAnimationPose();
            shield.visible=guard.hasShield();
            if (guard.getAction() == cn.blockforge.generated.goetysupreme.entity.AbstractBulwarkGuard.ACTION_NONE
                    && guard.isMoving()) {
				if (guard.hasShield()) {
					this.animateWalk(cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.WALK,
							limbSwing, limbSwingAmount, 2.0F, 2.5F);
				} else {
                    // 原版步行权重趋零时回到持盾绑定姿势，用无盾待机补足余量。
                    float rest=1F-net.minecraft.util.Mth.clamp(limbSwingAmount*2.5F,0F,1F);
                    if(rest>0F) net.minecraft.client.animation.KeyframeAnimations.animate(this,
                            cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.IDLE_COMBAT_BROKEN,
                            0L,rest,new org.joml.Vector3f());
					this.animateWalk(cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.WALK_BROKEN,
							limbSwing, limbSwingAmount, 2.0F, 2.5F);
				}
			}
			this.animate(guard.idleAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.IDLE, ageInTicks);
			this.animate(guard.idleBrokenAnimation,
					guard.specialLeftArm()?HeartlessBulwarkGuardAnimations.SPECIAL_BROKEN:HeartlessBulwarkGuardAnimations.IDLE_BROKEN, ageInTicks);
			this.animate(guard.idleCombatAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.IDLE_COMBAT, ageInTicks);
			this.animate(guard.idleCombatBrokenAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.IDLE_COMBAT_BROKEN, ageInTicks);
			this.animate(guard.attackAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.ATTACK, ageInTicks);
			this.animate(guard.attackBrokenAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.ATTACK_BROKEN, ageInTicks);
			this.animate(guard.shieldBreakAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.SHIELD_BREAK, ageInTicks);
			this.animate(guard.chargeAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.CHARGE, ageInTicks);
			this.animate(guard.chargeEndAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.CHARGE_END, ageInTicks);
            this.animate(guard.breakElbowAnimation, HeartlessBulwarkGuardAnimations.BREAK_ELBOW, ageInTicks);
            this.animate(guard.attackElbowAnimation, HeartlessBulwarkGuardAnimations.ATTACK_ELBOW, ageInTicks);
            this.animate(guard.spinAnimation, HeartlessBulwarkGuardAnimations.SPIN, ageInTicks);
            this.animate(guard.spinStabAnimation, HeartlessBulwarkGuardAnimations.SPIN_STAB, ageInTicks);
			this.animate(guard.stayAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.STAY, ageInTicks);
			this.animate(guard.stayBrokenAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.STAY_BROKEN, ageInTicks);
			// 复用工程交接器：跨动作取最短转角，回旋动作内部仍保留整圈旋转。
            handoff.finish(guard, root(), System.identityHashCode(guard.currentAnimState()), ageInTicks, 3);
            // 独立视线只叠加一次，不写回动画交接缓存。
            if (guard.getAction() == cn.blockforge.generated.goetysupreme.entity.AbstractBulwarkGuard.ACTION_NONE) {
                head.yRot += netHeadYaw * net.minecraft.util.Mth.DEG_TO_RAD;
                head.xRot += headPitch * net.minecraft.util.Mth.DEG_TO_RAD;
            } else if (guard.attackAnimation.isStarted() || guard.attackBrokenAnimation.isStarted()
                    || guard.attackElbowAnimation.isStarted()
                    || (guard.spinStabAnimation.isStarted() && guard.spinStabAnimation.getAccumulatedTime() >= 1500L)) {
                aimStab(netHeadYaw, headPitch);
            }
        }
    }

    // 把视线变换到脖子的局部坐标。模型正前方为 -Z，Y 向下，保留头部原稿的侧倾。
    private void aimStab(float yaw, float pitch) {
        ModelPart base = root.getChild("凋零骷髅");
        var look = new org.joml.Vector3f(0, 0, -1)
                .rotateX((float)Math.toRadians(pitch)).rotateY((float)Math.toRadians(yaw));
        new org.joml.Quaternionf().rotationZYX(root.zRot, root.yRot, root.xRot)
                .rotateZYX(base.zRot, base.yRot, base.xRot)
                .rotateZYX(body.zRot, body.yRot, body.xRot)
                .rotateZ(head.zRot).transformInverse(look);
        head.yRot = (float)Math.atan2(-look.x, -look.z);
        head.xRot = (float)Math.atan2(look.y, Math.hypot(look.x, look.z));
    }

    private final AnimationHandoff handoff = new AnimationHandoff();

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}
