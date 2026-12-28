package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.data.*;
import com.Polarice3.Goety.common.ritual.CraftItemRitual;
import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=CraftItemRitual.class,remap=false)
abstract class SerponFocusRewardMixin {
    @Inject(method="finish",at=@At("RETURN"),remap=false)
    private void supreme$firstFocus(Level level,BlockPos pos,DarkAltarBlockEntity altar,Player p,ItemStack input,CallbackInfo ci){
        if(level.isClientSide || p==null || altar==null)return;
        var recipe=((CraftItemRitual)(Object)this).getRecipe();
        if(recipe==null || !recipe.getId().getNamespace().equals("goety_supreme"))return;
        var inventory=altar.itemStackHandler.orElse(null);if(inventory==null)return;
        var id=ForgeRegistries.ITEMS.getKey(inventory.getStackInSlot(0).getItem());
        if(id!=null && id.getNamespace().equals("goety_supreme") && recipe.getId().getPath().equals("ritual_"+id.getPath()))
            SerponRelations.focus(p,id.getPath());
    }
}
