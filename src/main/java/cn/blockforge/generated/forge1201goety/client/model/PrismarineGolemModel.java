package cn.blockforge.generated.goetysupreme.client.model;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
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
 * 海晶石巨像模型（用户 2026-12-08 提供 Blockbench 导出）。
 *
 * <p>只做了三处机械调整：包名/类名、`LAYER_LOCATION` 的命名空间，以及把
 * Blockbench 里带空格的分组名（`Right Arm` 等）在<b>字段名</b>上去掉空格——
 * {@link ModelPart#getChild(String)} 里的字符串仍然是原始名字。
 */
public class PrismarineGolemModel<T extends cn.blockforge.generated.goetysupreme.entity.PrismarineGolem>
        extends HierarchicalModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(GeneratedMod.MOD_ID, "prismarine_golem"), "main");

    private final ModelPart root;
    private final ModelPart Waist;
    private final ModelPart Head;
    private final ModelPart eyes;
    private final ModelPart light;
    private final ModelPart right;
    private final ModelPart left;
    private final ModelPart Body;
    private final ModelPart RightArm;
    private final ModelPart LeftArm;
    private final ModelPart RightLeg;
    private final ModelPart LeftLeg;

    public PrismarineGolemModel(ModelPart root) {
        this.root = root.getChild("root");
        this.Waist = this.root.getChild("Waist");
        this.Head = this.Waist.getChild("Head");
        this.eyes = this.Head.getChild("eyes");
        this.light = this.Head.getChild("light");
        this.right = this.Head.getChild("right");
        this.left = this.Head.getChild("left");
        this.Body = this.Waist.getChild("Body");
        this.RightArm = this.Waist.getChild("Right Arm");
        this.LeftArm = this.Waist.getChild("Left Arm");
        this.RightLeg = this.root.getChild("Right Leg");
        this.LeftLeg = this.root.getChild("Left Leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition Waist = root.addOrReplaceChild("Waist", CubeListBuilder.create(), PartPose.offset(0.0F, -20.0F, 0.0F));

        PartDefinition Head = Waist.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(0, 24).addBox(-6.0F, -12.0F, -6.0F, 12.0F, 15.0F, 12.0F, new CubeDeformation(0.25F))
        .texOffs(0, 0).addBox(-6.0F, -12.0F, -6.0F, 12.0F, 12.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -20.0F, 0.0F));

        PartDefinition Head_r1 = Head.addOrReplaceChild("Head_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0.0F, -10.3F, -5.9F, 0.0F, 0.0F, 0.7854F));

        PartDefinition eyes = Head.addOrReplaceChild("eyes", CubeListBuilder.create().texOffs(108, 0).addBox(-5.0F, -2.0F, 0.0F, 10.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -6.0F, -6.01F));

        PartDefinition light = Head.addOrReplaceChild("light", CubeListBuilder.create().texOffs(116, 2).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -4.0F, 6.01F));

        PartDefinition right = Head.addOrReplaceChild("right", CubeListBuilder.create().texOffs(0, 3).addBox(-3.0F, -2.0F, 0.0F, 4.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -7.0F, -6.3F, 0.0F, 0.0F, 0.1745F));

        PartDefinition left = Head.addOrReplaceChild("left", CubeListBuilder.create().texOffs(0, 3).mirror().addBox(-1.0F, -2.0F, 0.0F, 4.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(2.0F, -7.0F, -6.3F, 0.0F, 0.0F, -0.1309F));

        PartDefinition Body = Waist.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(48, 0).addBox(-6.0F, -20.0F, -3.0F, 12.0F, 20.0F, 6.0F, new CubeDeformation(0.2F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition RightArm = Waist.addOrReplaceChild("Right Arm", CubeListBuilder.create().texOffs(72, 26).addBox(-6.0F, -3.0F, -4.0F, 6.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
        .texOffs(84, 0).addBox(-5.0F, -2.0F, -3.0F, 6.0F, 20.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(100, 28).addBox(-5.0F, 8.0F, -3.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.25F)), PartPose.offset(-7.0F, -18.0F, 0.0F));

        PartDefinition LeftArm = Waist.addOrReplaceChild("Left Arm", CubeListBuilder.create().texOffs(72, 26).mirror().addBox(0.0F, -3.0F, -4.0F, 6.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(84, 0).mirror().addBox(-1.0F, -2.0F, -3.0F, 6.0F, 20.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(100, 28).mirror().addBox(-1.0F, 8.0F, -3.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.25F)).mirror(false), PartPose.offset(7.0F, -18.0F, 0.0F));

        PartDefinition RightLeg = root.addOrReplaceChild("Right Leg", CubeListBuilder.create().texOffs(48, 26).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 20.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, -20.0F, 0.0F));

        PartDefinition LeftLeg = root.addOrReplaceChild("Left Leg", CubeListBuilder.create().texOffs(48, 26).mirror().addBox(-3.0F, 0.0F, -3.0F, 6.0F, 20.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(3.0F, -20.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        // 生命周期姿态独占，不能与待机/攻击/雷暴相加。
        if (entity.isDeadOrDying()) {
            entity.deathAnimationState.startIfStopped(entity.tickCount - entity.deathTime);
            this.animate(entity.deathAnimationState, PrismarineGolemAnimation.DEATH, ageInTicks);
            return;
        }
        if (entity.isActivating()) {
            entity.activationAnimationState.startIfStopped(entity.tickCount - entity.getActivationElapsedTicks());
            this.animate(entity.activationAnimationState, PrismarineGolemAnimation.ACTIVATE, ageInTicks);
            return;
        }
        // 姿态机：待机(外八) ↔ 起步过渡(STANDBY_START，外八→直) ↔ 行走 ↔ 停步过渡(STANDBY_END，直→外八)。
        // 这样腿不会在 IDLE/WALK 之间瞬跳（用户 2026-12-08 方案 A）。
        // 待命三兄弟按 Goety 的 isStaying 状态切（照 CoalGolem:730-747 的 STAY_START/IDLE/END）：
        //   刚切到待命 → STANDBY_START(外八→直)；待命中 → STANDBY(loop)；刚解除 → STANDBY_END(直→外八)。
        if (entity.stayTransitionTick > 0) {
            if (entity.isStaying()) {
                this.animate(entity.stayStartAnimationState, PrismarineGolemAnimation.STANDBY_START, ageInTicks);
            } else {
                this.animate(entity.stayEndAnimationState, PrismarineGolemAnimation.STANDBY_END, ageInTicks);
            }
        } else if (entity.isStaying()) {
            this.animate(entity.stayIdleAnimationState, PrismarineGolemAnimation.STANDBY, ageInTicks);
        } else {
            // 参数照 CoalGolemModel:277 的 (2.5F, 20.0F)——巨像体型大，位移缩放要大。
            this.animateWalk(PrismarineGolemAnimation.WALK, limbSwing, limbSwingAmount, 2.5F, 20.0F);
            this.animate(entity.idleAnimationState, PrismarineGolemAnimation.IDLE, ageInTicks);
        }
        this.animate(entity.attackAnimationState, PrismarineGolemAnimation.ATTACK, ageInTicks);
        this.animate(entity.stompAnimationState, PrismarineGolemAnimation.STOMP, ageInTicks);
        this.animate(entity.roarAnimationState, PrismarineGolemAnimation.ROAR, ageInTicks);
        // 雷暴攻击：照 SoarWingServant 的惯例——模型对**三个 state 全部 animate**，
        // 谁 start 谁动（实体侧 startOnlyThunderAnimation 每 tick 只留一个）。
        // 不要在模型里判断 isThundering()，否则任一端状态偏差都会导致整段动画不播。
        this.animate(entity.thunderStartAnimationState,
                PrismarineGolemAnimation.THUNDER_START, ageInTicks);
        this.animate(entity.thunderChargeAnimationState,
                PrismarineGolemAnimation.THUNDER_CHARGE, ageInTicks);
        this.animate(entity.thunderEndAnimationState,
                PrismarineGolemAnimation.THUNDER_END, ageInTicks);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight,
            int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
