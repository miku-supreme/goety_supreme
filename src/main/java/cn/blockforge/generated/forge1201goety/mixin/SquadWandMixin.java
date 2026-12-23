package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.data.Squads;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

/** 只接法杖已核验施法玩家、目标与距离后的派发，不拦截存档加载和普通跟随。 */
@Mixin(value=DarkWand.class,remap=false)
abstract class SquadWandMixin {
    @Redirect(method={"m_6880_","interactLivingEntity"},at=@At(value="INVOKE",target="Lcom/Polarice3/Goety/api/entities/ally/IServant;setCommandPosEntity(Lnet/minecraft/world/entity/LivingEntity;)V"),require=1)
    private void supreme$assign(IServant unit,LivingEntity target){if(!Squads.assign(unit,target))unit.setCommandPosEntity(target);}
    @Redirect(method={"m_6880_","interactLivingEntity"},at=@At(value="INVOKE",target="Lcom/Polarice3/Goety/api/entities/ally/IServant;setCommandPosEntityOrder(Lnet/minecraft/world/entity/LivingEntity;)V"),require=1)
    private void supreme$order(IServant unit,LivingEntity target){if(!Squads.assign(unit,target))unit.setCommandPosEntityOrder(target);}
    @Redirect(method={"m_6880_","interactLivingEntity","onLeftClickEntity"},at=@At(value="INVOKE",target="Lcom/Polarice3/Goety/api/entities/ally/IServant;updateMoveMode(Lnet/minecraft/world/entity/player/Player;)V"),require=2)
    private void supreme$leave(IServant unit,Player player){if(!Squads.leave(unit,player))unit.updateMoveMode(player);}
}
