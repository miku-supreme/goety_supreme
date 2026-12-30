package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.compat.LadderPassives;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import com.Polarice3.Goety.api.magic.ISpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets={"com.mc_xiaoming.GoetyLadder.api.magic.spell.special_spell.passive.PassiveToggleSpell",
        "com.mc_xiaoming.GoetyLadder.api.magic.spell.PassiveToggleSpell"},remap=false)
abstract class LadderPassiveMixin implements LadderPassives.Native {
    @Shadow protected abstract int getMaxPassives(LivingEntity owner);
    @Shadow protected abstract int getActivePassiveCount(LivingEntity caster);
    @Shadow protected abstract boolean isInPassiveState(LivingEntity caster);
    public boolean supreme$hasRoom(LivingEntity caster,LivingEntity owner){
        return !isInPassiveState(caster) && getActivePassiveCount(caster)<getMaxPassives(owner);
    }
    @Redirect(method="SpellResult",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;m_6117_()Z"),require=0)
    private boolean supreme$using(LivingEntity entity){
        return entity instanceof PlayerMobServant && LadderPassives.accepts(this) || entity.isUsingItem();
    }
    @Inject(method="enterPassiveState",at=@At("RETURN"),require=0)
    private void supreme$enter(ServerLevel level,LivingEntity caster,ItemStack wand,@Coerce Object ctx,CallbackInfo ci){
        if(caster instanceof PlayerMobServant mob)mob.ladderPassives.entered(mob,(ISpell)this,wand,ctx);
    }
    @Inject(method="tickPassive",at=@At("HEAD"),require=0)
    private void supreme$pulse(LivingEntity caster,ItemStack wand,@Coerce Object ctx,CallbackInfo ci){
        if(caster instanceof PlayerMobServant mob)mob.ladderPassives.beforePulse(mob,(ISpell)this);
    }
    @Inject(method="endPassiveState",at=@At("RETURN"),require=0)
    private void supreme$end(ServerLevel level,LivingEntity caster,ItemStack wand,boolean forced,@Coerce Object ctx,CallbackInfo ci){
        if(caster instanceof PlayerMobServant mob)mob.ladderPassives.ended(mob,(ISpell)this);
    }
}
