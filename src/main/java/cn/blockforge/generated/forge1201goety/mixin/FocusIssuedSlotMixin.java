package cn.blockforge.generated.goetysupreme.mixin;
import cn.blockforge.generated.goetysupreme.util.FocusIssued;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import java.util.Optional;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=Slot.class,remap=false)
abstract class FocusIssuedSlotMixin {
    @Inject(method={"tryRemove","m_150641_"},at=@At("HEAD"),cancellable=true,require=1)
    private void supreme$collect(int amount,int limit,Player player,CallbackInfoReturnable<Optional<ItemStack>> ci){
        Slot slot=(Slot)(Object)this;
        if(!player.isCreative() && slot.container!=player.getInventory() && FocusIssued.locked(slot.getItem())
                && FocusIssued.managed(player.containerMenu))ci.setReturnValue(Optional.empty());
    }
}
