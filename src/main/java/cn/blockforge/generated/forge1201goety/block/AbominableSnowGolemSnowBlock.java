package cn.blockforge.generated.goetysupreme.block;

import cn.blockforge.generated.goetysupreme.compat.MutantMonstersCompat;
import com.Polarice3.Goety.utils.ModDamageSource;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import cn.blockforge.generated.goetysupreme.entity.AbominableSnowGolemServant;
import cn.blockforge.generated.goetysupreme.block.AbominableSnowGolemSnowBlock;
import cn.blockforge.generated.goetysupreme.entity.HarmfulSnowball;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.block.MutantSnowGolemServantIceBlock;

public final class AbominableSnowGolemSnowBlock extends ThrowableProjectile {

    public static final double SPLASH_RADIUS = 3.5D;

    /**
     * 溅射的垂直半高。
     *
     * <p>以前垂直和水平都取 {@link #SPLASH_RADIUS}（±3.5 格），但雪块经常在怪物头顶上方引爆，
     * 这时 {@code dy} 已经吃掉大半预算，能打到的怪比在脚底引爆少一大截。
     * 垂直单独放宽，让「头顶炸」和「脚底炸」覆盖到的人数接近。
     */
    public static final double SPLASH_HEIGHT = 5.0D;

    private static final double SPLASH_DISTANCE_SQR = SPLASH_RADIUS * SPLASH_RADIUS;

    private static final int SPLASH_PARTICLE_COUNT = 96;

    public static final int SPLASH_SNOWFLAKE_COUNT = 40;

    private static final int CHILL_TICKS = 100;

    private float damage;

    public AbominableSnowGolemSnowBlock(EntityType<? extends AbominableSnowGolemSnowBlock> entityType, Level level) {
        super(entityType, level);
    }

    /**
     * 照搬原 {@code ThrowableBlock(MutantSnowGolem)} 构造里唯一有效的两步：设朝向 + 归属。
     * 原来那套「造临时 ThrowableBlock 抄 NBT」里的位置、方块状态、owner 随后都会被覆盖，是纯废操作；
     * 摘掉它之后巨型雪傀儡不再依赖 mutantmonsters（用户口径 2026-11-14）。
     */
    public AbominableSnowGolemSnowBlock(AbominableSnowGolemServant servant) {
        this(cn.blockforge.generated.goetysupreme.util.ModEntityTypes.ABOMINABLE_SNOW_GOLEM_SNOW_BLOCK.get(),
                servant.level());
        setOwner(servant);
        setYRot(servant.getYRot());
    }

    /** 照搬 ThrowableBlock 的雪傀儡分支（{@code ThrowableBlock.java:187} 的 0.06F）。 */
    @Override
    protected float getGravity() {
        return 0.06F;
    }

