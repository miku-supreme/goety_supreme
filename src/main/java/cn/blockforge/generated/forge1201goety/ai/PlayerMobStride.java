package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.entity.BattleTrace;
import cn.blockforge.generated.goetysupreme.entity.*;
import cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.ForgeMod;

/** 只读导航意图；不写目标、不改变路线。 */
final class PlayerMobStride {
    private int nextHop,airborneUntil;
    private int left,requested=-1,series,mode,requestedMode;
    private Vec3 heading=Vec3.ZERO,requestedDir=Vec3.ZERO;
    private Entity objective,requestedTarget;
    private boolean landed;
    private int flightUntil,launchTick;
    private Entity flightTarget;
    private Vec3 flightHeading=Vec3.ZERO;
    boolean airControl(PlayerMobServant mob){
        if(flightTarget==null || mob.tickCount==launchTick)return false;
        if(mob.onGround() || mob.tickCount>flightUntil || !mob.isSprinting() || !mob.canRunJump() || mob.isUsingItem()
                || mob.isInWater() || mob.isInLava() || mob.onClimbable() || mob.horizontalCollision || mob.skills.active()
                || mob.pearlFlying() || mob.tactics.retreating() || mob.tactics.onCircuit() || mob.isUnderPanicEscape()
                || mob.isCommanded() || mob.isLeashed() || mob.hurtTime>0 || mob.projectileDangerUntil>=mob.tickCount
                || mob.getNavigation() instanceof PlayerMobHazards nav && (nav.trapped() || nav.escapingFire())
                || !flightTarget.isAlive() || (mob.getTarget()==null?mob.getTrueOwner():mob.getTarget())!=flightTarget
                || mob.getTarget()!=null && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,flightTarget)<=mob.meleeAttackReachSqr()
                || mob.getTarget()==null && mob.distanceToSqr(flightTarget)<=4 || mob.getNavigation().isDone()){
            flightTarget=null;return false;
        }
        return true;
    }
    Vec3 steer(PlayerMobServant mob,Vec3 input){
        double yaw=mob.getYRot()*net.minecraft.util.Mth.DEG_TO_RAD;
        Vec3 localInput=input.multiply(1,0,1).normalize();
        if(localInput.lengthSqr()==0)return input;
        Vec3 dir=localInput.yRot((float)-yaw);
        var path=mob.getNavigation().getPath();
        if(path==null || path.isDone())return input;
        // 空中越过短节点时看后续同向点；真正转弯、终点或撞墙时不强推。
        if(dir.dot(flightHeading)>=.5)return new Vec3(localInput.x*.98F,input.y,localInput.z*.98F);
        int nextIndex=path.getNextNodeIndex()+1;
        if(nextIndex<path.getNodeCount()){
            Vec3 next=path.getEntityPosAtNode(mob,nextIndex).subtract(mob.position()).multiply(1,0,1).normalize();
            if(next.dot(flightHeading)>=.5)dir=next;
        }
        if(dir.dot(flightHeading)<.5){flightTarget=null;return input;}
        Vec3 local=dir.yRot((float)yaw).normalize().scale(.98F);
        return new Vec3(local.x,input.y,local.z);
    }
    private void interrupt(PlayerMobServant mob){
        if(left>0)if(BattleTrace.enabled(mob))BattleTrace.event(mob,"连跳中断",series,left,mode,mob.horizontalCollision,mob.isSprinting(),mob.isUsingItem(),BattleTrace.caller());
        if(left>0)nextHop=mob.tickCount+(mode==1?40:PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL);
        left=0;mode=0;objective=requestedTarget=null;heading=Vec3.ZERO;
    }
    void update(PlayerMobServant mob){
        if(requested!=mob.tickCount){requested=-1;requestedTarget=null;}
        if(left==0)return;
        if(objective==null || !mob.canRunJump() || !mob.isSprinting() || mob.tactics.retreating() || mob.tactics.onCircuit()
                || mob.skills.active() || mob.isInWater() || mob.horizontalCollision || mob.onClimbable() || mob.isInLava()
                || (mode==1?mob.getTrueOwner()!=objective || !mob.catchingOwner():mob.getTarget()!=objective || !objective.isAlive()
                || PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,objective)<=mob.meleeAttackReachSqr())){interrupt(mob);return;}
        if(mob.onGround()){
            if(landed && mob.tickCount>=airborneUntil+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL){interrupt(mob);return;}
            if(landed)return;
            landed=true;airborneUntil=mob.tickCount;
        }
    }
    void launched(PlayerMobServant mob){
        if(requested!=mob.tickCount || requestedMode==0 || !mob.isSprinting()){interrupt(mob);return;}
        requested=-1;landed=false;
        flightTarget=requestedTarget;flightHeading=requestedDir;flightUntil=airborneUntil;launchTick=mob.tickCount;
        if(left==0){
            // 独立交替三、四跳；错开不同成员，避免额外消耗战斗随机序列。
            left=3+((mob.getId()+series++)&1);mode=requestedMode;objective=requestedTarget;
        }
        heading=requestedDir;
        if(BattleTrace.enabled(mob))BattleTrace.event(mob,"连跳",series,mode,left-1,airborneUntil);
        if(--left==0){nextHop=airborneUntil+(mode==1?40:PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL);objective=null;}
        else nextHop=mob.tickCount;
    }
    private boolean lowShot;
    void avoidLow(){lowShot=true;}
    boolean consideringJump(){return lowShot;}
    boolean approved(PlayerMobServant p){return requested==p.tickCount;}
    static int flight(double dy,double g,double rise){
        if(g<=0 || dy<=0)return 0;
        double h=0;
        for(int t=1;t<=20;t++){
            h+=dy;if(dy<0 && h<=rise)return t;
            dy=(dy-g)*.98F;
        }
        return 0;
    }
    void step(PlayerMobServant mob,PlayerMobHazards nav,Vec3 forward){
        boolean dodge=lowShot;lowShot=false;
        if(!dodge && mob.projectileDangerUntil>=mob.tickCount){interrupt(mob);return;}
        if(mob.skills.active() || !mob.canRunJump() || mob.isInWater() || mob.onClimbable() || mob.isNoGravity() || mob.isInLava()
                || nav.trapped() || nav.escapingFire() || mob.pearlFlying() || mob.isUnderPanicEscape()){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",61);return;}
        Vec3 dir=forward.multiply(1,0,1).normalize();
        if(dir.lengthSqr()==0){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",63);return;}
        if((mob.tactics.onCircuit() || mob.fleeEatActive && mob.dangerLevel()==0) && !dodge)passBy(mob,dir);
        if(!mob.onGround() || mob.tickCount<airborneUntil || mob.isUsingItem() && (!mob.isUsingShield() || !mob.isSprinting()
                || mob.getTarget()!=null && mob.braceForHit(mob.getTarget()))){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",66);return;}
        var path=nav.getPath();
        if(!dodge && (path==null || path.isDone())){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",68);return;}
        double g=mob.getAttributeValue(ForgeMod.ENTITY_GRAVITY.get());
        double launch=mob.stridePower();
        double speed=mob.getDeltaMovement().horizontalDistance();
        if(dodge)speed=Math.max(speed,mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
        if(speed<=0 || g<=0 || launch<=0){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",73);return;}
        boolean follow=mob.catchingOwner();
        boolean chase=mob.isSprinting() || mob.tactics.onCircuit() || mob.tactics.retreating();
        if(left>0 && heading.dot(dir)<.5){
            if(objective!=null && objective.position().subtract(mob.position()).dot(heading)<=0)interrupt(mob);
            if(!dodge){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",76);return;}
        }
        double rise=0,edge=Double.POSITIVE_INFINITY;
        if(path!=null && !path.isDone()){
            for(int i=path.getNextNodeIndex();i<path.getNodeCount();i++){
                Vec3 delta=path.getEntityPosAtNode(mob,i).subtract(mob.position());
                if(delta.horizontalDistance()>speed*20)break;
                if(delta.y>mob.maxUpStep()){
                    if(delta.y>1 || delta.dot(dir)<=0){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",83);return;}
                    edge=delta.dot(dir)-.5-mob.getBbWidth()/2;rise=delta.y;break;
                }
                if(delta.y<0){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",86);return;}
            }
        }
        int ticks=flight(launch,g,rise);
        if(ticks==0){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",90);return;}
        if(rise>0){
            double h=0,v=launch;int up=0;
            while(h<rise && v>0){h+=v;v=(v-g)*.98F;up++;}
            if(h<rise || edge>speed*(up+1)){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",94);return;}
        }else if(!dodge){
            var hunter=mob.tactics.pursuingBoss();
            if(hunter!=null && mob.recoveryActive() && hunter.hasLineOfSight(mob)){
                interrupt(mob);if(BattleTrace.enabled(mob))BattleTrace.note(mob,"撤离禁跳",hunter.getId(),"低血暴露，保留地面变向");return;
            }
            if(mob.tickCount<nextHop || !chase && !follow || mob.recoveryActive() && !mob.tactics.retreating()){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",96);return;}
            if(follow && left==0 && mob.distanceToSqr(mob.getTrueOwner())<=PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS*PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",97);return;}
            Vec3 dest=path.getEndNode()==null?mob.position():Vec3.atBottomCenterOf(path.getEndNode().asBlockPos());
            if(dest.subtract(mob.position()).dot(dir)<=0 && !mob.tactics.onCircuit()){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",99);return;}
            if(mob.getTarget()!=null && !mob.tactics.retreating() && !mob.tactics.onCircuit()
                    && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,mob.getTarget())<=mob.meleeAttackReachSqr()){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",101);return;}
        }
        if(mob.getDeltaMovement().multiply(1,0,1).normalize().dot(dir)<.5 && !dodge){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",103);return;}
        // 原版 jumpFromGround 只按身体朝向加一次水平冲量；这里仅预测，不写入速度。
        Vec3 facing=Vec3.directionFromRotation(0,mob.getYRot());
        if(!dodge && facing.dot(dir)<.5){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",106);return;}
        Vec3 planar=mob.getDeltaMovement().multiply(1,0,1);
        float friction=mob.strideFriction();
        if(!(friction>0)){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",109);return;}
        double input=Math.min(1,mob.getSpeed()*.98F);
        double impulse=mob.getSpeed()*.21600002F/(friction*friction*friction)*input;
        // 起步时方向可以已对准但还没有助跑速度。台阶贴墙时交给原版自动跨步。
        if(!dodge && (mob.horizontalCollision || left==0 && planar.dot(dir)<impulse*friction*.91F)){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",113);return;}
        if(follow || chase)planar=planar.add(facing.scale(.2F));
        boolean urgent=mob.tactics.onCircuit() || mob.tactics.retreating();
        boolean powered=!urgent && !dodge && rise==0 && (follow || mob.getTarget()!=null) && mob.isSprinting()
                && !mob.isCommanded() && !mob.isLeashed() && mob.hurtTime==0;
        Vec3 travel=Vec3.ZERO,prior=Vec3.ZERO;
        double h=0,v=launch;
        for(int t=1;t<=ticks;t++){
            h+=v;v=(v-g)*.98F;
            planar=planar.add(dir.scale(t==1?impulse:powered?PlayerMobStrafeMoveControl.SPRINT_AIR*.98F:.02F*input));
            travel=travel.add(planar);
            planar=planar.scale(t==1?friction*.91F:.91F);
            Vec3 delta=travel.add(0,Math.max(t==ticks?rise:0,h),0);
            if(mob.getMoveControl() instanceof PlayerMobStrafeMoveControl control && control.jumpIntersects(t,prior,delta)){interrupt(mob);return;}
            prior=delta;
            var box=mob.getBoundingBox().move(delta);
            if(!mob.level().hasChunkAt(BlockPos.containing(box.getCenter())) || !mob.level().noCollision(mob,box) || nav.unsafe(box)){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",124);return;}
        }
        Vec3 end=mob.position().add(travel).add(0,rise,0);
        if(!dodge && rise>0 && travel.dot(dir)<=edge+mob.getBbWidth()/2){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",127);return;}
        if(!dodge && rise==0 && !mob.tactics.onCircuit() && path.getEndNode()!=null
                && Vec3.atBottomCenterOf(path.getEndNode().asBlockPos()).subtract(end).dot(dir)<0){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",129);return;}
        if(follow && end.distanceToSqr(mob.getTrueOwner().position())<4){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",130);return;}
        BlockPos pos=BlockPos.containing(end);
        if(!mob.level().loadedAndEntityCanStandOn(pos.below(),mob) || !mob.isWithinRestriction(pos)
                || !mob.level().getWorldBorder().isWithinBounds(pos) || nav.crosses(travel)
                || ServantTeleportHelper.isDangerousLanding(mob.level(),mob,end.x,end.y,end.z)){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"未跳分支行",134);return;}
        if(mob.isUsingShield())mob.stopShieldGuard();
        if(follow || chase)mob.setCombatChaseSprint(true);
        requestedMode=!powered?0:follow?1:2;
        requestedTarget=follow?mob.getTrueOwner():mob.getTarget();requestedDir=dir;requested=mob.tickCount;
        mob.getJumpControl().jump();airborneUntil=mob.tickCount+ticks;
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"跑跳请求",follow,chase,dodge,ticks,end.toString(),mob.isSprinting());
        if(urgent)nextHop=airborneUntil;
    }
    private void passBy(PlayerMobServant mob,Vec3 dir){
        if(mob.readiness.contact()!=null)return;
        if(mob.recoveryActive() && (!mob.fleeEatActive || mob.tactics.pursuingBoss()!=null) || mob.swinging || mob.dangerLevel()>=2 || !PlayerMobServant.isMeleeWeapon(mob.getMainHandItem()))return;
        long now=mob.level().getGameTime();
        if(mob.meleeTiming.remaining(now,MeleeTiming.interval(mob.getAttributeValue(Attributes.ATTACK_SPEED)))>0)return;
        double reach=mob.meleeAttackReachSqr();Mob best=null;
        for(Mob e:mob.level().getEntitiesOfClass(Mob.class,mob.getBoundingBox().inflate(Math.sqrt(reach)))){
            if(e==mob || PlayerMobBattlefield.leader(e) || !mob.isValidCombatTargetForGoal(e) || !mob.canAttack(e)
                    || !(e instanceof net.minecraft.world.entity.monster.Enemy || mob.isHostileTowardServant(e))
                    || e.position().subtract(mob.position()).dot(dir)<0 || PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,e)>reach
                    || PlayerMobAttackValue.meleeWait(mob,e)>0 || !mob.hasLineOfSight(e))continue;
            if(best==null || e.getHealth()<best.getHealth())best=e;
        }
        if(best==null)return;
        passingStrike(mob,best,now);
    }
    void defendWhileMoving(PlayerMobServant mob){
        var foe=mob.readiness.contact();
        if(foe==null || !foe.isAlive() || mob.isUsingItem() && !mob.canStrikeWhileGuarding() || mob.swinging || mob.isCastingWand() || mob.skills.active() || mob.eatingBite
                || mob.isPassenger() || mob.pearlFlying() || mob.meleeTiming.waiting() || !mob.onGround() || mob.projectileDangerUntil>=mob.tickCount
                || !(mob.tactics.retreating() || mob.tactics.onCircuit()) || !PlayerMobServant.isMeleeWeapon(mob.getMainHandItem())
                || cn.blockforge.generated.goetysupreme.compat.BetterMobCombatCompat.isLoaded()
                || PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,foe)>mob.meleeAttackReachSqr() || PlayerMobAttackValue.meleeWait(mob,foe)>0
                || !mob.isValidCombatTargetForGoal(foe) || !mob.canAttack(foe) || !PlayerMobMeleeAttackGoal.visible(mob,foe))return;
        long now=mob.level().getGameTime();
        if(mob.meleeTiming.remaining(now,MeleeTiming.interval(mob.getAttributeValue(Attributes.ATTACK_SPEED)))>0)return;
        if(BattleTrace.enabled(mob))BattleTrace.event(mob,"撤离自卫",foe.getId(),mob.getHealth());
        passingStrike(mob,foe,now);
    }
    private void passingStrike(PlayerMobServant mob,net.minecraft.world.entity.LivingEntity best,long now){
        boolean sprint=mob.isSprinting(),falling=mob.fallDistance>0 && !mob.onGround();
        if(falling)mob.setCombatChaseSprint(false);
        try{mob.meleeTiming.swing(now,falling);mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);mob.strikeReachablePart(best);}
        finally{if(sprint)mob.setCombatChaseSprint(true);}
    }
}
