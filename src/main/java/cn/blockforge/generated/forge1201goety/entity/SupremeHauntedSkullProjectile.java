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
 * <p>为什么不用 mixin 改 Goety 的 {@link HauntedSkullProjectile}：
 * <ul>
 *   <li>{@code xPower/yPower/zPower} 只是射向目标的位移差，父构造器会归一化，放大它们不改速度；</li>
 *   <li>在 mixin 类里声明 {@code getDimensions} 不会被调用（目标类自己没有该方法）。</li>
 * </ul>
 *
 * <p>两个实测坑（2026-12-08 日志确认）：
 * <ul>
 *   <li>构造器里 {@code getDeltaMovement()} 还是 0（父类在更晚的时机才设），
 *       所以速度不能在构造器里取；改为在 {@code tick} 里观测到真实初速后再锁定；</li>
 *   <li>构造器里 {@code getOwner()} 还是 null，体型判定必须用构造参数存下来的 shooter。</li>
 * </ul>
 */
public class SupremeHauntedSkullProjectile extends HauntedSkullProjectile {

    /** 每级飞行速度 +20%（用户 2026-12-08 口径）。 */
    private static final double SPEED_PER_STAGE = 0.20D;
    /** 每级体型 +15%（用户 2026-12-08 口径）。 */
    private static final double SIZE_PER_STAGE = 0.15D;

    /** 造它的巨像；构造期的 getOwner() 可能还是 null，用它兜底。 */
    private final LivingEntity supreme$shooter;

    /** 构造参数给出的飞行方向（= 目标位置 - 发射位置，一定朝目标）。 */
    private final Vec3 supreme$dir;

    /** 目标速度倍率；1.0 = 不强化。 */
    private final double supreme$speedScale;

    /** tick 里观测到的真实初速；-1 = 还没观测到。 */
    private double supreme$baseSpeed = -1.0D;

    /** 是否已经做过一次性提速。 */
    private boolean supreme$boosted;

    /** 尺寸刷新节流（每 20 刻一次）。 */
    private int supreme$sizeTick;

    public SupremeHauntedSkullProjectile(LivingEntity shooter, double xPower, double yPower,
            double zPower, Level level) {
        super(shooter, xPower, yPower, zPower, level);
        this.supreme$shooter = shooter;
        // GraveGolem.shootProjectile 传的是「目标 - 发射点」，方向朝目标；用它做提速方向。
        Vec3 raw = new Vec3(xPower, yPower, zPower);
        this.supreme$dir = raw.lengthSqr() > 1.0E-6D ? raw.normalize() : Vec3.ZERO;
        int stages = GraveSoulBoundEnhancements.stages(shooter);
        this.supreme$speedScale = stages <= 0 ? 1.0D : 1.0D + SPEED_PER_STAGE * stages;
        if (stages > 0) {
            this.refreshDimensions();
        }
        com.mojang.logging.LogUtils.getLogger().warn(
                "[supreme_skull] created stages={} bb={}x{} speedScale={} dir={}",
                stages, this.getBbWidth(), this.getBbHeight(), this.supreme$speedScale, this.supreme$dir);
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
        if (!this.level().isClientSide && !this.supreme$boosted && this.supreme$speedScale > 1.0D) {
            // 只提速一次：原版飞颅的速度不是恒定的（tick 里自己会推进/衰减），
            // 每刻锁模长会把它压到初速附近，实测表现为「变慢」。这里只把第一刻的
            // 推进量整体乘上一次倍率，之后完全交还原版曲线。
            Vec3 motion = this.getDeltaMovement();
            double length = motion.length();
            if (length > 1.0E-6D) {
                this.supreme$baseSpeed = length;
                this.supreme$boosted = true;
                this.setDeltaMovement(motion.scale(this.supreme$speedScale));
                com.mojang.logging.LogUtils.getLogger().warn(
                        "[supreme_skull] boost once {} -> {}",
                        this.supreme$baseSpeed, this.supreme$baseSpeed * this.supreme$speedScale);
            }
        }
        super.tick();
        if (!this.level().isClientSide && ++this.supreme$sizeTick >= 20) {
            this.supreme$sizeTick = 0;
            this.refreshDimensions();
        }
    }
}
