package cn.blockforge.generated.goetysupreme.model;
import cn.blockforge.generated.goetysupreme.entity.PrisonGuard;
import net.minecraft.client.animation.*;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;

/** 原始监狱警卫 BB5 模型：保留骨骼、方块 UV、镜像、膨胀量和全部关键帧。 */
public final class PrisonGuardModel extends HierarchicalModel<PrisonGuard> implements net.minecraft.client.model.HeadedModel {
    private final ModelPart root=build().bakeRoot();
    private final ModelPart headPart=root.getChild("body").getChild("head");
    private final ModelPart right=getAnyDescendantWithName("RightLeg").orElseThrow(),left=getAnyDescendantWithName("LeftLeg").orElseThrow();
    @Override public ModelPart getHead(){return headPart;}
    @Override public ModelPart root(){return root;}
    private static LayerDefinition build(){
        MeshDefinition mesh=new MeshDefinition();
        PartDefinition base=mesh.getRoot();
        PartDefinition body=base.addOrReplaceChild("body",CubeListBuilder.create()
            .texOffs(16,20).mirror(false).addBox(-4.0F, -12.0F, -3.0F, 8.0F, 12.0F, 6.0F,new CubeDeformation(0F))
            .texOffs(14,38).mirror(false).addBox(-4.5F, -12.0F, -3.5F, 9.0F, 13.0F, 7.0F,new CubeDeformation(0.1F))
            ,PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, -0.0F, -0.0F, 0.0F));
        PartDefinition head=body.addOrReplaceChild("head",CubeListBuilder.create()
            .texOffs(0,0).mirror(false).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F,new CubeDeformation(0F))
            .texOffs(32,0).mirror(false).addBox(-4.5F, -10.0F, -4.5F, 9.0F, 10.0F, 9.0F,new CubeDeformation(0.02F))
            .texOffs(68,5).mirror(false).addBox(-4.5F, -6.0F, -5.5F, 9.0F, 5.0F, 4.0F,new CubeDeformation(0.1F))
            ,PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, -0.0F, -0.0F, 0.0F));
        PartDefinition nose=head.addOrReplaceChild("nose",CubeListBuilder.create()
            .texOffs(24,0).mirror(false).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F,new CubeDeformation(0F))
            ,PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, -0.0F, -0.0F, 0.0F));
        PartDefinition RightArm=body.addOrReplaceChild("RightArm",CubeListBuilder.create()
            .texOffs(44,22).mirror(false).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F,new CubeDeformation(0F))
            .texOffs(60,22).mirror(false).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F,new CubeDeformation(0.25F))
            ,PartPose.offsetAndRotation(-5.0F, -10.0F, 0.0F, -0.0F, -0.0F, 0.0F));
        PartDefinition weapon=RightArm.addOrReplaceChild("weapon",CubeListBuilder.create()
            .texOffs(0,58).mirror(false).addBox(-0.5F, -3.0F, -3.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(48,62).mirror(false).addBox(-0.5F, -4.0F, -4.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(30,62).mirror(false).addBox(-0.5F, -5.0F, -5.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(24,62).mirror(false).addBox(-0.5F, -6.0F, -6.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(18,62).mirror(false).addBox(-0.5F, -7.0F, -7.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(24,58).mirror(false).addBox(-0.5F, -8.0F, -8.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(18,58).mirror(false).addBox(-0.5F, -9.0F, -9.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(12,62).mirror(false).addBox(-0.5F, -10.0F, -10.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(12,58).mirror(false).addBox(-0.5F, -11.0F, -11.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(6,58).mirror(false).addBox(-0.5F, -12.0F, -12.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(0,62).mirror(false).addBox(-0.5F, -13.0F, -13.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(48,58).mirror(false).addBox(-0.5F, -2.0F, -5.0F, 1.0F, 1.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(42,58).mirror(false).addBox(-0.5F, -1.0F, -6.0F, 1.0F, 1.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(36,58).mirror(false).addBox(-0.5F, 0.0F, -7.0F, 1.0F, 1.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(42,62).mirror(false).addBox(-0.5F, -2.0F, -2.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(36,62).mirror(false).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(30,58).mirror(false).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            .texOffs(6,62).mirror(false).addBox(-0.5F, 1.0F, 1.0F, 1.0F, 2.0F, 2.0F,new CubeDeformation(0F))
            ,PartPose.offsetAndRotation(-0.5F, 8.0F, 0.0F, 0.7853981633974483F, -0.0F, 0.0F));
        PartDefinition LeftArm=body.addOrReplaceChild("LeftArm",CubeListBuilder.create()
            .texOffs(44,22).mirror(true).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F,new CubeDeformation(0F))
            .texOffs(60,22).mirror(true).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F,new CubeDeformation(0.25F))
            ,PartPose.offsetAndRotation(5.0F, -10.0F, 0.0F, -0.0F, -0.0F, 0.0F));
        PartDefinition RightLeg=base.addOrReplaceChild("RightLeg",CubeListBuilder.create()
            .texOffs(0,22).mirror(false).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F,new CubeDeformation(0F))
            ,PartPose.offsetAndRotation(-2.0F, 12.0F, 0.0F, -0.0F, -0.0F, 0.0F));
        PartDefinition LeftLeg=base.addOrReplaceChild("LeftLeg",CubeListBuilder.create()
            .texOffs(0,22).mirror(true).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F,new CubeDeformation(0F))
            ,PartPose.offsetAndRotation(2.0F, 12.0F, 0.0F, -0.0F, -0.0F, 0.0F));
        return LayerDefinition.create(mesh,128,128);
    }
    // 待机
    private static final AnimationDefinition A0=AnimationDefinition.Builder.withLength(2.25F).looping()
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.5F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.degreeVec(-0.0F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(2.5F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.degreeVec(-0.0F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(-2.5F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.posVec(-0.0F, -0.4F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.6213F, 17.4828F, 3.2879F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(2.6213F, 17.4828F, 3.2879F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(-2.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.degreeVec(7.6342F, 10.5217F, 19.514F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.posVec(-0.0F, -1.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.degreeVec(5.9125F, 0.6624F, -12.2825F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.posVec(-0.0F, -1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .build();
    // 闲置
    private static final AnimationDefinition A1=AnimationDefinition.Builder.withLength(3F)
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.5F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.degreeVec(2.4784F, -10.0024F, 0.1107F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(2.443F, -2.5092F, 0.4345F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(2.4998F, 12.4769F, 1.0819F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.83333F,KeyframeAnimations.degreeVec(2.4774F, 10.3871F, 0.9892F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F,KeyframeAnimations.degreeVec(2.597F, 19.9695F, 1.4289F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.degreeVec(2.5266F, 14.9745F, 1.1947F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.75F,KeyframeAnimations.degreeVec(3.611F, -47.4549F, -2.1206F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F,KeyframeAnimations.degreeVec(3.7948F, -49.9497F, -2.3652F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.75F,KeyframeAnimations.degreeVec(4.0063F, -52.4439F, -2.6366F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3F,KeyframeAnimations.degreeVec(2.5F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.degreeVec(-2.4784F, 10.0024F, 0.1107F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(-2.6417F, 22.49F, -0.4697F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(-2.5285F, 27.4802F, -0.7182F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F,KeyframeAnimations.degreeVec(-2.5897F, 29.9777F, -0.8455F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.degreeVec(-2.6591F, 32.4751F, -0.9794F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.75F,KeyframeAnimations.degreeVec(-2.2624F, 7.4973F, 0.1536F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.16667F,KeyframeAnimations.degreeVec(-2.2452F, -2.4951F, 0.5467F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.75F,KeyframeAnimations.degreeVec(-2.2516F, -4.9932F, 0.645F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3F,KeyframeAnimations.degreeVec(-2.5F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.6213F, 17.4828F, 3.2879F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.degreeVec(2.1671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(-0.3329F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(12.1671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.degreeVec(12.1671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.75F,KeyframeAnimations.degreeVec(19.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F,KeyframeAnimations.degreeVec(-2.8329F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(2.1671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.75F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.375F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.95833F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.degreeVec(7.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(12.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(-5.038F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.degreeVec(-5.038F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F,KeyframeAnimations.degreeVec(-0.038F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.degreeVec(-5.038F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.75F,KeyframeAnimations.degreeVec(-25.038F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F,KeyframeAnimations.degreeVec(12.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(-2.538F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.54167F,KeyframeAnimations.degreeVec(-5.038F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .build();
    // 移动
    private static final AnimationDefinition A2=AnimationDefinition.Builder.withLength(0.75F).looping()
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-0.0F, -15.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.degreeVec(-5.0F, -20.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(-0.0F, -17.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(-5.0F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(-0.0F, -15.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(5.0536F, 14.9904F, 0.2255F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.degreeVec(7.6943F, 19.9705F, 0.6935F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(5.1181F, 17.4806F, 0.4563F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(7.5F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(5.0536F, 14.9904F, 0.2255F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.posVec(-0.0F, -1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.posVec(-0.0F, -1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.degreeVec(-12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.degreeVec(10.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F,KeyframeAnimations.posVec(-0.0F, 1.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.posVec(-0.0F, 0.0F, 2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.degreeVec(7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(17.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.degreeVec(-10.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.posVec(-0.0F, 1.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.posVec(-0.0F, 0.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(7.1671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.degreeVec(14.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(17.1671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.degreeVec(4.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(7.1671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.degreeVec(-17.538F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(-5.038F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.degreeVec(7.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(10.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .build();
    // 移动 锁定目标
    private static final AnimationDefinition A3=AnimationDefinition.Builder.withLength(0.75F).looping()
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-0.0F, -15.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.degreeVec(-5.0F, -20.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(-0.0F, -17.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(-5.0F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(-0.0F, -15.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(5.0536F, 14.9904F, 0.2255F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.degreeVec(7.6943F, 19.9705F, 0.6935F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(5.1181F, 17.4806F, 0.4563F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(7.5F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(5.0536F, 14.9904F, 0.2255F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.posVec(-0.0F, -1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.posVec(-0.0F, -1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.degreeVec(-12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.degreeVec(10.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F,KeyframeAnimations.posVec(-0.0F, 1.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.posVec(-0.0F, 0.0F, 2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.degreeVec(7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(17.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.degreeVec(-10.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.posVec(-0.0F, 1.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.posVec(-0.0F, 0.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-150.3873F, 15.1951F, -11.5322F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.degreeVec(-158.939F, 19.3591F, -15.437F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(-163.939F, 19.3591F, -15.437F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(-165.3873F, 15.1951F, -11.5322F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(-150.3873F, 15.1951F, -11.5322F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.posVec(-0.0F, 1.58F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.posVec(-0.0F, 2.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.posVec(-0.0F, 1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.degreeVec(-17.538F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(-5.038F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.degreeVec(7.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.degreeVec(10.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(5.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .build();
    // 攻击 修复版
    private static final AnimationDefinition A4=AnimationDefinition.Builder.withLength(1F)
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.5F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(12.7514F, -27.4845F, -0.7292F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(-5.3896F, -26.768F, -0.4546F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(-13.6185F, -9.1935F, -9.5851F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(-28.8703F, -3.3826F, -14.5038F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(3.4218F, 10.6605F, 10.3221F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.degreeVec(7.8368F, 5.5016F, 2.6737F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.degreeVec(2.5F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(-5.4843F, 29.9578F, -1.2433F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(-5.5345F, 29.9451F, -1.3675F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(18.9531F, 23.2176F, 1.4122F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(40.5941F, -10.7309F, -3.7038F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(32.6621F, -36.2932F, -2.6376F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.degreeVec(16.4807F, -37.4391F, 1.8936F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.degreeVec(-2.5F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.6213F, 17.4828F, 3.2879F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(9.9883F, 54.7288F, 72.7817F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(70.3753F, 63.893F, 154.503F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(-149.5034F, 54.4841F, -40.2909F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(-86.0302F, -4.252F, -48.0005F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(-80.3521F, -52.487F, 15.8348F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.79167F,KeyframeAnimations.degreeVec(-52.1341F, -30.4307F, 29.81F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-1.0F, -1.0F, 2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.posVec(-1.0F, -1.0F, 2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.posVec(-0.0F, 1.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.posVec(2.0F, 0.0F, -5.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.posVec(1.0F, 0.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(-40.2512F, 16.8403F, -41.0087F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(12.2488F, 16.8403F, -41.0087F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(49.7488F, 16.8403F, -41.0087F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(25.4115F, 15.7804F, -38.6495F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.degreeVec(16.8706F, 4.1261F, -16.147F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.posVec(-0.0F, 1.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.posVec(-0.0F, -1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.posVec(-0.0F, -1.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(17.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(-15.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(-20.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(52.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(22.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .build();
    // 连击
    private static final AnimationDefinition A5=AnimationDefinition.Builder.withLength(2.25F)
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.5F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.degreeVec(7.6929F, -24.9873F, -0.5968F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(-14.7642F, -2.9953F, -2.4921F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54167F,KeyframeAnimations.degreeVec(-4.9235F, 11.7562F, 0.9304F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.degreeVec(-9.4003F, 24.8015F, 8.5733F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.83333F,KeyframeAnimations.degreeVec(-6.6225F, 31.7227F, 4.2358F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95833F,KeyframeAnimations.degreeVec(-26.0119F, -20.5016F, 9.8417F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.08333F,KeyframeAnimations.degreeVec(5.5538F, -22.3042F, -9.053F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.29167F,KeyframeAnimations.degreeVec(7.0216F, -34.9734F, -7.4804F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.degreeVec(22.4874F, -37.391F, -8.2692F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.625F,KeyframeAnimations.degreeVec(25.3806F, -22.8252F, -4.1048F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.70833F,KeyframeAnimations.degreeVec(-27.5F, 32.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.875F,KeyframeAnimations.degreeVec(-12.5F, 32.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(2.5F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(-5.1929F, 24.9873F, -0.5968F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.degreeVec(-5.3056F, 27.4768F, -0.8518F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(23.3687F, 8.9984F, 5.52F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54167F,KeyframeAnimations.degreeVec(36.3483F, -20.5931F, -8.9647F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.degreeVec(11.7174F, -35.1272F, -1.4735F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.83333F,KeyframeAnimations.degreeVec(5.4293F, -40.298F, 0.4525F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95833F,KeyframeAnimations.degreeVec(46.991F, 27.4718F, 15.0676F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.08333F,KeyframeAnimations.degreeVec(23.8642F, 37.5209F, -1.0051F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.29167F,KeyframeAnimations.degreeVec(-8.6323F, 42.1598F, -5.068F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.degreeVec(-15.3561F, 49.4678F, -7.4536F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.625F,KeyframeAnimations.degreeVec(14.38F, 23.3989F, 9.0615F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.70833F,KeyframeAnimations.degreeVec(42.2964F, -25.2309F, -21.1975F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.875F,KeyframeAnimations.degreeVec(36.0821F, -30.2224F, -18.3558F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(-2.5F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-0.0F, 1.06F, 0.06F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54167F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.83333F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95833F,KeyframeAnimations.posVec(-0.0F, -1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.08333F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.29167F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.625F,KeyframeAnimations.posVec(-0.0F, -1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.70833F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.875F,KeyframeAnimations.posVec(-0.0F, -1.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.6213F, 17.4828F, 3.2879F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(2.6213F, 17.4828F, 3.2879F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(-2.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.degreeVec(-191.8803F, 54.5339F, -79.8053F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.degreeVec(-187.3571F, 55.479F, -71.2378F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(-109.6007F, 7.9982F, -42.9329F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54167F,KeyframeAnimations.degreeVec(-58.0355F, -21.4367F, -31.1702F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.degreeVec(-115.4045F, -27.1468F, 45.54F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.83333F,KeyframeAnimations.degreeVec(-149.334F, -15.1731F, 50.2306F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95833F,KeyframeAnimations.degreeVec(-60.0429F, 15.6304F, 72.3807F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.08333F,KeyframeAnimations.degreeVec(8.9224F, 3.3779F, 67.7874F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.29167F,KeyframeAnimations.degreeVec(-8.9414F, 2.2341F, 60.3661F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.degreeVec(-28.5309F, -22.2765F, 60.9026F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.625F,KeyframeAnimations.degreeVec(-32.3971F, -0.5921F, 59.8027F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.70833F,KeyframeAnimations.degreeVec(-51.9293F, 14.8468F, 98.3684F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.875F,KeyframeAnimations.degreeVec(-59.6816F, 12.5613F, 97.2443F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.posVec(-0.0F, 0.0F, 2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.posVec(-0.0F, 1.0F, 2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.posVec(-0.0F, 2.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54167F,KeyframeAnimations.posVec(2.0F, -1.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.posVec(2.0F, -1.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.83333F,KeyframeAnimations.posVec(3.0F, 0.0F, -5.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95833F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.08333F,KeyframeAnimations.posVec(-0.0F, -1.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.29167F,KeyframeAnimations.posVec(2.0F, -1.0F, 3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.posVec(-0.0F, -1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.625F,KeyframeAnimations.posVec(-0.0F, -2.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.70833F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.875F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.degreeVec(-42.0747F, -3.9271F, -19.4387F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.degreeVec(-41.9199F, -5.6F, -21.303F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(-0.4222F, -20.1576F, -38.9604F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54167F,KeyframeAnimations.degreeVec(36.3508F, -12.3139F, -55.4749F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.degreeVec(-3.3747F, -18.0945F, -47.0141F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.83333F,KeyframeAnimations.degreeVec(-41.9774F, 0.395F, -34.2994F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95833F,KeyframeAnimations.degreeVec(-19.4728F, -12.7542F, -55.2047F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.08333F,KeyframeAnimations.degreeVec(-38.7225F, -1.8515F, -57.6529F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.29167F,KeyframeAnimations.degreeVec(-49.1446F, 4.0919F, 0.133F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.degreeVec(-20.2611F, 27.867F, 50.2108F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.625F,KeyframeAnimations.degreeVec(-18.1192F, 31.6153F, 55.0929F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.70833F,KeyframeAnimations.degreeVec(-79.2515F, 57.6149F, 20.7893F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.875F,KeyframeAnimations.degreeVec(-84.8652F, 57.7214F, 34.8364F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.08333F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.29167F,KeyframeAnimations.posVec(-1.0F, 0.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.posVec(-3.0F, -1.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.625F,KeyframeAnimations.posVec(-4.0F, -1.0F, -6.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.70833F,KeyframeAnimations.posVec(-5.0F, 0.0F, -5.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.875F,KeyframeAnimations.posVec(-5.0F, -2.0F, -5.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.degreeVec(5.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.degreeVec(-12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(-30.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54167F,KeyframeAnimations.degreeVec(80.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.degreeVec(42.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.83333F,KeyframeAnimations.degreeVec(22.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95833F,KeyframeAnimations.degreeVec(-17.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.08333F,KeyframeAnimations.degreeVec(52.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.29167F,KeyframeAnimations.degreeVec(57.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.625F,KeyframeAnimations.degreeVec(7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.70833F,KeyframeAnimations.degreeVec(72.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.875F,KeyframeAnimations.degreeVec(92.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .build();
    // 冲刺 开始
    private static final AnimationDefinition A6=AnimationDefinition.Builder.withLength(0.91667F)
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.5F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(12.6328F, -14.9401F, -0.5599F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(4.6992F, -0.2869F, 2.6851F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(10.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.degreeVec(15.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(-10.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.degreeVec(-5.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(-4.7355F, 19.5233F, -8.2736F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(-0.0F, -2.5F, 7.5F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(-4.7781F, -4.5419F, 5.4062F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.degreeVec(10.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-0.0F, -1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.posVec(-0.0F, 1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.6213F, 17.4828F, 3.2879F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(7.6213F, 17.4828F, 3.2879F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(10.8849F, 17.027F, 5.8619F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(10.8849F, 17.027F, 5.8619F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.degreeVec(10.8849F, 17.027F, 5.8619F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(5.0368F, 0.5418F, 0.4743F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F,KeyframeAnimations.degreeVec(-2.4632F, 0.5418F, 0.4743F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.posVec(-0.0F, 1.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F,KeyframeAnimations.posVec(-0.0F, 0.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(-0.0607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(2.4393F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(2.4393F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.degreeVec(2.4393F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F,KeyframeAnimations.degreeVec(20.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F,KeyframeAnimations.posVec(-0.0F, 0.0F, 2.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(19.3078F, -5.572F, 27.2832F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(-6.0119F, -4.3007F, 45.734F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(-80.9544F, -8.1118F, 72.4503F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.degreeVec(-82.5167F, -7.5025F, 90.1099F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(-84.9407F, 12.4223F, 91.8533F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.degreeVec(-84.9841F, 9.932F, 91.6295F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-0.0F, -1.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.posVec(-0.0F, -1.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.posVec(-0.0F, -1.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.posVec(-0.0F, -1.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(12.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(-23.052F, 12.3609F, -20.428F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(-79.9899F, 20.1713F, -72.6225F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.degreeVec(-84.2055F, 10.9782F, -81.7594F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(-89.2181F, -4.0205F, -81.9656F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.degreeVec(-89.2197F, -1.5207F, -81.9315F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.posVec(-0.0F, -1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.posVec(-0.0F, 0.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.posVec(-0.0F, 0.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(17.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(85.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(97.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(40.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .build();
    // 冲刺 进行
    private static final AnimationDefinition A7=AnimationDefinition.Builder.withLength(0.66667F).looping()
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54167F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(15.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.degreeVec(12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.degreeVec(15.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54167F,KeyframeAnimations.degreeVec(12.79F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(15.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.posVec(-0.0F, 1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54167F,KeyframeAnimations.posVec(-0.0F, 1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-7.4632F, 0.5418F, 0.4743F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F,KeyframeAnimations.degreeVec(0.0368F, 0.5418F, 0.4743F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.degreeVec(47.5368F, 0.5418F, 0.4743F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(27.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(-32.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(-7.4632F, 0.5418F, 0.4743F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, -1.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.04167F,KeyframeAnimations.posVec(-0.0F, 0.07F, -2.96F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.posVec(-0.0F, 1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.posVec(-0.0F, 2.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.posVec(-0.0F, -1.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(45.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F,KeyframeAnimations.degreeVec(27.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.degreeVec(-35.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.degreeVec(-12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(45.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F,KeyframeAnimations.posVec(-0.0F, 1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.posVec(-0.0F, 2.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.posVec(-0.0F, -1.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.posVec(-0.0F, 0.07F, -2.96F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-84.8218F, 17.4024F, 92.3148F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.degreeVec(-84.9407F, 12.4223F, 91.8533F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.degreeVec(-84.8218F, 17.4024F, 92.3148F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(-84.9407F, 12.4223F, 91.8533F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(-84.8218F, 17.4024F, 92.3148F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, -1.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.posVec(-0.0F, -1.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.posVec(-0.0F, -1.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-89.2102F, -9.0201F, -82.0346F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.degreeVec(-89.2181F, -4.0205F, -81.9656F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.degreeVec(-89.2102F, -9.0201F, -82.0346F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(-89.2181F, -4.0205F, -81.9656F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(-89.2102F, -9.0201F, -82.0346F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.posVec(-0.0F, 0.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.posVec(-0.0F, 0.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .build();
    // 冲刺 进行1.5倍速
    private static final AnimationDefinition A8=AnimationDefinition.Builder.withLength(0.44444F).looping()
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.13889F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.22222F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.36111F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44444F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(15.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.13889F,KeyframeAnimations.degreeVec(12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.22222F,KeyframeAnimations.degreeVec(15.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.36111F,KeyframeAnimations.degreeVec(12.79F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44444F,KeyframeAnimations.degreeVec(15.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.13889F,KeyframeAnimations.posVec(-0.0F, 1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.22222F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.36111F,KeyframeAnimations.posVec(-0.0F, 1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44444F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-7.4632F, 0.5418F, 0.4743F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.08333F,KeyframeAnimations.degreeVec(0.0368F, 0.5418F, 0.4743F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.22222F,KeyframeAnimations.degreeVec(47.5368F, 0.5418F, 0.4743F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.30556F,KeyframeAnimations.degreeVec(27.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.38889F,KeyframeAnimations.degreeVec(-32.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44444F,KeyframeAnimations.degreeVec(-7.4632F, 0.5418F, 0.4743F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, -1.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.02778F,KeyframeAnimations.posVec(-0.0F, 0.07F, -2.96F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.08333F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.22222F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.30556F,KeyframeAnimations.posVec(-0.0F, 1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.38889F,KeyframeAnimations.posVec(-0.0F, 2.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44444F,KeyframeAnimations.posVec(-0.0F, -1.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(45.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.08333F,KeyframeAnimations.degreeVec(27.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(-35.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.22222F,KeyframeAnimations.degreeVec(-12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.30556F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44444F,KeyframeAnimations.degreeVec(45.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.08333F,KeyframeAnimations.posVec(-0.0F, 1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-0.0F, 2.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.22222F,KeyframeAnimations.posVec(-0.0F, -1.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F,KeyframeAnimations.posVec(-0.0F, 0.07F, -2.96F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.30556F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44444F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-84.8218F, 17.4024F, 92.3148F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(-84.9407F, 12.4223F, 91.8533F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.22222F,KeyframeAnimations.degreeVec(-84.8218F, 17.4024F, 92.3148F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.38889F,KeyframeAnimations.degreeVec(-84.9407F, 12.4223F, 91.8533F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44444F,KeyframeAnimations.degreeVec(-84.8218F, 17.4024F, 92.3148F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, -1.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.22222F,KeyframeAnimations.posVec(-0.0F, -1.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44444F,KeyframeAnimations.posVec(-0.0F, -1.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-89.2102F, -9.0201F, -82.0346F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(-89.2181F, -4.0205F, -81.9656F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.22222F,KeyframeAnimations.degreeVec(-89.2102F, -9.0201F, -82.0346F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.38889F,KeyframeAnimations.degreeVec(-89.2181F, -4.0205F, -81.9656F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44444F,KeyframeAnimations.degreeVec(-89.2102F, -9.0201F, -82.0346F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.22222F,KeyframeAnimations.posVec(-0.0F, 0.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44444F,KeyframeAnimations.posVec(-0.0F, 0.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .build();
    // 冲刺 结束
    private static final AnimationDefinition A9=AnimationDefinition.Builder.withLength(1.20833F)
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(5.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(15.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.degreeVec(-12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(-25.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(-15.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.degreeVec(-30.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.20833F,KeyframeAnimations.degreeVec(2.5F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(1.20833F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(15.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.degreeVec(17.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(22.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(27.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.degreeVec(30.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.20833F,KeyframeAnimations.degreeVec(-2.5F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.posVec(-0.0F, -1.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.20833F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(10.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.degreeVec(25.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(37.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(27.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.04167F,KeyframeAnimations.degreeVec(12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.20833F,KeyframeAnimations.degreeVec(2.6213F, 17.4828F, 3.2879F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, -1.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.04167F,KeyframeAnimations.posVec(-0.0F, 0.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.posVec(-0.0F, 0.0F, 3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.posVec(-0.0F, -1.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.posVec(-0.0F, -2.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.04167F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.20833F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(45.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(35.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(-10.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.degreeVec(5.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.degreeVec(-5.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.16667F,KeyframeAnimations.degreeVec(-2.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-0.0F, 1.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.posVec(-0.0F, 0.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.posVec(-0.0F, 0.0F, -7.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.posVec(-0.0F, 0.0F, -7.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.posVec(-0.0F, 0.0F, -6.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.posVec(-0.0F, 0.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.04167F,KeyframeAnimations.posVec(-0.0F, 1.0F, -1.41F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.16667F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-84.8218F, 17.4024F, 92.3148F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(-85.0549F, 2.4602F, 90.975F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(-84.9832F, -9.993F, 89.8896F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.degreeVec(-84.8218F, 17.4024F, 92.3149F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(-85.6872F, 22.5918F, 90.1062F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(-85.5074F, 27.5771F, 90.5299F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.degreeVec(-78.6436F, 14.6009F, 79.1711F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.20833F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, -1.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-0.0F, -1.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.posVec(-0.0F, -1.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.posVec(-0.0F, -1.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.20833F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-89.2102F, -9.0201F, -82.0346F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(-89.2186F, 3.4788F, -81.8633F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(-89.1887F, 15.9778F, -81.6874F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.degreeVec(-89.2102F, -9.02F, -82.0346F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(-89.196F, -14.0196F, -82.1056F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(-89.1615F, -21.5188F, -82.2184F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.degreeVec(-88.0342F, -38.5532F, -63.7134F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.20833F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-0.0F, 0.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.posVec(-0.0F, 0.0F, -4.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.posVec(-0.0F, 0.0F, -3.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.20833F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(-5.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.degreeVec(-7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.degreeVec(-10.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.91667F,KeyframeAnimations.degreeVec(7.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.20833F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(1.20833F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .build();
    // 范围buff强化监狱生物 吹哨召集挥动警棍强化
    private static final AnimationDefinition A10=AnimationDefinition.Builder.withLength(2.5F)
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.5F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.degreeVec(20.0F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(23.0115F, -17.1113F, -1.9999F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(2.189F, -12.2295F, 0.8137F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(-3.4466F, -1.8863F, 0.4109F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.66667F,KeyframeAnimations.degreeVec(-8.2979F, -16.3108F, 2.0322F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(-12.811F, -12.2295F, 0.8137F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.83333F,KeyframeAnimations.degreeVec(-14.3768F, -4.6812F, -1.1704F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95833F,KeyframeAnimations.degreeVec(-17.9081F, -15.1306F, 2.0203F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.08333F,KeyframeAnimations.degreeVec(-20.311F, -12.2295F, 0.8137F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.29167F,KeyframeAnimations.degreeVec(-5.311F, -12.2295F, 0.8137F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.degreeVec(9.9124F, -17.1567F, -0.0659F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.75F,KeyframeAnimations.degreeVec(-8.2961F, 9.6252F, 0.5189F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F,KeyframeAnimations.degreeVec(-3.4931F, 6.7064F, -2.6836F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(-13.4931F, 6.7064F, -2.6836F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F,KeyframeAnimations.degreeVec(2.5F, -12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.degreeVec(-12.2131F, 2.7304F, 2.1564F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(-7.2611F, -4.5629F, 3.9593F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(7.5926F, 3.2024F, 2.4865F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(9.7013F, 13.5468F, 1.3061F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.08333F,KeyframeAnimations.degreeVec(4.7013F, 13.5468F, 1.3061F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.29167F,KeyframeAnimations.degreeVec(2.2013F, 13.5468F, 1.3061F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.degreeVec(-7.094F, 20.5049F, -3.7032F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.79167F,KeyframeAnimations.degreeVec(-7.361F, 25.4652F, -4.3863F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F,KeyframeAnimations.degreeVec(13.2448F, -8.5017F, -1.0023F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(18.2448F, -8.5017F, -1.0023F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F,KeyframeAnimations.degreeVec(-2.5F, 12.5F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20833F,KeyframeAnimations.posVec(-0.0F, -1.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.posVec(-0.0F, -1.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.posVec(-0.0F, -1.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.08333F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.6213F, 17.4828F, 3.2879F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F,KeyframeAnimations.degreeVec(2.6213F, 17.4828F, 3.2879F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F,KeyframeAnimations.degreeVec(-2.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(22.981F, 9.0312F, 21.6951F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.83333F,KeyframeAnimations.degreeVec(27.981F, 9.0312F, 21.6951F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.08333F,KeyframeAnimations.degreeVec(22.981F, 9.0312F, 21.6951F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.29167F,KeyframeAnimations.degreeVec(12.981F, 9.0312F, 21.6951F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.degreeVec(-172.0109F, 23.3456F, -28.4915F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.79167F,KeyframeAnimations.degreeVec(-179.5428F, 10.8461F, -28.5993F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F,KeyframeAnimations.degreeVec(-81.7846F, 9.1091F, 0.1162F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(-86.7846F, 9.1091F, 0.1162F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.79167F,KeyframeAnimations.posVec(-0.0F, 1.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F,KeyframeAnimations.posVec(-0.0F, 0.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(-71.5024F, 15.0962F, 23.8467F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.degreeVec(-86.0705F, 39.1244F, 38.4893F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.degreeVec(-120.2485F, 44.7511F, 9.6992F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.08333F,KeyframeAnimations.degreeVec(-125.7493F, 51.2704F, 5.5045F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.29167F,KeyframeAnimations.degreeVec(-69.4296F, 24.774F, 17.6583F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.degreeVec(-40.8231F, -4.5242F, 2.6063F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.75F,KeyframeAnimations.degreeVec(-30.024F, -13.8844F, -24.8864F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F,KeyframeAnimations.degreeVec(25.9985F, 0.1329F, -28.8698F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(31.0578F, -5.9813F, -33.1868F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F,KeyframeAnimations.degreeVec(2.462F, 0.434F, -9.9906F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftArm",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.posVec(1.0F, -1.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F,KeyframeAnimations.posVec(1.0F, -2.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F,KeyframeAnimations.posVec(1.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.08333F,KeyframeAnimations.posVec(1.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.29167F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.75F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F,KeyframeAnimations.posVec(-0.0F, 0.0F, 1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.posVec(-0.0F, 0.0F, 2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.29167F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F,KeyframeAnimations.degreeVec(2.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.79167F,KeyframeAnimations.degreeVec(-12.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F,KeyframeAnimations.degreeVec(55.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F,KeyframeAnimations.degreeVec(70.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .build();
    private final org.joml.Vector3f scratch=new org.joml.Vector3f();
    private void layer(net.minecraft.world.entity.AnimationState state,AnimationDefinition clip,float age,float weight){
        state.updateTime(age,1F);
        if(state.isStarted() && weight>0)KeyframeAnimations.animate(this,clip,state.getAccumulatedTime(),weight,scratch);
    }
    private final ModelPart[] parts=root.getAllParts().toArray(ModelPart[]::new);
    private final java.util.Map<PrisonGuard,Blend> history=new java.util.WeakHashMap<>();
    // 同 WitherWarlordModel 的四刻全身过渡，缓存数组按实体隔离，同一帧重复绘制不推进。
    private static final class Blend {
        int mode;
        float last=Float.NEGATIVE_INFINITY, start=Float.NEGATIVE_INFINITY;
        final float[] previous, from;
        Blend(int n){previous=new float[n*6];from=new float[n*6];}
    }

    private void blend(PrisonGuard entity,int mode,float age){
        Blend state=history.computeIfAbsent(entity,key->new Blend(parts.length));
        if(age<state.last || age-state.last>4)state.start=Float.NEGATIVE_INFINITY;
        else if(state.mode!=mode){
            System.arraycopy(state.previous,0,state.from,0,state.previous.length);
            state.start=age;
        }
        float t=Math.min(1,(age-state.start)/4F);
        t=t*t*(3-2*t);
        float[] f=state.from,p=state.previous;
        int i=0;
        for(var part:parts){
            if(t<1){
                part.x=f[i]+(part.x-f[i])*t;part.y=f[i+1]+(part.y-f[i+1])*t;part.z=f[i+2]+(part.z-f[i+2])*t;
                part.xRot=angle(f[i+3],part.xRot,t);part.yRot=angle(f[i+4],part.yRot,t);part.zRot=angle(f[i+5],part.zRot,t);
            }
            p[i++]=part.x;p[i++]=part.y;p[i++]=part.z;p[i++]=part.xRot;p[i++]=part.yRot;p[i++]=part.zRot;
        }
        state.mode=mode;state.last=age;
    }
    private static float angle(float from,float to,float fraction){
        return from+net.minecraft.util.Mth.wrapDegrees((to-from)*net.minecraft.util.Mth.RAD_TO_DEG)*net.minecraft.util.Mth.DEG_TO_RAD*fraction;
    }

    @Override public void setupAnim(PrisonGuard mob,float swing,float amount,float age,float yaw,float pitch){
        sample(mob,swing,amount,age,yaw,pitch);
        int mode=mob.action();
        if(mode==PrisonGuard.RUSH && mob.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED))mode=-PrisonGuard.RUSH;
        if(mode==0 && mob.lookAroundAnimation.isStarted())mode=-PrisonGuard.WHISTLE;
        blend(mob,mode,age);
    }
    private void sample(PrisonGuard mob,float swing,float amount,float age,float yaw,float pitch){
        root.getAllParts().forEach(ModelPart::resetPose);
        float free=1F;
        boolean whistle=mob.whistleAnimationState.isStarted();
        var action=whistle?mob.whistleAnimationState:mob.attackAnimationState;
        if(action.isStarted()){
            var clip=switch(mob.action()){
                case PrisonGuard.WHISTLE->A10;
                case PrisonGuard.COMBO->A5;
                case PrisonGuard.READY->A6;
                case PrisonGuard.RUSH->mob.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED)?A8:A7;
                case PrisonGuard.FINISH->A9;
                default->A4;
            };
            action.updateTime(age,1F);
            // 只在末段回到行走层，原片挥棍、命中、吹哨、强化关键帧不改速。
            float weight=mob.action()>=PrisonGuard.READY?1F:net.minecraft.util.Mth.clamp((clip.lengthInSeconds()*1000F-action.getAccumulatedTime())/((whistle?50-40:20-9)*50F),0F,1F);
            KeyframeAnimations.animate(this,clip,action.getAccumulatedTime(),weight,scratch);
            free=1F-weight;
        }
        float combat=mob.combatBlend(net.minecraft.util.Mth.clamp(age-mob.tickCount,0F,1F));
        float walk=net.minecraft.util.Mth.clamp(amount*2F,0F,1F);
        if(mob.action()==PrisonGuard.FINISH)walk*=net.minecraft.util.Mth.clamp((PrisonGuard.IMPACT-action.getAccumulatedTime()/50F)/4F,0F,1F);
        if(walk>0 && (mob.action()==PrisonGuard.SWING || mob.action()==PrisonGuard.COMBO || mob.action()==PrisonGuard.FINISH)){
            var r=right.storePose();var l=left.storePose();
            right.resetPose();left.resetPose();
            animateWalk(LEGS,swing,walk,1.5F,1F);
            blendLeg(right,r,walk);blendLeg(left,l,walk);
            var walkingR=right.storePose();var walkingL=left.storePose();
            animateWalk(A3,swing,free*walk,1.5F,1F);
            right.loadPose(walkingR);left.loadPose(walkingL);
            return;
        }
        // 同相位、归一权重，模型共享时不保存任何实体的步态进度。
        animateWalk(A2,swing,free*walk*(1F-combat),1.5F,1F);
        animateWalk(A3,swing,free*walk*combat,1.5F,1F);
        if(mob.lookAroundAnimation.isStarted())layer(mob.lookAroundAnimation,A1,age,free*(1F-walk));
        else layer(mob.idleAnimation,A0,age,free*(1F-walk));
        var head=getAnyDescendantWithName("head").orElseThrow();
        head.yRot+=free*yaw*net.minecraft.util.Mth.DEG_TO_RAD;
        head.xRot+=free*pitch*net.minecraft.util.Mth.DEG_TO_RAD;
    }
    private static final AnimationDefinition LEGS=new AnimationDefinition(A3.lengthInSeconds(),true,
            java.util.Map.of("RightLeg",A3.boneAnimations().get("RightLeg"),"LeftLeg",A3.boneAnimations().get("LeftLeg")));
    private static void blendLeg(ModelPart part,PartPose pose,float walk){
        var rest=part.getInitialPose();float w=1F-walk;
        part.x+=(pose.x-rest.x)*w;part.y+=(pose.y-rest.y)*w;part.z+=(pose.z-rest.z)*w;
        part.xRot+=(pose.xRot-rest.xRot)*w;part.yRot+=(pose.yRot-rest.yRot)*w;part.zRot+=(pose.zRot-rest.zRot)*w;
    }
}
