package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.FocusIssued;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=AbstractContainerMenu.class,remap=false)
abstract class FocusIssuedMenuMixin {
    @Inject(method={"clicked","m_150399_"},at=@At("HEAD"),cancellable=true,require=1)
    private void supreme$issued(int slot,int button,ClickType type,Player player,CallbackInfo ci){
        var menu=(AbstractContainerMenu)(Object)this;
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.blocked(menu) || FocusIssued.intercept(menu,slot,button,type,player))ci.cancel();
    }
}
