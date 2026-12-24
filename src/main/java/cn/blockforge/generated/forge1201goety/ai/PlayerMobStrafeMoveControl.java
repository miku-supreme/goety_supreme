package cn.blockforge.generated.goetysupreme.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobStrafeMoveControl;

public final class PlayerMobStrafeMoveControl extends MoveControl {
    private final PlayerMobProjectileAvoidance dodge = new PlayerMobProjectileAvoidance();
    private boolean sidestepped;

    public PlayerMobStrafeMoveControl(Mob mob) {
        super(mob);
    }

    @Override
    public void tick() {
        if (sidestepped) {
            mob.setXxa(0);
            mob.setZza(0);
            sidestepped = false;
        }
        if (mob instanceof cn.blockforge.generated.goetysupreme.entity.PlayerMobServant servant
                && mob.getNavigation() instanceof PlayerMobHazards hazards && operation != Operation.JUMPING) {
            var direction = dodge.movement(servant, hazards);
            if (direction.lengthSqr() > 0) {
                var local = direction.yRot(mob.getYRot()*net.minecraft.util.Mth.DEG_TO_RAD);
                mob.setSpeed((float)mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
                mob.setXxa((float)local.x);
                mob.setZza((float)local.z);
                sidestepped = true;
                operation = Operation.WAIT;
                return;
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
                strafeRight = -strafeRight;
                strafeForwards = -strafeForwards;
                if (hazards.crosses(step.reverse())) strafeRight = strafeForwards = 0;
            }
        }
        this.mob.setZza(this.strafeForwards);
        this.mob.setXxa(this.strafeRight);
        this.operation = MoveControl.Operation.WAIT;
    }
}
