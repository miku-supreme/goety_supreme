package cn.blockforge.generated.goetysupreme.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import cn.blockforge.generated.goetysupreme.GeneratedMod;

/**
 * 黑大帅头盔模型（用户 2026-12-09 提供的 bbmodel，脚本自动转换，勿手改）。
 *
 * <p>坐标系：bbmodel 的 x/z 已是中心对齐、y 向上；Minecraft 的 y 向下，所以 y 取负。
 * UV 是标准 box 展开（bbmodel 里 box_uv = true），由 east 面反推 texOffs。
 *
 * <p>用 {@link EntityModel} 而不是 {@code HumanoidModel}：HeadModel 的构造器会取
 * hat/body/right_arm/left_arm/right_leg/left_leg，这个头盔只有 head，缺了会在渲染器构造时
 * 抛「Failed to create model for goety_supreme:wither_warlord_servant」把客户端打崩。
 */
public final class WitherWarlordHelmetModel extends HumanoidModel<LivingEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "wither_warlord_helmet"), "main");

    public WitherWarlordHelmetModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        return createBodyLayer(new CubeDeformation(0.0F));
    }

    public static LayerDefinition createOuterLayer() {
        return createBodyLayer(new CubeDeformation(0.0F));
    }

    public static LayerDefinition createInnerLayer() {
        return createBodyLayer(new CubeDeformation(0.0F));
    }

    public static LayerDefinition createBodyLayer(CubeDeformation deformation) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        // HumanoidModel 构造器会取这 6 个骨骼，缺一个就抛异常把客户端打崩；这里给空壳。
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("p0", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -11F, -4F, 8F, 11F, 8F, new CubeDeformation(0.1F)), PartPose.ZERO);
        head.addOrReplaceChild("p1", CubeListBuilder.create().texOffs(32, 16).addBox(0F, -2F, 0F, 2F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -5F, -5F, 0.0873F, 0.0873F, -0.7854F));
        head.addOrReplaceChild("p2", CubeListBuilder.create().texOffs(32, 16).addBox(0F, -2F, 0F, 2F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -8F, -4.5F, 0F, 0F, -0.7854F));
        head.addOrReplaceChild("p3", CubeListBuilder.create().texOffs(32, 19).addBox(-4F, -1F, -1F, 9F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.5F, -4F, -6F, -0.1309F, 0F, 0F));
        head.addOrReplaceChild("p4", CubeListBuilder.create().texOffs(32, 0).addBox(-4F, -2F, -4F, 8F, 2F, 8F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(0F, -5F, 0F, 0.0873F, 0F, 0F));
        head.addOrReplaceChild("p5", CubeListBuilder.create().texOffs(0, 39).addBox(-3F, -8F, 0F, 3F, 8F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4F, -0.5F, 2F, -0.7854F, 0.6981F, 0.3927F));
        head.addOrReplaceChild("p6", CubeListBuilder.create().texOffs(20, 39).addBox(-2F, -6F, 0F, 1F, 6F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(5.5F, -7F, -6.5F, -0.0436F, 0F, 0F));
        head.addOrReplaceChild("p7", CubeListBuilder.create().texOffs(9, 39).addBox(0F, -8F, 0F, 3F, 8F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4F, -0.5F, 2F, -0.7854F, -0.6981F, -0.3927F));
        head.addOrReplaceChild("p8", CubeListBuilder.create().texOffs(18, 39).addBox(0F, -6F, 0F, 2F, 6F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-8F, -4.5F, -3F, -1.0472F, 0.5672F, 0.2182F));
        head.addOrReplaceChild("p9", CubeListBuilder.create().texOffs(23, 39).addBox(1F, -6F, 0F, 1F, 6F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.5F, -7F, -6.5F, -0.0436F, 0F, 0F));
        head.addOrReplaceChild("p10", CubeListBuilder.create().texOffs(40, 13).addBox(-3F, -2F, -1F, 1F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2F, -5.25F, 1F, -0.7854F, 0F, 0F));
        head.addOrReplaceChild("p11", CubeListBuilder.create().texOffs(40, 13).addBox(2F, -2F, -1F, 1F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2F, -5.25F, 1F, -0.7854F, 0F, 0F));
        head.addOrReplaceChild("p12", CubeListBuilder.create().texOffs(32, 13).addBox(-1F, -12F, -1F, 2F, 1F, 2F, new CubeDeformation(0F)), PartPose.ZERO);
        head.addOrReplaceChild("p13", CubeListBuilder.create().texOffs(25, 19).addBox(-1F, -10F, -1F, 5F, 10F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1F, -11F, 0F, 0.7418F, -0.1309F, 0F));
        head.addOrReplaceChild("p14", CubeListBuilder.create().texOffs(0, 19).addBox(-1F, -10F, -1F, 5F, 10F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2F, -11F, 0F, 1.1345F, 0.1309F, 0F));
        head.addOrReplaceChild("p15", CubeListBuilder.create().texOffs(12, 39).addBox(-2F, -6F, 0F, 2F, 6F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(8F, -4.5F, -3F, -1.0472F, -0.5672F, -0.2182F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
