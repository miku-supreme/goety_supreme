package cn.blockforge.generated.goetysupreme.compat;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.entity.BattleTrace;
import cn.blockforge.generated.goetysupreme.focus.FocusProfile;
import cn.blockforge.generated.goetysupreme.util.PlayerMobSoulAccount;
import com.Polarice3.Goety.api.magic.ISpell;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import java.util.Set;

/** 原生 SpellResult 管理阶段、弹体和超时。仅将阶段/终结冷却转到仆从并独立结算。 */
public final class LadderCannon {
    private LadderCannon(){}
    public static final String ID="goety_ladder:soul_cannon_spell_focus";
    public interface Clock {
        boolean supreme$charging(LivingEntity caster);
        void supreme$end(LivingEntity caster,ItemStack wand);
    }
    public static boolean supports(Class<?> type){
        return ModList.get().isLoaded("goety_ladder") && Clock.class.isAssignableFrom(type)
                && type.getName().equals("com.mc_xiaoming.GoetyLadder.common.magic.spell.magic.SoulCannonSpell");
    }
    public static FocusProfile profile(FocusProfile raw){
        return new FocusProfile(Set.of(FocusProfile.Role.DAMAGE),FocusProfile.Target.ENEMY,FocusProfile.Shape.PROJECTILE,
                FocusProfile.Mode.STAGED,"",null,null,raw.evidence(),"阶梯原生阶段");
    }
    public static boolean pay(PlayerMobServant mob,ISpell spell,ItemStack wand){
        if(!(spell instanceof Clock clock) || !supports(spell.getClass()))return false;
        // 阶梯按施法者 UUID 判定后续免耗，不能把主人的加农炮状态串到仆从身上。
        if(!PlayerMobSoulAccount.pay(mob,spell.soulCost(mob,wand)))return false;
        mob.activeCannon=clock;
        mob.cannonWand=wand;
        BattleTrace.event(mob,"加农炮",clock.supreme$charging(mob)?"阶段射击":"开启充能");
        return true;
    }
    public static void cooldown(Object spell,PlayerMobServant mob,ItemStack wand,int stage){
        if(!supports(spell.getClass()) || !(spell instanceof ISpell magic))return;
        int ticks=magic.defaultSpellCooldown();
        if(stage>=0){
            try{ticks=(int)spell.getClass().getMethod("stageCooldown",LivingEntity.class,ItemStack.class,int.class).invoke(spell,mob,wand,stage);}
            catch(ReflectiveOperationException ex){com.mojang.logging.LogUtils.getLogger().warn("阶梯阶段冷却读取失败，退回最终冷却",ex);}
        }else{mob.activeCannon=null;mob.cannonWand=ItemStack.EMPTY;}
        mob.addWandFocusCooldown(ID,ticks);
        BattleTrace.event(mob,"加农炮冷却",stage,ticks);
    }
    public static void close(PlayerMobServant mob){
        Clock clock=mob.activeCannon;
        if(clock!=null){
            var wand=mob.cannonWand;
            mob.activeCannon=null;mob.cannonWand=ItemStack.EMPTY;
            if(clock.supreme$charging(mob))clock.supreme$end(mob,wand);
        }
    }
}
