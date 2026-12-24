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
    private boolean front, cleaner;
    private int guardUntil;
    public void guardIncoming(int ticks){guardUntil=mob.tickCount+ticks;}
    public boolean guardingShot(){return guardUntil>mob.tickCount;}
    private PlayerMobCombatProfile profile;
    PlayerMobTacticalTargeting(PlayerMobServant mob){this.mob=mob;}
    public PlayerMobCombatProfile profile(){
        if(profile==null || profileTick!=mob.tickCount){profile=PlayerMobCombatProfile.inspect(mob);profileTick=mob.tickCount;}
        return profile;
    }
    private LivingEntity squadBoss;
    private PlayerMobServant main;
    private net.minecraft.world.phys.Vec3 center;
    private java.util.UUID rosterId;
    private int lostAt=-1;
    public boolean striker(){return main==mob && squadBoss!=null && squadBoss.isAlive() && !recovering() && !kiting();}
    boolean otherBattle(LivingEntity target){return squadBoss!=null && squadBoss.isAlive() && squadBoss!=target;}
    public net.minecraft.world.phys.Vec3 center(){return center==null?mob.position():center;}
    void strategy(PlayerMobServant assigned,net.minecraft.world.phys.Vec3 point,java.util.UUID flag){
        main=assigned;center=point;rosterId=flag;
    }
    private LivingEntity lastFocus;
    private boolean retreating;
    private boolean circuit;
    public void runningCircuit(boolean state){circuit=state;}
    public boolean onCircuit(){return circuit;}
    public void setRetreating(boolean value){retreating=value;}
    public boolean retreating(){return retreating || mob.fleeEatActive || mob.pearlFlying();}
    public LivingEntity kiteTarget(){return kiting()?squadBoss:null;}
    boolean fighting(LivingEntity target){return squadBoss==target && target!=null && target.isAlive();}

    public boolean kiting(){
        return squadBoss instanceof Mob boss && boss.isAlive() && boss.getTarget()==mob
                && mob.getTarget()!=null && !mob.isStaying() && !mob.isPassenger()
                && !profile().caster() && !mob.recoveryActive() && !mob.eatingBite && !mob.fleeEatActive && !retreating();
    }
    void trackBoss(LivingEntity boss){
        if(squadBoss!=boss)lostAt=-1;
        squadBoss=boss;
        lastFocus=boss instanceof Mob m ? m.getTarget() : null;
    }
    public boolean front(){return front && !kiting() && !profile().caster() && !recovering();}
    public boolean recovering(){return mob.recoveryActive() || mob.fleeEatActive || mob.eatingBite
            || mob.isUnderPanicEscape() || retreating();}
    void assign(boolean value,boolean clearMobs,int seat,int total){
        front=value;cleaner=clearMobs;index=seat;size=total;assignedUntil=mob.tickCount+20;
    }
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
            && (e==attacker && hits>=2 && mob.tickCount-lastHit<40 && mob.dangerLevel()>=1 || mob.isHostileTowardServant(e) && mob.isUnderFocusFire());}
    private boolean needsHelp(Mob enemy){
        if(!(enemy.getTarget() instanceof PlayerMobServant ally) || ally==mob || !ally.isAlive()
                || !PlayerMobSquadTactics.sameOwner(mob,ally) || enemy.distanceToSqr(ally)>36)return false;
        if(ally.tactics.kiting() && !ally.isUnderFocusFire())return false;
        return ally==main || ally.tactics.recovering() || ally.isUnderFocusFire() || ally.tactics.endangered(enemy)
                || ally.isCastingWand() || PlayerMobCombatProfile.ranged(ally.getMainHandItem());
    }
    private void clear(){primary=temporary=null;trackBoss(null);strategy(null,null,null);front=cleaner=false;size=1;assignedUntil=review=0;}
    void tick(){
        if(!mob.isAlive() || !mob.isEffectiveAi() || mob.getOwnerId()==null){clear();return;}
        LivingEntity now=mob.getTarget(),order=mob.getPriorityTarget();
        if(squadBoss!=null && mob.level() instanceof net.minecraft.server.level.ServerLevel level){
            var book=cn.blockforge.generated.goetysupreme.data.SquadBook.get(level);
            var team=book.leading(mob.getUUID());if(team==null)team=book.assigned(mob.getUUID());
            if(!java.util.Objects.equals(rosterId,team==null?null:team.id))clear();
            else if(command==null && mob.distanceToSqr(squadBoss)>Math.pow(mob.getAttributeValue(Attributes.FOLLOW_RANGE),2)){
                if(lostAt<0)lostAt=mob.tickCount;
                if(mob.tickCount-lostAt>=cn.blockforge.generated.goetysupreme.util.PlayerMobServantGoals.PlayerMobFleeEatGoal.MAX_FLEE_TICKS && !kiting()){
                    if(now==squadBoss){mob.setTarget(null);now=null;}
                    clear();
                }
            }else lostAt=-1;
        }
        if(order!=command){command=order;clear();if(valid(order)){mob.setTarget(order);now=mob.getTarget();}}
        if(valid(squadBoss) && (command==null || command==squadBoss) && (now==null || primary==null) && !mob.isCommanded()){
            primary=squadBoss;mob.setTarget(primary);now=mob.getTarget();
        }
        if(!valid(primary) || primary!=command && primary!=squadBoss && mob.distanceToSqr(primary)>mob.getAttributeValue(Attributes.FOLLOW_RANGE)*mob.getAttributeValue(Attributes.FOLLOW_RANGE)){
            clear();if(!valid(now))return;primary=now;
        }
        if(mob.isCommanded() && order==null && now==null){clear();return;}
        if(now!=primary && now!=temporary && valid(now)){
            if(command==null && !RagingStarSupport.isBossLike(primary) && !endangered(now)){primary=now;temporary=null;}
            else if(temporary==null && !mob.isCastingWand()) mob.setTarget(primary);
        }
        if(mob.tickCount>=assignedUntil || front && recovering() || main!=null && (!main.isAlive() || main.recoveryActive() || main.tactics.retreating())
                || squadBoss instanceof Mob boss && (boss.getTarget()!=lastFocus || !boss.isAlive())) {
            LivingEntity anchor=valid(squadBoss) ? squadBoss : primary;
            PlayerMobSquadTactics.assign(mob,anchor);
        }
        if(mob.isCastingWand() || mob.isTrappedInHazard() || mob.eatingBite || mob.isUnderPanicEscape() || retreating() || mob.recoveryActive())return;
        if((kiting() || striker()) && valid(squadBoss) && (command==null || command==squadBoss)) {
            primary=squadBoss;
            temporary=null;
            if(mob.getTarget()!=squadBoss)mob.setTarget(squadBoss);
            return;
        }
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
        boolean opening=primary instanceof AbstractGreenSmith smith && smith.isCasting() && !smith.isFieldActive()
                || primary instanceof net.minecraft.world.entity.monster.SpellcasterIllager illager && illager.isCastingSpell();
        boolean clearAdds=cleaner && front() && command==null && !locked(primary) && !opening;
        boolean finish=primary.getHealth()<=mob.getAttributeValue(Attributes.ATTACK_DAMAGE)
                && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,primary)<=mob.meleeAttackReachSqr();
        LivingEntity choice=null;
        boolean support=front() && squadBoss!=null && command==null;
        if(!finish && (blocked || clearAdds || pressured || support)) {
            double best=Double.MAX_VALUE;
            for(var e:mob.level().getEntitiesOfClass(Mob.class,mob.getBoundingBox().inflate(16))) {
                if(e==primary || !valid(e) || RagingStarSupport.isBossLike(e) || PlayerMobSquadTactics.sameOwner(mob,e))continue;
                boolean direct=endangered(e);
                boolean peel=support && needsHelp(e);
                if(!peel && !direct && e.getTarget() instanceof PlayerMobServant p && p.tactics.kiting())continue;
                if(!peel && !direct && squadBoss!=null && e.distanceToSqr(squadBoss)>16*16)continue;
                if(!direct && (!blocked && !clearAdds && !peel || !MobUtil.isOwnedTargetable(mob,e)))continue;
                if(!direct && e.getTarget()!=mob && e.getTarget()!=mob.getTrueOwner()
                        && !(e.getTarget()!=null && PlayerMobSquadTactics.sameOwner(mob,e.getTarget())) && e.distanceToSqr(primary)>36)continue;
                if(!direct && e!=temporary && !mob.level().getEntitiesOfClass(PlayerMobServant.class,e.getBoundingBox().inflate(16),
                        other->other!=mob && other!=e.getTarget() && other.getTarget()==e && PlayerMobSquadTactics.sameOwner(mob,other)).isEmpty())continue;
                double score=direct?-2:peel?-1:e==temporary?0:mob.distanceToSqr(e);
                if(peel && e.getTarget() instanceof PlayerMobServant p && p.recoveryActive())score=-3;
                if(score<best && reachable(e)){best=score;choice=e;}
            }
        }
        temporary=choice;
        LivingEntity wanted=choice==null?primary:choice;
        if(mob.getTarget()!=wanted)mob.setTarget(wanted);
    }
}
