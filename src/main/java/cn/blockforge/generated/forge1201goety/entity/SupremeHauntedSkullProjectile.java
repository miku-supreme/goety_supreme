package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.util.GraveSoulBoundEnhancements;
import com.Polarice3.Goety.common.entities.projectiles.HauntedSkullProjectile;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;

/**
 * 墓灵巨像发射的「强化缠魂飞颅」。
 *
 * <p><b>速度的正确改法</b>（反编译原版 {@code AbstractHurtingProjectile.m_8119_} 确认）：
 * <pre>
 *   delta = (delta + xPower) * inertia        // inertia = getInertia()，默认 0.95
 *   setPos(pos + delta)
 *   xPower = normalize(构造参数) * 0.1
 * </pre>
 * 稳态速度 = {@code xPower * inertia / (1 - inertia) = xPower * 19}。
 * 所以：
 * <ul>
 *   <li>改 {@code deltaMovement} 无效——每 tick 都被 {@code (delta + xPower) * inertia} 重算覆盖；</li>
 *   <li>补位置也无效——{@code setPos} 只影响这一刻，下一 tick 仍按原 delta 走；</li>
 *   <li><b>放大 {@code xPower/yPower/zPower} 才是唯一正确的提速方式</b>。</li>
 * </ul>
 *
 * <p><b>体型</b>：构造期 {@code getOwner()} 还是 null，必须用构造参数存下来的 shooter 判断。
 *
 * <p>由 {@code GraveGolemSkullProjectileMixin} 把巨像 {@code shootProjectile} 里的
 * {@code new HauntedSkullProjectile(...)} 换成本类。
 */
public class SupremeHauntedSkullProjectile extends HauntedSkullProjectile {

    /** 每级飞行速度 +20%（用户 2026-12-08 口径）。 */
    private static final double SPEED_PER_STAGE = 0.20D;
    /** 每级体型 +15%（用户 2026-12-08 口径）。 */
    private static final double SIZE_PER_STAGE = 0.15D;

    /** 造它的巨像；构造期 getOwner() 可能还是 null，用它兜底。 */
    private final LivingEntity supreme$shooter;

    /** 尺寸刷新节流（每 20 刻一次）。 */
    private int supreme$sizeTick;

    public SupremeHauntedSkullProjectile(LivingEntity shooter, double xPower, double yPower,
            double zPower, Level level) {
        super(shooter, xPower, yPower, zPower, level);
        this.supreme$shooter = shooter;
        int stages = GraveSoulBoundEnhancements.stages(shooter);
        if (stages > 0) {
            // 稳态速度 = xPower * 19，所以直接放大 xPower 就是放大巡航速度。
            double scale = 1.0D + SPEED_PER_STAGE * stages;
            this.xPower *= scale;
            this.yPower *= scale;
            this.zPower *= scale;
            this.refreshDimensions();
        }
        com.mojang.logging.LogUtils.getLogger().warn(
                "[supreme_skull] created stages={} bb={}x{} power=({},{},{} len={})",
                stages, this.getBbWidth(), this.getBbHeight(),
                this.xPower, this.yPower, this.zPower,
                Math.sqrt(this.xPower * this.xPower + this.yPower * this.yPower
                        + this.zPower * this.zPower));
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions base = super.getDimensions(pose);
        int stages = this.supreme$shooter == null ? 0
                : GraveSoulBoundEnhancements.stages(this.supreme$shooter);
        if (stages <= 0) {
            return base;
        }
        return base.scale((float) (1.0D + SIZE_PER_STAGE * stages));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && ++this.supreme$sizeTick >= 20) {
            this.supreme$sizeTick = 0;
            this.refreshDimensions();
        }
    }
}
