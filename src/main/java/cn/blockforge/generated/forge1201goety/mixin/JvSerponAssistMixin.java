package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.data.SerponRelations;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** J 村 1.1.6：只对“可否帮助这个玩家”放行个体信任。后续对敌人和队友的检查不变。 */
@Pseudo
@Mixin(targets="com.jerotes.jerotesvillage.goal.SerponHelpPlayerGoal",remap=false)
abstract class JvSerponAssistMixin {
    @Inject(method="isCanAttacks",at=@At("HEAD"),cancellable=true,remap=false,require=0)
    private void supreme$trustedAlly(Mob mob,LivingEntity actor,LivingEntity target,CallbackInfoReturnable<Boolean> ci){
        if(actor==mob && target instanceof Player player && !mob.getPersistentData().hasUUID(SerponRelations.BATTLE)
                && SerponRelations.trusts(mob,player))ci.setReturnValue(false);
    }
}
