package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.ZombieServantModel;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieServant;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ZombieServantRenderer
        extends HumanoidMobRenderer<ZombieServant, ZombieServantModel<ZombieServant>> {

    protected static final ResourceLocation TEXTURE =
            new ResourceLocation("goety", "textures/entity/servants/zombie/zombie_servant.png");

    public ZombieServantRenderer(EntityRendererProvider.Context context) {
        super(context, new ZombieServantModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(ZombieServant entity) {
        return TEXTURE;
    }
}
