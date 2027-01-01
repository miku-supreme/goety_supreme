package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.data.*;
import com.Polarice3.Goety.common.ritual.SummonRitual;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=SummonRitual.class,remap=false)
abstract class SerponSummonRewardMixin {
    @Inject(method="spawnEntity",at=@At("RETURN"),remap=false)
    private void supreme$serponSummon(Player player,Entity mob,Level world,CallbackInfo ci){
        if(player==null || world.isClientSide || !mob.isAddedToWorld() || mob.isRemoved())return;
        var id=ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if(id==null || !id.getNamespace().equals("goety_supreme"))return;
        var recipe=((SummonRitual)(Object)this).getRecipe();
        if(recipe!=null)cn.blockforge.generated.goetysupreme.util.RitualGear.record(mob,recipe.getId());
        if(SerponRules.summon(id.getPath())==0)return;
        if(recipe!=null && recipe.getId().toString().equals("goety_supreme:ritual_summon_"+id.getPath()))
            SerponRelations.add(player,SerponRules.summon(id.getPath()));
    }
}
