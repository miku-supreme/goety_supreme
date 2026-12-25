package cn.blockforge.generated.goetysupreme.ai;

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
    private boolean lowShot;
    void avoidLow(){lowShot=true;}
    boolean consideringJump(){return lowShot;}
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
        if(mob.skills.active() || !mob.canRunJump() || mob.isInWater() || mob.onClimbable() || mob.isNoGravity() || mob.isInLava()
                || nav.trapped() || nav.escapingFire() || mob.pearlFlying() || mob.isUnderPanicEscape())return;
        Vec3 dir=forward.multiply(1,0,1).normalize();
        if(dir.lengthSqr()==0)return;
        if((mob.tactics.onCircuit() || mob.fleeEatActive && mob.dangerLevel()==0) && !dodge)passBy(mob,dir);
        if(!mob.onGround() || mob.tickCount<airborneUntil || mob.isUsingItem() && (!mob.isUsingShield() || !mob.isSprinting()
                || mob.getTarget()!=null && mob.braceForHit(mob.getTarget())))return;
        var path=nav.getPath();
        if(!dodge && (path==null || path.isDone()))return;
        double g=mob.getAttributeValue(ForgeMod.ENTITY_GRAVITY.get());
        double launch=mob.stridePower();
        double speed=Math.max(mob.getDeltaMovement().horizontalDistance(),mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
        if(speed<=0 || g<=0 || launch<=0)return;
        boolean follow=mob.catchingOwner();
        boolean chase=mob.isSprinting() || mob.tactics.onCircuit() || mob.tactics.retreating();
        double rise=0,edge=Double.POSITIVE_INFINITY;
        if(path!=null && !path.isDone()){
            for(int i=path.getNextNodeIndex();i<path.getNodeCount();i++){
                Vec3 delta=path.getEntityPosAtNode(mob,i).subtract(mob.position());
                if(delta.horizontalDistance()>speed*20)break;
                if(delta.y>mob.maxUpStep()){
                    if(delta.y>1 || delta.dot(dir)<=0)return;
                    edge=delta.dot(dir)-.5-mob.getBbWidth()/2;rise=delta.y;break;
                }
                if(delta.y<0)return;
            }
        }
        int ticks=flight(launch,g,rise);
        if(ticks==0)return;
        if(rise>0){
            double h=0,v=launch;int up=0;
            while(h<rise && v>0){h+=v;v=(v-g)*.98F;up++;}
            if(h<rise || edge>speed*(up+1))return;
        }else if(!dodge){
            if(mob.tickCount<nextHop || !chase && !follow || mob.recoveryActive() && !mob.tactics.retreating())return;
            if(follow && mob.distanceToSqr(mob.getTrueOwner())<=PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS*PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS)return;
            Vec3 dest=path.getEndNode()==null?mob.position():Vec3.atBottomCenterOf(path.getEndNode().asBlockPos());
            if(dest.subtract(mob.position()).dot(dir)<speed*ticks && !mob.tactics.onCircuit())return;
            if(mob.getTarget()!=null && !mob.tactics.retreating() && !mob.tactics.onCircuit()
                    && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,mob.getTarget())<=mob.meleeAttackReachSqr())return;
        }
        if(mob.getDeltaMovement().multiply(1,0,1).normalize().dot(dir)<.5 && !dodge)return;
        // 原版 jumpFromGround 只按身体朝向加一次水平冲量；这里仅预测，不写入速度。
        Vec3 facing=Vec3.directionFromRotation(0,mob.getYRot());
        if(!dodge && facing.dot(dir)<.5)return;
        Vec3 planar=mob.getDeltaMovement().multiply(1,0,1);
        if(follow || chase)planar=planar.add(facing.scale(.2F));
        Vec3 travel=Vec3.ZERO;
        double h=0,v=launch;
        for(int t=1;t<=ticks;t++){
            h+=v;v=(v-g)*.98F;
            travel=travel.add(planar);
            planar=planar.scale(.91F).add(dir.scale(.02F));
            Vec3 delta=travel.add(0,Math.max(t==ticks?rise:0,h),0);
            var box=mob.getBoundingBox().move(delta);
            if(!mob.level().hasChunkAt(BlockPos.containing(box.getCenter())) || !mob.level().noCollision(mob,box) || nav.unsafe(box))return;
        }
        Vec3 end=mob.position().add(travel).add(0,rise,0);
        BlockPos pos=BlockPos.containing(end);
        if(!mob.level().loadedAndEntityCanStandOn(pos.below(),mob) || !mob.isWithinRestriction(pos)
                || !mob.level().getWorldBorder().isWithinBounds(pos) || nav.crosses(travel)
                || ServantTeleportHelper.isDangerousLanding(mob.level(),mob,end.x,end.y,end.z))return;
        if(mob.isUsingShield())mob.stopShieldGuard();
        if(follow || chase)mob.setCombatChaseSprint(true);
        mob.getJumpControl().jump();airborneUntil=mob.tickCount+ticks;
        // 以实际腾空时长及已有重新寻路周期节流；跟随不做每刻概率判定。
        nextHop=airborneUntil+(mob.tactics.onCircuit() || mob.tactics.retreating()?0:follow?40:PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL);
    }
    private void passBy(PlayerMobServant mob,Vec3 dir){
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
        boolean sprint=mob.isSprinting(),falling=mob.fallDistance>0 && !mob.onGround();
        if(falling)mob.setCombatChaseSprint(false);
        try{mob.meleeTiming.swing(now,falling);mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);mob.strikeReachablePart(best);}
        finally{if(sprint)mob.setCombatChaseSprint(true);}
    }
}
