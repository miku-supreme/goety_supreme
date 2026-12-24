package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.ai.*;
import cn.blockforge.generated.goetysupreme.util.RagingStarSupport;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.RangedAttackMob;

/** 临时解围只改变自身攻击对象；主人指令和原有主目标各自保留。 */
public final class PlayerMobTacticalTargeting {
    private final PlayerMobServant mob;
    private LivingEntity primary,temporary,command,attacker;
    private int lastHit,hits,assignedUntil,review,profileTick=-1,index,size=1;
    private boolean front;
    private int guardUntil;
    public void guardIncoming(int ticks){guardUntil=mob.tickCount+ticks;}
    public boolean guardingShot(){return guardUntil>mob.tickCount;}
    private PlayerMobCombatProfile profile;
    PlayerMobTacticalTargeting(PlayerMobServant mob){this.mob=mob;}
    public PlayerMobCombatProfile profile(){
        if(profile==null || profileTick!=mob.tickCount){profile=PlayerMobCombatProfile.inspect(mob);profileTick=mob.tickCount;}
        return profile;
    }
    public boolean front(){return front && !profile().caster() && !recovering();}
    public boolean recovering(){return mob.getHealth()<=mob.getMaxHealth()*0.5F || mob.fleeEatActive || mob.eatingBite
            || mob.isUnderPanicEscape() || mob.focusFireEscapeCooldown>0;}
    void assign(boolean value,int seat,int total){front=value;index=seat;size=total;assignedUntil=mob.tickCount+20;}
    public boolean spread(){return size>=4 && !profile().caster();}
    public double flank(){return Math.PI*2*index/size;}
    public boolean locked(LivingEntity e){return focused(e) || primary!=e && focused(primary);}
    private boolean focused(LivingEntity e){return e instanceof Mob enemy && enemy.isAlive() && enemy.getTarget()==mob
            && (RagingStarSupport.isBossLike(e) || enemy instanceof RangedAttackMob);}
    void hit(Entity source){
        if(!(source instanceof LivingEntity e) || !valid(e))return;
        hits=e==attacker && mob.tickCount-lastHit<40?hits+1:1;
        attacker=e;lastHit=mob.tickCount;
    }
    private boolean valid(LivingEntity e){return e!=null && e.level()==mob.level() && !e.isRemoved() && !e.isSpectator()
            && mob.isValidCombatTargetForGoal(e) && mob.canAttack(e) && mob.isWithinRestriction(e.blockPosition());}
    private boolean unsafe(LivingEntity e){return mob.getNavigation() instanceof PlayerMobHazards nav && nav.preferRange(e);}
    private boolean reachable(LivingEntity e){
        if(!mob.hasLineOfSight(e) || unsafe(e))return false;
        if(PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,e)<=mob.meleeAttackReachSqr())return true;
        var path=mob.getNavigation().createPath(e,0);return path!=null && path.canReach();
    }
    private boolean endangered(LivingEntity e){return valid(e) && mob.distanceToSqr(e)<=36
            && (e==attacker && hits>=2 && mob.tickCount-lastHit<40 || mob.isHostileTowardServant(e) && mob.isUnderFocusFire());}
    private void clear(){primary=temporary=null;front=false;size=1;assignedUntil=review=0;}
    void tick(){
        if(!mob.isAlive() || !mob.isEffectiveAi() || mob.getOwnerId()==null){clear();return;}
        LivingEntity now=mob.getTarget(),order=mob.getPriorityTarget();
        if(order!=command){command=order;clear();if(valid(order)){mob.setTarget(order);now=mob.getTarget();}}
        if(!valid(primary) || primary!=command && mob.distanceToSqr(primary)>mob.getAttributeValue(Attributes.FOLLOW_RANGE)*mob.getAttributeValue(Attributes.FOLLOW_RANGE)){
            clear();if(!valid(now))return;primary=now;
        }
        if(mob.isCommanded() && order==null && now==null){clear();return;}
        if(now!=primary && now!=temporary && valid(now)){
            if(command==null && !RagingStarSupport.isBossLike(primary) && !endangered(now)){primary=now;temporary=null;}
            else if(temporary==null && !mob.isCastingWand()) mob.setTarget(primary);
        }
        if(mob.tickCount>=assignedUntil || front && recovering())PlayerMobSquadTactics.assign(mob,primary);
        if(mob.isCastingWand() || mob.isTrappedInHazard() || mob.eatingBite || mob.isUnderPanicEscape())return;
        if(temporary!=null && (!valid(temporary) || mob.distanceToSqr(temporary)>16*16 || unsafe(temporary))){
            temporary=null;mob.setTarget(primary);now=mob.getTarget();review=0;
        }
        if(mob.tickCount<review){if(temporary!=null && mob.getTarget()!=temporary)mob.setTarget(temporary);return;}
        if(now==null && temporary==null && command==null){clear();return;}
        review=mob.tickCount+10;
        var info=profile();
        boolean pressured=endangered(attacker) || mob.isUnderFocusFire();
        boolean blocked=!info.ranged() && !info.caster() && (unsafe(primary) || !mob.hasLineOfSight(primary)
                || mob.getNavigation().isDone() && !reachable(primary));
        boolean clearAdds=front() && command==null && !locked(primary);
        boolean finish=primary.getHealth()<=mob.getAttributeValue(Attributes.ATTACK_DAMAGE)
                && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,primary)<=mob.meleeAttackReachSqr();
        LivingEntity choice=null;
        if(!finish && (blocked || clearAdds || pressured)) {
            double best=Double.MAX_VALUE;
            for(var e:mob.level().getEntitiesOfClass(Mob.class,mob.getBoundingBox().inflate(16))) {
                if(e==primary || !valid(e) || RagingStarSupport.isBossLike(e) || PlayerMobSquadTactics.sameOwner(mob,e))continue;
                boolean direct=endangered(e);
                if(!direct && (!blocked && !clearAdds || !MobUtil.isOwnedTargetable(mob,e)))continue;
                if(!direct && e.getTarget()!=mob && e.getTarget()!=mob.getTrueOwner()
                        && !(e.getTarget()!=null && PlayerMobSquadTactics.sameOwner(mob,e.getTarget())) && e.distanceToSqr(primary)>36)continue;
                if(!direct && e!=temporary && !mob.level().getEntitiesOfClass(PlayerMobServant.class,e.getBoundingBox().inflate(16),
                        other->other!=mob && other.getTarget()==e && PlayerMobSquadTactics.sameOwner(mob,other)).isEmpty())continue;
                double score=direct?-1:e==temporary?0:mob.distanceToSqr(e);
                if(score<best && reachable(e)){best=score;choice=e;}
            }
        }
        temporary=choice;
        LivingEntity wanted=choice==null?primary:choice;
        if(mob.getTarget()!=wanted)mob.setTarget(wanted);
    }
}
