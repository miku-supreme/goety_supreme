package fuzs.mutantmonsters.client.model;

import fuzs.mutantmonsters.world.entity.mutant.MutantSkeleton;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

public class MutantSkeletonModel extends EntityModel<MutantSkeleton> {
    public MutantSkeletonModel(ModelPart root, ModelPart crossbowRoot) {
    }

    public MutantCrossbowModel getCrossbow() {
        return null;
    }

    public void translateHand(boolean leftHanded, com.mojang.blaze3d.vertex.PoseStack poseStack) {
    }

    @Override
    public void setupAnim(MutantSkeleton entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
            com.mojang.blaze3d.vertex.VertexConsumer vertexConsumer, int packedLight, int packedOverlay,
            float red, float green, float blue, float alpha) {
    }
}
