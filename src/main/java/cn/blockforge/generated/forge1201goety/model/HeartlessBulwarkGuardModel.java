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
    // 张望时只替换左臂链，原始导出动作和风暴先锋均不修改。
    private static final AnimationDefinition LOOK_AROUND=ordinaryLook();
    private static AnimationDefinition ordinaryLook(){
        var original=HeartlessBulwarkGuardAnimations.IDLE_BROKEN;
        var neutral=HeartlessBulwarkGuardAnimations.IDLE_COMBAT_BROKEN;
        var channels=new java.util.HashMap<>(original.boneAnimations());
        for(String bone:java.util.List.of("left arm","手部2","肩甲"))channels.put(bone,neutral.boneAnimations().get(bone));
        return new AnimationDefinition(original.lengthInSeconds(),original.looping(),channels);
    }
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

		PartDefinition 凋零骷髅 = partdefinition.addOrReplaceChild("凋零骷髅", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body = 凋零骷髅.addOrReplaceChild("body", CubeListBuilder.create().texOffs(64, 64).addBox(-4.0F, -10.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(70, 36).addBox(-4.0F, -10.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, -13.0F, 0.0F));

		PartDefinition 铠甲 = body.addOrReplaceChild("铠甲", CubeListBuilder.create().texOffs(72, 21).addBox(-7.0F, -10.0F, -1.0F, 8.0F, 11.0F, 4.0F, new CubeDeformation(0.1F)), PartPose.offset(3.0F, 0.0F, -1.0F));

		PartDefinition 裙甲 = 铠甲.addOrReplaceChild("裙甲", CubeListBuilder.create(), PartPose.offset(-3.0F, 0.0F, -1.25F));

		PartDefinition cube_r1 = 裙甲.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(92, 19).addBox(-5.0F, -6.0F, -1.0F, 6.0F, 6.0F, 0.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(2.0F, 6.0F, 0.0F, -0.1745F, 0.0F, 0.0F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 62).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, 0.0F));

		PartDefinition cube_r2 = head.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(92, 0).addBox(-8.0F, -3.0F, -1.0F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5F, 2.5F, -2.5F, 0.2618F, 0.0F, 0.0F));

		PartDefinition 头盔 = head.addOrReplaceChild("头盔", CubeListBuilder.create().texOffs(0, 40).addBox(-4.0F, -8.0F, -5.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.05F))
		.texOffs(88, 71).addBox(-1.0F, -9.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 1.0F));

		PartDefinition cube_r3 = 头盔.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(88, 74).addBox(-1.5F, -5.0F, 0.0F, 3.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -9.0F, -1.0F, 0.0F, -0.7854F, 0.0F));

		PartDefinition cube_r4 = 头盔.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(88, 74).addBox(-1.5F, -5.0F, 0.0F, 3.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -9.0F, -1.0F, 0.0F, 0.7854F, 0.0F));

		PartDefinition cube_r5 = 头盔.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(1, 1).addBox(-4.0F, -2.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, -1.75F, 3.0F, -0.3054F, 0.0F, 0.0F));

		PartDefinition 面甲 = 头盔.addOrReplaceChild("面甲", CubeListBuilder.create(), PartPose.offset(0.0F, -4.0F, 0.0F));

		PartDefinition cube_r6 = 面甲.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(32, 66).addBox(-7.0F, -6.0F, -1.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(3.0F, 4.2539F, -5.6857F, -0.0873F, 0.0F, 0.0F));

		PartDefinition 披风 = head.addOrReplaceChild("披风", CubeListBuilder.create().texOffs(72, 0).addBox(-4.0F, -1.0455F, 1.4137F, 8.0F, 20.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, 2.0F, 0.0436F, 0.0F, 0.0F));

		PartDefinition left_arm = body.addOrReplaceChild("left arm", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0F, -9.0F, 1.0F, -1.2208F, -0.0843F, -0.0226F));

		PartDefinition 手部2 = left_arm.addOrReplaceChild("手部2", CubeListBuilder.create().texOffs(26, 80).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.05F)).mirror(false)
		.texOffs(72, 80).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(42, 80).addBox(-2.0F, 4.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.2F)), PartPose.offset(1.0F, 0.0F, 0.0F));

		PartDefinition cube_r7 = 手部2.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(70, 55).addBox(-3.0F, -4.0F, -1.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 13.0F, -1.5F, 0.0F, 0.0F, 0.5672F));

		PartDefinition 肩甲 = 手部2.addOrReplaceChild("肩甲", CubeListBuilder.create(), PartPose.offset(1.5F, 2.5F, 0.0F));

		PartDefinition cube_r8 = 肩甲.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(7, 89).addBox(-3.0F, -4.0F, -1.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.5F, 5.0F, -1.5F, 0.0F, 0.0F, -0.1745F));

		PartDefinition cube_r9 = 肩甲.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(6, 78).addBox(-4.0F, -6.0F, -1.0F, 5.0F, 6.0F, 5.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(1.5F, 2.0F, -1.5F, 0.0F, 0.0F, -0.3491F));

		PartDefinition 盾 = 手部2.addOrReplaceChild("盾", CubeListBuilder.create().texOffs(40, 36).addBox(-8.0F, -10.0F, -2.0F, 14.0F, 27.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(58, 80).addBox(-9.0F, -2.0F, -3.0F, 1.0F, 19.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(0, 78).addBox(6.0F, -11.0F, -3.0F, 1.0F, 28.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(70, 52).addBox(-9.0F, 17.0F, -3.0F, 16.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(80, 83).addBox(-1.0F, -11.0F, -3.0F, 7.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(88, 55).addBox(-2.0F, -11.0F, -3.0F, 1.0F, 9.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(80, 80).addBox(-9.0F, -3.0F, -3.0F, 7.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(92, 89).addBox(-4.0F, -2.0F, -1.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(80, 86).addBox(-2.0F, -1.0F, -1.0F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.1007F, 13.1511F, -2.4973F, 1.1814F, -0.0619F, 0.0173F));

		PartDefinition right_arm = body.addOrReplaceChild("right arm", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, -8.6F, 1.3F, 0.0F, 0.0F, 0.1309F));

		PartDefinition 手部 = right_arm.addOrReplaceChild("手部", CubeListBuilder.create().texOffs(26, 80).addBox(-2.0F, -2.0F, -2.2427F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.05F))
		.texOffs(72, 80).addBox(-1.0F, -1.3431F, -1.2426F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0522F, 1.2897F, 0.3863F, 0.1339F, 0.05F, -0.0099F));

		PartDefinition 长矛 = 手部.addOrReplaceChild("长矛", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, 0.0F, -26.0F, 1.0F, 1.0F, 35.0F, new CubeDeformation(0.0F))
		.texOffs(45, 86).addBox(-1.0F, 0.0F, -26.0F, 1.0F, 1.0F, 35.0F, new CubeDeformation(0.1F))
		.texOffs(88, 67).addBox(-1.5F, -0.5F, 9.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(6, 89).addBox(-1.5F, -0.5F, -27.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(0, 36).addBox(-0.5F, -2.5F, -41.0F, 0.0F, 6.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.4131F, 8.9127F, -0.3694F, -0.1282F, -0.023F, -0.0663F));

		PartDefinition left_leg = 凋零骷髅.addOrReplaceChild("left leg", CubeListBuilder.create().texOffs(64, 80).mirror().addBox(-0.9128F, -0.0038F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(26, 93).addBox(-2.0F, 1.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.0873F));

		PartDefinition right_leg = 凋零骷髅.addOrReplaceChild("right leg", CubeListBuilder.create().texOffs(64, 80).addBox(-1.0872F, -0.0038F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(26, 93).mirror().addBox(-2.0F, 1.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(2.0F, -12.0F, 0.0F, 0.0F, 0.0F, -0.0873F));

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
					guard.specialLeftArm()?HeartlessBulwarkGuardAnimations.IDLE_BROKEN:LOOK_AROUND, ageInTicks);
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
			this.animate(guard.stayAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.STAY, ageInTicks);
			this.animate(guard.stayBrokenAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.STAY_BROKEN, ageInTicks);
			// 动画切换过渡（3 刻线性混合），避免骨骼硬切
			this.applyTransition(guard, guard.currentAnimState(), ageInTicks);
		}
	}

	/** 上一帧最终姿势，切换动画时做过渡用。 */
	private final java.util.List<net.minecraft.client.model.geom.ModelPart> cachedParts =
			new java.util.ArrayList<>();
	private final java.util.Map<Entity, TransitionState> transitions = new java.util.WeakHashMap<>();
	private static final int TRANSITION_TICKS = 3;

	private static final class TransitionState {
		private float[][] previousPose;
		private float[][] transitionPose;
		private float startAge;
		private net.minecraft.world.entity.AnimationState animation;
	}

	private java.util.List<net.minecraft.client.model.geom.ModelPart> parts() {
		if (this.cachedParts.isEmpty()) {
			this.root().getAllParts().forEach(this.cachedParts::add);
		}
		return this.cachedParts;
	}

	private void capturePose(TransitionState state) {
		java.util.List<net.minecraft.client.model.geom.ModelPart> ps = this.parts();
		if (state.previousPose == null || state.previousPose.length != ps.size()) {
			state.previousPose = new float[ps.size()][6];
		}
		for (int i = 0; i < ps.size(); i++) {
			net.minecraft.client.model.geom.ModelPart p = ps.get(i);
			float[] pose = state.previousPose[i];
			pose[0] = p.xRot;
			pose[1] = p.yRot;
			pose[2] = p.zRot;
			pose[3] = p.x;
			pose[4] = p.y;
			pose[5] = p.z;
		}
	}

	private void applyTransition(Entity entity, net.minecraft.world.entity.AnimationState anim, float ageInTicks) {
		if (anim == null) {
			return;
		}
		TransitionState state = this.transitions.computeIfAbsent(entity, key -> new TransitionState());
		if (anim != state.animation) {
			state.animation = anim;
			state.startAge = ageInTicks;
			if (state.previousPose != null) {
				state.transitionPose = new float[state.previousPose.length][6];
				for (int i = 0; i < state.previousPose.length; i++) {
					System.arraycopy(state.previousPose[i], 0, state.transitionPose[i], 0, 6);
				}
			}
		}
		if (state.transitionPose != null) {
			float w = net.minecraft.util.Mth.clamp((ageInTicks - state.startAge) / TRANSITION_TICKS, 0.0F, 1.0F);
			java.util.List<net.minecraft.client.model.geom.ModelPart> ps = this.parts();
			for (int i = 0; i < ps.size() && i < state.transitionPose.length; i++) {
				net.minecraft.client.model.geom.ModelPart p = ps.get(i);
				float[] f = state.transitionPose[i];
				p.xRot = f[0] + (p.xRot - f[0]) * w;
				p.yRot = f[1] + (p.yRot - f[1]) * w;
				p.zRot = f[2] + (p.zRot - f[2]) * w;
				p.x = f[3] + (p.x - f[3]) * w;
				p.y = f[4] + (p.y - f[4]) * w;
				p.z = f[5] + (p.z - f[5]) * w;
			}
			if (w >= 1.0F) {
				state.transitionPose = null;
			}
		}
		this.capturePose(state);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}
