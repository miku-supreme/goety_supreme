package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.data.Squads;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

/** 只接法杖已核验施法玩家、目标与距离后的派发，不拦截存档加载和普通跟随。 */
@Mixin(value=DarkWand.class,remap=false,priority=1100)
abstract class SquadWandMixin {
    @Redirect(method={"m_6880_","interactLivingEntity"},at=@At(value="INVOKE",target="Lcom/Polarice3/Goety/api/entities/ally/IServant;setCommandPosEntity(Lnet/minecraft/world/entity/LivingEntity;)V"),require=1)
    private void supreme$assign(IServant unit,LivingEntity target){if(!Squads.assign(unit,target))unit.setCommandPosEntity(target);}
    @Redirect(method={"m_6880_","interactLivingEntity"},at=@At(value="INVOKE",target="Lcom/Polarice3/Goety/api/entities/ally/IServant;setCommandPosEntityOrder(Lnet/minecraft/world/entity/LivingEntity;)V"),require=1)
    private void supreme$order(IServant unit,LivingEntity target){if(!Squads.assign(unit,target))unit.setCommandPosEntityOrder(target);}
    // 不独占 updateMoveMode：让凶兆退队 Redirect、原生灾厄队员和普通移动模式继续执行。
    @Inject(method="onLeftClickEntity",at=@At(value="INVOKE",target="Lcom/Polarice3/Goety/api/entities/ally/IServant;updateMoveMode(Lnet/minecraft/world/entity/player/Player;)V"),cancellable=true,require=1)
    private void supreme$leaveLeft(ItemStack stack,Player player,Entity target,CallbackInfoReturnable<Boolean> ci){
        if(target instanceof IServant unit && Squads.leave(unit,player))ci.setReturnValue(true);
    }
    @Inject(method={"m_6880_","interactLivingEntity"},at=@At(value="INVOKE",target="Lcom/Polarice3/Goety/api/entities/ally/IServant;updateMoveMode(Lnet/minecraft/world/entity/player/Player;)V"),cancellable=true,require=1)
    private void supreme$leaveRight(ItemStack stack,Player player,LivingEntity target,InteractionHand hand,CallbackInfoReturnable<InteractionResult> ci){
        if(target instanceof IServant unit && Squads.leave(unit,player))ci.setReturnValue(InteractionResult.SUCCESS);
    }
}
