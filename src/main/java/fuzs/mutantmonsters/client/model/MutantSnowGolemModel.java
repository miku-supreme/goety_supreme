package fuzs.mutantmonsters.client.model;

import fuzs.mutantmonsters.world.entity.mutant.MutantSnowGolem;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

public class MutantSnowGolemModel extends EntityModel<MutantSnowGolem> {
    public MutantSnowGolemModel(ModelPart root) {
    }

    public static LayerDefinition createBodyLayer(int textureWidth, int textureHeight) {
        return LayerDefinition.create(new MeshDefinition(), textureWidth, textureHeight);
    }

    public MutantSnowGolemModel setRenderHeadOnly() {
        return this;
    }

    public void copyPropertiesTo(MutantSnowGolemModel other) {
    }

    @Override
    public void prepareMobModel(MutantSnowGolem entity, float limbSwing, float limbSwingAmount, float partialTick) {
    }

    @Override
    public void setupAnim(MutantSnowGolem entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
            com.mojang.blaze3d.vertex.VertexConsumer vertexConsumer, int packedLight, int packedOverlay,
            float red, float green, float blue, float alpha) {
    }
}
