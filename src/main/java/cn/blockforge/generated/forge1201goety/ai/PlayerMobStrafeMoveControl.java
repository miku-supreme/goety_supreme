package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.entity.BattleTrace;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobStrafeMoveControl;

public final class PlayerMobStrafeMoveControl extends MoveControl {
    private final PlayerMobCombatMovement combat = new PlayerMobCombatMovement();
    private boolean peripheral;
    private int vanillaJumpTick=-1;
    public boolean vetoVanillaJump(){
        var p=(cn.blockforge.generated.goetysupreme.entity.PlayerMobServant)mob;
        if(vanillaJumpTick!=p.tickCount || p.projectileDangerUntil<p.tickCount || stride.approved(p) || p.isInWater() || p.isInLava()
                || !(p.getNavigation() instanceof PlayerMobHazards nav) || nav.trapped() || nav.escapingFire())return false;
        operation=Operation.WAIT;nav.trace("弹道预警暂缓自动跨阶");
        if(BattleTrace.enabled(p))BattleTrace.event(p,"暂缓自动跨阶",wantedX,wantedY,wantedZ);
        return true;
    }
    private int missingMovement;
    void perimeter() { peripheral=true; }
    private net.minecraft.world.phys.Vec3 exit;
    void fireEscape(net.minecraft.world.phys.Vec3 direction) { exit=direction; }
    private net.minecraft.world.phys.Vec3 casterRetreat;
    void retreatFromCast(net.minecraft.world.phys.Vec3 dir){casterRetreat=dir;}

    public PlayerMobStrafeMoveControl(Mob mob) {
        super(mob);
    }

    @Override
    public void tick() {
        var servant=(cn.blockforge.generated.goetysupreme.entity.PlayerMobServant)mob;
        stride.update(servant);
        boolean escaping=exit!=null;
        if (servant.isStaying() && !escaping && !servant.isTrappedInHazard()
                && !servant.isInWater() && !servant.isInWall()) {
            peripheral=false;
            casterRetreat=null;
            operation=Operation.WAIT;
            servant.setXxa(0);
            servant.setZza(0);
            servant.getNavigation().stop();
            return;
        }
        if(!escaping && !servant.onGround() && (servant.tactics.retreating() || servant.tactics.onCircuit() || servant.recoveryActive() || servant.eatingBite && servant.tactics.pursuingBoss()!=null)
                && servant.getNavigation() instanceof PlayerMobHazards nav && !nav.escapingFire() && !servant.pearlFlying() && !servant.isStaying() && !servant.skills.active()){
            var evade=combat.dodge.movement(servant,nav);
            boolean landing=evade.lengthSqr()==0;
            if(landing)evade=combat.dodge.saferLanding(servant,nav);
            if(evade.lengthSqr()>0){
                var local=evade.yRot(servant.getYRot()*net.minecraft.util.Mth.DEG_TO_RAD);
                servant.setXxa((float)local.x);servant.setZza((float)local.z);peripheral=false;casterRetreat=null;
                if(operation!=Operation.JUMPING)operation=Operation.WAIT;
                nav.trace(landing?"击飞择高落地":"腾空弹道转向");return;
            }
            if(nav.isDone() && operation==Operation.WAIT){
                var carry=nav.circuitAir(servant.getAttributeValue(Attributes.MOVEMENT_SPEED)*(servant.eatingBite?1.0D:1.25D));
                if(carry.lengthSqr()>0){
                    var local=carry.yRot(servant.getYRot()*net.minecraft.util.Mth.DEG_TO_RAD);
                    servant.setXxa((float)local.x);servant.setZza((float)local.z);peripheral=false;casterRetreat=null;
                    if(BattleTrace.enabled(servant))BattleTrace.note(servant,"最终移动","牵制空中续行",servant.xxa,servant.zza,servant.isSprinting(),0);
                    return;
                }
            }
        }
        if(!escaping && servant.onGround() && servant.tactics.retreating() && servant.recoveryActive() && operation==Operation.WAIT
                && servant.getNavigation() instanceof PlayerMobHazards nav && nav.isDone()){
            var hunter=servant.tactics.pursuingBoss();
            if(hunter!=null && hunter.hasLineOfSight(servant))nav.escapeStep(servant,hunter,servant.eatingBite?1.0D:1.2D);
        }
        tickMovement();
        if(!escaping && servant.readiness.contact()!=null && !servant.isTrappedInHazard())stride.defendWhileMoving(servant);
        if(!escaping)servant.alignCombatInput();
        if(BattleTrace.enabled(servant)){
            boolean empty=servant.xxa==0 && servant.zza==0 && servant.onGround() && servant.getNavigation().isDone() && servant.tactics.retreating();
            missingMovement=empty?missingMovement+1:0;
            BattleTrace.note(servant,"最终移动",escaping?"脱险":servant.tactics.retreating()?"撤离":servant.tactics.onCircuit()?"牵制":servant.getNavigation().isDone()?"局部输入":"寻路",servant.xxa,servant.zza,servant.isSprinting(),missingMovement);
        }
    }

