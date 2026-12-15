package cn.blockforge.generated.goetysupreme.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.AbstractWitherWarlord;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.animation.AnimationChannel;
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
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.world.entity.AnimationState;

/**
 * 黑大帅模型（用户 2026-12-09 提供的全新版本，完全替换旧模型）。
 *
 * <p>源骨骼名是中文（{@code 整体}/{@code 上半身}/...），这里原样保留——
 * 用户提供的 {@code 黑大帅动画.java} 里动画通道用的就是这些名字，改了就播不出来。
 * Java 字段改用英文。
 */
public final class WitherWarlordModel<T extends AbstractWitherWarlord> extends HierarchicalModel<T> {

    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "wither_warlord"), "main");

    /** 源骨骼名（供残影/图层按名字取部件）。 */
    public static final String[] PART_NAMES = {
            "整体",
            "上半身",
            "head",
            "右手除了肩甲",
            "右手肩甲",
            "军刀",
            "刀鞘",
            "左手",
            "left_arm",
            "左手肩甲",
            "披肩",
            "绳子",
            "披风",
            "裙甲组",
            "裙甲右",
            "裙甲左",
            "裤子",
            "右腿",
            "左腿",
            "右手"
    };

    private final ModelPart hierarchyRoot;

    // 来源：Git a585189 旧黑大帅的 4 tick 姿态混合。
    // 与本工程盾卫一样按实体隔离、使用 ageInTicks，避免串姿态和受帧率影响。
    private static final int TRANSITION_TICKS = 4;

    private static final float WALK_THRESHOLD = 0.05F;
    private static final Set<String> WALK_LEG_BONES = Set.of("右腿", "左腿");
    private static final AnimationDefinition NORMAL_WALK_LEGS = legsOnly(WitherWarlordAnimations.NORMAL_WALK);
    private static final AnimationDefinition COMBAT_WALK_LEGS = legsOnly(WitherWarlordAnimations.COMBAT_WALK);
    private final java.util.Map<Object, TransitionState> transitions = new java.util.WeakHashMap<>();
    private java.util.List<ModelPart> transitionParts;

    private static final class TransitionState {
        float[][] previousPose;
        float[][] fromPose;
        AnimationDefinition animation;
        AnimationDefinition selectedAnimation;
        float startAge;
    }

    private void animateSelected(Object entity, AnimationState state, AnimationDefinition animation, float age) {
        this.transitions.computeIfAbsent(entity, key -> new TransitionState()).selectedAnimation = animation;
        this.animate(state, animation, age);
    }

    private void applyTransition(Object entity, float age) {
        if (this.transitionParts == null) {
            this.transitionParts = this.hierarchyRoot.getAllParts().toList();
        }
        TransitionState state = this.transitions.computeIfAbsent(entity, key -> new TransitionState());
        if (state.animation != state.selectedAnimation) {
            state.animation = state.selectedAnimation;
            state.fromPose = state.previousPose;
            state.startAge = age;
        }
        float weight = net.minecraft.util.Mth.clamp((age - state.startAge) / TRANSITION_TICKS, 0, 1);
        float[][] pose = new float[this.transitionParts.size()][6];
        for (int i = 0; i < this.transitionParts.size(); i++) {
            ModelPart part = this.transitionParts.get(i);
            if (state.fromPose != null) {
                float[] from = state.fromPose[i];
                part.xRot = net.minecraft.util.Mth.lerp(weight, from[0], part.xRot);
                part.yRot = net.minecraft.util.Mth.lerp(weight, from[1], part.yRot);
                part.zRot = net.minecraft.util.Mth.lerp(weight, from[2], part.zRot);
                part.x = net.minecraft.util.Mth.lerp(weight, from[3], part.x);
                part.y = net.minecraft.util.Mth.lerp(weight, from[4], part.y);
                part.z = net.minecraft.util.Mth.lerp(weight, from[5], part.z);
            }
            pose[i] = new float[]{part.xRot, part.yRot, part.zRot, part.x, part.y, part.z};
        }
        if (weight >= 1) state.fromPose = null;
        // 不把下面额外叠加的视线角存进快照，否则会在过渡期间重复累加。
        state.previousPose = pose;
    }
    private final ModelPart root;

    private boolean helmetEnabled = true;

    /**
     * 刀鞘挂在「军刀」节点下，不补偿就会飘在身体旁边、并且跟着刀一起甩
     * （用户 2026-12-09：刀鞘一直在身上，战斗时也有）。照旧模型的补偿量。
     */
    private static final float SHEATH_ON_BLADE_DX = -9.0F;

    /** 刀鞘在「军刀」下的原始 x。来自 bbmodel：刀鞘 pivot - 军刀 pivot = -8.958，x 取反 = 8.958。 */
    private static final float SHEATH_REST_X = 8.958F;
    private final ModelPart upperBody;
    // 源骨骼：上半身
    private final ModelPart head;
    // 源骨骼：head
    private final ModelPart rightHand;
    private final ModelPart rightArm;
    // 源骨骼：右手除了肩甲
    private final ModelPart rightShoulder;
    // 源骨骼：右手肩甲
    private final ModelPart sabre;
    // 源骨骼：军刀
    private final ModelPart sheath;
    // 源骨骼：刀鞘
    private final ModelPart leftHand;
    // 源骨骼：左手
    private final ModelPart leftArm;
    // 源骨骼：left_arm
    private final ModelPart leftShoulder;
    // 源骨骼：左手肩甲
    private final ModelPart shoulderCloth;
    // 源骨骼：披肩
    private final ModelPart rope;
    // 源骨骼：绳子
    private final ModelPart cape;
    // 源骨骼：披风
    private final ModelPart skirtGroup;
    // 源骨骼：裙甲组
    private final ModelPart skirtRight;
    // 源骨骼：裙甲右
    private final ModelPart skirtLeft;
    // 源骨骼：裙甲左
    private final ModelPart pants;
    // 源骨骼：裤子
    private final ModelPart rightLeg;
    // 源骨骼：右腿
    private final ModelPart leftLeg;
    // 源骨骼：左腿

    public WitherWarlordModel(ModelPart root) {
        this.hierarchyRoot = root;
        this.root = root.getChild("整体");
        this.upperBody = this.root.getChild("上半身");
        this.head = this.root.getChild("上半身").getChild("head");
        this.rightHand = this.upperBody.getChild("右手");
        this.rightArm = this.rightHand.getChild("右手除了肩甲");
        this.rightShoulder = this.root.getChild("上半身").getChild("右手").getChild("右手肩甲");
        this.sabre = this.root.getChild("上半身").getChild("右手").getChild("右手除了肩甲").getChild("军刀");
        this.sheath = this.root.getChild("上半身").getChild("右手").getChild("右手除了肩甲").getChild("军刀").getChild("刀鞘");
        this.leftHand = this.root.getChild("上半身").getChild("左手");
        this.leftArm = this.root.getChild("上半身").getChild("左手").getChild("left_arm");
        this.leftShoulder = this.root.getChild("上半身").getChild("左手").getChild("左手肩甲");
        this.shoulderCloth = this.root.getChild("上半身").getChild("左手").getChild("披肩");
        this.rope = this.root.getChild("上半身").getChild("左手").getChild("左手肩甲").getChild("绳子");
        this.cape = this.root.getChild("上半身").getChild("披风");
        this.skirtGroup = this.root.getChild("裙甲组");
        this.skirtRight = this.root.getChild("裙甲组").getChild("裙甲右");
        this.skirtLeft = this.root.getChild("裙甲组").getChild("裙甲左");
        this.pants = this.root.getChild("裤子");
        this.rightLeg = this.root.getChild("右腿");
        this.leftLeg = this.root.getChild("左腿");
    }

    /** 把刀鞘对到刀身上（照旧模型：刀鞘是刀的子树，不补偿就会跟着刀甩）。 */
    private void alignSheathToBlade() {
        this.sheath.x = SHEATH_REST_X + SHEATH_ON_BLADE_DX;
    }

    /** 按源骨骼名取部件（残影快照用，照旧模型的 part(String)）。 */
    public ModelPart part(String name) {
        for (int i = 0; i < PART_NAMES.length; i++) {
            if (PART_NAMES[i].equals(name)) {
                return this.partByIdx(i);
            }
        }
        return null;
    }

    private ModelPart partByIdx(int idx) {
        return switch (idx) {
            case 0 -> this.root;
            case 1 -> this.upperBody;
            case 2 -> this.head;
            case 3 -> this.rightArm;
            case 4 -> this.rightShoulder;
            case 5 -> this.sabre;
            case 6 -> this.sheath;
            case 7 -> this.leftHand;
            case 8 -> this.leftArm;
            case 9 -> this.leftShoulder;
            case 10 -> this.shoulderCloth;
            case 11 -> this.rope;
            case 12 -> this.cape;
            case 13 -> this.skirtGroup;
            case 14 -> this.skirtRight;
            case 15 -> this.skirtLeft;
            case 16 -> this.pants;
            case 17 -> this.rightLeg;
            case 18 -> this.leftLeg;
            case 19 -> this.rightHand;
            default -> null;
        };
    }

    /** 头盔层用：把姿态推到头顶。 */
    public void applyHeadTransform(PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.upperBody.translateAndRotate(poseStack);
        this.head.translateAndRotate(poseStack);
    }

    /** 刀光层用：把姿态推到刀身（照旧模型的 applySaberTransform：整体→上半身→右手→刀）。 */
    public void applySaberTransform(PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.upperBody.translateAndRotate(poseStack);
        this.rightHand.translateAndRotate(poseStack);
        this.rightArm.translateAndRotate(poseStack);
        this.sabre.translateAndRotate(poseStack);
    }

    /** 盔甲层用：旧模型靠它隐藏自带头盔，新模型没有独立头盔骨骼，留空即可。 */
    public void setHelmetEnabled(boolean enabled) {
        this.helmetEnabled = enabled;
    }

    @Override
    public ModelPart root() {
        return this.hierarchyRoot;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        // **每次只播一段动画**（照换模型前那一版 setupAnim 的选择逻辑）。
        // HierarchicalModel.animate 对 ModelPart 是 `+=`，一旦把 18 段全部 animate，
        // 走路 + 待机 + 动作就会叠加到同一批骨骼上，整个模型被加成一坨。
        if (entity.deathTime > 0) {
            this.animateSelected(entity, entity.deathAnimationState, WitherWarlordAnimations.DEATH, ageInTicks);
            this.sheath.visible = false;
            this.applyTransition(entity, ageInTicks);
            return;
        }
        boolean action = this.animateAction(entity, ageInTicks);
        if (!action) {
            if (entity.isDrawAnimating()) {
                this.animateSelected(entity, entity.drawAnimationState, WitherWarlordAnimations.DRAW, ageInTicks);
            } else if (entity.isSheathAnimating()) {
                this.animateSelected(entity, entity.sheathAnimationState, WitherWarlordAnimations.SHEATH, ageInTicks);
            } else if (limbSwingAmount > WALK_THRESHOLD) {
                this.animateSelected(entity, entity.combatWalkAnimationState,
                        (entity.isCombatStance() || entity.isBladeDrawn()) ? WitherWarlordAnimations.COMBAT_WALK
                                : WitherWarlordAnimations.NORMAL_WALK,
                        ageInTicks);
            } else {
                boolean combat = entity.isCombatStance() || entity.isBladeDrawn();
                this.animateSelected(entity, combat ? entity.combatIdleAnimationState : entity.idleAnimationState,
                        combat ? WitherWarlordAnimations.COMBAT_IDLE : WitherWarlordAnimations.NORMAL_IDLE,
                        ageInTicks);
            }
        }
        // 刀鞘可见性 + 对位
        boolean drawFinished = entity.isDrawAnimating()
                && entity.drawAnimationState.getAccumulatedTime() >= 2167L;
        this.sheath.visible = entity.deathTime <= 0 && !entity.isBladeDrawn() && !drawFinished;
        if (this.sheath.visible && !entity.isDrawAnimating()) {
            this.alignSheathToBlade();
        }
        if (action && entity.onGround() && !entity.keepsAuthoredLegs() && limbSwingAmount > WALK_THRESHOLD) {
            // 沿用平时走路的时钟，只替换双腿。过渡快照也要记住实际迈步姿态。
            this.leftLeg.resetPose();
            this.rightLeg.resetPose();
            this.animate(entity.combatWalkAnimationState,
                    (entity.isCombatStance() || entity.isBladeDrawn()) ? COMBAT_WALK_LEGS : NORMAL_WALK_LEGS,
                    ageInTicks);
        }
        this.applyTransition(entity, ageInTicks);
        this.head.yRot += netHeadYaw * (float) (Math.PI / 180.0);
        this.head.xRot += headPitch * (float) (Math.PI / 180.0);
    }

    /** 从已有走路定义中只保留左右腿通道，避免把上半身/整体叠第二遍。 */
    private static AnimationDefinition legsOnly(AnimationDefinition source) {
        AnimationDefinition.Builder builder = AnimationDefinition.Builder.withLength(source.lengthInSeconds());
        if (source.looping()) {
            builder.looping();
        }
        for (Map.Entry<String, List<AnimationChannel>> entry : source.boneAnimations().entrySet()) {
            if (!WALK_LEG_BONES.contains(entry.getKey())) {
                continue;
            }
            for (AnimationChannel channel : entry.getValue()) {
                builder.addAnimation(entry.getKey(), channel);
            }
        }
        return builder.build();
    }

    /** 按当前技能挑**一段**动作播；播完（非循环且超时）返回 false 让调用方回落到走路/待机。 */
    private boolean animateAction(T entity, float ageInTicks) {
        if (entity.isTantrumAnimating()) {
            this.animateSelected(entity, entity.tantrumAnimationState, WitherWarlordAnimations.CHARGE_CALL, ageInTicks);
            return true;
        }
        AnimationState state = null;
        AnimationDefinition definition = null;
        switch (entity.getSkill()) {
            case AbstractWitherWarlord.SKILL_SLASH -> {
                state = entity.slashAnimationState;
                definition = WitherWarlordAnimations.SLASH;
            }
            case AbstractWitherWarlord.SKILL_BACKSTEP -> {
                state = entity.backstepAnimationState;
                definition = WitherWarlordAnimations.BACKSTEP;
            }
            case AbstractWitherWarlord.SKILL_INTOLERABLE -> {
                switch (entity.getBlockPhase()) {
                    case AbstractWitherWarlord.BLOCK_PHASE_DASH -> {
                        state = entity.counterChargeAnimationState;
                        definition = WitherWarlordAnimations.COUNTER_CHARGE;
                    }
                    case AbstractWitherWarlord.BLOCK_PHASE_END -> {
                        state = entity.blockEndAnimationState;
                        definition = WitherWarlordAnimations.BLOCK_END;
                    }
                    case AbstractWitherWarlord.BLOCK_PHASE_HOLD -> {
                        state = entity.blockLoopAnimationState;
                        definition = WitherWarlordAnimations.BLOCK_LOOP;
                    }
                    default -> {
                        state = entity.blockStartAnimationState;
                        definition = WitherWarlordAnimations.BLOCK_START;
                    }
                }
            }
            case AbstractWitherWarlord.SKILL_BLAZING -> {
                state = entity.blazingAnimationState;
                definition = WitherWarlordAnimations.BLAZING;
            }
            case AbstractWitherWarlord.SKILL_ELITE, AbstractWitherWarlord.SKILL_CHARGE -> {
                state = entity.chargeAnimationState;
                definition = WitherWarlordAnimations.CHARGE_CALL;
            }
            case AbstractWitherWarlord.SKILL_HELLFIRE_SLASH -> {
                state = entity.hellfireSlashAnimationState;
                definition = WitherWarlordAnimations.HELLFIRE_SLASH;
            }
            case AbstractWitherWarlord.SKILL_GREAT_LEAP -> {
                state = entity.greatLeapAnimationState;
                definition = WitherWarlordAnimations.GREAT_LEAP;
            }
            case AbstractWitherWarlord.SKILL_CATACLYSM -> {
                state = entity.cataclysmAnimationState;
                definition = WitherWarlordAnimations.CATACLYSM;
            }
            default -> {
            }
        }
        if (state == null || definition == null) {
            return false;
        }
        if (!definition.looping()
                && state.getAccumulatedTime() > (long) (definition.lengthInSeconds() * 1000.0F)) {
            return false;
        }
        this.animateSelected(entity, state, definition, ageInTicks);
        return true;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight,
            int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition 整体 = partdefinition.addOrReplaceChild("整体", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition 上半身 = 整体.addOrReplaceChild("上半身", CubeListBuilder.create().texOffs(95, 16).addBox(-4.0F, -11.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(64, 33).addBox(-4.0F, -10.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.05F))
		.texOffs(95, 32).addBox(-4.0F, -2.2F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.2F)), PartPose.offset(0.0F, -13.0F, 0.0F));

		// 零厚度布片正反两面完全共面，entityCutoutNoCull 会双面都画而互相争深度；
		// 居中加 0.03 模型单位厚度，保留原 UV/位置不变，只消除自身重叠闪烁。
		PartDefinition cube_r1 = 上半身.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(22, 62).mirror().addBox(-1.0F, -7.0F, -1.015F, 3.0F, 7.0F, 0.03F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-3.15F, -3.0F, -2.0F, 0.0F, -0.5236F, -0.2182F));

		PartDefinition cube_r6 = 上半身.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(22, 62).addBox(-2.0F, -7.0F, -1.015F, 3.0F, 7.0F, 0.03F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.15F, -3.0F, -2.0F, 0.0F, 0.5236F, 0.2182F));

		PartDefinition 右手 = 上半身.addOrReplaceChild("右手", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, -9.0F, 0.0F, 0.0F, 0.0F, 0.1309F));

		PartDefinition 右手除了肩甲 = 右手.addOrReplaceChild("右手除了肩甲", CubeListBuilder.create().texOffs(119, 16).addBox(-1.0939F, -0.3606F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(10, 68).addBox(-1.5F, 8.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(-0.9061F, -0.6394F, 0.0F, 0.039F, -0.2807F, 0.4796F));

		PartDefinition right_arm = 右手除了肩甲.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(16, 18).mirror().addBox(-3.0F, -3.0F, -2.0F, 4.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.9061F, 2.6394F, 0.0F));

		PartDefinition cube_r3 = right_arm.addOrReplaceChild("cube_r3", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, -2.0F, 0.0F, 0.0F, 0.0F, -0.4363F));

		PartDefinition 军刀 = 右手除了肩甲.addOrReplaceChild("军刀", CubeListBuilder.create().texOffs(23, 111).addBox(-1.042F, -1.8728F, -2.009F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(19, 98).addBox(-0.042F, -0.8728F, -1.009F, 1.0F, 2.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(0, 72).addBox(0.443F, -0.8728F, -22.009F, 0.03F, 2.0F, 20.0F, new CubeDeformation(0.0F))
		.texOffs(15, 104).addBox(0.443F, -0.8728F, -23.009F, 0.03F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.4743F, 10.4107F, 0.0F, -1.4548F, 1.4764F, -2.7394F));

		PartDefinition 刀鞘 = 军刀.addOrReplaceChild("刀鞘", CubeListBuilder.create().texOffs(58, 96).addBox(0.0F, -1.0F, -25.0F, 1.0F, 2.0F, 22.0F, new CubeDeformation(0.2F)), PartPose.offset(8.958F, 0.1272F, 0.991F));

		PartDefinition 右手肩甲 = 右手.addOrReplaceChild("右手肩甲", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.0599F, -1.9137F, -2.0F, 0.0F, 0.0F, -0.6981F));

		PartDefinition cube_r7 = 右手肩甲.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(61, 70).addBox(-8.0F, -3.0F, -3.5F, 9.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.1538F, 1.2743F, 2.0F, 0.0F, 0.0F, -0.1745F));

		PartDefinition cube_r2 = 右手肩甲.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(56, 40).addBox(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0599F, 1.9137F, 5.75F, 0.0F, 0.0F, -0.4363F));

		PartDefinition cube_r2_1_r1 = cube_r2.addOrReplaceChild("cube_r2_1_r1", CubeListBuilder.create().texOffs(56, 40).addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -0.1F, 0.0F, 0.0F, -0.2182F));

		PartDefinition head = 上半身.addOrReplaceChild("head", CubeListBuilder.create().texOffs(79, 0).addBox(-4.0F, -6.0F, -3.8F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -12.0F, 0.0F));

		PartDefinition cube_r8 = head.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(95, 50).addBox(-4.0F, -3.0F, -3.3F, 8.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 3.0F, -0.0873F, 0.0F, 0.0F));

		PartDefinition 左手 = 上半身.addOrReplaceChild("左手", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0F, -9.0F, 0.0F, 0.0F, 0.0F, -0.1309F));

		PartDefinition left_arm = 左手.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(1.0F, 3.0F, 0.0F));

		PartDefinition 披肩 = 左手.addOrReplaceChild("披肩", CubeListBuilder.create(), PartPose.offset(1.0F, 0.0F, 0.5F));

		PartDefinition 披肩_r1 = 披肩.addOrReplaceChild("披肩_r1", CubeListBuilder.create().texOffs(43, 64).addBox(-0.1086F, 0.1305F, -2.5F, 4.0F, 17.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, -1.0F, 0.0F, 0.0F, 0.0F, -0.1309F));

		PartDefinition 左手肩甲 = 左手.addOrReplaceChild("左手肩甲", CubeListBuilder.create().texOffs(61, 70).addBox(-0.9062F, -2.1285F, -3.5F, 9.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.3851F, -1.647F, 0.0F, 0.0F, 0.0F, 0.7854F));

		PartDefinition 绳子 = 左手肩甲.addOrReplaceChild("绳子", CubeListBuilder.create(), PartPose.offsetAndRotation(4.6149F, 4.647F, -1.25F, -0.131F, 0.0433F, -0.0057F));

		PartDefinition cube_r9 = 绳子.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(28, 98).addBox(0.0F, -7.0F, -1.015F, 1.0F, 7.0F, 0.03F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.5F, 0.0F, 0.2F, 0.0726F, -0.0603F, 2.5709F));

		PartDefinition cube_r10 = 绳子.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(28, 98).addBox(0.0F, -7.0F, -1.015F, 1.0F, 7.0F, 0.03F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.25F, 0.0823F, -0.0201F, 2.3558F));

		PartDefinition cube_r4 = 左手肩甲.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(56, 40).mirror().addBox(-3.0F, -2.5F, -0.5F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(1.6149F, 2.647F, 3.75F, 0.0F, 0.0F, 0.4363F));

		PartDefinition cube_r4_1_r1 = cube_r4.addOrReplaceChild("cube_r4_1_r1", CubeListBuilder.create().texOffs(56, 40).mirror().addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-1.5F, -1.0F, -0.1F, 0.0F, 0.0F, 0.2182F));

		PartDefinition cube_r11 = cube_r4.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(41, 86).addBox(-4.6322F, -5.1669F, 0.1376F, 8.0F, 8.0F, 0.03F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5F, -0.9137F, -6.3074F, -3.0265F, -0.0923F, 2.2408F));

		PartDefinition cube_r5 = cube_r4.addOrReplaceChild("cube_r5", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.4363F));

		PartDefinition 披风 = 上半身.addOrReplaceChild("披风", CubeListBuilder.create().texOffs(0, 33).addBox(-8.0F, 0.0F, -4.0F, 16.0F, 22.0F, 4.0F, new CubeDeformation(-0.1F))
		.texOffs(35, 7).addBox(-8.0F, 0.0F, -4.0F, 16.0F, 22.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -10.0F, 3.0F, 0.2182F, 0.0F, 0.0F));

		PartDefinition 裙甲组 = 整体.addOrReplaceChild("裙甲组", CubeListBuilder.create(), PartPose.offset(0.0F, -13.0F, 0.0F));

		PartDefinition 裙甲右 = 裙甲组.addOrReplaceChild("裙甲右", CubeListBuilder.create(), PartPose.offset(-2.0F, 2.0F, 0.0F));

		PartDefinition cube_r12 = 裙甲右.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(64, 49).addBox(-7.0F, -11.0F, -1.0F, 8.0F, 11.0F, 4.0F, new CubeDeformation(0.099F)), PartPose.offsetAndRotation(3.0F, 8.0F, -1.0F, 0.0F, 0.0F, 0.1745F));

		PartDefinition cube_r13 = 裙甲右.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(97, 62).addBox(-7.0F, -4.0F, -1.0F, 8.0F, 4.0F, 5.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, 1.0F, -1.5F, 0.0F, 0.0F, -1.0472F));

		PartDefinition 裙甲左 = 裙甲组.addOrReplaceChild("裙甲左", CubeListBuilder.create(), PartPose.offset(2.0F, 0.0F, -1.0F));

		PartDefinition cube_r14 = 裙甲左.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(97, 62).mirror().addBox(-2.6699F, -1.5F, -1.0F, 8.0F, 4.0F, 5.0F, new CubeDeformation(-0.1F)).mirror(false), PartPose.offsetAndRotation(3.0F, 3.0F, -0.5F, 0.0F, 0.0F, 1.0472F));

		PartDefinition cube_r15 = 裙甲左.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(40, 49).mirror().addBox(-1.0F, -11.0F, -1.0F, 8.0F, 11.0F, 4.0F, new CubeDeformation(0.1F)).mirror(false), PartPose.offsetAndRotation(-3.0F, 10.0F, 0.0F, 0.0F, 0.0F, -0.1745F));

		PartDefinition 裤子 = 整体.addOrReplaceChild("裤子", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, 1.0F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, 0.0F));

		PartDefinition cube_r16 = 裤子.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(91, 86).addBox(-2.0F, -1.0F, -0.115F, 4.0F, 12.0F, 0.03F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.0F, -2.0F, -0.0436F, 0.0F, 0.0F));

		PartDefinition 右腿 = 整体.addOrReplaceChild("右腿", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.0F, -11.0F, 0.0F, 0.0F, 0.0F, -0.0436F));

		PartDefinition cube_r17 = 右腿.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(79, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0873F));

		PartDefinition cube_r18 = 右腿.addOrReplaceChild("cube_r18", CubeListBuilder.create().texOffs(10, 61).addBox(-2.0F, 8.2F, -1.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, -1.0F, -0.5F, 0.0F, 0.0F, 0.0873F));

		PartDefinition 左腿 = 整体.addOrReplaceChild("左腿", CubeListBuilder.create(), PartPose.offsetAndRotation(2.0F, -11.0F, 0.0F, 0.0F, 0.0F, 0.0436F));

		PartDefinition cube_r19 = 左腿.addOrReplaceChild("cube_r19", CubeListBuilder.create().texOffs(10, 61).addBox(-2.0F, 8.2F, -1.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, -1.0F, -0.5F, 0.0F, 0.0F, -0.0873F));

		PartDefinition cube_r20 = 左腿.addOrReplaceChild("cube_r20", CubeListBuilder.create().texOffs(79, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, -0.0873F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}
}
