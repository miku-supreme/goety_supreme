package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.entity.*;
import cn.blockforge.generated.goetysupreme.util.*;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting.FocusEntry;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;

/** 只提出施法需求。施法仍由原有前摇、聚晶上下文、灵魂消耗和冷却流程执行。 */
final class PlayerMobWandSupport {
    record Action(FocusEntry focus, LivingEntity aim) {}
    private final PlayerMobWandSpellGoal goal;
    private final PlayerMobServant mob;
    private int nextThrow;
    PlayerMobWandSupport(PlayerMobWandSpellGoal goal){this.goal=goal;mob=goal.mob;}

    void fillGap(LivingEntity target) {
        if(target==null || !target.isAlive() || !mob.isWandInMainHand() || mob.isCastingWand() || mob.eatingBite)return;
        if(mob.getOffhandItem().getItem() instanceof ShieldItem) {
            if(mob.distanceToSqr(target)<=36 || mob.tactics.locked(target))goal.holdShield(goal.resolveLayout());
        } else if(mob.tickCount>=nextThrow && !mob.isUsingItem() && mob.isThrowableStack(mob.getOffhandItem())
                && mob.distanceToSqr(target)<=PlayerMobThrowAttackGoal.MAX_THROW_RANGE_SQR && mob.hasLineOfSight(target)) {
            if(mob.throwDuringWandGap(target))nextThrow=mob.tickCount+PlayerMobThrowAttackGoal.THROW_INTERVAL_TICKS;
        }
    }

    Action choose(LivingEntity target) {
        if(mob.tickCount<goal.nextStoredCastTick || mob.eatingBite || mob.fleeEatActive || mob.isCastingWand())return null;
        if(mob.isUsingItem() && !mob.isUsingShieldAnyHand() && !mob.isUnderPanicEscape())return null;
        Action control=null, buff=null, weaken=null;
        for(var candidate:PlayerMobWandArsenal.candidates(mob,e->goal.rotation.ready(e.itemId(),mob.tickCount)
                && !mob.isWandFocusOnCooldown(e.itemId()) && PlayerMobCombatProfile.utility(e))) {
            var e=candidate.entry();
            if(goal.master() instanceof net.minecraft.world.entity.player.Player player && !player.isCreative()) {
                try(var scope=PlayerMobWandFocusContext.use(mob,candidate.wand(),e.stack())) {
                    if(!com.Polarice3.Goety.utils.SEHelper.getSoulsAmount(player,Math.max(0,e.spell().soulCost(player,candidate.wand()))))continue;
                }
            }
            if(e.isHeal() && goal.healCondition(e))return new Action(e,null);
            if(e.isControl() && control==null){
                LivingEntity threat=protect(mob,e,candidate.wand(),target);
                if(threat!=null)control=new Action(e,threat);
            }
            if(target==null || !target.isAlive())continue;
            if(e.isWeakening() && goal.weakenNeeded(target) && goal.inFocusRadius(e,target))weaken=new Action(e,target);
            if((e.isChill() || goal.isBuffFocus(e)) && !e.isControl() && goal.isUsable(e,target))buff=new Action(e,null);
        }
        return control!=null?control:buff!=null?buff:weaken;
    }

    static LivingEntity protect(PlayerMobServant mob,FocusEntry e,ItemStack wand,LivingEntity target) {
        LivingEntity master=mob.getMasterOwner();
        var stats=PlayerMobWandCasting.buildStats(e.spell(),master!=null?master:mob.getTrueOwner());
        boolean right=e.spell() instanceof com.Polarice3.Goety.common.magic.Spell spell && spell.rightStaff(wand);
        double range=e.isWindBlast()?stats.getRange()*(right?2:1)+e.stack().getEnchantmentLevel(com.Polarice3.Goety.common.enchantments.ModEnchantments.RANGE.get())
                :((int)stats.getRadius()+e.stack().getEnchantmentLevel(com.Polarice3.Goety.common.enchantments.ModEnchantments.RADIUS.get()))*(right?2:1);
        if(range<=0)return null;
        LivingEntity best=null;
        double nearest=Double.MAX_VALUE;
        for(Mob enemy:mob.level().getEntitiesOfClass(Mob.class,mob.getBoundingBox().inflate(range))) {
            if(!mob.isValidCombatTargetForGoal(enemy) || !mob.hasLineOfSight(enemy) || !enemy.isAlive())continue;
            LivingEntity victim=enemy.getTarget();
            if(victim==null && enemy==target)victim=mob;
            if(victim==null || !victim.isAlive() || enemy.distanceToSqr(victim)>36)continue;
            if(victim==mob){
                if(!PlayerMobCombatProfile.ranged(mob.getMainHandItem()) && !mob.tactics.recovering())continue;
            } else {
                if(victim!=mob.getTrueOwner() && !MobUtil.areAllies(mob,victim))continue;
                if(victim!=mob.getTrueOwner() && victim.getHealth()>victim.getMaxHealth()*0.5F
                        && !(victim.getMainHandItem().getItem() instanceof ProjectileWeaponItem)
                        && !(victim instanceof PlayerMobServant p && (p.isCastingWand() || p.eatingBite)))continue;
                Vec3 push=enemy.position().subtract(mob.position()).multiply(1,0,1);
                if(push.dot(enemy.position().subtract(victim.position()))<=0)continue;
            }
            if(e.isWindBlast() && mob.distanceTo(enemy)>range)continue;
            if(!safePush(mob,enemy,range,e.isWindBlast()))continue;
            if(enemy.distanceToSqr(victim)<nearest){nearest=enemy.distanceToSqr(victim);best=enemy;}
        }
        return best;
    }

    private static boolean safePush(PlayerMobServant mob, Mob enemy,double range,boolean directed) {
        Vec3 axis=enemy.position().subtract(mob.position()).multiply(1,0,1).normalize();
        for (LivingEntity ally : mob.level().getEntitiesOfClass(LivingEntity.class,enemy.getBoundingBox().inflate(6),
                e->e!=mob && e.isAlive() && (e==mob.getTrueOwner() || MobUtil.areAllies(mob,e)))) {
            if(ally instanceof Mob fighter && fighter.getTarget()==enemy && fighter.isWithinMeleeAttackRange(enemy)
                    && !PlayerMobCombatProfile.ranged(fighter.getMainHandItem()) && fighter.getHealth()>fighter.getMaxHealth()*0.5F)return false;
            Vec3 toAlly=ally.position().subtract(enemy.position()).multiply(1,0,1);
            if(toAlly.dot(axis)>0 && ally.getBoundingBox().inflate(enemy.getBbWidth()).clip(enemy.position(),enemy.position().add(axis.scale(range))).isPresent())return false;
        }
        if(!directed) for(Mob nearby:mob.level().getEntitiesOfClass(Mob.class,mob.getBoundingBox().inflate(range))) {
            if(nearby==enemy || nearby.getTarget()==null || !mob.isValidCombatTargetForGoal(nearby))continue;
            var friend=nearby.getTarget();
            if(MobUtil.areAllies(mob,friend) && nearby.position().subtract(mob.position()).dot(nearby.position().subtract(friend.position()))<0)return false;
        }
        return true;
    }

    boolean cast(Action action) {
        var entry=action.focus();
        if(!PlayerMobWandArsenal.equipWand(mob,PlayerMobWandArsenal.wandFor(mob,entry)))return false;
        goal.castingAimEntity=action.aim();
        if(goal.beginCast(entry,goal.resolveLayout()))return true;
        goal.castingAimEntity=null;return false;
    }
}
