package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.entity.BattleTrace;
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
    private Mob hunter;
    private boolean backup;
        void traceState(){
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"战术",BattleTrace.id(primary),BattleTrace.id(temporary),BattleTrace.id(squadBoss),BattleTrace.id(hunter),backup,size,index,front,cleaner,BattleTrace.id(main),circuit,retreating,regrouping,hits,lastHit,guardUntil,mob.traceDanger);
        if(circuit && !backup && size<=1)if(BattleTrace.enabled(mob))BattleTrace.flag(mob,"SOLO_KITING",size,mob.traceDanger);
        if(mob.getTarget()!=null)CombatObservations.trace(mob,mob.getTarget());
    }
    private int retreatEvidence;
    private boolean regrouping;
    private double lastOwnerRange;
    private LivingEntity ownerBattle;
    public boolean regrouping(){return regrouping;}
    private boolean ownerLeaving(LivingEntity foe){
        if(foe==null || !foe.isAlive() || mob.isStaying() || mob.isWandering() || mob.isGuardingArea() || mob.isPatrolling()
                || mob.isCommanded() || mob.getPriorityTarget()!=null || pursuingBoss()!=null || mob.recoveryActive()
                || !(mob.getTrueOwner() instanceof net.minecraft.world.entity.player.Player p) || p.isCreative() || p.isSpectator()
                || !p.isAlive() || p.level()!=mob.level()){
            ownerBattle=null;retreatEvidence=0;return false;
        }
        double distance=p.distanceToSqr(foe);
        if(PlayerMobBattlefield.participant(mob,foe)!=null && ownerBattle!=foe){ownerBattle=foe;lastOwnerRange=distance;retreatEvidence=0;}
        if(ownerBattle!=foe)return false;
        boolean attacking=p.getLastHurtMob()==foe && p.tickCount-p.getLastHurtMobTimestamp()<20
                || p.isUsingItem() && !p.getUseItem().isEdible() || p.swinging;
        if(attacking || distance<=lastOwnerRange || p.distanceToSqr(mob)<36)retreatEvidence=0;
        else if(p.isSprinting() && p.getLookAngle().dot(foe.position().subtract(p.position()))<0)retreatEvidence++;
        else retreatEvidence=0;
        lastOwnerRange=distance;
        return retreatEvidence>=20 && mob.distanceToSqr(p)>16*16;
    }
    // 只有持续追击的主目标承担牵制；副头弹道与范围波及只影响个人避险。
    private boolean targetsMe(LivingEntity e){return e instanceof Mob b && b.isAlive() && !b.isRemoved()
            && b.level()==mob.level() && b.getTarget()==mob
            && PlayerMobBattlefield.leader(b) && mob.isValidCombatTargetForGoal(b);}
    private boolean secondary(LivingEntity e){
        return e instanceof net.minecraft.world.entity.boss.wither.WitherBoss w && w.isAlive() && w.level()==mob.level()
                && (w.getAlternativeTarget(1)==mob.getId() || w.getAlternativeTarget(2)==mob.getId());
    }
    public Mob pursuingBoss(){
        if(targetsMe(hunter))return hunter;
        if(targetsMe(squadBoss))return (Mob)squadBoss;
        if(targetsMe(primary))return (Mob)primary;
        if(targetsMe(mob.getTarget()))return (Mob)mob.getTarget();
        return targetsMe(attacker)?(Mob)attacker:null;
    }
    private void updateHunter(){
        Mob found=pursuingBoss();
        double range=mob.getAttributeValue(Attributes.FOLLOW_RANGE);
        if(found==null && ((mob.tickCount+mob.getId())%10==0 || hunter!=null)){
            for(var enemy:mob.level().getEntitiesOfClass(Mob.class,mob.getBoundingBox().inflate(range),this::targetsMe)){
                found=enemy;break;
            }
        }
        if(found!=hunter || (mob.tickCount+mob.getId())%10==0){
            hunter=found;backup=false;
            if(hunter!=null && PlayerMobBattlefield.participant(mob,hunter)!=null)backup=true;
            if(hunter!=null)for(var ally:mob.level().getEntitiesOfClass(PlayerMobServant.class,hunter.getBoundingBox().inflate(range),
                    p->p!=mob && p.isAlive() && !p.isStaying() && !p.isNoAi() && PlayerMobSquadTactics.sameOwner(mob,p))){
                if(ally.tactics.fighting(hunter) || ally.getTarget()==hunter || ally.getTarget()!=null
                        && ally.getTarget().distanceToSqr(hunter)<=16*16){backup=true;break;}
            }
        }
    }
    private PlayerMobServant main;
    private net.minecraft.world.phys.Vec3 center;
    private java.util.UUID rosterId;
    private int lostAt=-1;
    public boolean striker(){return main==mob && squadBoss!=null && squadBoss.isAlive() && !recovering() && !kiting();}
    boolean otherBattle(LivingEntity target){return squadBoss!=null && squadBoss.isAlive() && squadBoss!=target;}
    public net.minecraft.world.phys.Vec3 center(){return center==null || squadBoss!=pursuingBoss()?hunter==null?mob.position():hunter.position():center;}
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
    public LivingEntity kiteTarget(){return kiting()?pursuingBoss():null;}
    boolean fighting(LivingEntity target){return squadBoss==target && target!=null && target.isAlive();}

    public boolean kiting(){
        Mob boss=pursuingBoss();
        // 巨兽正面牵制不带着首领全场跑，低血、受压或飞行转阶段除外。
        if(boss!=null && PlayerMobBattlefield.heavy(boss) && !PlayerMobBattlefield.airborne(mob,boss)
                && !mob.recoveryActive() && mob.dangerLevel()<2 && profile().melee())return false;
        return boss!=null && (backup || boss==squadBoss || mob.recoveryActive() || mob.dangerLevel()>=1)
                && !mob.isStaying() && !mob.isPassenger() && !profile().caster() && !mob.eatingBite && !retreating();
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
    public boolean spread(){return (size>=4 || size>1 && PlayerMobBattlefield.heavy(squadBoss)) && !profile().caster();}
    public double flank(){return Math.PI*2*index/size;}
    public boolean locked(LivingEntity e){return pursuingBoss()!=null || secondary(e) || secondary(squadBoss) || focused(e) || primary!=e && focused(primary);}
    private boolean focused(LivingEntity e){return e instanceof Mob enemy && enemy.isAlive() && enemy.getTarget()==mob
            && (PlayerMobBattlefield.leader(e) || enemy instanceof RangedAttackMob);}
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
                || !PlayerMobSquadTactics.sameOwner(mob,ally))return false;
        if(PlayerMobAttackValue.control(enemy) && enemy.hasLineOfSight(ally))return true;
        if(enemy.distanceToSqr(ally)>36)return false;
        if(ally.tactics.kiting() && !ally.isUnderFocusFire())return enemy.isWithinMeleeAttackRange(ally);
        return ally==main || ally.tactics.recovering() || ally.isUnderFocusFire() || ally.tactics.endangered(enemy)
                || ally.isCastingWand() || PlayerMobCombatProfile.ranged(ally.getMainHandItem());
    }
    private void clear(){primary=temporary=null;trackBoss(null);strategy(null,null,null);front=cleaner=false;size=1;assignedUntil=review=0;}
    void tick(){
        if(!mob.isAlive() || !mob.isEffectiveAi() || mob.getOwnerId()==null){hunter=null;backup=false;clear();return;}
        updateHunter();
        LivingEntity now=mob.getTarget(),order=mob.getPriorityTarget();
        if(regrouping){
            var p=mob.getTrueOwner();
            if(p==null || !p.isAlive() || p.level()!=mob.level() || p.distanceToSqr(mob)<=36 || mob.isCommanded() || order!=null
                    || mob.isStaying() || mob.isWandering() || mob.isGuardingArea() || mob.isPatrolling() || pursuingBoss()!=null
                    || p.tickCount-p.getLastHurtMobTimestamp()<20 || mob.isUnderFocusFire())regrouping=false;
            else {if(now!=null)mob.setTarget(null);return;}
        }
        if(ownerLeaving(squadBoss!=null?squadBoss:now)){
            clear();mob.setTarget(null);regrouping=true;return;
        }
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
            if(command==null && !PlayerMobBattlefield.leader(primary) && !endangered(now)){primary=now;temporary=null;}
            else if(temporary==null && !mob.isCastingWand()) mob.setTarget(primary);
        }
        if(mob.tickCount>=assignedUntil || front && recovering() || main!=null && (!main.isAlive() || main.recoveryActive() || main.tactics.retreating())
                || squadBoss instanceof Mob boss && (boss.getTarget()!=lastFocus || !boss.isAlive())) {
            LivingEntity anchor=valid(squadBoss) ? squadBoss : primary;
            PlayerMobSquadTactics.assign(mob,anchor);
        }
        if(mob.isCastingWand() || mob.isTrappedInHazard() || mob.eatingBite || mob.isUnderPanicEscape() || retreating() || mob.recoveryActive())return;
        if(kiting())return;
        var participant=PlayerMobBattlefield.participant(mob,squadBoss);
        boolean ownerPressing=participant!=null && participant.getLastHurtMob()==squadBoss
                && participant.tickCount-participant.getLastHurtMobTimestamp()<20 && participant.distanceToSqr(squadBoss)<=36;
        if(striker() && !ownerPressing && valid(squadBoss) && (command==null || command==squadBoss)) {
            primary=squadBoss;
            temporary=null;
            if(mob.getTarget()!=squadBoss)mob.setTarget(squadBoss);
            return;
        }
        boolean chain=temporary!=null && !temporary.isAlive() && command==null;
        if(temporary!=null && (!valid(temporary) || mob.distanceToSqr(temporary)>16*16 || unsafe(temporary))){
            temporary=null;if(!chain)mob.setTarget(primary);now=mob.getTarget();review=0;
        }
        if(mob.tickCount<review){if(temporary!=null && mob.getTarget()!=temporary)mob.setTarget(temporary);return;}
        if(!chain && now==null && temporary==null && command==null){clear();return;}
        review=mob.tickCount+10;
        var info=profile();
        boolean pressured=endangered(attacker) || mob.isUnderFocusFire();
        boolean blocked=!info.ranged() && !info.caster() && (unsafe(primary) || !mob.hasLineOfSight(primary)
                || mob.getNavigation().isDone() && !reachable(primary));
        boolean opening=primary instanceof AbstractGreenSmith smith && smith.isCasting() && !smith.isFieldActive()
                || primary instanceof net.minecraft.world.entity.monster.SpellcasterIllager illager && illager.isCastingSpell();
        boolean clearAdds=(chain || ownerPressing || cleaner && front()) && command==null && !locked(primary) && !opening;
        boolean finish=primary.getHealth()<=mob.getAttributeValue(Attributes.ATTACK_DAMAGE)
                && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,primary)<=mob.meleeAttackReachSqr();
        LivingEntity choice=null;
        boolean support=front() && squadBoss!=null && command==null;
        boolean free=command==null && !info.caster();
        if(!finish && (blocked || clearAdds || pressured || support || free) && (command==null || pressured)) {
            var nearby=mob.level().getEntitiesOfClass(Mob.class,mob.getBoundingBox().inflate(16));
            var occupied=new PlayerMobAttackValue.Targets(mob,nearby);
            boolean split=free && !opening && (occupied.occupied(primary) || PlayerMobAttackValue.protection(primary)>0
                    || temporary!=null && valid(temporary) && !PlayerMobBattlefield.leader(primary));
            record Option(Mob enemy,int priority,int overlap,boolean protectedNow,int coverage,boolean current,double distance){}
            var options=new java.util.ArrayList<Option>();
            for(var e:nearby) {
                if(e==primary || !valid(e) || PlayerMobBattlefield.leader(e) || PlayerMobSquadTactics.sameOwner(mob,e))continue;
                boolean direct=endangered(e);
                boolean peel=support && needsHelp(e);
                LivingEntity victim=e.getTarget();
                boolean ownerThreat=free && victim instanceof net.minecraft.world.entity.player.Player p && p==mob.getTrueOwner() && !p.isCreative() && !p.isSpectator();
                boolean urgent=ownerThreat && (victim.isUsingItem() || victim.getHealth()<victim.getMaxHealth()*.5F || PlayerMobAttackValue.controlled(victim));
                peel|=ownerThreat && (urgent || e.isWithinMeleeAttackRange(victim));
                boolean threat=victim!=null && (victim==mob.getTrueOwner() || PlayerMobSquadTactics.sameOwner(mob,victim));
                boolean control=free && threat && PlayerMobAttackValue.control(e) && e.hasLineOfSight(victim);
                if(e!=temporary && !direct && !peel && !control && !blocked && !clearAdds && !occupied.occupied(primary)
                        && PlayerMobAttackValue.protection(primary)<=PlayerMobAttackValue.protection(e))continue;
                if(!control && !peel && !direct && victim instanceof PlayerMobServant p && p.tactics.kiting() && !e.isWithinMeleeAttackRange(p))continue;
                if(!peel && !direct && squadBoss!=null && e.distanceToSqr(squadBoss)>16*16)continue;
                if(!direct && !control && !urgent && (!blocked && !clearAdds && !peel && !split || !MobUtil.isOwnedTargetable(mob,e)))continue;
                if(!direct && e.getTarget()!=mob && e.getTarget()!=mob.getTrueOwner()
                        && !(e.getTarget()!=null && PlayerMobSquadTactics.sameOwner(mob,e.getTarget())) && e.distanceToSqr(primary)>36)continue;
                boolean rescue=threat && victim instanceof PlayerMobServant p && p.recoveryActive();
                if(occupied.occupied(e) && !rescue && !direct && (!blocked || ownerThreat))continue;
                if(!direct && !rescue && !control && !peel && !blocked && !clearAdds && !PlayerMobBattlefield.leader(primary)
                        && mob.distanceToSqr(e)>Math.max(36,mob.distanceToSqr(primary)))continue;
                if(!mob.hasLineOfSight(e))continue;
                int tier=rescue || urgent?0:control && victim instanceof PlayerMobServant p && (p.tactics.pursuingBoss()!=null || p.tactics.striker())?1:
                        control?2:direct?3:victim==mob.getTrueOwner() && threat?4:peel?5:6;
                options.add(new Option(e,tier,occupied.overlap(e),PlayerMobAttackValue.protection(e)>0,
                        occupied.coverage(e),e==temporary,mob.distanceToSqr(e)));
            }
            options.sort(java.util.Comparator.comparingInt(Option::priority).thenComparingInt(Option::overlap)
                    .thenComparing(Option::protectedNow).thenComparing(java.util.Comparator.comparingInt(Option::coverage).reversed())
                    .thenComparing(o->!o.current()).thenComparingDouble(Option::distance));
            for(var candidate:options){
                var e=candidate.enemy();
                if(info.ranged() && mob.distanceToSqr(e)<=16*16 || reachable(e)){choice=e;break;}
            }
        }
        temporary=choice;
        LivingEntity wanted=choice==null?primary:choice;
        if(mob.getTarget()!=wanted)mob.setTarget(wanted);
    }
}
