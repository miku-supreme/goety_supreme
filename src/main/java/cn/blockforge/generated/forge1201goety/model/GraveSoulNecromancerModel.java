package cn.blockforge.generated.goetysupreme.model;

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
import net.minecraft.util.Mth;
import cn.blockforge.generated.goetysupreme.entity.GraveSoulNecromancerServant;

/** 以用户Java为基准，仅补bbmodel导出遗漏的皇冠中心拉伸；UV和动画不变。 */
public class GraveSoulNecromancerModel extends HierarchicalModel<GraveSoulNecromancerServant> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath("goety_supreme", "haunt_necromancer"), "main");
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart crown;
    private final ModelPart arm;
    private final ModelPart ball;
    private final ModelPart arm2;

    // ---- 动画衔接过渡（照 GreenSmithModel 的 6 刻 smoothstep 混合，用户 2026-12-07）----
    /** 走路↔待机↔警觉↔技能之间切换时的过渡刻数。 */
    private static final int TRANSITION_TICKS = 6;
    private static final int STATE_IDLE = 0;
    private static final int STATE_WALK = 1;
    private static final int STATE_ALERT = 2;
    private static final int STATE_ACTION = 3;

    private java.util.List<ModelPart> poseParts;
    /** 上一帧的最终姿势（切换时拿它当过渡起点）。 */
    private float[][] lastPose;
    private float[][] blendFrom;
    private int blendTicks;
    private int lastState = -1;

    private void ensurePoseBuffers() {
        if (this.poseParts == null) {
            this.poseParts = this.root().getAllParts().toList();
        }
    }

    private float[][] capturePose() {
        float[][] out = new float[this.poseParts.size()][];
        for (int i = 0; i < out.length; i++) {
            ModelPart part = this.poseParts.get(i);
            out[i] = new float[] {part.x, part.y, part.z, part.xRot, part.yRot, part.zRot};
        }
        return out;
    }

    /** 把 {@code from} 的姿势按权重 {@code t} 混进当前姿势。 */
    private void applyBlend(float[][] from, float t) {
        for (int i = 0; i < this.poseParts.size(); i++) {
            ModelPart part = this.poseParts.get(i);
            float[] f = from[i];
            part.x = Mth.lerp(t, f[0], part.x);
            part.y = Mth.lerp(t, f[1], part.y);
            part.z = Mth.lerp(t, f[2], part.z);
            part.xRot = Mth.lerp(t, f[3], part.xRot);
            part.yRot = Mth.lerp(t, f[4], part.yRot);
            part.zRot = Mth.lerp(t, f[5], part.zRot);
        }
    }

    public GraveSoulNecromancerModel(ModelPart root) {
        this.root = root;
        ModelPart graveSoul = root.getChild("grave_soul");
        this.body = graveSoul.getChild("body");
        this.tail = body.getChild("tail");
        this.crown = body.getChild("crown");
        this.arm = body.getChild("arm");
        this.ball = arm.getChild("ball");
        this.arm2 = body.getChild("arm2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition graveSoul = root.addOrReplaceChild("grave_soul", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition body = graveSoul.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.0F, -3.0F, -3.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-2.0F, -20.0F, 2.0F));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(32, 9)
                        .addBox(-1.5F, 0.5985F, -2.0895F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(32, 0).addBox(-2.5F, -0.3015F, -3.0895F, 5.0F, 4.0F, 5.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 5.0F, 1.0F, 0.1745F, 0.0F, 0.0F));
        // bbmodel：上层stretch=1.25，下层=1.125，围绕各8方块中心拉伸。
        // (8 * stretch - 8) / 2：补回导出遗漏的1和0.5；UV仍使用原8方块展开。
        body.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(0, 32)
                        .addBox(-4.0F, -3.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.0F))
                        .texOffs(0, 16).addBox(-4.0F, -1.0F, -4.0F, 8.0F, 8.0F, 8.0F,
                                new CubeDeformation(0.5F)),
                PartPose.offset(0.0F, -3.0F, 1.0F));
        PartDefinition arm = body.addOrReplaceChild("arm", CubeListBuilder.create(),
                PartPose.offset(5.0F, -1.0F, 0.0F));
        arm.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(32, 16)
                        .addBox(-0.4F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 6.0F, -3.0F, -0.3491F, 0.0F, 0.0F));
        PartDefinition ball = arm.addOrReplaceChild("ball", CubeListBuilder.create(),
                PartPose.offset(1.0F, 9.0F, -5.0F));
        ball.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(34, 27)
                        .addBox(-2.0F, -3.0F, -1.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 1.0F, 1.0F, 0.6981F, 0.0F, 0.0F));
        PartDefinition arm2 = body.addOrReplaceChild("arm2", CubeListBuilder.create(),
                PartPose.offset(-5.0F, -1.0F, 0.0F));
        arm2.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(32, 16)
                        .addBox(-1.6F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 6.0F, -3.0F, -0.3491F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack pose,
            com.mojang.blaze3d.vertex.VertexConsumer consumer, int light, int overlay,
            float red, float green, float blue, float alpha) {
        // 与用户Java导出一致：从墓灵骨骼递归绘制，不拆成多套深度缓冲。
        root.getChild("grave_soul").render(pose, consumer, light, overlay, red, green, blue, alpha);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(GraveSoulNecromancerServant entity, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.ensurePoseBuffers();

        boolean actionAnimation = entity.attackAnimationState.isStarted()
                || entity.summonAnimationState.isStarted()
                || entity.spellAnimationState.isStarted();
        boolean walking = !actionAnimation && entity.walkAnimation.isMoving();
        boolean alerting = !actionAnimation && !walking && entity.isAlerting();
        // 状态变了就用上一帧最终姿势当过渡起点，抹平「走路→待机/警觉/技能」的硬切。
        int state = actionAnimation ? STATE_ACTION
                : walking ? STATE_WALK
                : alerting ? STATE_ALERT
                : STATE_IDLE;
        if (state != this.lastState) {
            if (this.lastPose != null) {
                this.blendFrom = this.lastPose;
                this.blendTicks = TRANSITION_TICKS;
            }
            this.lastState = state;
        }

        entity.walkAnimationState.animateWhen(walking, entity.tickCount);
        entity.alertAnimationState.animateWhen(alerting, entity.tickCount);
        entity.idleAnimationState.animateWhen(!actionAnimation && !walking && !alerting, entity.tickCount);
        if (walking) {
            this.animate(entity.walkAnimationState, GraveSoulNecromancerAnimation.WALK, ageInTicks, 1.0F);
        } else if (alerting) {
            this.animate(entity.alertAnimationState, GraveSoulNecromancerAnimation.ALERT, ageInTicks, 1.0F);
        } else if (!actionAnimation) {
            this.animate(entity.idleAnimationState, GraveSoulNecromancerAnimation.IDLE, ageInTicks, 1.0F);
        }

        this.animate(entity.attackAnimationState, GraveSoulNecromancerAnimation.THROW_BALL, ageInTicks, 1.0F);
        this.animate(entity.summonAnimationState, GraveSoulNecromancerAnimation.SUMMON_CHILD, ageInTicks, 1.0F);

        // 过渡：上一帧姿势 → 当前动画姿势，smoothstep 缓动（与 GreenSmithModel 同一套）。
        if (this.blendTicks > 0 && this.blendFrom != null
                && this.blendFrom.length == this.poseParts.size()) {
            float t = 1.0F - (float) this.blendTicks / TRANSITION_TICKS;
            t = t * t * (3.0F - 2.0F * t);
            this.applyBlend(this.blendFrom, t);
            --this.blendTicks;
        }
        this.lastPose = this.capturePose();
    }
}
