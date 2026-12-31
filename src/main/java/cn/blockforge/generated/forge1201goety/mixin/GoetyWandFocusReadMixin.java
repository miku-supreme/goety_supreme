package cn.blockforge.generated.goetysupreme.mixin;

import com.Polarice3.Goety.api.items.magic.IWand;
import org.spongepowered.asm.mixin.Mixin;

/** 仅在玩家生物仆从施法栈内把 Goety 的焦点读取转到已选中的外置聚晶。 */
@Mixin(value = IWand.class, remap = false)
public interface GoetyWandFocusReadMixin {}
