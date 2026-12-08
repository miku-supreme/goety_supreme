package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.util.GraveSoulBoundEnhancements;
import com.Polarice3.Goety.common.entities.projectiles.HauntedSkullProjectile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 墓灵巨像发射的「强化缠魂飞颅」。
 *
 * <p>为什么不直接在 Goety 的 {@link HauntedSkullProjectile} 上改：
 * <ul>
 *   <li>{@code xPower/yPower/zPower} 只是射向目标的位移差，父构造器会 normalize 成固定速度，
 *       放大它们只改方向不改速度；</li>
 *   <li>在 mixin 类里声明 {@code getDimensions} 不会被调用（目标类自己没有该方法），
 *       所以体型一直停在 0.5×0.5。</li>
 * </ul>
 *
 * <p>这是一个普通子类：尺寸用正常 {@code getDimensions} override、速度在 {@code tick}
 * 里锁模长，逻辑都写在 Java 里，不依赖 Mixin 的合并规则。
 * 由 {@code GraveGolemSkullProjectileMixin} 把巨像 {@code shootProjectile} 里的
 * {@code new HauntedSkullProjectile(...)} 重定向到本类。
 */
public class SupremeHauntedSkullProjectile extends HauntedSkullProjectile {

    /** 每级飞行速度 +20%（用户 2026-12-08 口径）。 */
    private static final double SPEED_PER_STAGE = 0.20D;
    /** 每级体型 +15%（用户 2026-12-08 口径）。 */
    private static final double SIZE_PER_STAGE = 0.15D;

    /** 目标速度；-1 = 未强化，不做干预。 */
    private double supreme$speed = -1.0D;
    /** 尺寸刷新节流（每 20 刻一次）。 */
    private int supreme$sizeTick;

    public SupremeHauntedSkullProjectile(LivingEntity shooter, double xPower, double yPower,
            double zPower, Level level) {
        super(shooter, xPower, yPower, zPower, level);
        int stages = GraveSoulBoundEnhancements.stages(shooter);
        com.mojang.logging.LogUtils.getLogger().warn(
                "[supreme_skull] created stages={} bb={}x{} speed0={}",
                stages, this.getBbWidth(), this.getBbHeight(), this.getDeltaMovement().length());
        if (stages > 0) {
            this.supreme$speed = this.getDeltaMovement().length() * (1.0D + SPEED_PER_STAGE * stages);
            this.refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions base = super.getDimensions(pose);
        Entity owner = this.getOwner();
        int stages = owner == null ? 0 : GraveSoulBoundEnhancements.stages(owner);
        if (stages <= 0) {
            return base;
        }
        return base.scale((float) (1.0D + SIZE_PER_STAGE * stages));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (this.supreme$speed > 0.0D) {
            Vec3 motion = this.getDeltaMovement();
            if (motion.lengthSqr() > 1.0E-8D) {
                this.setDeltaMovement(motion.normalize().scale(this.supreme$speed));
            }
        }
        if (++this.supreme$sizeTick >= 20) {
            this.supreme$sizeTick = 0;
            this.refreshDimensions();
        }
    }
}
