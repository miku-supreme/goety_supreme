package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

public class ZombieServantModel<T extends Summoned> extends HumanoidModel<T> {

    public ZombieServantModel(ModelPart root) {
        super(root);
    }
}
