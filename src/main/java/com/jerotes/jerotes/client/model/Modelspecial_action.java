package com.jerotes.jerotes.client.model;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class Modelspecial_action<T extends LivingEntity> extends PlayerModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation("jerotes", "modelspecial_action"), "main");

    public Modelspecial_action(ModelPart root) {
        super(root, false);
    }

    public static void specialAnim(LivingEntity living, Modelspecial_action model,
            float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
            float headPitch) {
    }

    public static void specialAnim(LivingEntity living, Modelspecial_action model,
            ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart body,
            float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
            float headPitch) {
    }
}
