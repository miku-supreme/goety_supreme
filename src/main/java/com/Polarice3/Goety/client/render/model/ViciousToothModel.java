package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.common.entities.projectiles.ViciousTooth;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

public class ViciousToothModel<T extends ViciousTooth> extends HierarchicalModel<T> {

    public ViciousToothModel(ModelPart root) {
    }

    @Override
    public ModelPart root() {
        return null;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
    }
}
