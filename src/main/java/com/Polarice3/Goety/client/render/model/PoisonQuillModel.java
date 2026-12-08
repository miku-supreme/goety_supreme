package com.Polarice3.Goety.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;

public class PoisonQuillModel extends Model {

    public PoisonQuillModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
    }

    public static net.minecraft.client.model.geom.builders.LayerDefinition createBodyLayer() {
        return null;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
            int packedOverlay, float red, float green, float blue, float alpha) {
    }
}
