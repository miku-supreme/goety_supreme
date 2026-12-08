package cn.blockforge.generated.goetysupreme.entity.goal;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/**
 * 海晶石巨像的咆哮 goal（用户 2026-12-08 口径）。
 *
 * <p>触发规则：只有「脱战 10 秒后重新发现敌人」才放一次，战斗中不再重复；
 * 玩家按 R 也能主动释放（走网络包直接调 {@link PrismarineGolem#performRoar()}）。
 */
public class PrismarineGolemRoarGoal extends Goal {

    private final PrismarineGolem golem;

    public PrismarineGolemRoarGoal(PrismarineGolem golem) {
        this.golem = golem;
    }

    @Override
    public boolean canUse() {
        // 施法（雷暴读条）期间不插咆哮，避免两套动作互相打断（用户 2026-12-08）。
        return this.golem.canRoarNow()
                && !this.golem.isCasting()
                && this.golem.getTarget() != null
                && this.golem.getTarget().isAlive();
    }

    @Override
    public void start() {
        this.golem.performRoar();
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    /**
     * 嘴部声纹：复用强化红石巨兽（`GoetyRedstoneMonstrosityRagingMixin:1502`）的算法——
     * 身前 `bbWidth × 0.6`、高度 `bbHeight × 0.70`，颜色换成海晶石巨像的青绿（取自她的纹理亮部）。
     */
    public static void spawnRoarWave(PrismarineGolem self) {
        if (!(self.level() instanceof ServerLevel server)) {
            return;
        }
        Vec3 look = self.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0D, look.z);
        flat = flat.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 0.0D, 1.0D) : flat.normalize();
        double forward = self.getBbWidth() * 0.6D;
        double mouthX = self.getX() + flat.x * forward;
        double mouthY = self.getY() + self.getBbHeight() * 0.70D;
        double mouthZ = self.getZ() + flat.z * forward;
        server.sendParticles(new cn.blockforge.generated.goetysupreme.client.particles.TintedRoarWaveOption(
                        106, 185, 174),
                mouthX, mouthY, mouthZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }
}
