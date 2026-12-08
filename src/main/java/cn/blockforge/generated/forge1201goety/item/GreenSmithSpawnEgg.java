package cn.blockforge.generated.goetysupreme.item;

import net.minecraftforge.common.ForgeSpawnEggItem;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;

/**
 * 绿豆刷怪蛋。
 *
 * <p>贴图已经换成完整的自定义蛋形（{@code item/generated}），所以不再需要原版
 * 「底色 × 斑点」两层染色；但 {@link ForgeSpawnEggItem} 会在 {@code ItemColors}
 * 按物品注册 tint，它作用于<b>所有</b> layer，会把自定义贴图整体乘成
 * {@code 0x1B3B12} 这种深色，看起来就是「很暗」。这里把 tint 固定成白色，
 * 只保留生成生物的行为，不再染色。</p>
 */
public final class GreenSmithSpawnEgg extends ForgeSpawnEggItem {
    public GreenSmithSpawnEgg() {
        super(ModEntityTypes.GREEN_SMITH, 0x1B3B12, 0x7CE23A, new Properties());
    }

    @Override
    public int getColor(int tintIndex) {
        return 0xFFFFFF;
    }
}
