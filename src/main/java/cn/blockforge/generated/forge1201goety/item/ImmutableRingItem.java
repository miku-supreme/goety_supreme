package cn.blockforge.generated.goetysupreme.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class ImmutableRingItem extends AbstractTemperedRingItem {

    public ImmutableRingItem() {
        this(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE));
    }

    public ImmutableRingItem(Item.Properties properties) {
        super(properties,"immutable_ring");
    }

    @Override public boolean supportsIndirectServants(){return true;}

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
            TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("item.goety_supreme.immutable_ring.desc")
                .withStyle(ChatFormatting.BLUE));
    }
}
