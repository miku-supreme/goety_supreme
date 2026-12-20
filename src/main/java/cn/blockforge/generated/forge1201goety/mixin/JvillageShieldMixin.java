package cn.blockforge.generated.goetysupreme.mixin;

import org.spongepowered.asm.mixin.Mixin;

/** 只在两个前置存在时应用。接口的具体方法由三个仆从类提供。 */
@Mixin(targets = {
        "cn.blockforge.generated.goetysupreme.entity.AbstractSedimentServant",
        "cn.blockforge.generated.goetysupreme.entity.AbstractSerpon",
        "cn.blockforge.generated.goetysupreme.entity.SecondRounderAnimatedArmorServant"
}, remap = false)
public abstract class JvillageShieldMixin implements com.jerotes.jerotes.entity.Interface.UseShieldEntity {}