    /**
     * 照搬原版 {@code ThrowableBlock.tick()} 的 {@code noPhysics = true}（反编译 :250-253）。
     *
     * <p>解耦成 {@code ThrowableProjectile} 之后这行被漏掉了。原版雪块飞行时是「无物理」的：
     * 位置由 {@code ThrowableProjectile.tick} 自己 setPos 推进、命中由 {@code ProjectileUtil} 射线判定。
     * 漏掉它就会开启 {@code Entity} 的物理碰撞 —— 雪块一出生就卡在雪傀儡自己的碰撞箱里被推挤/提前终结，
     * {@code onHit} 一次也不会被触发，表现就是「爆裂的代码全都在，但从不执行」。
     *
     * <p>必须在 {@code super.tick()} **之前**设，否则这一 tick 的推进已经用旧值跑完了。
     */
    @Override
    public void tick() {
        this.noPhysics = true;
        super.tick();
        // 飞行拖尾：雪花 + 雪块碎屑
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    getX(), getY() + 0.5D, getZ(), 4, 0.25D, 0.25D, 0.25D, 0.01D);
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,
                            Blocks.SNOW_BLOCK.defaultBlockState()),
                    getX(), getY() + 0.5D, getZ(), 2, 0.2D, 0.2D, 0.2D, 0.01D);
        }
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    private AbominableSnowGolemServant servant() {
        return getOwner() instanceof AbominableSnowGolemServant servant ? servant : null;
    }

    /** 雪块弹体永远渲染成雪块（原版里由 ThrowableBlock 的 blockState 字段承载）。 */
    public BlockState getBlockState() {
        return Blocks.SNOW_BLOCK.defaultBlockState();
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Damage", damage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Damage")) {
            damage = tag.getFloat("Damage");
        }
    }

    @Override
    public boolean canHitEntity(Entity target) {
        AbominableSnowGolemServant servant = servant();
        if (servant == null || target == this || isAlly(servant, target)) {
            return false;
        }
        return super.canHitEntity(target);
    }

    private boolean isAlly(AbominableSnowGolemServant servant, Entity candidate) {
        if (candidate == servant) {
            return true;
        }
        LivingEntity master = servant.getTrueOwner();
        if (master != null && candidate == master) {
            return true;
        }
        return candidate instanceof LivingEntity living && servant.isAlliedTo(living);
    }

    @Override
    public void onHit(HitResult result) {
        Level level = level();
        if (level.isClientSide()) {
            discard();
            return;
        }
        AbominableSnowGolemServant servant = servant();
        if (servant == null) {
            discard();
            return;
        }
        LivingEntity owner = servant.getTrueOwner() != null ? servant.getTrueOwner() : servant;
        Entity directHit = result.getType() == HitResult.Type.ENTITY && result instanceof EntityHitResult entityHit
                ? entityHit.getEntity() : null;
        AABB box = getBoundingBox().inflate(SPLASH_RADIUS, SPLASH_HEIGHT, SPLASH_RADIUS);
        for (Mob mob : level.getEntitiesOfClass(Mob.class, box, this::canDamage)) {
            if (mob == servant || mob == directHit) {
                continue;
            }
            if (inSplash(mob, SPLASH_RADIUS, SPLASH_HEIGHT)) {
                mob.hurt(ModDamageSource.summonAttack(servant, owner), servant.snowBlockAoeDamage());
                servant.applyMeleeChill(mob, CHILL_TICKS, 0);
            }
        }
        if (directHit instanceof LivingEntity living && canDamage(living)) {
            living.hurt(ModDamageSource.summonAttack(servant, owner), damage);
            servant.applyMeleeChill(living, CHILL_TICKS, 0);
        }
        // 在实际碰撞点发一次独立通知，方向为碰撞面法线；不依赖已经移除的雪块。
        if (level instanceof ServerLevel serverLevel) {
            var hit=result.getLocation();
            var normal=result instanceof net.minecraft.world.phys.BlockHitResult wall
                    ? net.minecraft.world.phys.Vec3.atLowerCornerOf(wall.getDirection().getNormal())
                    : getDeltaMovement().normalize().reverse();
            serverLevel.sendParticles(cn.blockforge.generated.goetysupreme.GeneratedMod.SNOW_IMPACT.get(),
                    hit.x,hit.y,hit.z,0,normal.x,normal.y,normal.z,1);
            BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, snow),
                    getX(), getY() + 0.5D, getZ(), 60, getBbWidth(), 0.5D, getBbWidth(), 3.0D);
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, snow),
                    getX(), getY() + 0.5D, getZ(), SPLASH_PARTICLE_COUNT,
                    SPLASH_RADIUS * 0.7D, 0.4D, SPLASH_RADIUS * 0.7D, 0.25D);
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    getX(), getY() + 0.1D, getZ(), SPLASH_SNOWFLAKE_COUNT,
                    SPLASH_RADIUS, 0.15D, SPLASH_RADIUS, 0.03D);
        }
        playSound(Blocks.SNOW_BLOCK.defaultBlockState().getSoundType().getBreakSound(), 1.5F,
                0.8F + (random.nextFloat() - random.nextFloat()) * 0.2F);
        discard();
    }

    private boolean inSplash(Entity mob, double radius, double height) {
        double dx = mob.getX() - getX();
        double dz = mob.getZ() - getZ();
        double dy = mob.getBoundingBox().getCenter().y - getY();
        return dx * dx + dz * dz <= radius * radius && Math.abs(dy) <= height;
    }

    private boolean canDamage(Entity candidate) {
        AbominableSnowGolemServant servant = servant();
        if (servant == null || candidate == null || candidate == this || !candidate.isAlive()) {
            return false;
        }
        return !isAlly(servant, candidate);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id != 3) {
            super.handleEntityEvent(id);
            return;
        }
        if (!level().isClientSide) {
            return;
        }
        BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();
        for (int i = 0; i < 60; ++i) {
            double x = getX() + (random.nextFloat() * getBbWidth() * 2.0F) - getBbWidth();
            double y = getY() + 0.5D + random.nextFloat() * getBbHeight();
            double z = getZ() + (random.nextFloat() * getBbWidth() * 2.0F) - getBbWidth();
            double vx = (random.nextFloat() - random.nextFloat()) * 3.0D;
            double vy = 0.5D + random.nextFloat() * 2.0D;
            double vz = (random.nextFloat() - random.nextFloat()) * 3.0D;
            level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, snow), x, y, z, vx, vy, vz);
        }
        for (int i = 0; i < SPLASH_PARTICLE_COUNT; ++i) {
            double angle = random.nextDouble() * (Math.PI * 2.0D);
            double radius = 0.35D + random.nextDouble() * SPLASH_RADIUS;
            double x = getX() + Math.cos(angle) * radius;
            double z = getZ() + Math.sin(angle) * radius;
            double y = getY() + 0.2D + random.nextDouble() * 0.9D;
            double speed = 0.18D + random.nextDouble() * 0.22D;
            double vx = Math.cos(angle) * speed;
            double vz = Math.sin(angle) * speed;
            double vy = 0.12D + random.nextDouble() * 0.24D;
            level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, snow), x, y, z, vx, vy, vz);
        }
        for (int i = 0; i < SPLASH_SNOWFLAKE_COUNT; ++i) {
            double angle = (Math.PI * 2.0D) * i / SPLASH_SNOWFLAKE_COUNT + random.nextDouble() * 0.12D;
            double radius = SPLASH_RADIUS * (0.82D + random.nextDouble() * 0.18D);
            double x = getX() + Math.cos(angle) * radius;
            double z = getZ() + Math.sin(angle) * radius;
            level().addParticle(ParticleTypes.SNOWFLAKE, x, getY() + 0.1D, z,
                    0.0D, 0.02D + random.nextDouble() * 0.03D, 0.0D);
        }
    }
}
