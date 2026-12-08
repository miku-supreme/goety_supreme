package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import com.Polarice3.Goety.client.particles.CircleExplodeParticleOption;
import com.Polarice3.Goety.client.particles.DustCloudParticleOption;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.client.particles.SphereExplodeParticleOption;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.Polarice3.Goety.utils.SpellExplosion;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * 煤炭傀儡的手炮炮弹。
 *
 * <p>爆炸判定、击退、粒子、音效全部照搬 Goety 的 {@code ScatterBomb}（同样的 4.5 半径、
 * 同样的 {@code CircleExplodeParticleOption} / {@code SphereExplodeParticleOption} / 尘云），
 * 只有两处不同：
 * <ol>
 *   <li><b>伤害</b>：{@code ScatterBomb} 是「攻击力 ÷ 2」，这里是<b>攻击力本身</b>；</li>
 *   <li><b>弹道</b>：{@code ScatterBomb} 每刻 {@code ×0.95} 阻尼 + {@code -0.03} 重力，
 *       是投掷炸弹的抛物线；这里<b>不加阻尼</b>、重力只留 {@code 0.006}，
 *       所以飞出去基本是直线，只缓慢下沉（用户口径 2026-11-14）。</li>
 * </ol>
 */
public class CoalCannonShell extends Projectile {

    /** 每刻重力；ScatterBomb 是 0.03，这里只留五分之一，所以看起来几乎是直线。 */
    private static final double GRAVITY = 0.006D;

    /** 爆炸半径，照 ScatterBomb。 */
    private static final float BLAST_RADIUS = 4.5F;

    public CoalCannonShell(EntityType<? extends CoalCannonShell> entityType, Level level) {
        super(entityType, level);
    }

    public CoalCannonShell(LivingEntity owner, Level level) {
        this(ModEntityTypes.COAL_CANNON_SHELL.get(), level);
        this.setOwner(owner);
        this.setPos(owner.getX(), owner.getEyeY() - 0.1D, owner.getZ());
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double size = this.getBoundingBox().getSize() * 4.0D;
        if (Double.isNaN(size)) {
            size = 4.0D;
        }
        size *= 64.0D;
        return distance < size * size;
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        super.tick();
        HitResult hitresult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        boolean flag = false;
        if (hitresult.getType() == HitResult.Type.BLOCK) {
            BlockPos blockpos = ((BlockHitResult) hitresult).getBlockPos();
            BlockState blockstate = this.level().getBlockState(blockpos);
            if (blockstate.is(Blocks.NETHER_PORTAL)) {
                this.handleInsidePortal(blockpos);
                flag = true;
            } else if (blockstate.is(Blocks.END_GATEWAY)) {
                BlockEntity blockentity = this.level().getBlockEntity(blockpos);
                if (blockentity instanceof TheEndGatewayBlockEntity gateway
                        && TheEndGatewayBlockEntity.canEntityTeleport(this)) {
                    TheEndGatewayBlockEntity.teleportEntity(this.level(), blockpos, blockstate, this, gateway);
                }
                flag = true;
            }
        }

        if (hitresult.getType() != HitResult.Type.MISS && !flag
                && !net.minecraftforge.event.ForgeEventFactory.onProjectileImpact(this, hitresult)) {
            this.onHit(hitresult);
        }

        this.checkInsideBlocks();
        Vec3 motion = this.getDeltaMovement();
        double nextX = this.getX() + motion.x;
        double nextY = this.getY() + motion.y;
        double nextZ = this.getZ() + motion.z;
        this.updateRotation();

        // 【不要加阻尼】ScatterBomb 的 scale(0.95) 会让炮弹越飞越慢，那是炸弹的手感；
        // 炮弹只要直线飞，所以这里完全不衰减，只留一个很小的重力。
        if (!this.isNoGravity()) {
            this.setDeltaMovement(motion.x, motion.y - GRAVITY, motion.z);
        }
        this.setPos(nextX, nextY, nextZ);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level().isClientSide()) {
            return;
        }
        this.playSound(SoundEvents.GENERIC_EXPLODE, 4.0F,
                (1.0F + (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.2F) * 0.7F);
        // 伤害 = 发射者的攻击力（ScatterBomb 原本是 /2）
        float damage = 12.5F;
        if (this.getOwner() instanceof Mob mob && mob.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            damage = (float) mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
        }
        AABB aabb = new AABB(this.position(), this.position()).inflate(BLAST_RADIUS);
        Entity trueSource = this.getOwner() != null ? this.getOwner() : this;
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, aabb)) {
            boolean hurt = !living.ignoreExplosion();
            if (MobUtil.areAllies(trueSource, living) || living == trueSource) {
                hurt = false;
            }
            if (!hurt) {
                continue;
            }
            double dx = living.getX() - this.getX();
            double dy = living.getEyeY() - this.getY();
            double dz = living.getZ() - this.getZ();
            double falloff = Math.sqrt(living.distanceToSqr(this.position())) / BLAST_RADIUS;
            if (falloff <= 1.0D) {
                double seen = SpellExplosion.getSeenPercent(this.position(), living);
                double strength = (1.0D - falloff) * seen;
                double knockback = ProtectionEnchantment.getExplosionKnockbackAfterDampener(living, strength);
                double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (length != 0.0D) {
                    dx /= length;
                    dy /= length;
                    dz /= length;
                    MobUtil.push(living, dx * knockback, dy * knockback, dz * knockback);
                }
            }
            if (MobUtil.canPositionBeSeen(this.level(), living, this.getX(), this.getY(), this.getZ())) {
                if (living.hurt(this.damageSources().explosion(this, this.getOwner()), damage)) {
                    living.invulnerableTime = 15;
                }
            }
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            ServerParticleUtil.addParticlesAroundSelf(serverLevel, ModParticleTypes.BIG_FIRE.get(), this);
            ServerParticleUtil.addAuraParticles(serverLevel, ModParticleTypes.BIG_FIRE_GROUND.get(), this, 2.0F);
            ColorUtil colorUtil = new ColorUtil(0xffe183);
            serverLevel.sendParticles(new CircleExplodeParticleOption(colorUtil.red, colorUtil.green,
                            colorUtil.blue, BLAST_RADIUS, 1),
                    this.getX(), BlockFinder.moveDownToGround(this), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            serverLevel.sendParticles(new SphereExplodeParticleOption(colorUtil.red, colorUtil.green,
                            colorUtil.blue, BLAST_RADIUS, 1),
                    this.getX(), BlockFinder.moveDownToGround(this) + 0.5F, this.getZ(), 1, 0, 0, 0, 0);
            DustCloudParticleOption cloud = new DustCloudParticleOption(
                    new Vector3f(Vec3.fromRGB24(0x814342).toVector3f()), 1.0F);
            ServerParticleUtil.circularParticles(serverLevel, cloud,
                    this.getX(), this.getY() + 0.25D, this.getZ(), 0, 0.14D, 0, 1.0F);
        }
        this.discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
