package cn.blockforge.generated.goetysupreme.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobStrafeMoveControl;

public final class PlayerMobStrafeMoveControl extends MoveControl {

    public PlayerMobStrafeMoveControl(Mob mob) {
        super(mob);
    }

    @Override
    public void tick() {
        if (this.operation != MoveControl.Operation.STRAFE) {
            super.tick();
            return;
        }
        float speed = (float) this.speedModifier
                * (float) this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
        this.mob.setSpeed(speed);
        if (mob.getNavigation() instanceof PlayerMobHazards hazards) {
            var step = new net.minecraft.world.phys.Vec3(strafeRight, 0, strafeForwards)
                    .yRot(-mob.getYRot() * net.minecraft.util.Mth.DEG_TO_RAD).scale(speed);
            if (hazards.crosses(step)) {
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
