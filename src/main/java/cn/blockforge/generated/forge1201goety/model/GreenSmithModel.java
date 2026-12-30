package cn.blockforge.generated.goetysupreme.model;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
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
import cn.blockforge.generated.goetysupreme.entity.AbstractGreenSmith;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.model.GreenSmithModel;

public class GreenSmithModel extends HierarchicalModel<AbstractGreenSmith> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "green_smith"), "main");

    private final ModelPart root;
    private final ModelPart head;

    public GreenSmithModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("skeleton").getChild("上半身").getChild("头");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    /**
     * 厚度为 0 的「平面」部件的实际厚度。
     *
     * <p>Blockbench 导出时会把勋章、裤缝、角这类单片做成 0 厚度立方体。0 厚度意味着
     * 立方体的正反两个面处于同一深度，渲染时深度值打平 → 这就是换新模型后那种
     * 「纹理重叠的闪烁」。给一个极小的厚度把两面分开即可，肉眼看不出来。</p>
     */
    private static final float ZERO_THICKNESS = 0.01F;

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition skeleton = partdefinition.addOrReplaceChild("skeleton", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition 上半身 = skeleton.addOrReplaceChild("上半身", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.0F, -0.2618F, 0.0F));

        PartDefinition 头 = 上半身.addOrReplaceChild("头", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.0F, 0.2618F, 0.0F));

        PartDefinition hat = 头.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 1).addBox(-4.0F, -10.75F, -4.0F, 8.0F, 7.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition horns = hat.addOrReplaceChild("horns", CubeListBuilder.create().texOffs(23, 92).addBox(-9.5F, -37.7F, 0.5F, 19.0F, 8.0F, ZERO_THICKNESS, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition 右手 = 上半身.addOrReplaceChild("右手", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.0F, -10.0F, 0.0F, -1.3963F, 0.2618F, 0.0F));

        PartDefinition 右胳膊 = 右手.addOrReplaceChild("右胳膊", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -2.0F, -2.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(0, 110).addBox(-2.0F, -1.0F, -3.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(-0.5F, 0.0F, -0.5F)), PartPose.offset(0.0F, 0.0F, 1.0F));

        PartDefinition 魔杖 = 右胳膊.addOrReplaceChild("魔杖", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 10.0F, 4.5F, 1.4399F, 0.0F, 0.0F));

        PartDefinition handle = 魔杖.addOrReplaceChild("handle", CubeListBuilder.create().texOffs(60, 39).addBox(0.5F, -16.0F, -19.0F, 1.0F, 24.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, 7.0F, 19.0F));

        PartDefinition group = 魔杖.addOrReplaceChild("group", CubeListBuilder.create().texOffs(52, 28).addBox(2.5F, -18.0F, -21.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F))
        .texOffs(52, 28).addBox(-1.5F, -18.0F, -21.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F))
        .texOffs(31, 57).addBox(-1.5F, -21.0F, -16.0F, 5.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(38, 57).addBox(-1.5F, -17.0F, -21.0F, 5.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, 7.0F, 19.0F));

        PartDefinition 绿豆本体 = 魔杖.addOrReplaceChild("绿豆本体", CubeListBuilder.create().texOffs(48, 50).addBox(-1.5F, -2.1874F, -1.7596F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(29, 48).addBox(-2.5F, -4.1874F, -2.2596F, 5.0F, 4.0F, 4.0F, new CubeDeformation(-0.9375F, -0.5F, -0.25F)), PartPose.offset(0.0F, -10.8126F, 0.7596F));

        PartDefinition right_pauldron = 右手.addOrReplaceChild("right_pauldron", CubeListBuilder.create().texOffs(0, 48).addBox(-4.0F, -4.0F, -3.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 1.0472F, -0.0873F, -0.2618F));

        PartDefinition 左肩 = 上半身.addOrReplaceChild("左肩", CubeListBuilder.create(), PartPose.offsetAndRotation(5.0F, -10.0F, 0.0F, 0.0F, 0.0F, -0.0873F));

        PartDefinition 左胳膊 = 左肩.addOrReplaceChild("左胳膊", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.1492F, -1.3626F, -1.1895F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(0, 110).addBox(-2.1492F, -0.3626F, -2.1895F, 4.0F, 8.0F, 4.0F, new CubeDeformation(-0.5F, 0.0F, -0.5F)), PartPose.offset(0.1492F, -0.6374F, 0.1895F));

        PartDefinition leftItem = 左胳膊.addOrReplaceChild("leftItem", CubeListBuilder.create(), PartPose.offset(0.8508F, 7.6374F, 0.8105F));

        PartDefinition left_pauldron = 左肩.addOrReplaceChild("left_pauldron", CubeListBuilder.create().texOffs(0, 48).mirror().addBox(-1.0F, -4.0F, -3.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.0F, 1.0F));

        PartDefinition 披风 = 上半身.addOrReplaceChild("披风", CubeListBuilder.create().texOffs(24, 64).addBox(-8.0F, 0.0F, -2.0F, 16.0F, 23.99F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -12.0F, 1.0F));

        PartDefinition 身体and勋章 = 上半身.addOrReplaceChild("身体and勋章", CubeListBuilder.create().texOffs(2, 2).addBox(3.0F, -21.5F, -2.5F, 2.0F, 4.0F, ZERO_THICKNESS, new CubeDeformation(0.0F))
        .texOffs(16, 16).addBox(-4.0F, -24.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition cube_r1 = 身体and勋章.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(1, 84).addBox(-2.0F, -3.0F, -1.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, -20.0F, -2.0F, 0.0F, 0.0F, 0.7854F));

        PartDefinition 裤子 = skeleton.addOrReplaceChild("裤子", CubeListBuilder.create().texOffs(16, 32).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 11.99F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -12.0F, 0.0F));

        PartDefinition middle = 裤子.addOrReplaceChild("middle", CubeListBuilder.create().texOffs(40, 36).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 10.0F, ZERO_THICKNESS, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -2.0F));

        PartDefinition 右腿 = skeleton.addOrReplaceChild("右腿", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.98F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.0436F));

        PartDefinition cube_r2 = 右腿.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 92).addBox(-1.5F, -3.9F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

        PartDefinition 左腿 = skeleton.addOrReplaceChild("左腿", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.98F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(0, 92).addBox(-1.5F, 8.1F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, -12.0F, 0.0F, 0.0F, 0.0F, -0.1309F));

        return LayerDefinition.create(meshdefinition, 64, 128);
    }

    private static AnimationDefinition createIdle() {
        return AnimationDefinition.Builder.withLength(2.0F).looping()
.addAnimation("头", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("上半身", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("右手", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左肩", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左腿", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("right_pauldron", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("披风", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("右腿", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.build();
    }

    private static AnimationDefinition createWalk() {
        return AnimationDefinition.Builder.withLength(1.0F).looping()
.addAnimation("skeleton", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, -0.25F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.3333F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.6667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, -0.25F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.8333F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("头", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, -15.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, -22.5F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, -15.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, -7.5F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, -15.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("上半身", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 15.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 22.5F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 15.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 7.5F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 15.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("右手", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(5.0F, -2.5F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(10.0F, 10.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左肩", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左腿", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(25.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左腿", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.8333F, KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("披风", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("right_pauldron", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("绿豆本体", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 4.9952F, 0.2181F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, 0.0428F, -0.4326F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 4.9952F, 0.2181F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 0.0428F, -0.4326F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 4.9952F, 0.2181F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("绿豆本体", new AnimationChannel(AnimationChannel.Targets.SCALE,
new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.125F, KeyframeAnimations.scaleVec(1.0F, 1.4F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.25F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.375F, KeyframeAnimations.scaleVec(1.0F, 1.4F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.5F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.625F, KeyframeAnimations.scaleVec(1.0F, 1.4F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.75F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.875F, KeyframeAnimations.scaleVec(1.0F, 1.4F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)
))
.addAnimation("右腿", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, -2.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, -2.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(25.0F, 0.0F, -2.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.5F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("右腿", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.build();
    }

    private static AnimationDefinition createAttack() {
        return AnimationDefinition.Builder.withLength(1.0F)
.addAnimation("右手", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.degreeVec(-55.0F, -45.0F, -50.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.375F, KeyframeAnimations.degreeVec(-55.0F, -45.0F, -50.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左肩", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.degreeVec(-65.0F, -30.0F, -20.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.375F, KeyframeAnimations.degreeVec(-65.0F, -30.0F, -20.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(45.0F, 25.0F, -25.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.375F, KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(72.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(72.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.posVec(1.0F, 1.0F, -10.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.375F, KeyframeAnimations.posVec(1.0F, 1.0F, -10.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.0F, -5.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 0.0F, -5.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.875F, KeyframeAnimations.posVec(0.0F, 0.0F, -4.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("上半身", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.degreeVec(-15.0F, 60.0F, -15.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.375F, KeyframeAnimations.degreeVec(-15.0F, 60.0F, -15.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(30.0F, -10.0F, -20.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("头", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.degreeVec(15.0F, -60.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.375F, KeyframeAnimations.degreeVec(15.0F, -60.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(16.5F, 13.5F, 12.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左腿", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.degreeVec(-17.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.375F, KeyframeAnimations.degreeVec(-17.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("裤子", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.degreeVec(1.0F, 0.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.375F, KeyframeAnimations.degreeVec(1.0F, 0.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(-25.0F, 10.0F, 15.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.degreeVec(-7.5F, 0.0F, -12.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(-17.02F, 0.0F, 0.8F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("披风", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.375F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(70.0F, 10.0F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("right_pauldron", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.degreeVec(55.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.375F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("绿豆本体", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.4167F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.posVec(-1.4355F, 6.8443F, 0.3085F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("右腿", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.degreeVec(20.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.375F, KeyframeAnimations.degreeVec(20.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.build();
    }

    private static AnimationDefinition createSummon() {
        return AnimationDefinition.Builder.withLength(1.7917F)
.addAnimation("头", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.0F, -15.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(-8.9426F, 14.9685F, 7.1139F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-8.9426F, 14.9685F, 7.1139F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("右手", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-10.0F, -15.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-10.0F, -15.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(-32.5209F, 15.7337F, 5.6273F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-32.5209F, 15.7337F, 5.6273F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左肩", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-105.0F, 0.0F, -85.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-105.0F, 0.0F, -85.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(-50.0F, 0.0F, -32.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-50.0F, 0.0F, -32.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.3333F, KeyframeAnimations.degreeVec(7.5F, -90.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5833F, KeyframeAnimations.degreeVec(7.5F, -90.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(1.0833F, KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(1.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.3333F, KeyframeAnimations.posVec(0.0F, 1.0F, -5.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, 1.0F, -5.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 1.0F, -10.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.posVec(0.0F, 1.0F, -10.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.6667F, KeyframeAnimations.posVec(0.0F, 1.0F, -5.17F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.posVec(0.0F, 0.0F, 1.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("上半身", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.3333F, KeyframeAnimations.degreeVec(80.0F, 15.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5833F, KeyframeAnimations.degreeVec(80.0F, 15.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(-12.5F, -15.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-12.5F, -15.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左腿", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.3333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, -30.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.degreeVec(0.0F, -30.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左腿", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 0.0F, 1.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.posVec(0.0F, 0.0F, 1.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("裤子", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-80.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-80.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(-6.9776F, -5.2483F, -11.3608F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-7.5995F, -4.2954F, -3.8956F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0417F, KeyframeAnimations.degreeVec(-6.9776F, -5.2483F, -11.3608F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.2083F, KeyframeAnimations.degreeVec(-7.5995F, -4.2954F, -3.8956F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-6.9776F, -5.2483F, -11.3608F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("right_pauldron", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(10.0F, -2.0F, -45.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.degreeVec(10.0F, -2.0F, -45.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("披风", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(90.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.875F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0417F, KeyframeAnimations.degreeVec(77.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.degreeVec(40.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("left_pauldron", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.1667F, KeyframeAnimations.degreeVec(52.7476F, -15.7627F, 12.8426F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.3333F, KeyframeAnimations.degreeVec(180.0F, -80.0F, -115.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5833F, KeyframeAnimations.degreeVec(180.0F, -80.0F, -115.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(30.0F, -15.0F, 70.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.degreeVec(30.0F, -15.0F, 70.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("left_pauldron", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.3333F, KeyframeAnimations.posVec(0.0F, 0.0F, -1.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, 0.0F, -2.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("右腿", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.3333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("右腿", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 0.0F, -1.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.posVec(0.0F, 0.0F, -1.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.build();
    }

    private static AnimationDefinition createCast() {
        return AnimationDefinition.Builder.withLength(3.0F)
.addAnimation("上半身", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, 5.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, 5.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("头", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(-15.0F, 30.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(-15.0F, 30.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("右手", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(-45.0F, -5.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(-45.0F, -5.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(55.0F, -2.5F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(55.0F, -2.5F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, 1.0F, -3.25F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, -1.0F, -6.5F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.75F, KeyframeAnimations.posVec(0.0F, -1.0F, -6.5F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("right_pauldron", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(30.0F, 5.0F, 15.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(30.0F, 5.0F, 15.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左肩", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(-45.0F, -10.0F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(-45.0F, -10.0F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("裤子", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(-10.0F, -2.5F, -15.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(-10.0F, -2.5F, -15.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("披风", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.25F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左腿", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(20.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(20.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("绿豆本体", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.2083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.2083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.2083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.5F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("绿豆本体", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.0417F, KeyframeAnimations.posVec(0.2001F, 6.9965F, -0.0923F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.4167F, KeyframeAnimations.posVec(0.2001F, 6.9965F, -0.0923F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0417F, KeyframeAnimations.posVec(0.2001F, 6.9965F, -0.0923F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.posVec(0.2001F, 6.9965F, -0.0923F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0417F, KeyframeAnimations.posVec(0.2001F, 6.9965F, -0.0923F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.4167F, KeyframeAnimations.posVec(0.2001F, 6.9965F, -0.0923F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("右腿", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.build();
    }

    private static AnimationDefinition createCastForward() {
        return AnimationDefinition.Builder.withLength(4.0F)
.addAnimation("上半身", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-15.0F, 39.44F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(-15.0F, 39.44F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(55.4779F, -18.0531F, -24.7422F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.875F, KeyframeAnimations.degreeVec(52.9813F, -15.1285F, -19.9798F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(55.4779F, -18.0531F, -24.7422F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.125F, KeyframeAnimations.degreeVec(52.9813F, -15.1285F, -19.9798F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.degreeVec(55.4779F, -18.0531F, -24.7422F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.375F, KeyframeAnimations.degreeVec(52.9813F, -15.1285F, -19.9798F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(55.4779F, -18.0531F, -24.7422F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.625F, KeyframeAnimations.degreeVec(52.9813F, -15.1285F, -19.9798F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.degreeVec(55.4779F, -18.0531F, -24.7422F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.875F, KeyframeAnimations.degreeVec(52.9813F, -15.1285F, -19.9798F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(55.4779F, -18.0531F, -24.7422F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.125F, KeyframeAnimations.degreeVec(52.9813F, -15.1285F, -19.9798F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.25F, KeyframeAnimations.degreeVec(55.4779F, -18.0531F, -24.7422F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.375F, KeyframeAnimations.degreeVec(52.9813F, -15.1285F, -19.9798F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.degreeVec(55.4779F, -18.0531F, -24.7422F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.625F, KeyframeAnimations.degreeVec(52.9813F, -15.1285F, -19.9798F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(55.4779F, -18.0531F, -24.7422F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.875F, KeyframeAnimations.degreeVec(52.9813F, -15.1285F, -19.9798F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(55.4779F, -18.0531F, -24.7422F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.125F, KeyframeAnimations.degreeVec(52.9813F, -15.1285F, -19.9798F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(55.4779F, -18.0531F, -24.7422F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.375F, KeyframeAnimations.degreeVec(52.9813F, -15.1285F, -19.9798F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.5F, KeyframeAnimations.degreeVec(55.4779F, -18.0531F, -24.7422F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.625F, KeyframeAnimations.degreeVec(52.9813F, -15.1285F, -19.9798F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("头", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(-56.2333F, 22.2932F, -15.7641F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.875F, KeyframeAnimations.degreeVec(-49.4556F, 17.8843F, -8.3363F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(-56.2333F, 22.2932F, -15.7641F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.125F, KeyframeAnimations.degreeVec(-49.4556F, 17.8843F, -8.3363F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.degreeVec(-56.2333F, 22.2932F, -15.7641F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.375F, KeyframeAnimations.degreeVec(-49.4556F, 17.8843F, -8.3363F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(-56.2333F, 22.2932F, -15.7641F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.625F, KeyframeAnimations.degreeVec(-49.4556F, 17.8843F, -8.3363F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.degreeVec(-56.2333F, 22.2932F, -15.7641F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.875F, KeyframeAnimations.degreeVec(-49.4556F, 17.8843F, -8.3363F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(-56.2333F, 22.2932F, -15.7641F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.125F, KeyframeAnimations.degreeVec(-49.4556F, 17.8843F, -8.3363F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.25F, KeyframeAnimations.degreeVec(-56.2333F, 22.2932F, -15.7641F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.375F, KeyframeAnimations.degreeVec(-49.4556F, 17.8843F, -8.3363F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.degreeVec(-56.2333F, 22.2932F, -15.7641F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.625F, KeyframeAnimations.degreeVec(-49.4556F, 17.8843F, -8.3363F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(-56.2333F, 22.2932F, -15.7641F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.875F, KeyframeAnimations.degreeVec(-49.4556F, 17.8843F, -8.3363F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(-56.2333F, 22.2932F, -15.7641F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.125F, KeyframeAnimations.degreeVec(-49.4556F, 17.8843F, -8.3363F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(-56.2333F, 22.2932F, -15.7641F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.375F, KeyframeAnimations.degreeVec(-49.4556F, 17.8843F, -8.3363F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.5F, KeyframeAnimations.degreeVec(-56.2333F, 22.2932F, -15.7641F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.625F, KeyframeAnimations.degreeVec(-49.4556F, 17.8843F, -8.3363F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(8.1652F, 14.8929F, -87.4132F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(75.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.875F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(75.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.125F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.degreeVec(75.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.375F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(75.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.625F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.degreeVec(75.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.875F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(75.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.125F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.25F, KeyframeAnimations.degreeVec(75.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.375F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.degreeVec(75.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.625F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(75.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.875F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(75.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.125F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(75.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.375F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.5F, KeyframeAnimations.degreeVec(75.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.625F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, 0.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 0.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, 0.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 0.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.posVec(0.0F, 0.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.25F, KeyframeAnimations.posVec(0.0F, 0.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.posVec(0.0F, 0.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.posVec(0.0F, 0.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.posVec(0.0F, 0.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.posVec(0.0F, 0.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.5F, KeyframeAnimations.posVec(0.0F, 0.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("裤子", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.2917F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.4167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.9167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.125F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.875F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.25F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.4167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.625F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.375F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.5417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.75F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("披风", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.2917F, KeyframeAnimations.degreeVec(32.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.4167F, KeyframeAnimations.degreeVec(27.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(32.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.875F, KeyframeAnimations.degreeVec(57.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.125F, KeyframeAnimations.degreeVec(57.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.375F, KeyframeAnimations.degreeVec(57.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.625F, KeyframeAnimations.degreeVec(57.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.875F, KeyframeAnimations.degreeVec(57.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.125F, KeyframeAnimations.degreeVec(57.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.25F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.375F, KeyframeAnimations.degreeVec(57.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.625F, KeyframeAnimations.degreeVec(57.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.875F, KeyframeAnimations.degreeVec(57.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.125F, KeyframeAnimations.degreeVec(57.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.375F, KeyframeAnimations.degreeVec(57.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.5F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.625F, KeyframeAnimations.degreeVec(57.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左腿", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
))
.addAnimation("右腿", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.2917F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
))
.addAnimation("右胳膊", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.2917F, KeyframeAnimations.degreeVec(157.3308F, -84.0199F, -74.9239F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(157.3308F, -84.0199F, -74.9239F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(-58.5479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.875F, KeyframeAnimations.degreeVec(-56.0479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(-58.5479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.125F, KeyframeAnimations.degreeVec(-56.0479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.degreeVec(-58.5479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.375F, KeyframeAnimations.degreeVec(-56.0479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(-58.5479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.625F, KeyframeAnimations.degreeVec(-56.0479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.degreeVec(-58.5479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.875F, KeyframeAnimations.degreeVec(-56.0479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(-58.5479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.125F, KeyframeAnimations.degreeVec(-56.0479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.25F, KeyframeAnimations.degreeVec(-58.5479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.375F, KeyframeAnimations.degreeVec(-56.0479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.degreeVec(-58.5479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.625F, KeyframeAnimations.degreeVec(-56.0479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(-58.5479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.875F, KeyframeAnimations.degreeVec(-56.0479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(-58.5479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.125F, KeyframeAnimations.degreeVec(-56.0479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(-58.5479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.375F, KeyframeAnimations.degreeVec(-56.0479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.5F, KeyframeAnimations.degreeVec(-58.5479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.625F, KeyframeAnimations.degreeVec(-56.0479F, -36.8976F, 105.8383F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左胳膊", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-79.6548F, -14.7668F, -2.664F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(-79.6548F, -14.7668F, -2.664F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(-79.6548F, -14.7668F, -2.664F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.875F, KeyframeAnimations.degreeVec(-78.7569F, -27.0477F, -5.1653F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(-79.6548F, -14.7668F, -2.664F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.125F, KeyframeAnimations.degreeVec(-78.7569F, -27.0477F, -5.1653F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.degreeVec(-79.6548F, -14.7668F, -2.664F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.375F, KeyframeAnimations.degreeVec(-78.7569F, -27.0477F, -5.1653F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(-79.6548F, -14.7668F, -2.664F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.625F, KeyframeAnimations.degreeVec(-78.7569F, -27.0477F, -5.1653F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.degreeVec(-79.6548F, -14.7668F, -2.664F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.875F, KeyframeAnimations.degreeVec(-78.7569F, -27.0477F, -5.1653F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(-79.6548F, -14.7668F, -2.664F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.125F, KeyframeAnimations.degreeVec(-78.7569F, -27.0477F, -5.1653F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.25F, KeyframeAnimations.degreeVec(-79.6548F, -14.7668F, -2.664F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.375F, KeyframeAnimations.degreeVec(-78.7569F, -27.0477F, -5.1653F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.degreeVec(-79.6548F, -14.7668F, -2.664F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.625F, KeyframeAnimations.degreeVec(-78.7569F, -27.0477F, -5.1653F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(-79.6548F, -14.7668F, -2.664F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.875F, KeyframeAnimations.degreeVec(-78.7569F, -27.0477F, -5.1653F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(-79.6548F, -14.7668F, -2.664F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.125F, KeyframeAnimations.degreeVec(-78.7569F, -27.0477F, -5.1653F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(-79.6548F, -14.7668F, -2.664F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.375F, KeyframeAnimations.degreeVec(-78.7569F, -27.0477F, -5.1653F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.5F, KeyframeAnimations.degreeVec(-79.6548F, -14.7668F, -2.664F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.625F, KeyframeAnimations.degreeVec(-78.7569F, -27.0477F, -5.1653F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.build();
    }

    private static AnimationDefinition createWind() {
        return AnimationDefinition.Builder.withLength(2.5F)
.addAnimation("上半身", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(27.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.4167F, KeyframeAnimations.degreeVec(27.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.375F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.5417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(1.375F, KeyframeAnimations.degreeVec(-1800.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1800.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(-1800.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.degreeVec(-1800.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.posVec(1.3483F, -15.955F, -25.3697F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.375F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("绿豆本体", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(1.4167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.8333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.875F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.9167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.9583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("绿豆本体", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(1.3333F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.4167F, KeyframeAnimations.posVec(-0.7924F, 7.9382F, 0.5978F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("披风", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(27.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(1.2083F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(47.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
))
.addAnimation("右胳膊", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(-32.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.build();
    }

    private static AnimationDefinition createDrain() {
        return AnimationDefinition.Builder.withLength(3.25F)
.addAnimation("上半身", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, 5.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, 5.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.degreeVec(-17.3304F, 2.7911F, 14.8816F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(-11.7021F, 22.1207F, -10.2735F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(-17.3304F, 2.7911F, 14.8816F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("头", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(-15.0F, 30.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("头", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
))
.addAnimation("右手", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(-45.0F, -5.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(55.0F, -2.5F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, 1.0F, -3.25F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, -1.0F, -6.5F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.0F, KeyframeAnimations.posVec(0.0F, -1.0F, -6.5F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.25F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("绿豆本体", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.2083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.5F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("绿豆本体", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.0417F, KeyframeAnimations.posVec(0.2001F, 6.9965F, -0.0923F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.4167F, KeyframeAnimations.posVec(0.2001F, 6.9965F, -0.0923F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("right_pauldron", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(30.0F, 5.0F, 15.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左肩", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(-45.0F, -10.0F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("裤子", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(-10.0F, -2.5F, -15.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("披风", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.625F, KeyframeAnimations.degreeVec(55.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(55.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.375F, KeyframeAnimations.degreeVec(55.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左腿", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(20.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("右腿", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("右胳膊", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -32.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 42.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(-35.0F, 0.0F, -32.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左胳膊", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(-32.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左胳膊", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.build();
    }

    private static AnimationDefinition createField() {
        // 起手和收招只播一次，中间按本体 4.0～5.25 秒的同姿势关键帧循环。
        return AnimationDefinition.Builder.withLength(7.0F)
.addAnimation("上半身", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.625F, KeyframeAnimations.degreeVec(65.6542F, 4.1129F, -2.918F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.degreeVec(55.6542F, 4.1129F, -2.918F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(6.5F, KeyframeAnimations.degreeVec(55.6542F, 4.1129F, -2.918F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(7.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("头", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.degreeVec(-65.8557F, -11.376F, -5.2589F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(6.5F, KeyframeAnimations.degreeVec(-65.8557F, -11.376F, -5.2589F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(7.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(50.6577F, 4.6044F, 37.5333F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(50.6577F, 4.6044F, 37.5333F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.625F, KeyframeAnimations.degreeVec(-13.0923F, 4.6044F, 37.5333F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.degreeVec(-1.8423F, 4.6044F, 37.5333F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(6.5F, KeyframeAnimations.degreeVec(-1.8423F, 4.6044F, 37.5333F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(7.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.posVec(-1.2442F, -1.3579F, -6.4504F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(6.5F, KeyframeAnimations.posVec(-1.2442F, -1.3579F, -6.4504F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(7.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("绿豆本体", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(1.75F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.posVec(0.0F, 16.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.875F, KeyframeAnimations.posVec(0.0F, 16.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.999F, KeyframeAnimations.posVec(0.0F, 16.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.0F, KeyframeAnimations.posVec(0.0F, 46.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.249F, KeyframeAnimations.posVec(0.0F, 46.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.25F, KeyframeAnimations.posVec(-15.0F, 25.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.5833F, KeyframeAnimations.posVec(16.0F, 25.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(4.249F, KeyframeAnimations.posVec(0.0F, 1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(4.25F, KeyframeAnimations.posVec(0.0F, 46.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(4.499F, KeyframeAnimations.posVec(0.0F, 46.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(4.5F, KeyframeAnimations.posVec(-15.0F, 25.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(4.8333F, KeyframeAnimations.posVec(16.0F, 25.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(5.25F, KeyframeAnimations.posVec(0.0F, 1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(5.499F, KeyframeAnimations.posVec(0.0F, 1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(5.5F, KeyframeAnimations.posVec(0.0F, 46.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(5.749F, KeyframeAnimations.posVec(0.0F, 46.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(5.75F, KeyframeAnimations.posVec(-15.0F, 25.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(6.0833F, KeyframeAnimations.posVec(16.0F, 25.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(6.5F, KeyframeAnimations.posVec(0.0F, 1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(6.999F, KeyframeAnimations.posVec(0.0F, 1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(7.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("裤子", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.6667F, KeyframeAnimations.degreeVec(-57.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-7.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(7.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("披风", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.degreeVec(25.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.degreeVec(25.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.degreeVec(72.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.0F, KeyframeAnimations.degreeVec(15.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.25F, KeyframeAnimations.degreeVec(27.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.5F, KeyframeAnimations.degreeVec(15.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(27.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(72.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(15.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.5F, KeyframeAnimations.degreeVec(27.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(3.75F, KeyframeAnimations.degreeVec(15.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(4.0F, KeyframeAnimations.degreeVec(27.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(4.25F, KeyframeAnimations.degreeVec(72.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(4.5F, KeyframeAnimations.degreeVec(15.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(4.75F, KeyframeAnimations.degreeVec(27.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(5.0F, KeyframeAnimations.degreeVec(15.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(5.25F, KeyframeAnimations.degreeVec(27.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(5.5F, KeyframeAnimations.degreeVec(72.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(5.75F, KeyframeAnimations.degreeVec(15.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(6.0F, KeyframeAnimations.degreeVec(27.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(6.25F, KeyframeAnimations.degreeVec(15.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(6.5F, KeyframeAnimations.degreeVec(27.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(7.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左腿", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(1.375F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5417F, KeyframeAnimations.posVec(0.0F, 3.0F, -2.5F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.6667F, KeyframeAnimations.posVec(0.0F, 0.0F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(6.5F, KeyframeAnimations.posVec(0.0F, 0.0F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(7.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("右胳膊", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(-43.8558F, -32.4105F, -29.1541F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(6.5F, KeyframeAnimations.degreeVec(-43.8558F, -32.4105F, -29.1541F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(7.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左胳膊", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(-129.7658F, 15.6999F, -16.3248F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(6.5F, KeyframeAnimations.degreeVec(-129.7658F, 15.6999F, -16.3248F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(7.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
))
.build();
    }

    private static AnimationDefinition createDeath() {
        return AnimationDefinition.Builder.withLength(4.5F)
.addAnimation("skeleton", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(82.7529F, 1.936F, 14.8773F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("上半身", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(-27.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("头", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, -12.5F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("魔杖", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.75F, KeyframeAnimations.posVec(-7.0F, -2.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, -9.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.25F, KeyframeAnimations.posVec(-6.0F, -9.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, -9.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.75F, KeyframeAnimations.posVec(-2.0F, -9.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.875F, KeyframeAnimations.posVec(0.0F, -9.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("绿豆本体", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(1.875F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, -82.5F, -90.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.75F, KeyframeAnimations.degreeVec(0.0F, -82.5F, -90.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.875F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.9167F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.9583F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.0F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.0417F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.0833F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.125F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.1667F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.2083F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.25F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.2917F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.3333F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.375F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.4167F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.4583F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.5F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.5417F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.5833F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.625F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.6667F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.7083F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.75F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.7917F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.8333F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.875F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.9167F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.9583F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(4.0F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(4.0417F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(4.0833F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(4.125F, KeyframeAnimations.degreeVec(44.754F, -79.4086F, -135.2462F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(4.1667F, KeyframeAnimations.degreeVec(-44.7539F, -79.4086F, -44.7538F), AnimationChannel.Interpolations.LINEAR)
))
.addAnimation("绿豆本体", new AnimationChannel(AnimationChannel.Targets.POSITION,
new Keyframe(1.875F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.249F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.25F, KeyframeAnimations.posVec(-25.0F, 0.0F, 23.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.749F, KeyframeAnimations.posVec(-25.0F, 0.0F, 23.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.75F, KeyframeAnimations.posVec(-25.0F, 0.0F, 23.0F), AnimationChannel.Interpolations.LINEAR)
))
.addAnimation("绿豆本体", new AnimationChannel(AnimationChannel.Targets.SCALE,
new Keyframe(2.75F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(2.875F, KeyframeAnimations.scaleVec(1.0F, 1.4F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.0F, KeyframeAnimations.scaleVec(2.1F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.125F, KeyframeAnimations.scaleVec(1.0F, 1.4F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.25F, KeyframeAnimations.scaleVec(2.1F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.375F, KeyframeAnimations.scaleVec(1.0F, 1.4F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.5F, KeyframeAnimations.scaleVec(2.1F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.5417F, KeyframeAnimations.scaleVec(1.0F, 1.4F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.6667F, KeyframeAnimations.scaleVec(2.1F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.7917F, KeyframeAnimations.scaleVec(1.0F, 1.4F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(3.9167F, KeyframeAnimations.scaleVec(2.1F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(4.0417F, KeyframeAnimations.scaleVec(1.0F, 1.4F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(4.1667F, KeyframeAnimations.scaleVec(2.1F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
new Keyframe(4.25F, KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
))
.addAnimation("裤子", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, -15.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("披风", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(27.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(77.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("右胳膊", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(-0.6543F, 4.9571F, 72.4717F), AnimationChannel.Interpolations.CATMULLROM)
))
.addAnimation("左胳膊", new AnimationChannel(AnimationChannel.Targets.ROTATION,
new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(0.5F, KeyframeAnimations.degreeVec(-69.0993F, -60.8722F, -18.4477F), AnimationChannel.Interpolations.CATMULLROM),
new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -70.0F), AnimationChannel.Interpolations.CATMULLROM)
))
.build();
    }

    public static final AnimationDefinition IDLE = createIdle();
    public static final AnimationDefinition WALK = createWalk();
    public static final AnimationDefinition ATTACK = createAttack();
    public static final AnimationDefinition SUMMON = createSummon();
    public static final AnimationDefinition CAST = createCast();
    public static final AnimationDefinition CAST_FORWARD = createCastForward();
    public static final AnimationDefinition WIND = createWind();
    public static final AnimationDefinition DRAIN = createDrain();
    public static final AnimationDefinition FIELD = createField();
    public static final AnimationDefinition DEATH = createDeath();


    /** 动画切换时的过渡时长（刻）：走路↔待机、技能起手/收招都靠它抹平跳变。 */
    private static final int TRANSITION_TICKS = 6;

    private java.util.List<ModelPart> poseParts;
    private static final class PoseHistory {
        float[][] last, from;
        float started;
        float clipStart;
        int window, clipSerial;
        int cast = -1;
        boolean moving;
    }
    private final java.util.Map<AbstractGreenSmith,PoseHistory> histories = new java.util.WeakHashMap<>();

    private void ensurePoseBuffers() {
        if (this.poseParts == null) {
            this.poseParts = this.root().getAllParts().toList();
        }
    }

    private float[][] capturePose(float[][] out) {
        if (out==null) out = new float[this.poseParts.size()][6];
        for (int i = 0; i < out.length; i++) {
            ModelPart part = this.poseParts.get(i);
            float[] p=out[i];
            p[0]=part.x; p[1]=part.y; p[2]=part.z; p[3]=part.xRot; p[4]=part.yRot; p[5]=part.zRot;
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
            part.xRot = Mth.lerp(t, f[3], part.xRot+AnimationHandoff.branch(f[3],part.xRot));
            part.yRot = Mth.lerp(t, f[4], part.yRot+AnimationHandoff.branch(f[4],part.yRot));
            part.zRot = Mth.lerp(t, f[5], part.zRot+AnimationHandoff.branch(f[5],part.zRot));
        }
    }

    @Override
    public void setupAnim(AbstractGreenSmith entity, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.ensurePoseBuffers();

        // 动画状态变了（走路↔待机、技能起手/收招/换招）→ 用上一帧的最终姿势做过渡起点。
        boolean moving = entity.isMovingForAnimation();
        int cast = entity.getCastAnimation();
        PoseHistory history=histories.computeIfAbsent(entity, ignored -> new PoseHistory());
        int window=entity.chargeWindow();
        boolean restarted = history.clipSerial != entity.castClipSerial();
        history.clipSerial = entity.castClipSerial();
        if(restarted || cast!=history.cast || window!=history.window){
            int length=cast==AbstractGreenSmith.CAST_FIELD?445:cast==AbstractGreenSmith.CAST_FORWARD?80:window>0?window+20:Math.max(60,-window);
            history.clipStart=entity.tickCount-Math.max(0,length-entity.getCastAnimationTick());
            history.window=window;
        }
        if (restarted || cast != history.cast || (cast == AbstractGreenSmith.CAST_NONE && moving != history.moving)) {
            float[][] spare=history.from;
            history.from=history.last;
            history.last=spare;
            history.started=ageInTicks;
            history.cast=cast;
        }
        history.moving=moving;

        if (entity.deathTime > 0) {
            this.animate(entity.deathAnimationState, DEATH, ageInTicks);
        } else {
            if (moving) {
                this.animate(entity.walkAnimationState, WALK, ageInTicks);
            } else {
                this.animate(entity.idleAnimationState, IDLE, ageInTicks);
            }
            switch (cast) {
                case AbstractGreenSmith.CAST_ATTACK ->
                        this.animate(entity.castAnimationState, ATTACK, ageInTicks, entity.getAttackSpeed());
                case AbstractGreenSmith.CAST_SUMMON ->
                        this.animate(entity.castAnimationState, SUMMON, ageInTicks);
                case AbstractGreenSmith.CAST_CAST -> {
                    // 仅入段对表，后续连续采样客户端时钟，避免同步包停顿后跳帧。
                    float elapsed=Math.max(0,ageInTicks-history.clipStart);
                    float frame=window==0?-1:window<0?Math.min(45,elapsed*45/-window):
                            elapsed<window?elapsed*40/window:Math.min(60,40+elapsed-window);
                    if(frame<0)this.animate(entity.castAnimationState,CAST,ageInTicks);
                    else KeyframeAnimations.animate(this,CAST,(long)(frame*50),1,new org.joml.Vector3f());
                }
                case AbstractGreenSmith.CAST_FORWARD -> {
                    float frame=Mth.clamp(ageInTicks-history.clipStart,0,80);
                    KeyframeAnimations.animate(this,CAST_FORWARD,(long)(frame*50),1,new org.joml.Vector3f());
                }
                case AbstractGreenSmith.CAST_WIND ->
                        this.animate(entity.castAnimationState, WIND, ageInTicks);
                case AbstractGreenSmith.CAST_RALLY ->
                        this.animate(entity.castAnimationState, DRAIN, ageInTicks);
                case AbstractGreenSmith.CAST_FIELD -> {
                    float t=Mth.clamp(ageInTicks-history.clipStart,0,445);
                    // 80 刻起手，12 个完整周期，中段末次从 80 播到 130，最后 10 刻收招。
                    float frame=t<80?t:t<385?80+((t-80)*300/305)%25:80+t-385;
                    KeyframeAnimations.animate(this,FIELD,(long)(frame*50),1,new org.joml.Vector3f());
                }
                case AbstractGreenSmith.CAST_DEATH ->
                        this.animate(entity.castAnimationState, DEATH, ageInTicks);
                default -> {
                }
            }
        }
        if (this.head != null && entity.deathTime <= 0) {
            if (entity.cantDo > 0) {
                this.head.zRot = 0.3F * Mth.sin(0.45F * ageInTicks);
                this.head.xRot = 0.4F;
            } else {
                this.head.yRot = netHeadYaw * (float) (Math.PI / 180.0);
                this.head.xRot = headPitch * (float) (Math.PI / 180.0);
            }
        }

        // 过渡：上一帧姿势 → 当前动画姿势，smoothstep 缓动。
        int duration=cast==AbstractGreenSmith.CAST_FORWARD?15:TRANSITION_TICKS;
        if (history.from != null && ageInTicks-history.started < duration && entity.deathTime<=0) {
            float t = Mth.clamp((ageInTicks-history.started)/duration,0,1);
            t = t * t * (3.0F - 2.0F * t);
            this.applyBlend(history.from, t);
        }
        history.last = this.capturePose(history.last);
    }
}
