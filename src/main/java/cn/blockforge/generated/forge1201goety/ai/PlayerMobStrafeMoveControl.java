package cn.blockforge.generated.goetysupreme.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobStrafeMoveControl;

public final class PlayerMobStrafeMoveControl extends MoveControl {
    private final PlayerMobCombatMovement combat = new PlayerMobCombatMovement();
    private boolean peripheral;
    void perimeter() { peripheral=true; }
    private net.minecraft.world.phys.Vec3 exit;
    void fireEscape(net.minecraft.world.phys.Vec3 direction) { exit=direction; }

    public PlayerMobStrafeMoveControl(Mob mob) {
        super(mob);
    }

    @Override
    public void tick() {
        boolean outside=peripheral;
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
            if(stride.consideringJump() && direction.lengthSqr()>0)stride.step(servant,hazards,direction);
            else if(direction.lengthSqr()==0 && operation==Operation.MOVE_TO)
                stride.step(servant,hazards,new net.minecraft.world.phys.Vec3(wantedX-mob.getX(),0,wantedZ-mob.getZ()));
            if (direction.lengthSqr() > 0) {
                var local = direction.yRot(mob.getYRot()*net.minecraft.util.Mth.DEG_TO_RAD);
                strafe((float)local.z,(float)local.x);
                speedModifier=servant.isUsingItem() || servant.isCastingWand() || servant.isShiftKeyDown()
                        ? Math.min(speedModifier,cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig.SHIELD_APPROACH_SPEED.get()) : 1.0D;
                strafeRight*=mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
                strafeForwards*=mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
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
            super.tick();
            return;
        }
        float speed = (float) this.speedModifier
                * (float) this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
        this.mob.setSpeed(speed);
        if (mob.getNavigation() instanceof PlayerMobHazards hazards) {
            var step = new net.minecraft.world.phys.Vec3(strafeRight, 0, strafeForwards)
                    .yRot(-mob.getYRot() * net.minecraft.util.Mth.DEG_TO_RAD).normalize()
                    .scale(speed + mob.getBbWidth() + mob.getDeltaMovement().horizontalDistance());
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
