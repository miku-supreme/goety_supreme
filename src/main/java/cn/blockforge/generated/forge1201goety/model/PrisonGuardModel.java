package cn.blockforge.generated.goetysupreme.model;
import cn.blockforge.generated.goetysupreme.entity.PrisonGuard;
import net.minecraft.client.animation.*;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;

/** 原始监狱警卫 BB5 模型：保留骨骼、方块 UV、镜像、膨胀量和全部关键帧。 */
public final class PrisonGuardModel extends HierarchicalModel<PrisonGuard> {
    private final ModelPart root=build().bakeRoot();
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
    // 攻击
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
            new Keyframe(0F,KeyframeAnimations.degreeVec(-2.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(7.4393F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.degreeVec(-2.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.degreeVec(-12.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(-10.0607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.degreeVec(-2.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F,KeyframeAnimations.degreeVec(-2.5607F, -12.4879F, -4.446F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("LeftLeg",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.posVec(-0.0F, 1.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.33333F,KeyframeAnimations.posVec(-0.0F, 0.0F, -2.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.41667F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.posVec(-0.0F, -1.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.posVec(-0.0F, 0.0F, -1.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("RightArm",new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F,KeyframeAnimations.degreeVec(9.6671F, 10.9516F, 17.0073F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(9.9883F, 54.7288F, 72.7817F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(39.7791F, 58.6673F, 128.7986F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(205.8685F, 23.656F, 280.1907F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(305.6714F, -3.9306F, 316.8969F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(242.9911F, -34.3618F, 432.0054F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.degreeVec(235.2199F, -60.5967F, 461.8069F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.degreeVec(368.371F, 10.1211F, 378.5668F),AnimationChannel.Interpolations.CATMULLROM)))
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
            new Keyframe(0.16667F,KeyframeAnimations.degreeVec(20.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.29167F,KeyframeAnimations.degreeVec(17.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F,KeyframeAnimations.degreeVec(-15.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45833F,KeyframeAnimations.degreeVec(55.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58333F,KeyframeAnimations.degreeVec(17.5F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.70833F,KeyframeAnimations.degreeVec(-15.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.degreeVec(-0.0F, -0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("weapon",new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F,KeyframeAnimations.posVec(-0.0F, 0.0F, 0.0F),AnimationChannel.Interpolations.CATMULLROM)))
        .build();
    // 范围buff强化监狱生物 吹哨召集挥动警棍强化
    private static final AnimationDefinition A5=AnimationDefinition.Builder.withLength(2.5F)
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
    @Override public void setupAnim(PrisonGuard mob,float swing,float amount,float age,float yaw,float pitch){
        root.getAllParts().forEach(ModelPart::resetPose);
        float free=1F;
        boolean whistle=mob.whistleAnimationState.isStarted();
        var action=whistle?mob.whistleAnimationState:mob.attackAnimationState;
        if(action.isStarted()){
            var clip=whistle?A5:A4;
            action.updateTime(age,1F);
            // 只在末段回到行走层，原片挥棍、命中、吹哨、强化关键帧不改速。
            float weight=net.minecraft.util.Mth.clamp((clip.lengthInSeconds()*1000F-action.getAccumulatedTime())/((whistle?50-40:20-9)*50F),0F,1F);
            KeyframeAnimations.animate(this,clip,action.getAccumulatedTime(),weight,scratch);
            free=1F-weight;
        }
        float combat=mob.combatBlend(net.minecraft.util.Mth.clamp(age-mob.tickCount,0F,1F));
        float walk=net.minecraft.util.Mth.clamp(amount*2F,0F,1F);
        // 同相位、归一权重，模型共享时不保存任何实体的步态进度。
        animateWalk(A2,swing,free*walk*(1F-combat),1.5F,1F);
        animateWalk(A3,swing,free*walk*combat,1.5F,1F);
        if(mob.lookAroundAnimation.isStarted())layer(mob.lookAroundAnimation,A1,age,free*(1F-walk));
        else layer(mob.idleAnimation,A0,age,free*(1F-walk));
        var head=getAnyDescendantWithName("head").orElseThrow();
        head.yRot+=free*yaw*net.minecraft.util.Mth.DEG_TO_RAD;
        head.xRot+=free*pitch*net.minecraft.util.Mth.DEG_TO_RAD;
    }
}
