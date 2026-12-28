package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.ai.PlayerMobMeleeAttackGoal;
import cn.blockforge.generated.goetysupreme.util.PlayerMobServantGoals;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import java.util.IdentityHashMap;

/** 每刻只做一次受压决策。换装、转火和进食读取同一快照，不另起 MOVE/LOOK 目标。 */
public final class PlayerMobCombatReadiness {
    private final PlayerMobServant mob;
    private final IdentityHashMap<LivingEntity,Integer> contacts=new IdentityHashMap<>();
    private LivingEntity contact;
    private boolean support;
    private LivingEntity cleanup;
    static int recoveryStage(boolean recovering,float hp,float max){
        if(!recovering || hp>=max*.8F)return 0;
        return hp>=max*.7F?70:hp>=max*.6F?60:1;
    }
    public boolean cleaning(){return cleanup!=null && cleanup==mob.getTarget() && cleanup.isAlive();}
    void cleanup(LivingEntity target){cleanup=target;}
    int cleanupRadius(){
        int stage=recoveryStage(mob.recoveryActive(),mob.getHealth(),mob.getMaxHealth());
        if(stage<60 || contact!=null || support || mob.eatingBite || mob.isUsingItem() && !mob.isUsingShield()
                || mob.isCommanded() || mob.isStaying() || mob.isPassenger() || mob.isCastingWand() || mob.skills.active()
                || mob.isUnderPanicEscape() || mob.isUnderFocusFire() || mob.dangerLevel()>0 || mob.pearlFlying() || mob.isTrappedInHazard()
                || mob.tactics.pursuingBoss()!=null || mob.tactics.guardingShot() || mob.projectileDangerUntil>=mob.tickCount
                || mob.hasCastableHeal() || mob.canRescueSelf() || !mob.tactics.profile().melee() || mob.tactics.profile().caster()
                || mob.nearbyAttackers(6).size()>=2)return 0;
        return stage==70?16:6;
    }
    private LivingEntity movingShot;
    private LivingEntity drawFor;
    LivingEntity drawFor(){return drawFor;}
    PlayerMobCombatReadiness(PlayerMobServant mob){this.mob=mob;}
    void record(LivingEntity enemy){contacts.put(enemy,mob.tickCount);}
    private boolean valid(LivingEntity e){
        return e!=null && e.isAlive() && e.level()==mob.level() && !e.isRemoved() && mob.isValidCombatTargetForGoal(e)
                && mob.canAttack(e) && mob.isWithinRestriction(e.blockPosition());
    }
    private boolean close(LivingEntity e){
        return valid(e) && !PlayerMobBattlefield.leader(e) && mob.distanceToSqr(e)<=36 && mob.hasLineOfSight(e)
                && (PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,e)<=mob.meleeAttackReachSqr()
                    || e instanceof Mob enemy && enemy.getTarget()==mob && enemy.isWithinMeleeAttackRange(mob));
    }
    public LivingEntity contact(){return contact;}
    public boolean support(){return support;}
    public boolean movingShot(){return movingShot!=null && movingShot==mob.getTarget() && movingShot==mob.tactics.pursuingBoss();}
    public boolean needsEscape(){return mob.recoveryActive() && !support && !cleaning();}
    public boolean interruptSnack(){return contact!=null && !mob.healingCast() && !mob.canRescueSelf() && !mob.hasCastableHeal();}
    void sample(){
        if(!mob.recoveryActive() || cleanup!=mob.getTarget() || mob.dangerLevel()>0)cleanup=null;
        LivingEntity old=contact;boolean was=support;var oldShot=movingShot;contact=null;support=false;movingShot=drawFor=null;
        if(contacts.isEmpty() && !mob.recoveryActive() && mob.getTarget()==null)return;
        contacts.entrySet().removeIf(e->mob.tickCount-e.getValue()>=PlayerMobServant.FOCUS_FIRE_LONG_WINDOW_TICKS || !valid(e.getKey()));
        if(mob.isNoAi() || !mob.isAlive() || mob.isCommanded() || mob.getPriorityTarget()!=null || mob.isPassenger() || mob.isCastingWand()
                || mob.skills.active() || mob.pearlFlying() || mob.isTrappedInHazard())return;
        if(mob.meleeTiming.waiting()){if(close(old))contact=old;return;}
        // 轻伤仍按原来的掉血分级，不让无害蹭伤反复打断主攻。
        if(mob.dangerLevel()>0 || mob.recoveryActive()){
            if(old!=null && contacts.containsKey(old) && close(old))contact=old;
            else for(var foe:contacts.keySet())if(close(foe) && (contact==null || mob.distanceToSqr(foe)<mob.distanceToSqr(contact)))contact=foe;
            if(contact==null && !contacts.isEmpty())for(var e:mob.nearbyAttackers(6))if(close(e)){contact=e;break;}
        }
        LivingEntity target=mob.getTarget();
        var hunter=mob.tactics.pursuingBoss();
        boolean kite=hunter!=null && hunter==target && !mob.recoveryActive() && mob.dangerLevel()==0 && mob.tactics.kiting();
        if(contact==null && !cleaning() && (kite || mob.recoveryActive() && hunter==null && mob.canRegenerate() && !mob.hasCastableHeal() && !mob.canRescueSelf())
                && !mob.eatingBite && !mob.isUnderPanicEscape() && !mob.isUnderFocusFire() && mob.getHealth()>mob.getMaxHealth()*.5F
                && mob.projectileDangerUntil<mob.tickCount && !mob.tactics.guardingShot() && !mob.tactics.regrouping()
                && valid(target) && !PlayerMobAttackValue.projectileArmor(target) && mob.hasLineOfSight(target)
                && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,target)>=PlayerMobServantGoals.PlayerMobFleeEatGoal.ESCAPE_DISTANCE_SQR
                && mob.nearbyAttackers(6).isEmpty()){
            var held=mob.getMainHandItem();double reach=range(held);
            if(mob.distanceToSqr(target)<=reach && reach>0){
                if(kite)movingShot=target;else support=true;
            }else if(reach==0 && !mob.swinging && !mob.isUsingItem() && mob.tactics.profile().ranged()
                    && !mob.tactics.profile().caster() && PlayerMobServant.isMeleeWeapon(held))drawFor=target;
        }
        if(BattleTrace.enabled(mob) && (old!=contact || was!=support || oldShot!=movingShot))BattleTrace.event(mob,"战斗协调",BattleTrace.id(contact),contacts.size(),mob.dangerLevel(),support,mob.getHealth(),BattleTrace.id(movingShot));
    }
    static double range(net.minecraft.world.item.ItemStack held){
        return held.getItem() instanceof BowItem?20*20:held.getItem() instanceof CrossbowItem?15*15:
                PlayerMobServant.isTridentLike(held)?PlayerMobServantGoals.PlayerMobTridentAttackGoal.MAX_THROW_RANGE_SQR:0;
    }
}
