package fuzs.mutantmonsters.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import fuzs.mutantmonsters.world.entity.mutant.MutantEnderman;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;

public class MutantEndermanModel extends EntityModel<MutantEnderman> {
    public MutantEndermanModel(ModelPart root) {
    }

    public static LayerDefinition createBodyLayer() {
        return LayerDefinition.create(new net.minecraft.client.model.geom.builders.MeshDefinition(), 128, 64);
    }

    public void translateRotateArm(PoseStack poseStack, int arm) {
    }

    @Override
    public void setupAnim(MutantEnderman entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer vertexConsumer,
            int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
    }
}
