package cn.blockforge.generated.goetysupreme.client;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** 堕落之盾的客户端扩展：交给 {@link FellShieldRenderer} 渲染。 */
public final class FellShieldClientExtensions implements IClientItemExtensions {

    private static final FellShieldClientExtensions INSTANCE = new FellShieldClientExtensions();

    private FellShieldClientExtensions() {
    }

    public static FellShieldClientExtensions getInstance() {
        return INSTANCE;
    }

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return FellShieldRenderer.getInstance();
    }
}
