package cn.blockforge.generated.goetysupreme.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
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
import cn.blockforge.generated.goetysupreme.entity.CoalGolem;
import cn.blockforge.generated.goetysupreme.renderer.CoalGolemAnimations;
import cn.blockforge.generated.goetysupreme.renderer.CoalGolemAnimationsExtra;
import cn.blockforge.generated.goetysupreme.renderer.ProCoalGolemAnimations;
import net.minecraft.world.entity.Entity;

public class CoalGolemModel<T extends Entity> extends HierarchicalModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("goety_supreme", "coal_golem"), "main");
	/** 「pro coal golem」形态用的独立模型（256×256 图集，多一副眼镜）。 */
	public static final ModelLayerLocation PRO_LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("goety_supreme", "coal_golem_pro"), "main");
	private final ModelPart root;
	private final ModelPart proRoot;
	private final ModelPart proHead;
	private boolean proForm;
	private final ModelPart golem;
	private final ModelPart downbody;
	private final ModelPart upbody;
	private final ModelPart core;
	private final ModelPart head;
	private final ModelPart leftarm;
	private final ModelPart leftarm2;
	private final ModelPart bone5;
	private final ModelPart hand;
	private final ModelPart bone4;
	private final ModelPart bone6;
	private final ModelPart bone7;
	private final ModelPart rightarm;
	private final ModelPart rightarm2;
	private final ModelPart bone;
	private final ModelPart bone2;
	private final ModelPart bone3;
	private final ModelPart leftleg;
	private final ModelPart rightleg;

	public CoalGolemModel(ModelPart root) {
		this(root, root);
	}

	public CoalGolemModel(ModelPart root, ModelPart proRoot) {
		this.root = root;
		this.proRoot = proRoot;
		this.proHead = proRoot.getChild("golem").getChild("downbody").getChild("upbody").getChild("head");
		this.golem = root.getChild("golem");
		this.downbody = this.golem.getChild("downbody");
		this.upbody = this.downbody.getChild("upbody");
		this.core = this.upbody.getChild("core");
		this.head = this.upbody.getChild("head");
		this.leftarm = this.upbody.getChild("leftarm");
		this.leftarm2 = this.leftarm.getChild("leftarm2");
		this.bone5 = this.leftarm2.getChild("bone5");
		this.hand = this.leftarm2.getChild("hand");
		this.bone4 = this.hand.getChild("bone4");
		this.bone6 = this.hand.getChild("bone6");
		this.bone7 = this.hand.getChild("bone7");
		this.rightarm = this.upbody.getChild("rightarm");
		this.rightarm2 = this.rightarm.getChild("rightarm2");
		this.bone = this.rightarm2.getChild("bone");
		this.bone2 = this.rightarm2.getChild("bone2");
		this.bone3 = this.rightarm2.getChild("bone3");
		this.leftleg = this.golem.getChild("leftleg");
		this.rightleg = this.golem.getChild("rightleg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition golem = partdefinition.addOrReplaceChild("golem", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition downbody = golem.addOrReplaceChild("downbody", CubeListBuilder.create().texOffs(120, 36).addBox(-11.0F, -8.0F, -7.0F, 22.0F, 8.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -20.0F, 0.0F));

		PartDefinition upbody = downbody.addOrReplaceChild("upbody", CubeListBuilder.create().texOffs(0, 0).addBox(-20.0F, -32.0F, -10.0F, 40.0F, 32.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -8.0F, 0.0F));

		PartDefinition cube_r1 = upbody.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 7).addBox(-2.0F, -4.0F, 0.0F, 4.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(11.0F, -36.0F, -2.0F, 0.0F, -0.7854F, 0.0F));

		PartDefinition cube_r2 = upbody.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 7).addBox(-2.0F, -4.0F, 0.0F, 4.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(11.0F, -36.0F, -2.0F, 0.0F, 0.7854F, 0.0F));

		PartDefinition cube_r3 = upbody.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.5F, -35.5F, 2.2F, 0.0F, -0.7854F, 0.0F));

		PartDefinition cube_r4 = upbody.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.5F, -35.5F, 2.2F, 0.0F, 0.7854F, 0.0F));

		PartDefinition core = upbody.addOrReplaceChild("core", CubeListBuilder.create().texOffs(49, 90).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -12.0F, 6.0F));

		PartDefinition head = upbody.addOrReplaceChild("head", CubeListBuilder.create().texOffs(124, 8).addBox(-8.0F, -8.0F, -12.0F, 16.0F, 16.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(180, 12).addBox(4.0F, 8.0F, -12.0F, 4.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -24.0F, -10.0F));

		PartDefinition cube_r5 = head.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(168, 1).addBox(0.0F, -5.5F, -3.0F, 0.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.4F, -10.5F, -8.0F, 0.0F, -0.7854F, 0.0F));

		PartDefinition cube_r6 = head.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(168, 9).addBox(-0.5F, -2.5F, -3.5F, 0.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.4F, -10.5F, -8.0F, 0.0F, 0.7854F, 0.0F));

		PartDefinition leftarm = upbody.addOrReplaceChild("leftarm", CubeListBuilder.create().texOffs(3, 122).addBox(-14.0F, 0.0F, -6.0F, 14.0F, 24.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(-20.0F, -30.0F, 0.0F));

		PartDefinition leftarm2 = leftarm.addOrReplaceChild("leftarm2", CubeListBuilder.create().texOffs(55, 134).addBox(-7.0F, 0.0F, -7.0F, 14.0F, 10.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(-11.0F, 24.0F, 0.0F));

		PartDefinition bone5 = leftarm2.addOrReplaceChild("bone5", CubeListBuilder.create().texOffs(111, 135).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 12.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 9.0F, 0.0F));

		PartDefinition hand = leftarm2.addOrReplaceChild("hand", CubeListBuilder.create().texOffs(159, 138).addBox(-7.0F, 0.0F, -7.0F, 14.0F, 7.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 18.0F, 0.0F));

		PartDefinition bone4 = hand.addOrReplaceChild("bone4", CubeListBuilder.create().texOffs(201, 141).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.5F, 7.0F, -5.5F));

		PartDefinition bone6 = hand.addOrReplaceChild("bone6", CubeListBuilder.create().texOffs(201, 141).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.5F, 7.0F, 5.5F));

		PartDefinition bone7 = hand.addOrReplaceChild("bone7", CubeListBuilder.create().texOffs(201, 141).mirror().addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.5F, 7.0F, -0.1F));

		PartDefinition rightarm = upbody.addOrReplaceChild("rightarm", CubeListBuilder.create().texOffs(0, 52).mirror().addBox(0.0F, 0.0F, -6.0F, 14.0F, 24.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(20.0F, -30.0F, 0.0F));

		PartDefinition cube_r7 = rightarm.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.5F, -2.5F, 1.2F, 0.0F, -0.7854F, 0.0F));

		PartDefinition cube_r8 = rightarm.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.5F, -3.5F, 1.2F, 0.0F, 0.7854F, 0.0F));

		PartDefinition rightarm2 = rightarm.addOrReplaceChild("rightarm2", CubeListBuilder.create().texOffs(3, 88).mirror().addBox(-5.5F, 0.0F, -6.0F, 11.0F, 22.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(11.0F, 24.0F, 0.0F));

		PartDefinition bone = rightarm2.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(3.0F, 20.0F, -3.0F));

		PartDefinition cube_r9 = bone.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(97, 55).addBox(-1.5F, -5.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition bone2 = rightarm2.addOrReplaceChild("bone2", CubeListBuilder.create(), PartPose.offset(3.0F, 20.0F, 3.0F));

		PartDefinition cube_r10 = bone2.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(97, 55).addBox(-1.5F, -5.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition bone3 = rightarm2.addOrReplaceChild("bone3", CubeListBuilder.create(), PartPose.offset(-3.5F, 20.0F, -3.0F));

		PartDefinition cube_r11 = bone3.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(81, 57).addBox(-1.5F, -4.0F, -2.5F, 3.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition leftleg = golem.addOrReplaceChild("leftleg", CubeListBuilder.create().texOffs(113, 58).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 20.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(-12.0F, -20.0F, 0.0F));

		PartDefinition rightleg = golem.addOrReplaceChild("rightleg", CubeListBuilder.create().texOffs(161, 58).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 20.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(12.0F, -20.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	public static LayerDefinition createProBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition golem = partdefinition.addOrReplaceChild("golem", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition downbody = golem.addOrReplaceChild("downbody", CubeListBuilder.create().texOffs(120, 36).addBox(-11.0F, -8.0F, -7.0F, 22.0F, 8.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -20.0F, 0.0F));

		PartDefinition upbody = downbody.addOrReplaceChild("upbody", CubeListBuilder.create().texOffs(0, 0).addBox(-20.0F, -32.0F, -10.0F, 40.0F, 32.0F, 20.0F, new CubeDeformation(0.0F))
		.texOffs(0, 158).addBox(-20.0F, -32.0F, -10.0F, 40.0F, 32.0F, 20.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, -8.0F, 0.0F));

		PartDefinition cube_r1 = upbody.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 7).addBox(-2.0F, -4.0F, 0.0F, 4.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(11.0F, -36.0F, -2.0F, 0.0F, -0.7854F, 0.0F));

		PartDefinition cube_r2 = upbody.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 7).addBox(-2.0F, -4.0F, 0.0F, 4.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(11.0F, -36.0F, -2.0F, 0.0F, 0.7854F, 0.0F));

		PartDefinition cube_r3 = upbody.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.5F, -35.5F, 2.2F, 0.0F, -0.7854F, 0.0F));

		PartDefinition cube_r4 = upbody.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.5F, -35.5F, 2.2F, 0.0F, 0.7854F, 0.0F));

		PartDefinition core = upbody.addOrReplaceChild("core", CubeListBuilder.create().texOffs(49, 90).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -12.0F, 6.0F));

		PartDefinition head = upbody.addOrReplaceChild("head", CubeListBuilder.create().texOffs(124, 8).addBox(-8.0F, -8.0F, -12.0F, 16.0F, 16.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(180, 12).addBox(4.0F, 8.0F, -12.0F, 4.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -24.0F, -10.0F));

		PartDefinition cube_r5 = head.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(238, 20).addBox(0.0F, -5.5F, -5.0F, 0.0F, 11.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0465F, -13.5F, -7.6465F, -3.1416F, -0.7854F, 3.1416F));

		PartDefinition cube_r6 = head.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(238, 20).addBox(0.0F, -8.5F, -4.0F, 0.0F, 11.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(168, 1).addBox(0.0F, -5.5F, -3.0F, 0.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.4F, -10.5F, -8.0F, 0.0F, -0.7854F, 0.0F));

		PartDefinition cube_r7 = head.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(168, 9).addBox(-0.5F, -2.5F, -3.5F, 0.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.4F, -10.5F, -8.0F, 0.0F, 0.7854F, 0.0F));

		PartDefinition glasses = head.addOrReplaceChild("glasses", CubeListBuilder.create().texOffs(200, 11).addBox(-8.0F, -2.5F, -6.0F, 16.0F, 5.0F, 12.0F, new CubeDeformation(0.2F)), PartPose.offset(0.0F, 5.5F, -6.0F));

		PartDefinition leftarm = upbody.addOrReplaceChild("leftarm", CubeListBuilder.create().texOffs(3, 122).addBox(-14.0F, 0.0F, -6.0F, 14.0F, 24.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(120, 202).addBox(-14.0F, 0.0F, -6.0F, 14.0F, 24.0F, 12.0F, new CubeDeformation(0.3F))
		.texOffs(172, 202).addBox(-14.0F, 18.0F, -6.0F, 14.0F, 6.0F, 12.0F, new CubeDeformation(0.6F)), PartPose.offset(-20.0F, -30.0F, 0.0F));

		PartDefinition leftarm2 = leftarm.addOrReplaceChild("leftarm2", CubeListBuilder.create().texOffs(55, 134).addBox(-7.0F, 0.0F, -7.0F, 14.0F, 10.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(-11.0F, 24.0F, 0.0F));

		PartDefinition bone5 = leftarm2.addOrReplaceChild("bone5", CubeListBuilder.create().texOffs(111, 135).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 12.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 9.0F, 0.0F));

		PartDefinition hand = leftarm2.addOrReplaceChild("hand", CubeListBuilder.create().texOffs(159, 138).addBox(-7.0F, 0.0F, -7.0F, 14.0F, 7.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 18.0F, 0.0F));

		PartDefinition bone4 = hand.addOrReplaceChild("bone4", CubeListBuilder.create().texOffs(201, 141).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.5F, 7.0F, -5.5F));

		PartDefinition bone6 = hand.addOrReplaceChild("bone6", CubeListBuilder.create().texOffs(201, 141).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.5F, 7.0F, 5.5F));

		PartDefinition bone7 = hand.addOrReplaceChild("bone7", CubeListBuilder.create().texOffs(201, 141).mirror().addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.5F, 7.0F, -0.1F));

		PartDefinition rightarm = upbody.addOrReplaceChild("rightarm", CubeListBuilder.create().texOffs(0, 52).mirror().addBox(0.0F, 0.0F, -6.0F, 14.0F, 24.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(120, 166).mirror().addBox(0.0F, 0.0F, -6.0F, 14.0F, 24.0F, 12.0F, new CubeDeformation(0.3F)).mirror(false), PartPose.offset(20.0F, -30.0F, 0.0F));

		PartDefinition cube_r8 = rightarm.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.5F, -2.5F, 1.2F, 0.0F, -0.7854F, 0.0F));

		PartDefinition cube_r9 = rightarm.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.5F, -3.5F, 1.2F, 0.0F, 0.7854F, 0.0F));

		PartDefinition rightarm2 = rightarm.addOrReplaceChild("rightarm2", CubeListBuilder.create().texOffs(3, 88).mirror().addBox(-5.5F, 0.0F, -6.0F, 11.0F, 22.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(172, 166).mirror().addBox(-5.5F, 0.0F, -6.0F, 11.0F, 22.0F, 12.0F, new CubeDeformation(0.5F)).mirror(false), PartPose.offset(11.0F, 24.0F, 0.0F));

		PartDefinition bone = rightarm2.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(3.0F, 20.0F, -3.0F));

		PartDefinition cube_r10 = bone.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(97, 55).addBox(-1.5F, -5.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition bone2 = rightarm2.addOrReplaceChild("bone2", CubeListBuilder.create(), PartPose.offset(3.0F, 20.0F, 3.0F));

		PartDefinition cube_r11 = bone2.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(97, 55).addBox(-1.5F, -5.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition bone3 = rightarm2.addOrReplaceChild("bone3", CubeListBuilder.create(), PartPose.offset(-3.5F, 20.0F, -3.0F));

		PartDefinition cube_r12 = bone3.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(81, 57).addBox(-1.5F, -4.0F, -2.5F, 3.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition leftleg = golem.addOrReplaceChild("leftleg", CubeListBuilder.create().texOffs(113, 58).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 20.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(-12.0F, -20.0F, 0.0F));

		PartDefinition rightleg = golem.addOrReplaceChild("rightleg", CubeListBuilder.create().texOffs(161, 58).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 20.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(12.0F, -20.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	/** 中英文彩蛋名都忽略大小写和首尾空格。 */
	public static boolean isProForm(CoalGolem golem) {
		net.minecraft.network.chat.Component name = golem.getCustomName();
		String value = name == null ? "" : name.getString().trim();
		return "pro coal golem".equalsIgnoreCase(value) || "煤炭傀儡pro".equalsIgnoreCase(value);
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.proForm = entity instanceof CoalGolem golem0 && isProForm(golem0);
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (entity instanceof CoalGolem golem) {
			// 【休眠 = 冻结在苏醒动画第 0 帧】
			// 之前休眠时让 activateAnimationState 正常播：播完 isStarted() 变 false，
			// anyAction 跟着变 false，下一帧就掉回 idle 待机动画 —— 待机有呼吸起伏，
			// 表现出来就是矿坑里的煤炭傀儡一直「抽搐」。
			// 这里每帧把时间强制压回 0、速度设 0，姿态就永远停在苏醒的第一帧。
			if (golem.isDormant()) {
				golem.activateAnimationState.stop();
				golem.activateAnimationState.start(0);
				this.animate(golem.activateAnimationState, CoalGolemAnimations.苏醒, 0.0F, 0.0F);
				return;
			}
			// 动作动画（苏醒/攻击/掀地板/坐/死亡等）末帧与待机首帧一致（作者对齐好了）：
			// 有动作时只播动作、不叠 idle；没有动作时才播待机并在被 stop 后从首帧重新接上。
			boolean anyAction = golem.activateAnimationState.isStarted()
					|| golem.noveltyAnimationState.isStarted()
					|| golem.attackAnimationState.isStarted()
					|| golem.summonAnimationState.isStarted()
					|| golem.sitAnimationState.isStarted()
					|| golem.toSitAnimationState.isStarted()
					|| golem.toStandAnimationState.isStarted()
					|| golem.deathAnimationState.isStarted()
					|| golem.smashAnimationState.isStarted()
					|| golem.handCannonAnimationState.isStarted()
					|| golem.stayStartAnimationState.isStarted()
					|| golem.stayIdleAnimationState.isStarted()
					|| golem.stayEndAnimationState.isStarted();
			if (!anyAction) {
				golem.idleAnimationState.startIfStopped(entity.tickCount);
				this.animate(golem.idleAnimationState, CoalGolemAnimations.待机, ageInTicks);
			}
			if (!golem.isSummoning() && !golem.isDeadOrDying()) {
				ModelPart headPart = this.proForm ? this.proHead : this.head;
				headPart.yRot = netHeadYaw * ((float)Math.PI / 180F);
				headPart.xRot = headPitch * ((float)Math.PI / 180F);
			}
			this.animate(golem.activateAnimationState, CoalGolemAnimations.苏醒, ageInTicks);
			// 【不要在这里调 Y 轴】（用户 2026-11-13：苏醒动画不需要任何 Y 轴调整，
			// 苏醒中途脚穿模到地下是正常的、就应该如此。之前加过的 `if (isDormant()) golem.y += 6.0F`
			// 属于擅自补偿，已撤销。）
			this.animate(golem.noveltyAnimationState, CoalGolemAnimations.闲置, ageInTicks);
			this.animateWalk(CoalGolemAnimations.移动, limbSwing, limbSwingAmount, 2.5F, 20.0F);
			this.animate(golem.attackAnimationState, CoalGolemAnimations.攻击, ageInTicks);
			this.animate(golem.summonAnimationState, CoalGolemAnimationsExtra.掀地板, ageInTicks);
			this.animate(golem.sitAnimationState, CoalGolemAnimations.闲置, ageInTicks);
			this.animate(golem.toSitAnimationState, CoalGolemAnimations.闲置, ageInTicks);
			this.animate(golem.toStandAnimationState, CoalGolemAnimations.苏醒, ageInTicks);
			this.animate(golem.deathAnimationState, CoalGolemAnimationsExtra.死亡, ageInTicks);
			this.animate(golem.smashAnimationState, CoalGolemAnimations.重击, ageInTicks);
			this.animate(golem.handCannonAnimationState, CoalGolemAnimationsExtra.手炮发射, ageInTicks);
			// pro coal golem：待命三段整体换成用户给的「特殊待命开始 / 特殊待命 / 特殊待命结束」。
			this.animate(golem.stayStartAnimationState,
					this.proForm ? ProCoalGolemAnimations.特殊待命开始 : CoalGolemAnimationsExtra.待命开始, ageInTicks);
			this.animate(golem.stayIdleAnimationState,
					this.proForm ? ProCoalGolemAnimations.特殊待命 : CoalGolemAnimationsExtra.待命, ageInTicks);
			this.animate(golem.stayEndAnimationState,
					this.proForm ? ProCoalGolemAnimations.特殊待命结束 : CoalGolemAnimationsExtra.待命结束, ageInTicks);
		}
	}

	/**
	 * 必须返回<b>虚拟根</b>，不能返回 {@code golem}。
	 *
	 * <p>MC 的动画系统是靠 {@code HierarchicalModel#getAnyDescendantWithName(name)} 找骨骼的，它的实现是
	 * 「在 {@code root().getAllParts()} 里找<b>谁的名字叫 =={@code name} 的子节点</b>」。
	 * 如果这里返回 {@code golem} 自己，那就是「在 golem 的子节点里找 golem」——永远找不到，
	 * 于是 {@code 苏醒} 里那 6 个 {@code golem} POSITION 关键帧（-14 → 0）会被整段静默丢掉：
	 * 姿势（腿/身体/头都在 golem 下面）照常播，只有根骨那段从地里升起来的 Y 位移不生效，
	 * 表现就是「一直在空中坐着起身」。
	 */
	@Override
	public ModelPart root() {
		return this.proForm ? this.proRoot : this.root;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		(this.proForm ? this.proRoot : this.root).render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}
