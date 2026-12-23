package cn.blockforge.generated.goetysupreme.mixin;

import java.util.UUID;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** target 是限定拾取人，getOwner 返回投掷者；不能混用。 */
@Mixin(value=ItemEntity.class,remap=false)
public interface PickupTargetAccessor {
    @Accessor(value="f_265881_",remap=false) UUID supreme$pickupTarget();
}
