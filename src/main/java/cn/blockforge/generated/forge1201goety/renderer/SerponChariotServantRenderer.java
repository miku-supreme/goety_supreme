package cn.blockforge.generated.goetysupreme.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

import cn.blockforge.generated.goetysupreme.entity.SerponChariotServant;
import cn.blockforge.generated.goetysupreme.model.SerponChariotModel;

/**
 * 蛇龙战车渲染器：照 J 村 {@code SerponChariotRenderer}
 * （阴影 0.5、方块光照恒 6、死亡不侧翻）。
 */
public final class SerponChariotServantRenderer
        extends MobRenderer<SerponChariotServant, SerponChariotModel<SerponChariotServant>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "jerotesvillage", "textures/entity/serpon_chariot.png");

    public SerponChariotServantRenderer(EntityRendererProvider.Context context) {
        super(context, new SerponChariotModel<>(context.bakeLayer(SerponChariotModel.LAYER)), 0.5F);
    }

    @Override
    protected int getBlockLightLevel(SerponChariotServant entity, BlockPos pos) {
        return 6;
    }

    @Override
    protected float getFlipDegrees(SerponChariotServant entity) {
        return 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(SerponChariotServant entity) {
        return TEXTURE;
    }
}
