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
    // 同一份目标决策供选敌、站位和移动使用，不新增互抢 MOVE 的目标。
    private LivingEntity waitingFor;
    private int waitingUntil;
    private String duty="接敌";
    public int flankSide(){return ((size>1?index:mob.getId())&1)==0?1:-1;}
    boolean inRangeNow(LivingEntity target){
        return mob.hasLineOfSight(target) && (PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,target)<=mob.meleeAttackReachSqr()
                || profile().ranged() && !PlayerMobAttackValue.projectileArmor(target));
    }
    boolean canPressure(LivingEntity target){
        if(target==null || !target.isAlive() || mob.eatingBite || retreating() || mob.isTrappedInHazard())return false;
        return inRangeNow(target) || !unsafe(target) && profile().melee() || profile().melee() && !limited(target) && !profile().ranged();
    }
    public boolean limited(LivingEntity enemy){
        if(enemy==null || !profile().melee() || profile().ranged() || profile().caster() || mob.isThrowableStack(mob.getOffhandItem()) || mob.isThrowableStack(mob.getMainHandItem()))return false;
        double reach=mob.skills.range(mob.getMainHandItem());
        return reach<=0 || PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,enemy)>reach*reach;
    }
    public void waitForOpening(LivingEntity target){
        if(waitingFor!=target || waitingUntil<mob.tickCount)review=0;
        if(target==primary && temporary==null)duty="外围找位";
        if(main==mob && !canPressure(target))assignedUntil=0;
        waitingFor=target;waitingUntil=mob.tickCount+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;
    }
    public void clearOpening(LivingEntity target){if(waitingFor==target){waitingFor=null;waitingUntil=0;}}
    private boolean reserve(LivingEntity target){
        return target!=null && target==squadBoss && command==null && !mob.isCommanded() && !mob.isStaying()
                && (target==waitingFor && waitingUntil>=mob.tickCount || temporary!=null) && limited(target) && unsafe(target);
    }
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
    private Mob formerHunter;
    private LivingEntity selfDefense;
    private LivingEntity recoveryAdd,fastCandidate;
    private net.minecraft.core.BlockPos fastBlock;
    private boolean fastInReach;
    // 在常规重评间隔内只检测机会边沿；同一只卡在原地的敌人不逐刻重算路径。
    private boolean freshOpening(int radius){
        if(!(mob.level() instanceof net.minecraft.server.level.ServerLevel server))return false;
        LivingEntity next=null;
        for(var e:PlayerMobBattlefield.around(server,mob,radius)){
            if(e==primary || e==mob || !valid(e) || PlayerMobBattlefield.leader(e) || PlayerMobSquadTactics.sameOwner(mob,e))continue;
            var victim=e.getTarget();
            if(victim==null || victim!=mob && victim!=mob.getTrueOwner() && !PlayerMobSquadTactics.sameOwner(mob,victim))continue;
            if(mob.distanceToSqr(e)>radius*radius || !mob.hasLineOfSight(e) || unsafe(e))continue;
            if(next==null || mob.distanceToSqr(e)<mob.distanceToSqr(next))next=e;
        }
        boolean inReach=next!=null && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,next)<=mob.meleeAttackReachSqr();
        boolean trigger=next!=null && (next!=fastCandidate || inReach && !fastInReach || !java.util.Objects.equals(next.blockPosition(),fastBlock));
        fastInReach=inReach;
        fastCandidate=next;fastBlock=next==null?null:next.blockPosition();
        if(trigger && BattleTrace.enabled(mob))BattleTrace.note(mob,"清杂提前重评",next.getId(),review-mob.tickCount);
        return trigger;
    }
    private boolean recoveryAllowed(LivingEntity e,int radius){
        if(!(e instanceof Mob enemy) || !valid(e) || e==mob || PlayerMobBattlefield.leader(e) || PlayerMobSquadTactics.sameOwner(mob,e)
                || mob.distanceToSqr(e)>radius*radius || !mob.hasLineOfSight(e) || unsafe(e) || !MobUtil.isOwnedTargetable(mob,e))return false;
        var victim=enemy.getTarget();
        boolean defending=victim!=null && (victim==mob || victim==mob.getTrueOwner() || PlayerMobSquadTactics.sameOwner(mob,victim));
        if(!defending && !(e instanceof net.minecraft.world.entity.monster.Enemy && e.distanceToSqr(primary)<=36))return false;
        if(radius==6 && !defending && e.getHealth()>mob.getAttributeValue(Attributes.ATTACK_DAMAGE))return false;
        if(squadBoss!=null && squadBoss.isAlive() && e.distanceToSqr(squadBoss)<cn.blockforge.generated.goetysupreme.util.PlayerMobServantGoals.PlayerMobFleeEatGoal.ESCAPE_DISTANCE_SQR
                && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,e)>mob.meleeAttackReachSqr())return false;
        return true;
    }
    private boolean assistRecovery(int radius){
        if(radius==0 || command!=null || !valid(primary) || !(mob.level() instanceof net.minecraft.server.level.ServerLevel server))return false;
        if(recoveryAdd!=null && recoveryAllowed(recoveryAdd,radius) && (!mob.getNavigation().isDone() || reachable(recoveryAdd)))return true;
        if(mob.tickCount<review && !freshOpening(radius))return false;
        review=mob.tickCount+10;LivingEntity best=null;
        for(var e:PlayerMobBattlefield.around(server,mob,radius)){
            if(!recoveryAllowed(e,radius) || best!=null && mob.distanceToSqr(e)>=mob.distanceToSqr(best))continue;
            if(reachable(e))best=e;
        }
        if(best==null)return false;
        recoveryAdd=best;return true;
    }
    private PlayerMobServant rallyMember;
    private int rallyScan;
    public Mob formerHunter(){return formerHunter;}
    public LivingEntity rallyAnchor(){
        if(main!=null && main!=mob && main.isAlive() && main.level()==mob.level() && !main.tactics.kiting()
                && !main.tactics.retreating() && PlayerMobSquadTactics.sameOwner(mob,main))return main;
        LivingEntity battle=valid(squadBoss)?squadBoss:formerHunter;
        if(battle!=null && battle.isAlive() && battle.level()==mob.level() && mob.level() instanceof net.minecraft.server.level.ServerLevel level){
            if(mob.tickCount>=rallyScan){
                rallyScan=mob.tickCount+10;rallyMember=null;
                for(var other:PlayerMobBattlefield.around(level,battle,mob.getAttributeValue(Attributes.FOLLOW_RANGE))){
                    if(!(other instanceof PlayerMobServant p) || !rallyCandidate(p,battle))continue;
                    if(rallyMember==null || mob.distanceToSqr(p)<mob.distanceToSqr(rallyMember))rallyMember=p;
                }
            }
            if(rallyMember!=null && rallyCandidate(rallyMember,battle))return rallyMember;
            if(battle instanceof Mob boss && boss.getTarget() instanceof PlayerMobServant ally && ally!=mob && ally.isAlive()
                    && PlayerMobSquadTactics.sameOwner(mob,ally) && java.util.Objects.equals(rosterId,ally.tactics.rosterId))return battle;
        }
        return mob.getTrueOwner();
    }
    private boolean rallyCandidate(PlayerMobServant p,LivingEntity battle){
        return p!=mob && p.isAlive() && p.level()==mob.level() && !p.tactics.kiting() && !p.tactics.retreating()
                && (p.tactics.fighting(battle) || p.getTarget()==battle) && PlayerMobSquadTactics.sameOwner(mob,p)
                && java.util.Objects.equals(rosterId,p.tactics.rosterId);
    }
    private boolean backup;
        void traceState(){
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"战术",BattleTrace.id(primary),BattleTrace.id(temporary),BattleTrace.id(squadBoss),BattleTrace.id(hunter),backup,size,index,front,cleaner,BattleTrace.id(main),circuit,retreating,regrouping,hits,lastHit,guardUntil,mob.traceDanger);
        if(circuit && !backup && size<=1)if(BattleTrace.enabled(mob))BattleTrace.flag(mob,"SOLO_KITING",size,mob.traceDanger);
        if(mob.getTarget()!=null)CombatObservations.trace(mob,mob.getTarget());
        if(BattleTrace.enabled(mob)){
            BattleTrace.note(mob,"分工",mob.readiness.movingShot()?"牵制反击":circuit?"牵制":retreating()?"撤离":mob.isCastingWand()?"施法":duty,BattleTrace.id(waitingFor),waitingUntil-mob.tickCount);
            if(mob.recoveryActive())BattleTrace.note(mob,"恢复参战",PlayerMobCombatReadiness.recoveryStage(true,mob.getHealth(),mob.getMaxHealth()),mob.readiness.cleaning(),mob.readiness.support(),mob.dangerLevel(),BattleTrace.id(pursuingBoss()));
        }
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
        if(BattleTrace.enabled(mob) && found!=null)BattleTrace.note(mob,"追杀",found.getId(),found.getTarget()==mob,found.hasLineOfSight(mob),mob.recoveryActive(),retreating());
        double range=mob.getAttributeValue(Attributes.FOLLOW_RANGE);
        if(found==null && ((mob.tickCount+mob.getId())%10==0 || hunter!=null)){
            for(var enemy:mob.level().getEntitiesOfClass(Mob.class,mob.getBoundingBox().inflate(range),this::targetsMe)){
                found=enemy;break;
            }
        }
        if(found!=null || !mob.recoveryActive() && !mob.eatingBite && !retreating() || formerHunter!=null && formerHunter.level()!=mob.level())formerHunter=null;
        if(found==null && hunter!=null && (mob.recoveryActive() || mob.eatingBite || retreating())){
            formerHunter=hunter;review=0;
            if(BattleTrace.enabled(mob))BattleTrace.event(mob,"追杀解除",hunter.getId(),BattleTrace.id(hunter.getTarget()),mob.getHealth());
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
        if(main!=assigned && (main==mob || assigned==mob))review=0;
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
        if(mob.recoveryActive() && (mob.hasFleeEatFood() || mob.canRegenerate() || mob.hasCastableHeal() || mob.canRescueSelf()))return false;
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
    public boolean front(){return front && !mob.readiness.support() && !kiting() && !profile().caster() && !recovering();}
    public boolean recovering(){return mob.readiness.needsEscape() || mob.fleeEatActive || mob.eatingBite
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
    private void clear(){primary=temporary=waitingFor=selfDefense=recoveryAdd=fastCandidate=null;fastBlock=null;rallyMember=null;rallyScan=0;duty="接敌";trackBoss(null);strategy(null,null,null);front=cleaner=false;size=1;assignedUntil=review=0;}
    void tick(){
        if(!mob.isAlive() || !mob.isEffectiveAi() || mob.getOwnerId()==null){hunter=formerHunter=null;backup=false;clear();return;}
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
                if(mob.tickCount-lostAt>=cn.blockforge.generated.goetysupreme.util.PlayerMobServantGoals.PlayerMobFleeEatGoal.MAX_FLEE_TICKS && !kiting()
                        && !(formerHunter==squadBoss && mob.recoveryActive() && valid(squadBoss) && rallyAnchor()!=mob.getTrueOwner())){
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
        if(mob.tickCount>=assignedUntil || front && recovering() || main!=null && (!main.isAlive() || main.readiness.needsEscape() || main.tactics.retreating())
                || squadBoss instanceof Mob boss && (boss.getTarget()!=lastFocus || !boss.isAlive())) {
            LivingEntity anchor=valid(squadBoss) ? squadBoss : primary;
            PlayerMobSquadTactics.assign(mob,anchor);
        }
        var contact=mob.readiness.contact();
        int radius=mob.readiness.cleanupRadius();
        if(assistRecovery(radius)){
            temporary=recoveryAdd;duty=radius==6?"恢复就近清杂":"恢复主动清杂";
            if(mob.getTarget()!=recoveryAdd)mob.setTarget(recoveryAdd);
            mob.readiness.cleanup(recoveryAdd);
            if(BattleTrace.enabled(mob))BattleTrace.note(mob,"恢复清杂",duty,recoveryAdd.getId(),mob.getHealth());
            return;
        }
        if(recoveryAdd!=null){
            mob.readiness.cleanup(null);
            if(temporary==recoveryAdd)temporary=null;
            if(now==recoveryAdd && valid(primary) && contact==null){mob.setTarget(primary);now=primary;}
            recoveryAdd=null;review=0;
        }
        if(selfDefense!=null && selfDefense!=contact){
            if(temporary==selfDefense)temporary=null;
            if((now==selfDefense || now==null) && valid(primary)){mob.setTarget(primary);now=mob.getTarget();}
            selfDefense=null;review=0;
        }
        if(contact!=null && command==null && !mob.isCommanded() && !mob.isCastingWand() && !mob.eatingBite && !kiting()){
            selfDefense=contact;temporary=contact==primary?null:contact;duty="近身自卫";
            if(now!=contact)mob.setTarget(contact);
            return;
        }
        if(mob.isCastingWand() || mob.isTrappedInHazard() || mob.eatingBite || mob.isUnderPanicEscape() || retreating() || mob.readiness.needsEscape())return;
        if(mob.readiness.support()){duty="恢复中远程支援";return;}
        if(kiting())return;
        boolean standby=reserve(primary);
        if(valid(now) && command==null && !mob.isUnderFocusFire() && (mob.meleeTiming.waiting() || mob.skills.active()
                || mob.isUsingItem() && PlayerMobCombatProfile.ranged(mob.getUseItem())))return;
        // 主人命令与自身自救优先。在同场首领仍追杀残血成员时优先压制首领，不篡改它的仇恨。
        if(!standby && command==null && !mob.isCommanded() && !mob.isStaying() && !mob.isUnderFocusFire() && !endangered(now)
                && squadBoss instanceof Mob boss && valid(boss) && boss.getTarget() instanceof PlayerMobServant ally && ally!=mob
                && ally.isAlive() && ally.recoveryActive() && PlayerMobSquadTactics.sameOwner(mob,ally)
                && boss.hasLineOfSight(ally) && mob.hasLineOfSight(boss) && !profile().caster()){
            duty="压制追兵";primary=boss;temporary=null;if(now!=boss)mob.setTarget(boss);
            if(BattleTrace.enabled(mob))BattleTrace.note(mob,"保护撤离",ally.getId(),boss.getId());return;
        }
        var participant=PlayerMobBattlefield.participant(mob,squadBoss);
        boolean ownerPressing=participant!=null && participant.getLastHurtMob()==squadBoss
                && participant.tickCount-participant.getLastHurtMobTimestamp()<20 && participant.distanceToSqr(squadBoss)<=36;
        boolean pressure=!standby && striker() && !ownerPressing && valid(squadBoss) && canPressure(squadBoss) && (command==null || command==squadBoss);
        if(pressure)primary=squadBoss;
        boolean chain=temporary!=null && !temporary.isAlive() && command==null;
        if(temporary!=null && (!valid(temporary) || mob.distanceToSqr(temporary)>16*16 || !profile().ranged() && unsafe(temporary) && !standby)){
            temporary=null;if(!chain)mob.setTarget(primary);now=mob.getTarget();review=0;
        }
        if(mob.tickCount<review && !(standby && temporary==null && freshOpening(16))){if(temporary!=null && mob.getTarget()!=temporary)mob.setTarget(temporary);return;}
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
        boolean support=(standby || front()) && squadBoss!=null && command==null;
        duty=standby?"外围找位":pressure?"主攻":info.caster()?"施法":info.ranged()?"远程支援":"接敌";
        boolean free=command==null && !info.caster();
        if(!finish && (blocked || clearAdds || pressured || support || free) && (command==null || pressured)) {
            if(!(mob.level() instanceof net.minecraft.server.level.ServerLevel server))return;
            var nearby=PlayerMobBattlefield.around(server,mob,16);
            int busy=0,hidden=0,noPath=0,notThreat=0;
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
                if(standby && victim instanceof PlayerMobServant ally && threat && (ally.isCastingWand() || ally.recoveryActive()
                        || PlayerMobCombatProfile.ranged(ally.getMainHandItem()) || ally.tactics.kiting() && e.isWithinMeleeAttackRange(ally)))peel=true;
                boolean control=free && threat && PlayerMobAttackValue.control(e) && e.hasLineOfSight(victim);
                boolean save=threat && victim instanceof PlayerMobServant ally && ally.recoveryActive();
                if(pressure && !urgent && !direct){
                    if(occupied.occupied(e) || !(victim instanceof PlayerMobServant ally) || !save && !(control && ally.tactics.kiting()))continue;
                    // 能接手的队友已在附近时保留对首领压力；否则当前输出者也能救场。
                    if(nearby.stream().anyMatch(other->other instanceof PlayerMobServant p && p!=mob && p!=ally
                            && p.tactics.fighting(squadBoss) && java.util.Objects.equals(p.tactics.rosterId,rosterId)
                            && !p.tactics.kiting() && !p.tactics.recovering() && !p.isStaying() && !p.isCommanded()
                            && p.tactics.inRangeNow(e)))continue;
                }
                if(e!=temporary && !direct && !peel && !control && !save && !blocked && !clearAdds && !occupied.occupied(primary)
                        && PlayerMobAttackValue.protection(primary)<=PlayerMobAttackValue.protection(e))continue;
                if(!control && !peel && !direct && !standby && victim instanceof PlayerMobServant p && p.tactics.kiting() && !e.isWithinMeleeAttackRange(p))continue;
                if(!peel && !direct && squadBoss!=null && e.distanceToSqr(squadBoss)>16*16)continue;
                if(!direct && !control && !urgent && (!blocked && !clearAdds && !peel && !split && !save || !MobUtil.isOwnedTargetable(mob,e))){notThreat++;continue;}
                if(!direct && e.getTarget()!=mob && e.getTarget()!=mob.getTrueOwner()
                        && !(e.getTarget()!=null && PlayerMobSquadTactics.sameOwner(mob,e.getTarget())) && e.distanceToSqr(primary)>36)continue;
                boolean rescue=threat && victim instanceof PlayerMobServant p && p.recoveryActive();
                if(occupied.occupied(e) && !rescue && !direct && !urgent && !control && !peel && standby
                        && e.getHealth()<=mob.getAttributeValue(Attributes.ATTACK_DAMAGE) && !mob.isWithinMeleeAttackRange(e)){busy++;continue;}
                if(occupied.occupied(e) && !rescue && !direct && (!blocked || ownerThreat) && !standby){busy++;continue;}
                if(!direct && !rescue && !control && !peel && !blocked && !clearAdds && !PlayerMobBattlefield.leader(primary)
                        && mob.distanceToSqr(e)>Math.max(36,mob.distanceToSqr(primary)))continue;
                if(!mob.hasLineOfSight(e) && !standby){hidden++;continue;}
                int tier=rescue || urgent?0:control && victim instanceof PlayerMobServant p && (p.tactics.pursuingBoss()!=null || p.tactics.striker())?1:
                        control?2:direct?3:victim==mob.getTrueOwner() && threat?4:peel?5:6;
                options.add(new Option(e,tier,occupied.overlap(e),PlayerMobAttackValue.protection(e)>0,
                        occupied.coverage(e),e==temporary,mob.distanceToSqr(e)));
            }
            options.sort(java.util.Comparator.comparingInt(Option::priority).thenComparing(o->standby && !o.current()).thenComparingInt(Option::overlap)
                    .thenComparing(Option::protectedNow).thenComparing(java.util.Comparator.comparingInt(Option::coverage).reversed())
                    .thenComparing(o->!o.current()).thenComparingDouble(Option::distance));
            for(var candidate:options){
                var e=candidate.enemy();
                boolean pursuing=standby && e==temporary && mob.getNavigation() instanceof PlayerMobHazards route && route.followingIntercept(e);
                if(pursuing || info.ranged() && mob.distanceToSqr(e)<=16*16 || reachable(e) || standby && (unsafe(e)
                        ? mob.getNavigation() instanceof PlayerMobHazards nav && nav.canIntercept(e)
                        : !mob.hasLineOfSight(e) && safeIntercept(e))){
                    choice=e;duty=candidate.priority()<=1 || candidate.priority()==4 || candidate.priority()==5?"护卫拦截":occupied.occupied(e)?"协助清兵":"独立清兵";break;
                }
                noPath++;
                if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未选杂兵",e.getId(),unsafe(e)?"危险区":!mob.hasLineOfSight(e)?"无视线且不能拦截":"路径不可达");
            }
            if(BattleTrace.enabled(mob))BattleTrace.note(mob,"候选筛选",options.size(),busy,hidden,noPath,notThreat,BattleTrace.id(choice),duty);
        }
        temporary=choice;
        LivingEntity wanted=choice==null?primary:choice;
        if(mob.getTarget()!=wanted)mob.setTarget(wanted);
    }
    private boolean safeIntercept(Mob e){
        if(e.getTarget()==null || e.getTarget()!=mob.getTrueOwner() && !PlayerMobSquadTactics.sameOwner(mob,e.getTarget()))return false;
        var path=mob.getNavigation().createPath(e,0);
        return path!=null && path.canReach() && !path.isDone();
    }
}
