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

/**
 * 凌翅（SoarWing）模型。结构照用户 2026-11-27 给的 Blockbench 导出，
 * 只把中文部件名换成英文（原文件名带 "/" 和中文，无法直接编译），关键帧与 cube 数据一字未改。
 */
public class SoarWingModel<T extends cn.blockforge.generated.goetysupreme.entity.SoarWingServant> extends HierarchicalModel<T> {

	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("goety_supreme", "soar_wing"), "main");
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart l_jaw;
	private final ModelPart r_jaw;
	private final ModelPart spine;
	private final ModelPart tail;
	private final ModelPart tail2;
	private final ModelPart tail3;
	private final ModelPart sting;
	private final ModelPart l_wing;
	private final ModelPart l_wing_joint;
	private final ModelPart r_wing;
	private final ModelPart r_wing_joint;

	public SoarWingModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.head = this.body.getChild("head");
		this.l_jaw = this.head.getChild("l_jaw");
		this.r_jaw = this.head.getChild("r_jaw");
		this.spine = this.body.getChild("spine");
		this.tail = this.spine.getChild("tail");
		this.tail2 = this.tail.getChild("tail2");
		this.tail3 = this.tail2.getChild("tail3");
		this.sting = this.tail3.getChild("sting");
		this.l_wing = this.body.getChild("l_wing");
		this.l_wing_joint = this.l_wing.getChild("l_wing_joint");
		this.r_wing = this.body.getChild("r_wing");
		this.r_wing_joint = this.r_wing.getChild("r_wing_joint");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 3.5858F, -1.4142F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 0.435F, -2.435F));

		PartDefinition l_jaw = head.addOrReplaceChild("l_jaw", CubeListBuilder.create().texOffs(90, 182).addBox(-6.0F, -3.0F, -12.0F, 6.0F, 6.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(103, 0).mirror().addBox(-5.0F, -3.0F, -12.0F, 2.0F, 6.0F, 12.0F, new CubeDeformation(-0.02F)).mirror(false), PartPose.offset(1.0F, -1.0F, -11.0F));

		PartDefinition r_jaw = head.addOrReplaceChild("r_jaw", CubeListBuilder.create().texOffs(90, 164).addBox(0.0F, -3.0F, -12.0F, 6.0F, 6.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(103, 0).addBox(3.0F, -3.0F, -12.0F, 2.0F, 6.0F, 12.0F, new CubeDeformation(-0.02F)), PartPose.offset(-1.0F, -1.0F, -11.0F));

		PartDefinition spine = body.addOrReplaceChild("spine", CubeListBuilder.create().texOffs(238, 234).addBox(-6.0F, -19.0F, 0.0F, 12.0F, 6.0F, 11.0F, new CubeDeformation(0.1F))
		.texOffs(216, 91).addBox(-5.0F, -16.4F, 12.0F, 10.0F, 7.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(216, 46).addBox(0.0F, -21.0F, 10.0F, 0.0F, 3.0F, 30.0F, new CubeDeformation(0.0F))
		.texOffs(210, 150).addBox(-1.0F, -17.99F, 10.0F, 2.0F, 2.0F, 30.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.435F, -13.435F));

		PartDefinition tail = spine.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(210, 118).addBox(-1.0F, -0.99F, 0.0F, 2.0F, 2.0F, 30.0F, new CubeDeformation(0.0F))
		.texOffs(0, 226).addBox(0.0F, -3.0F, 1.0F, 0.0F, 2.0F, 30.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -17.0F, 40.0F));

		PartDefinition tail2 = tail.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(100, 239).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(134, 239).addBox(0.0F, -3.0F, 0.0F, 0.0F, 2.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 30.0F));

		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(60, 226).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(164, 239).addBox(0.0F, -2.0F, 0.0F, 0.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 15.0F));

		PartDefinition sting = tail3.addOrReplaceChild("sting", CubeListBuilder.create().texOffs(184, 239).addBox(-2.0F, -2.0F, 19.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(60, 239).addBox(0.0F, -1.0F, 1.0F, 0.0F, 2.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 9.0F));

		PartDefinition cube_r1 = sting.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(-6, 13).addBox(-3.0F, 0.0F, -1.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, 23.0F, 0.0F, 0.6109F, 1.5708F));

		PartDefinition cube_r2 = sting.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(-6, 13).mirror().addBox(-3.0F, 0.0F, -1.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.0F, 24.0F, 0.0F, -0.3927F, 1.5708F));

		PartDefinition cube_r3 = sting.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(-6, 13).addBox(-3.0F, 0.0F, -1.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, 0.0F, 24.0F, 0.0F, 0.2618F, 0.0F));

		PartDefinition cube_r4 = sting.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(-6, 13).mirror().addBox(-3.0F, 0.0F, -1.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-2.0F, 0.0F, 24.0F, 0.0F, -0.2618F, 0.0F));

		PartDefinition l_wing = body.addOrReplaceChild("l_wing", CubeListBuilder.create().texOffs(294, 13).mirror().addBox(-9.0F, -0.8F, 1.0F, 2.0F, 2.0F, 45.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 118).mirror().addBox(-27.0F, -0.5F, -1.0F, 18.0F, 1.0F, 45.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(3, 164).mirror().addBox(-8.0F, -0.5F, 1.0F, 12.0F, 1.0F, 30.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 0).mirror().addBox(-29.0F, -0.8F, 1.0F, 2.0F, 2.0F, 57.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(210, 182).addBox(-28.0F, -2.0F, -6.0F, 32.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, -1.565F, -7.435F));

		PartDefinition cube_r5 = l_wing.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(-7, 0).addBox(-4.0F, 0.0F, -1.5F, 4.0F, 0.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-27.9F, 0.2F, 58.5F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r6 = l_wing.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(-7, 0).addBox(-4.0F, 0.0F, -1.5F, 4.0F, 0.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-7.9F, 0.2F, 46.5F, 0.0F, -0.2618F, 0.0F));

		PartDefinition l_wing_joint = l_wing.addOrReplaceChild("l_wing_joint", CubeListBuilder.create().texOffs(238, 224).mirror().addBox(-21.0F, -1.6F, -2.0F, 20.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(7, 0).mirror().addBox(-24.0F, -1.0F, -4.0F, 4.0F, 0.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(118, 82).mirror().addBox(-15.0F, -0.5F, 5.0F, 14.0F, 1.0F, 35.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(7, 0).mirror().addBox(-24.0F, 0.0F, -4.0F, 4.0F, 0.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(163, 201).mirror().addBox(-17.0F, -1.0F, 5.0F, 2.0F, 2.0F, 36.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-27.0F, 0.6F, -4.0F));

		PartDefinition cube_r7 = l_wing_joint.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(-7, 0).addBox(-4.0F, 0.0F, -0.5F, 4.0F, 0.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-15.9F, 0.0F, 40.5F, 0.0F, -0.1309F, 0.0F));

		PartDefinition r_wing = body.addOrReplaceChild("r_wing", CubeListBuilder.create().texOffs(294, 13).addBox(7.0F, -0.8F, 5.0F, 2.0F, 2.0F, 45.0F, new CubeDeformation(0.0F))
		.texOffs(0, 118).addBox(9.0F, -0.5F, 3.0F, 18.0F, 1.0F, 45.0F, new CubeDeformation(0.0F))
		.texOffs(3, 164).addBox(-4.0F, -0.5F, 5.0F, 12.0F, 1.0F, 30.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(27.0F, -0.8F, 5.0F, 2.0F, 2.0F, 57.0F, new CubeDeformation(0.0F))
		.texOffs(210, 182).mirror().addBox(-4.0F, -2.0F, -2.0F, 32.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.0F, -1.565F, -11.435F));

		PartDefinition cube_r8 = r_wing.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(-7, 0).mirror().addBox(0.0F, 0.0F, -0.5F, 4.0F, 0.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(28.1F, 0.2F, 60.5F, 0.0F, 0.3491F, 0.0F));

		PartDefinition cube_r9 = r_wing.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(-7, 0).mirror().addBox(0.0F, 0.0F, 0.5F, 4.0F, 0.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(7.1F, 0.2F, 48.5F, 0.0F, 0.2618F, 0.0F));

		PartDefinition r_wing_joint = r_wing.addOrReplaceChild("r_wing_joint", CubeListBuilder.create().texOffs(238, 224).addBox(1.0F, -1.5F, -1.0F, 20.0F, 3.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(7, 0).addBox(20.6F, -1.0F, -3.0F, 4.0F, 0.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(7, 0).addBox(20.6F, 0.0F, -3.0F, 4.0F, 0.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(163, 201).addBox(15.0F, -1.0F, 6.0F, 2.0F, 2.0F, 36.0F, new CubeDeformation(0.0F))
		.texOffs(118, 82).addBox(1.0F, -0.5F, 6.0F, 14.0F, 1.0F, 35.0F, new CubeDeformation(0.0F)), PartPose.offset(27.0F, 0.5F, -1.0F));

		PartDefinition cube_r10 = r_wing_joint.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(-7, 0).mirror().addBox(-1.0F, 0.0F, 0.5F, 4.0F, 0.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(16.1F, 0.0F, 40.5F, 0.0F, 0.1309F, 0.0F));

		return LayerDefinition.create(meshdefinition, 512, 512);
	}


    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        // 过渡状态必须每个实体一份：模型实例被所有同类型实体共享，
        // 用模型字段会出现「一只切待机，其他凌翅跟着同一姿势」。
        TransState st = this.transStates.computeIfAbsent(entity, e -> new TransState());
        float[][] prevPose = this.capturePose();
        this.root().getAllParts().forEach(ModelPart::resetPose);
        // 照 NamelessWitherModel：对每个动画 state 都 animate，实体侧 startOnlyAnimation
        // 只让当前 state 计时、其余 stop，所以只有当前动画会真正驱动骨骼。
        this.animate(entity.flyAnimationState, cn.blockforge.generated.goetysupreme.animation.SoarWingAnimation.FLY, ageInTicks);
        this.animate(entity.divePrepareAnimationState, cn.blockforge.generated.goetysupreme.animation.SoarWingAnimation.DIVE_PREPARE, ageInTicks);
        this.animate(entity.diveAnimationState, cn.blockforge.generated.goetysupreme.animation.SoarWingAnimation.DIVE, ageInTicks);
        this.animate(entity.diveEndAnimationState, cn.blockforge.generated.goetysupreme.animation.SoarWingAnimation.DIVE_END, ageInTicks);
        this.animate(entity.glideAnimationState, cn.blockforge.generated.goetysupreme.animation.SoarWingAnimation.GLIDE, ageInTicks);
        this.animate(entity.windBladeAnimationState, cn.blockforge.generated.goetysupreme.animation.SoarWingAnimation.WIND_BLADE, ageInTicks);
        this.animate(entity.wailAnimationState, cn.blockforge.generated.goetysupreme.animation.SoarWingAnimation.WAIL_SUMMON, ageInTicks);
        this.animate(entity.bannerAnimationState, cn.blockforge.generated.goetysupreme.animation.SoarWingAnimation.BANNER_REST, ageInTicks);
        this.animate(entity.deathAnimationState, cn.blockforge.generated.goetysupreme.animation.SoarWingAnimation.CRASH_DEATH, ageInTicks);
        this.animate(entity.biteAnimationState, cn.blockforge.generated.goetysupreme.animation.SoarWingAnimation.BITE, ageInTicks);
        this.animate(entity.bannerCosAnimationState, cn.blockforge.generated.goetysupreme.animation.SoarWingAnimation.BANNER_COS, ageInTicks);
        this.animate(entity.bannerReleaseAnimationState, cn.blockforge.generated.goetysupreme.animation.SoarWingAnimation.BANNER_RELEASE, ageInTicks);

        // 旗帜：BANNER_REST 的 body 自带 88px（5.5 格）抬高 + -90° 横躺。
        // 实体侧 tickBanner 缓缓落地，模型保留这段抬高 → 旗帜挂在落地后的凌翅上方 5.5 格。

        // 动画切换的那一帧，用上一帧姿势做几刻过渡，避免骨骼硬切
        net.minecraft.world.entity.AnimationState anim = entity.currentAnimState();
        if (anim != st.lastAnimState) {
            boolean enteringDiveEnd = anim == entity.diveEndAnimationState
                    && st.lastAnimState != entity.diveEndAnimationState;
            boolean enteringDive = anim == entity.diveAnimationState
                    && st.lastAnimState != entity.diveAnimationState;
            st.lastAnimState = anim;
            st.transitionPose = copyPose(prevPose);
            st.transitionStartAge = -1.0F;
            st.transitionTicks = enteringDive ? DIVE_TRANSITION_TICKS : TRANSITION_TICKS;
            st.rollActive = enteringDiveEnd;
            if (enteringDiveEnd) {
                // 进俯冲收尾这一刻，身体还停在 DIVE 的滚转角上（0~720° 循环）。
                // DIVE_END 动画的 body Z 写死是 0°，不能靠 4 刻过渡硬抽回去，
                // 这里单独记下起点，整个 DIVE_END 期间匀速正向补完到最近的 360° 倍数。
                int bodyIndex = this.cachedParts().indexOf(this.body);
                st.rollFromRad = (bodyIndex >= 0 && prevPose != null && bodyIndex < prevPose.length)
                        ? prevPose[bodyIndex][2]
                        : 0.0F;
                float fromDeg = st.rollFromRad * net.minecraft.util.Mth.RAD_TO_DEG;
                float destDeg = net.minecraft.util.Mth.ceil(fromDeg / 360.0F) * 360.0F;
                st.rollDestRad = destDeg * net.minecraft.util.Mth.DEG_TO_RAD;
                st.rollStartAge = ageInTicks;
            }
        }
        this.applyTransition(ageInTicks, st);
        this.applyDiveRoll(ageInTicks, st);
    }

    /** 动画切换时的过渡时长（刻），照 WitherWarlordModel 的 TRANSITION_TICKS。 */
    private static final int TRANSITION_TICKS = 4;

    /**
     * 「准备俯冲 → 俯冲」这一下的过渡时长（刻）。
     *
     * <p>DIVE_PREPARE 的末帧是「身体低头 45° + pos(0, 1.38, −21.86)」（前伸 1.37 格），
     * DIVE 的第 0 帧是「平飞 + pos 全 0」。用 4 刻过渡的话，那 0.2 秒里身体是往后
     * 「缩回来」的，看起来像准备俯冲结束后先愣一下再冲。这里单独压到 2 刻。</p>
     */
    private static final int DIVE_TRANSITION_TICKS = 0;

    /** 俯冲收尾的滚转补完时长（刻）：DIVE_END 动画 length 0.875s = 17.5 刻，取整 18。 */
    private static final float DIVE_ROLL_TICKS = 18.0F;

    /**
     * 动画过渡状态：<b>每个实体一份</b>。
     *
     * <p>{@code MobRenderer} 的模型实例是所有同类型实体共享的，这些状态如果放模型字段，
     * 一只凌翅切动画就会污染另一只（表现就是「一只切待命，其他凌翅也跟着同一姿势」）。</p>
     */
    private static final class TransState {
        private net.minecraft.world.entity.AnimationState lastAnimState;
        private float[][] transitionPose;
        private float transitionStartAge = -1.0F;
        private int transitionTicks = TRANSITION_TICKS;
        private boolean rollActive;
        private float rollFromRad;
        private float rollDestRad;
        private float rollStartAge;
    }

    private final java.util.Map<T, TransState> transStates = new java.util.WeakHashMap<>();

    private java.util.List<ModelPart> cachedParts;
    private float[][] prevBuffer;

    private java.util.List<ModelPart> cachedParts() {
        if (this.cachedParts == null) {
            this.cachedParts = this.root().getAllParts()
                    .collect(java.util.stream.Collectors.toList());
        }
        return this.cachedParts;
    }

    /** 每帧复用同一个 buffer，不再每帧 new float[n][6]。 */
    private float[][] capturePose() {
        java.util.List<ModelPart> parts = this.cachedParts();
        if (this.prevBuffer == null || this.prevBuffer.length != parts.size()) {
            this.prevBuffer = new float[parts.size()][6];
        }
        for (int i = 0; i < parts.size(); i++) {
            ModelPart p = parts.get(i);
            this.prevBuffer[i][0] = p.xRot;
            this.prevBuffer[i][1] = p.yRot;
            this.prevBuffer[i][2] = p.zRot;
            this.prevBuffer[i][3] = p.x;
            this.prevBuffer[i][4] = p.y;
            this.prevBuffer[i][5] = p.z;
        }
        return this.prevBuffer;
    }

    /** 只在动画切换那一刻拷贝一次（不频繁），避免和每帧复用的 prevBuffer 共用同一块内存。 */
    private float[][] copyPose(float[][] src) {
        if (src == null) {
            return null;
        }
        float[][] dst = new float[src.length][];
        for (int i = 0; i < src.length; i++) {
            dst[i] = java.util.Arrays.copyOf(src[i], 6);
        }
        return dst;
    }

    private void blendFromPose(float[][] from, float w, TransState st) {
        if (from == null) {
            return;
        }
        java.util.List<ModelPart> parts = this.cachedParts();
        for (int i = 0; i < parts.size() && i < from.length; i++) {
            ModelPart p = parts.get(i);
            p.xRot = blendAngleShortest(from[i][0], p.xRot, w);
            p.yRot = blendAngleShortest(from[i][1], p.yRot, w);
            if (p == this.body) {
                // 俯冲收尾期间 body 的 Z 由 applyDiveRoll 按整段 18 刻补完，
                // 不能让 4 刻过渡也去写它（两边同时写就是那一下「啪」）。
                if (!st.rollActive) {
                    p.zRot = blendRollForward(from[i][2], p.zRot, w);
                }
            } else {
                p.zRot = blendAngleShortest(from[i][2], p.zRot, w);
            }
            p.x = from[i][3] + (p.x - from[i][3]) * w;
            p.y = from[i][4] + (p.y - from[i][4]) * w;
            p.z = from[i][5] + (p.z - from[i][5]) * w;
        }
    }

    /** 最短路径角度混合：差值规约到 [-180°, 180°]，小角度部件不会绕远路。 */
    private static float blendAngleShortest(float from, float to, float w) {
        float diff = net.minecraft.util.Mth.wrapDegrees(
                (to - from) * net.minecraft.util.Mth.RAD_TO_DEG) * net.minecraft.util.Mth.DEG_TO_RAD;
        return from + diff * w;
    }

    /** 正向滚转补完：差值归一到 [0°, 360°)，让 540° → 0° 走成 540° → 720°（顺转 180°）。 */
    private static float blendRollForward(float from, float to, float w) {
        float diffDeg = (to - from) * net.minecraft.util.Mth.RAD_TO_DEG;
        diffDeg -= 360.0F * (float) Math.floor(diffDeg / 360.0F);
        return from + diffDeg * net.minecraft.util.Mth.DEG_TO_RAD * w;
    }

    /** 按 ageInTicks 计时，帧率变化不会改变过渡快慢。 */
    private void applyTransition(float ageInTicks, TransState st) {
        if (st.transitionPose == null) {
            return;
        }
        // transitionTicks <= 0 = 这一下不做混合（直接切），避免除 0。
        if (st.transitionTicks <= 0) {
            st.transitionPose = null;
            st.transitionStartAge = -1.0F;
            return;
        }
        if (st.transitionStartAge < 0.0F) {
            st.transitionStartAge = ageInTicks;
        }
        float w = Math.min(1.0F, (ageInTicks - st.transitionStartAge) / st.transitionTicks);
        this.blendFromPose(st.transitionPose, w, st);
        if (w >= 1.0F) {
            st.transitionPose = null;
            st.transitionStartAge = -1.0F;
        }
    }

    /**
     * 俯冲收尾的滚转补完：从撞到目标那一刻的滚转角，整段 DIVE_END（18 刻）匀速转到
     * 最近的 360° 倍数。转完视觉上就是 0°，接 GLIDE 时 wrapDegrees 正好等价、不跳。
     */
    private void applyDiveRoll(float ageInTicks, TransState st) {
        if (!st.rollActive) {
            return;
        }
        float w = net.minecraft.util.Mth.clamp(
                (ageInTicks - st.rollStartAge) / DIVE_ROLL_TICKS, 0.0F, 1.0F);
        this.body.zRot = st.rollFromRad + (st.rollDestRad - st.rollFromRad) * w;
        if (w >= 1.0F) {
            st.rollActive = false;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight,
            int packedOverlay, float red, float green, float blue, float alpha) {
        body.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
