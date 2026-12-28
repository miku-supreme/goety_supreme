package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.data.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="com.jerotes.jerotesvillage.inventory.CarvedFactionMenu",remap=false)
abstract class JvSerponMenuMixin extends AbstractContainerMenu implements SerponMenuData {
    protected JvSerponMenuMixin(MenuType<?> type,int id){super(type,id);}
    @Unique private ContainerData supreme$relations;
    @Inject(method="<init>(ILnet/minecraft/world/entity/player/Inventory;)V",at=@At("RETURN"),remap=false)
    private void supreme$attach(int id,Inventory inv,CallbackInfo ci){
        supreme$relations=new SimpleContainerData(2);
        if(!inv.player.level().isClientSide){
            supreme$relations.set(0,SerponRelations.known(inv.player)?1:0);
            supreme$relations.set(1,SerponRelations.get(inv.player));
        }
        addDataSlots(supreme$relations);
    }
    @Override public boolean supreme$knowsSerpon(){return supreme$relations.get(0)==1;}
    @Override public int supreme$serponScore(){return supreme$relations.get(1);}
}
