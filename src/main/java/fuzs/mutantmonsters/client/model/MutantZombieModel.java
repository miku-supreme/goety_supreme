package fuzs.mutantmonsters.client.model;

import fuzs.mutantmonsters.world.entity.mutant.MutantZombie;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

public class MutantZombieModel extends EntityModel<MutantZombie> {
    public MutantZombieModel(ModelPart root) {
    }

    public static LayerDefinition createBodyLayer() {
        return LayerDefinition.create(new MeshDefinition(), 128, 128);
    }

    public void prepareMobModel(MutantZombie entity, float limbSwing, float limbSwingAmount, float partialTick) {
    }

    @Override
    public void setupAnim(MutantZombie entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
            com.mojang.blaze3d.vertex.VertexConsumer vertexConsumer, int packedLight, int packedOverlay,
            float red, float green, float blue, float alpha) {
    }
}
