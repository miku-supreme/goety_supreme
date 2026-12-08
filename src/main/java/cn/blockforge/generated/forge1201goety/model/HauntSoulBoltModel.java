package cn.blockforge.generated.goetysupreme.model;

import cn.blockforge.generated.goetysupreme.entity.HauntSoulBolt;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class HauntSoulBoltModel extends HierarchicalModel<HauntSoulBolt> {
    public static final net.minecraft.client.model.geom.ModelLayerLocation LAYER =
            new net.minecraft.client.model.geom.ModelLayerLocation(
                    ResourceLocation.fromNamespaceAndPath("goety_supreme", "haunt_soul_bolt"), "main");
    private final ModelPart root;
    private final ModelPart bolt;

    public HauntSoulBoltModel(ModelPart root) {
        this.root = root;
        this.bolt = root.getChild("bolt");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("bolt", CubeListBuilder.create()
                .texOffs(0, 10).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(-2.0F, -2.0F, 2.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -2.0F, 0.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(HauntSoulBolt entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.bolt.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.bolt.xRot = headPitch * ((float) Math.PI / 180.0F);
    }
}
