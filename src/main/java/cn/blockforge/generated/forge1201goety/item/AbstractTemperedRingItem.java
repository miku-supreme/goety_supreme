package cn.blockforge.generated.goetysupreme.item;

import com.Polarice3.Goety.common.items.curios.SingleStackItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 两种戒指共享基础待遇，间接召唤是上位戒指独有的能力。 */
public abstract class AbstractTemperedRingItem extends SingleStackItem {
    private final String advancement;
    protected AbstractTemperedRingItem(Properties properties,String advancement){
        super(properties);
        this.advancement=advancement;
    }
    public boolean supportsIndirectServants(){return false;}

    @Override public void onCraftedBy(ItemStack stack, Level level, Player player){
        super.onCraftedBy(stack, level, player);
        if(player instanceof ServerPlayer serverPlayer){
            var id=ResourceLocation.fromNamespaceAndPath("goety_supreme",advancement);
            var progress=serverPlayer.server.getAdvancements().getAdvancement(id);
            if(progress!=null)serverPlayer.getAdvancements().award(progress,"crafted");
        }
    }
}
