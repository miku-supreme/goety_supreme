package cn.blockforge.generated.goetysupreme.model;

import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.ArmedModel;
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
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Vector3f;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.PrismarineSoldier;

/** Prismarine soldier model, ported from the supplied Blockbench model and animation set. */
public final class PrismarineSoldierModel extends HierarchicalModel<PrismarineSoldier> implements ArmedModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "prismarine_soldier"), "main");

    private static final float TRANSITION_TICKS = 6.0F;
    /** BLOCK_COUNTER 片段长 1.0s，留出混入时间后共 22 刻。 */
    private static final float COUNTER_WINDOW_TICKS = 22.0F;
    private static final Vector3f ANIMATION_CACHE = new Vector3f();
    private static final Map<String, AnimationDefinition> CLIPS = Map.ofEntries(
            Map.entry("idle", PrismarineSoldierAnimation.IDLE),
            Map.entry("walk", PrismarineSoldierAnimation.WALK),
            Map.entry("sprint_ranged", PrismarineSoldierAnimation.SPRINT_RANGED),
            Map.entry("aim", PrismarineSoldierAnimation.AIM),
            Map.entry("ranged", PrismarineSoldierAnimation.RANGED_ATTACK),
            Map.entry("aim_release", PrismarineSoldierAnimation.AIM_RELEASE),
            Map.entry("thunder", PrismarineSoldierAnimation.THUNDER),
            Map.entry("sprint_melee", PrismarineSoldierAnimation.SPRINT_MELEE),
            Map.entry("melee", PrismarineSoldierAnimation.MELEE_ATTACK),
            Map.entry("heavy_slam", PrismarineHeavySlamAnimation.HEAVY_SLAM),
            Map.entry("block_start", PrismarineSoldierAnimation.BLOCK_START),
            Map.entry("block_hold", PrismarineSoldierAnimation.BLOCK_HOLD),
            Map.entry("block_counter", PrismarineSoldierAnimation.BLOCK_COUNTER));

    private final ModelPart root;
    private final ModelPart waist;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final Map<PrismarineSoldier, BlendState> blendStates = new WeakHashMap<>();

    private static final class BlendState {
        private String current = "idle";
        private String previous = "idle";
        private float transitionStarted;
        private float clipStarted;
        private float currentTime;
        private float previousTime;
        private float counterUntil;
        private float releaseUntil;
        private boolean wasUsingBow;
        private boolean wasBowAttack;
        private boolean wasBlocking;
        private int attackSequence = -1;
        private int attackAnimation = -1;
        private int attackDurationTicks;
        private float attackStartedAt;
    }

    public PrismarineSoldierModel(ModelPart bakedRoot) {
        this.root = bakedRoot.getChild("root");
        this.waist = this.root.getChild("Waist");
        this.head = this.waist.getChild("Head");
        this.body = this.waist.getChild("Body");
        this.rightArm = this.waist.getChild("Right Arm");
        this.leftArm = this.waist.getChild("Left Arm");
        this.rightLeg = this.root.getChild("Right Leg");
        this.leftLeg = this.root.getChild("Left Leg");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition meshRoot = mesh.getRoot();
        PartDefinition root = meshRoot.addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition waist = root.addOrReplaceChild("Waist", CubeListBuilder.create(),
                PartPose.offset(0.0F, -12.0F, 0.0F));

        PartDefinition head = waist.addOrReplaceChild("Head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 60).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -12.0F, 0.0F));
        PartDefinition helmet = head.addOrReplaceChild("头盔", CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F,
                                new CubeDeformation(0.25F))
                        .texOffs(18, 53).addBox(-4.0F, -11.5F, -4.0F, 8.0F, 3.0F, 8.0F,
                                new CubeDeformation(0.25F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        helmet.addOrReplaceChild("Head_r1", CubeListBuilder.create().texOffs(0, 58)
                        .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -9.5F, -4.3F, 0.0F, 0.0F, 0.7854F));

        PartDefinition body = waist.addOrReplaceChild("Body", CubeListBuilder.create()
                        .texOffs(16, 16).addBox(-4.0F, -12.0F, -2.0F, 8.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("胸甲", CubeListBuilder.create().texOffs(16, 32)
                        .addBox(-4.0F, -12.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition rightArm = waist.addOrReplaceChild("Right Arm", CubeListBuilder.create()
                        .texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offset(-5.0F, -10.0F, 0.0F));
        rightArm.addOrReplaceChild("右臂护甲", CubeListBuilder.create()
                        .texOffs(56, 16).addBox(-4.0F, -2.5F, -2.5F, 4.0F, 5.0F, 5.0F,
                                new CubeDeformation(-0.02F))
                        .texOffs(58, 26).addBox(-1.0F, -3.1F, -3.0F, 1.0F, 3.0F, 6.0F,
                                new CubeDeformation(0.0F))
                        .texOffs(74, 15).addBox(-2.0F, -1.1F, -3.0F, 1.0F, 4.0F, 6.0F,
                                new CubeDeformation(0.0F))
                        .texOffs(64, 8).addBox(-4.5F, 1.9F, -3.0F, 3.0F, 1.0F, 6.0F,
                                new CubeDeformation(0.0F))
                        .texOffs(64, 57).addBox(-1.5F, 9.0F, -2.5F, 2.0F, 2.0F, 5.0F,
                                new CubeDeformation(0.0F))
                        .texOffs(50, 53).addBox(-3.5F, 5.0F, -2.5F, 2.0F, 6.0F, 5.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        waist.addOrReplaceChild("Left Arm", CubeListBuilder.create()
                        .texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(5.0F, -10.0F, 0.0F));
        root.addOrReplaceChild("Right Leg", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offset(-2.0F, -12.0F, 0.0F));
        root.addOrReplaceChild("Left Leg", CubeListBuilder.create()
                        .texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(2.0F, -12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(PrismarineSoldier entity, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
        BlendState state = this.blendStates.computeIfAbsent(entity, ignored -> new BlendState());
        float now = ageInTicks;
        String desired = this.chooseClip(entity, limbSwingAmount, now, state);
        if (!desired.equals(state.current)) {
            state.previous = state.current;
            state.previousTime = state.currentTime;
            state.current = desired;
            state.transitionStarted = now;
            state.clipStarted = now;
        }
        state.currentTime = this.clipTime(state.current, entity, now, state);

        this.root.getAllParts().forEach(ModelPart::resetPose);
        // THUNDER 的根骨骼 Y 关键帧是模型自带的小跳；实体本身已经用物理跳跃把整只士兵
        // 抬到 6 格，这里再叠加会出现“跳两次/落地后又往下掉一截”。动画期间根骨骼的
        // 竖直位移改由实体位置负责，其余骨骼动画照常播放。
        float restRootY = this.root.y;
        float blend = Mth.clamp((now - state.transitionStarted) / TRANSITION_TICKS, 0.0F, 1.0F);
        blend = blend * blend * (3.0F - 2.0F * blend);
        if (blend < 1.0F) {
            // 淡出期间继续推进旧片段，避免攻击起手前的走路/冲刺姿势被冻结成一帧。
            float previousTime = state.previousTime + Math.max(0.0F, now - state.transitionStarted) / 20.0F;
            this.applyClip(state.previous, previousTime, 1.0F - blend);
        }
        this.applyClip(state.current, state.currentTime, blend);
        if ("thunder".equals(state.current) || "thunder".equals(state.previous)) {
            this.root.y = restRootY;
        }
        this.head.yRot += (float) Math.toRadians(netHeadYaw);
        this.head.xRot += (float) Math.toRadians(headPitch);
    }

    private String chooseClip(PrismarineSoldier entity, float movement, float now, BlendState state) {
        boolean usingBow = entity.holdsBow() && entity.isUsingItem();
        boolean bowAttack = entity.isAttackAnimating()
                && entity.getAttackAnimation() == PrismarineSoldier.ATTACK_BOW;
        boolean blocking = entity.isBlockActive();
        if (state.wasUsingBow && !usingBow) {
            state.releaseUntil = now + 10.0F;
        }
        if (state.wasBowAttack && !bowAttack) {
            state.releaseUntil = now + 10.0F;
        }
        if (state.wasBlocking && !blocking) {
            state.counterUntil = now + COUNTER_WINDOW_TICKS;
        }
        state.wasUsingBow = usingBow;
        state.wasBowAttack = bowAttack;
        state.wasBlocking = blocking;

        int sequence = entity.getAttackAnimationSequence();
        if (sequence != state.attackSequence) {
            state.attackSequence = sequence;
            state.attackAnimation = entity.getAttackAnimation();
            state.attackDurationTicks = Math.max(entity.getAttackAnimationTicks(), 1);
            state.attackStartedAt = now;
        }
        boolean localAttackActive = state.attackSequence >= 0
                && now - state.attackStartedAt < state.attackDurationTicks;
        if (state.attackSequence >= 0 && (entity.isAttackAnimating() || localAttackActive)) {
            int animation = state.attackAnimation;
            float elapsed = Math.max(0.0F, now - state.attackStartedAt) / 20.0F;
            if (animation == PrismarineSoldier.ATTACK_BLOCK) {
                return elapsed < PrismarineSoldierAnimation.BLOCK_START.lengthInSeconds()
                        ? "block_start" : "block_hold";
            }
            return switch (animation) {
                case PrismarineSoldier.ATTACK_BOW -> "ranged";
                case PrismarineSoldier.ATTACK_THUNDER -> "thunder";
                case PrismarineSoldier.ATTACK_HEAVY -> "heavy_slam";
                case PrismarineSoldier.ATTACK_SINGLE, PrismarineSoldier.ATTACK_MELEE -> "melee";
                default -> "melee";
            };
        }
        if (usingBow) {
            return "aim";
        }
        if (now < state.counterUntil) {
            return "block_counter";
        }
        if (now < state.releaseUntil) {
            return "aim_release";
        }
        // 部分情况下 walkAnimation 的幅度会被压低到阈值以下，但实体确实在位移；
        // 只要当前有水平速度就仍播放走路/冲刺腿动画，避免“平移滑行”。
        boolean moving = movement > 0.01F
                || entity.getDeltaMovement().horizontalDistanceSqr() > 0.0025D;
        if (moving) {
            // 冲刺片段只在“确实在跑向远处目标”时播放；贴身缠斗或被击退时退回走路动作。
            boolean sprint = entity.wantsSprintAnimation();
            if (entity.holdsBow()) {
                return sprint ? "sprint_ranged" : "walk";
            }
            return sprint ? "sprint_melee" : "walk";
        }
        return "idle";
    }

    public boolean drawsBlade(PrismarineSoldier entity, HumanoidArm arm) {
        BlendState state = this.blendStates.get(entity);
        if (state == null || !entity.isAttackAnimating()) return false;
        if (state.attackAnimation == PrismarineSoldier.ATTACK_HEAVY)
            return arm == entity.getMainArm() && "heavy_slam".equals(state.current);
        if (!"melee".equals(state.current)) return false;
        return swingWindow(state.attackAnimation, arm == entity.getMainArm(), state.currentTime);
    }

    // 对齐 MELEE_ATTACK 双臂关键帧；另一只手随腰部转动不算挥砍。
    static boolean swingWindow(int attack, boolean main, float time) {
        if (main) return (attack == PrismarineSoldier.ATTACK_SINGLE || attack == PrismarineSoldier.ATTACK_MELEE)
                && time >= 0.4167F && time < 0.75F;
        return attack == PrismarineSoldier.ATTACK_MELEE && time >= 0.75F && time <= 1.0417F;
    }

    private boolean isAttackClip(String name) {
        // block_counter 是格挡结束后的独立收招片段，不算攻击片段：
        // 否则它会沿用格挡开始时刻的计时，被永远钉在动画末帧（反击动作“丢失”）。
        return name.equals("ranged") || name.equals("thunder") || name.equals("melee")
                || name.equals("heavy_slam")
                || name.equals("block_start") || name.equals("block_hold");
    }

    private float clipTime(String name, PrismarineSoldier entity, float now, BlendState state) {
        if (name.equals("aim") || name.equals("aim_release")) {
            // 拉弓/收弓都是以“本次使用武器”的起点计时；不能用实体全局 age，
            // 否则超过 0.5 秒片段长度后会落回前段关键帧，看上去像拉满又回到第 0 帧。
            if (name.equals("aim") && "ranged".equals(state.previous)) {
                // 上一发已经放完、目标仍在射程内：继续停在拉满姿态，别从 AIM 第 0 帧
                // （垂弓待机）重新抬手，否则连射看起来就是“射一箭、放下弓、再射”。
                return PrismarineSoldierAnimation.AIM.lengthInSeconds();
            }
            return Math.max(0.0F, now - state.clipStarted) / 20.0F;
        }
        if (name.equals("block_counter") || name.equals("sprint_melee") || name.equals("sprint_ranged")) {
            // 反击与冲刺片段从自身 0 秒姿态起步，避免从走路中段直接切入造成腿部跳变。
            return Math.max(0.0F, now - state.clipStarted) / 20.0F;
        }
        if (this.isAttackClip(name)) {
            if (state.attackSequence >= 0) {
                return Math.max(0.0F, now - state.attackStartedAt) / 20.0F;
            }
            return Math.max(0.0F, (now - state.clipStarted) / 20.0F);
        }
        return now / 20.0F;
    }

    private void applyClip(String name, float timeSeconds, float weight) {
        AnimationDefinition definition = CLIPS.get(name);
        if (definition != null && weight > 0.0F) {
            float time = definition.looping() ? timeSeconds
                    : Mth.clamp(timeSeconds, 0.0F, definition.lengthInSeconds());
            KeyframeAnimations.animate(this, definition, Math.max(0L, (long) (time * 1000.0F)),
                    weight, ANIMATION_CACHE);
        }
    }

    public void translateToHand(HumanoidArm arm, PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.waist.translateAndRotate(poseStack);
        (arm == HumanoidArm.RIGHT ? this.rightArm : this.leftArm).translateAndRotate(poseStack);
        poseStack.translate(0.0F, 10.0F / 16.0F, 0.0F);
    }
}
