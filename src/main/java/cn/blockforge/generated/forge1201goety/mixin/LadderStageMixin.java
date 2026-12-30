package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.compat.LadderCannon;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets={"com.mc_xiaoming.GoetyLadder.api.magic.spell.special_spell.staged.StagedCastSpell",
        "com.mc_xiaoming.GoetyLadder.api.magic.spell.StagedCastSpell"},remap=false)
abstract class LadderStageMixin implements LadderCannon.Clock {
    @Shadow protected abstract boolean isInCastState(LivingEntity caster);
    @Shadow public abstract void forceEndCastState(LivingEntity caster,ItemStack wand);
    public boolean supreme$charging(LivingEntity caster){return isInCastState(caster);}
    public void supreme$end(LivingEntity caster,ItemStack wand){forceEndCastState(caster,wand);}
    @Inject(method="addStageCooldown",at=@At("HEAD"),require=0)
    private void supreme$stage(LivingEntity caster, ItemStack wand,int stage,CallbackInfo ci){
        if(caster instanceof PlayerMobServant mob)LadderCannon.cooldown(this,mob,wand,stage);
    }
    @Inject(method="addFinalCooldown",at=@At("HEAD"),require=0)
    private void supreme$final(LivingEntity caster, ItemStack wand,CallbackInfo ci){
        if(caster instanceof PlayerMobServant mob)LadderCannon.cooldown(this,mob,wand,-1);
    }
}
