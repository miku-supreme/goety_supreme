package cn.blockforge.generated.goetysupreme.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;
import cn.blockforge.generated.goetysupreme.entity.IronGolemServant;
import cn.blockforge.generated.goetysupreme.model.IronGolemServantModel;

public final class IronGolemServantModel extends EntityModel<IronGolemServant> {

    /** 「pro golem」形态的独立模型（128×128，骨骼名 body → Head/arm0/arm1/leg0/leg1）。 */
    public static final net.minecraft.client.model.geom.ModelLayerLocation PRO_LAYER_LOCATION =
            new net.minecraft.client.model.geom.ModelLayerLocation(
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("goety_supreme", "iron_golem_pro"), "main");

    private final ModelPart root;
    private final ModelPart proRoot;
    private final ModelPart proHead;
    private final ModelPart proArm0;
    private final ModelPart proArm1;
    private final ModelPart proLeg0;
    private final ModelPart proLeg1;
    /** 本帧是否使用 pro 形态（由 prepareMobModel 按实体名字设置）。 */
    private boolean proForm;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public IronGolemServantModel(ModelPart root) {
        this(root, root);
    }

    public IronGolemServantModel(ModelPart root, ModelPart proRoot) {
        this.root = root;
        this.proRoot = proRoot;
        this.proHead = proRoot.getChild("body").getChild("Head");
        this.proArm0 = proRoot.getChild("body").getChild("arm0");
        this.proArm1 = proRoot.getChild("body").getChild("arm1");
        this.proLeg0 = proRoot.getChild("body").getChild("leg0");
        this.proLeg1 = proRoot.getChild("body").getChild("leg1");
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        return IronGolemModel.createBodyLayer();
    }

    @Override
    public void prepareMobModel(IronGolemServant servant, float limbSwing, float limbSwingAmount, float partialTick) {
        this.proForm = isProForm(servant);
        ModelPart rightArm = this.proForm ? this.proArm0 : this.rightArm;
        ModelPart leftArm = this.proForm ? this.proArm1 : this.leftArm;
        int attack = servant.getAttackAnimationTick();
        if (attack > 0) {
            rightArm.xRot = -2.0F + 1.5F * Mth.triangleWave((float) attack - partialTick, 10.0F);
            leftArm.xRot = -2.0F + 1.5F * Mth.triangleWave((float) attack - partialTick, 10.0F);
        } else {
            rightArm.xRot = (-0.2F + 1.5F * Mth.triangleWave(limbSwing, 13.0F)) * limbSwingAmount;
            leftArm.xRot = (-0.2F - 1.5F * Mth.triangleWave(limbSwing, 13.0F)) * limbSwingAmount;
        }
    }

    @Override
    public void setupAnim(IronGolemServant servant, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        ModelPart head = this.proForm ? this.proHead : this.head;
        ModelPart rightLeg = this.proForm ? this.proLeg0 : this.rightLeg;
        ModelPart leftLeg = this.proForm ? this.proLeg1 : this.leftLeg;
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        rightLeg.xRot = -1.5F * Mth.triangleWave(limbSwing, 13.0F) * limbSwingAmount;
        leftLeg.xRot = 1.5F * Mth.triangleWave(limbSwing, 13.0F) * limbSwingAmount;
        rightLeg.yRot = 0.0F;
        leftLeg.yRot = 0.0F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight,
            int packedOverlay, float red, float green, float blue, float alpha) {
        (this.proForm ? this.proRoot : this.root).render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    /** 中英文彩蛋名都忽略大小写和首尾空格。 */
    public static boolean isProForm(IronGolemServant servant) {
        net.minecraft.network.chat.Component name = servant.getCustomName();
        String value = name == null ? "" : name.getString().trim();
        return "pro golem".equalsIgnoreCase(value) || "铁傀儡pro".equalsIgnoreCase(value);
    }

    public static LayerDefinition createProBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 40).addBox(-9.0F, -2.0F, -6.0F, 18.0F, 12.0F, 11.0F, new CubeDeformation(0.0F))
		.texOffs(0, 85).addBox(-9.0F, -2.0F, -6.0F, 18.0F, 12.0F, 11.0F, new CubeDeformation(0.3F))
		.texOffs(0, 70).addBox(-4.5F, 10.0F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.5F))
		.texOffs(2, 4).addBox(-6.0F, 0.7F, -6.4F, 2.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -7.0F, 0.0F));

		PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(2, 2).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 1.0F, -6.5F, 0.0F, 0.0F, 0.7854F));

		PartDefinition Head = body.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -12.0F, -5.5F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(0, 18).addBox(-4.0F, -7.0F, -5.5F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.3F))
		.texOffs(82, 2).addBox(-4.0F, -12.0F, -5.5F, 8.0F, 11.0F, 8.0F, new CubeDeformation(0.5F))
		.texOffs(24, 0).addBox(-1.0F, -5.0F, -7.5F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -2.0F));

		PartDefinition arm0 = body.addOrReplaceChild("arm0", CubeListBuilder.create().texOffs(60, 21).addBox(-13.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(80, 21).addBox(-13.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F, new CubeDeformation(0.3F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition arm1 = body.addOrReplaceChild("arm1", CubeListBuilder.create().texOffs(60, 58).addBox(9.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(80, 21).mirror().addBox(9.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F, new CubeDeformation(0.3F)).mirror(false), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition leg0 = body.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(37, 0).addBox(-3.5F, -3.0F, -3.0F, 6.0F, 16.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, 18.0F, 0.0F));

		PartDefinition leg1 = body.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(60, 0).mirror().addBox(-3.5F, -3.0F, -3.0F, 6.0F, 16.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.0F, 18.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}
}