    public void launched(){stride.launched((cn.blockforge.generated.goetysupreme.entity.PlayerMobServant)mob);}
    // 1.20.1 Player.getFlyingSpeed 非飞行疾跑分支；只对确认起跳的普通跑跳使用。
    public static final float SPRINT_AIR=.025999999F;
    public net.minecraft.world.phys.Vec3 airInput(net.minecraft.world.phys.Vec3 input){
        var p=(cn.blockforge.generated.goetysupreme.entity.PlayerMobServant)mob;
        return stride.airControl(p)?stride.steer(p,input):input;
    }
    public boolean jumpIntersects(int tick,net.minecraft.world.phys.Vec3 from,net.minecraft.world.phys.Vec3 to){
        return combat.dodge.jumpIntersects((cn.blockforge.generated.goetysupreme.entity.PlayerMobServant)mob,tick,from,to);
    }
    public void forecastBeforeJump(){
        if(mob.onGround() && mob.getNavigation() instanceof PlayerMobHazards nav && !nav.escapingFire())
            combat.dodge.movement((cn.blockforge.generated.goetysupreme.entity.PlayerMobServant)mob,nav);
    }
    private void tickMovement(){
        var retreat=casterRetreat;casterRetreat=null;
        boolean outside=peripheral;
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"移动控制",operation.name(),speedModifier,strafeForwards,strafeRight,String.valueOf(exit));
        peripheral=false;
        if (exit != null) {
            var next=mob.position().add(exit);
            if(exit.y>mob.maxUpStep() && mob.onGround())mob.getJumpControl().jump();
            exit=null;
            mob.getLookControl().setLookAt(next.x,mob.getEyeY(),next.z,30,30);
            mob.setXxa(0);
            setWantedPosition(next.x,next.y,next.z,cn.blockforge.generated.goetysupreme.entity.PlayerMobServant.HAZARD_RUN_SPEED);
            super.tick();
            return;
        }
        if (mob instanceof cn.blockforge.generated.goetysupreme.entity.PlayerMobServant servant
                && mob.getNavigation() instanceof PlayerMobHazards hazards && operation != Operation.JUMPING) {
            if(servant.catchingOwner())servant.setCombatChaseSprint(true);
            var direction = combat.choose(servant, hazards, outside);
            if(retreat!=null && direction.lengthSqr()==0 && !hazards.escapingFire() && !hazards.trapped()){
                var local=retreat.yRot(mob.getYRot()*net.minecraft.util.Mth.DEG_TO_RAD);
                strafe((float)local.z,(float)local.x);
                speedModifier=1.0D;
                strafeRight*=mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
                strafeForwards*=mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
            }
            // 贴身撤离时面向威胁倒退，而不是背向敌人举盾。越阶或有障碍时仍由导航接管。
            if(direction.lengthSqr()==0 && servant.tactics.retreating() && servant.isUsingShield() && servant.closePursuit(servant.getTarget())
                    && mob.onGround() && operation==Operation.MOVE_TO && Math.abs(wantedY-mob.getY())<=mob.maxUpStep()){
                var back=new net.minecraft.world.phys.Vec3(wantedX-mob.getX(),0,wantedZ-mob.getZ()).normalize();
                if(back.dot(mob.position().subtract(servant.getTarget().position()))>0 && hazards.safeStep(back.scale(mob.getBbWidth()+mob.getDeltaMovement().horizontalDistance()))){
                    servant.lookAt(servant.getTarget(),30,30);
                    mob.getLookControl().setLookAt(servant.getTarget(),30,30);
                    direction=back;
                }
            }
            if(servant.onGround() && !servant.isStaying() && !servant.isCommanded() && !servant.isCastingWand() && !servant.skills.active()){
                var intended=direction;
                if(intended.lengthSqr()==0 && operation==Operation.MOVE_TO)intended=new net.minecraft.world.phys.Vec3(wantedX-mob.getX(),0,wantedZ-mob.getZ());
                if(intended.lengthSqr()==0 && operation==Operation.STRAFE)intended=new net.minecraft.world.phys.Vec3(strafeRight,0,strafeForwards).yRot(-mob.getYRot()*net.minecraft.util.Mth.DEG_TO_RAD);
                var keep=combat.dodge.guardReturn(servant,hazards,intended);
                if(keep.lengthSqr()>0)direction=keep;
            }
            if(stride.consideringJump() && direction.lengthSqr()>0)stride.step(servant,hazards,direction);
            else if(direction.lengthSqr()==0 && operation==Operation.MOVE_TO)
                stride.step(servant,hazards,new net.minecraft.world.phys.Vec3(wantedX-mob.getX(),0,wantedZ-mob.getZ()));
            if (direction.lengthSqr() > 0) {
                var local = direction.yRot(mob.getYRot()*net.minecraft.util.Mth.DEG_TO_RAD);
                strafe((float)local.z,(float)local.x);
                speedModifier=servant.isUsingItem() || servant.isCastingWand() || servant.isShiftKeyDown()
                        ? Math.min(speedModifier,cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig.SHIELD_APPROACH_SPEED.get()) : 1.0D;
                if(!servant.tactics.retreating() && !servant.tactics.onCircuit() && !servant.eatingBite){
                    strafeRight*=mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
                    strafeForwards*=mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
                }
            }
        }
        if (operation == Operation.MOVE_TO && mob.getNavigation() instanceof PlayerMobHazards hazards) {
            var delta = new net.minecraft.world.phys.Vec3(wantedX - mob.getX(), wantedY - mob.getY(), wantedZ - mob.getZ());
            double lookAhead = mob.getBbWidth() + mob.getDeltaMovement().horizontalDistance()
                    + speedModifier * mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
            if (hazards.crosses(delta.normalize().scale(Math.min(delta.length(), lookAhead)))) {
                hazards.obstructed();
                hazards.trace("拦截直行");
                operation = Operation.WAIT;
                mob.setZza(0);
                mob.setXxa(0);
                mob.setSpeed(0);
                return;
            }
        }
        if (this.operation != MoveControl.Operation.STRAFE) {
            mob.setXxa(0);
            boolean walking=operation==Operation.MOVE_TO;
            super.tick();
            if(walking && operation==Operation.JUMPING)vanillaJumpTick=mob.tickCount;
            return;
        }
        float speed = (float) this.speedModifier
                * (float) this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
        this.mob.setSpeed(speed);
        if (mob.getNavigation() instanceof PlayerMobHazards hazards) {
            var step = new net.minecraft.world.phys.Vec3(strafeRight, 0, strafeForwards)
                    .yRot(-mob.getYRot() * net.minecraft.util.Mth.DEG_TO_RAD).normalize()
                    .scale(speed + mob.getBbWidth() + mob.getDeltaMovement().horizontalDistance());
            if(mob.horizontalCollision && mob.onGround() && step.lengthSqr()>0 && !hazards.safeStep(step)
                    && cn.blockforge.generated.goetysupreme.entity.PlayerMobCombatProfile.ranged(mob.getMainHandItem())){
                var side=new net.minecraft.world.phys.Vec3(-step.z,0,step.x);
                var escape=hazards.safeStep(side)?side:hazards.safeStep(side.reverse())?side.reverse():hazards.safeStep(step.reverse())?step.reverse():net.minecraft.world.phys.Vec3.ZERO;
                var local=escape.normalize().yRot(mob.getYRot()*net.minecraft.util.Mth.DEG_TO_RAD).scale(Math.hypot(strafeRight,strafeForwards));
                strafeRight=(float)local.x;strafeForwards=(float)local.z;step=escape;
            }
            if (hazards.crosses(step)) {
                hazards.trace("拦截横移");
                strafeRight = strafeForwards = 0;
            }
        }
        this.mob.setZza(this.strafeForwards);
        this.mob.setXxa(this.strafeRight);
        this.operation = MoveControl.Operation.WAIT;
    }
    final PlayerMobStride stride=new PlayerMobStride();
}
