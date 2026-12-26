package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** 沿用持弓目标每刻的转角限制。移动输入仍按世界方向转换，不替换弹道预判。 */
public final class PlayerMobRangedAim {
    public static final float TURN = 30.0F;
    public static float toward(float current,float wanted){return Mth.approachDegrees(current,wanted,TURN);}
    private PlayerMobRangedAim() {}

    static boolean aligned(float angle, float wanted) {
        return Math.abs(Mth.wrapDegrees(wanted-angle)) <= TURN;
    }

    public static boolean track(PlayerMobServant mob, LivingEntity target) {
        double dx=target.getX()-mob.getX(), dz=target.getZ()-mob.getZ();
        float yaw=dx==0 && dz==0 ? mob.getYRot() : (float)Math.toDegrees(Math.atan2(dz,dx))-90F;
        mob.getLookControl().setLookAt(target,TURN,TURN);
        mob.lookAt(target,TURN,TURN);
        mob.setYHeadRot(Mth.approachDegrees(mob.getYHeadRot(),yaw,TURN));
        mob.yBodyRot=toward(mob.yBodyRot,yaw);
        return aligned(mob.getYRot(),yaw) && aligned(mob.yBodyRot,yaw) && aligned(mob.getYHeadRot(),yaw);
    }
}
