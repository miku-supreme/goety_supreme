package cn.blockforge.generated.goetysupreme.item;

import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShieldItem;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import cn.blockforge.generated.goetysupreme.client.FellShieldClientExtensions;
import cn.blockforge.generated.goetysupreme.event.FellShieldEvents;
import cn.blockforge.generated.goetysupreme.item.FellShieldItem;

public final class FellShieldItem extends ShieldItem {

    public static final int DURABILITY = 336 * 2;

    public FellShieldItem() {
        super(new Item.Properties().durability(DURABILITY).rarity(Rarity.RARE));
    }

    /**
     * 模型 parent 是 builtin/entity，ItemRenderer 会走 BlockEntityWithoutLevelRenderer，
     * 交给照抄 sakura_sword 写法的 FellShieldRenderer 用原版 ShieldModel 画。
     * 这样举盾姿势由模型 json 的 display 决定，不再被 ArmPose.BLOCK 带偏。
     */
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(FellShieldClientExtensions.getInstance());
    }
}
