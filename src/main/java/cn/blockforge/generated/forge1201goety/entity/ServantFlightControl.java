package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.api.entities.ally.IServant;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.player.Player;

/** 空中寻路使用飞行速度，Goety 的地面待命减速并不能阻止它。只拦截自主推进。 */
final class ServantFlightControl extends FlyingMoveControl {
    ServantFlightControl(Mob mob, int turn, boolean hover) {
        super(mob, turn, hover);
    }

    @Override public void tick() {
        if (mob instanceof IServant servant && servant.isStaying() && !servant.isCommanded()
                && !(mob.getControllingPassenger() instanceof Player) && !mob.isInWall()
                && !mob.isInLava() && mob.getY() >= mob.level().getMinBuildHeight()) {
            operation = Operation.WAIT;
            mob.getNavigation().stop();
            mob.setXxa(0);
            mob.setYya(0);
            mob.setZza(0);
            return;
        }
        super.tick();
    }
}
