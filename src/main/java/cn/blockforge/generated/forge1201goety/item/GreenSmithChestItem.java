package cn.blockforge.generated.goetysupreme.item;

import cn.blockforge.generated.goetysupreme.renderer.GreenSmithChestItemRenderer;
import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/**
 * 青苹果宝箱的物品。
 *
 * <p>照 Goety {@code BlockISTERItem} 的写法：方块本体走方块模型之外的 ISTER 渲染，
 * 物品栏里也是同一套几何，只换贴图。
 */
public class GreenSmithChestItem extends BlockItem {

    public GreenSmithChestItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return GreenSmithChestItemRenderer.get();
            }
        });
    }
}
