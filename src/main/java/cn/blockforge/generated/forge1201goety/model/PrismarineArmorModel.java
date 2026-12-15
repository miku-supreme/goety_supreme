package cn.blockforge.generated.goetysupreme.model;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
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

/**
 * 海晶石套装（头盔 / 胸甲 / 靴子）的穿戴模型，形制来自玩家提供的 Blockbench 导出
 * （海晶石盔甲.java），UV 按 64×64 的新贴图重排，因此不能再用原版 HumanoidArmorModel。
 */
public final class PrismarineArmorModel extends HumanoidModel<LivingEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "prismarine_armor"), "main");

    public PrismarineArmorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, new CubeDeformation(1.0F))
                        .texOffs(0, 16).addBox(-4.0F, -11.5F, -4.0F, 8, 3, 8, new CubeDeformation(1.0F)),
                PartPose.ZERO);
        // 额头蓝宝石：头盔外壳带 1.0 膨胀，表面在 y∈[-9,1]、z∈[-5,5]；
        // 所以宝石要贴在「脑门」上——y=-5.0（额头高度）、z=-5.1（略突出前表面），
        // 原来 y=-9.5 / z=-4.3 是塞在头顶外壳里面、贴着脑袋中央，看着像插进脑子里。
        head.addOrReplaceChild("Head_r1", CubeListBuilder.create()
                        .texOffs(14, 43).addBox(-1.0F, -1.0F, 0.0F, 2, 2, 0, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -5.0F, -5.1F, 0.0F, 0.0F, 0.7854F));

        // 原版 HumanoidArmorLayer 渲染头盔时会同时打开 head 和 hat 两个部件；
        // 这里必须把 hat 清空，否则会多套一层按帽子 UV 采样的膨胀方块，头盔看起来发毛/发胖。
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 27).addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, new CubeDeformation(0.25F)),
                PartPose.ZERO);

        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(24, 27).addBox(-4.0F, -2.5F, -2.5F, 4, 5, 5, new CubeDeformation(-0.02F))
                        .texOffs(42, 27).addBox(-1.0F, -3.1F, -3.0F, 1, 3, 6, new CubeDeformation(0.0F))
                        .texOffs(38, 37).addBox(-2.0F, -1.1F, -3.0F, 1, 4, 6, new CubeDeformation(0.0F))
                        .texOffs(32, 20).addBox(-4.5F, 1.9F, -3.0F, 3, 1, 6, new CubeDeformation(0.0F))
                        .texOffs(24, 37).addBox(-3.5F, 5.0F, -2.5F, 2, 6, 5, new CubeDeformation(0.0F))
                        .texOffs(0, 43).addBox(-1.5F, 9.0F, -2.5F, 2, 2, 5, new CubeDeformation(0.0F)),
                PartPose.offset(-5.0F, 2.0F, 0.0F));

        // 导出里左臂是空部件，这里保持原样（左臂不带护甲壳），避免凭空补出不存在的几何体。
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));

        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-2.1F, 6.0F, -2.0F, 4, 6, 4, new CubeDeformation(0.3F)),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(32, 10).addBox(-1.9F, 6.0F, -2.0F, 4, 6, 4, new CubeDeformation(0.3F)),
                PartPose.offset(1.9F, 12.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }
}
