package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.data.Squads;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.items.magic.CommandHorn;
import com.Polarice3.Goety.common.items.magic.PatrolPlan;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value=CommandHorn.class,remap=false)
abstract class SquadHornMixin {
    @Redirect(method={"use","m_7203_"},at=@At(value="INVOKE",target="Lcom/Polarice3/Goety/api/entities/ally/IServant;canUpdateMove()Z"),require=1)
    private boolean supreme$patrol(IServant unit,Level level,Player player,InteractionHand hand){
        // 吹号分配路线时只让队长接计划书，不给每名下属写一份独立巡逻路线。
        if(player.getOffhandItem().getItem() instanceof PatrolPlan && CommandHorn.isNone(player.getItemInHand(hand))
                && unit instanceof Mob mob && Squads.leader(mob)!=null)return false;
        return unit.canUpdateMove();
    }
}
