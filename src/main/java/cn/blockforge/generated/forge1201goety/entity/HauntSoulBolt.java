package cn.blockforge.generated.goetysupreme.entity;

import java.util.Arrays;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class HauntSoulBolt extends SmallFireball {
    private final Vec3[] trailPositions = new Vec3[64];
    private int trailPointer = -1;
    private int animation;
    private float extraDamage;
    private boolean necro;

    public HauntSoulBolt(EntityType<? extends HauntSoulBolt> type, Level level) {
        super(type, level);
    }

    public HauntSoulBolt(LivingEntity shooter, double xPower, double yPower, double zPower, Level level) {
        this(ModEntityTypes.HAUNT_SOUL_BOLT.get(), level);
        this.setOwner(shooter);
        this.setDeltaMovement(xPower, yPower, zPower);
        this.setRot(shooter.getYRot(), shooter.getXRot());
        // SmallFireball / AbstractHurtingProjectile 的 tick 会用私有的 xPower/yPower/zPower
        // 字段每刻重算速度，而那两个字段没有 setter；只 setDeltaMovement 时它们还是 0，
        // 于是飞几刻后速度归零。这里记住初速，tick 里强制维持（用户 2026-12-08 截图）。
        this.initialSpeed = Math.sqrt(xPower * xPower + yPower * yPower + zPower * zPower);
    }

    /** 构造时的初速，用来抵消父类 tick 的速度归零。 */
    private double initialSpeed;

    public void setExtraDamage(float damage) {
        this.extraDamage = damage;
    }

    public void setNecro(boolean necro) {
        this.necro = necro;
    }

    public boolean isNecro() {
        return this.necro;
    }

    public int getAnimation() {
        return this.animation;
    }

    public ResourceLocation getResourceLocation() {
        return ResourceLocation.fromNamespaceAndPath(
                "goety_supreme", "textures/entity/projectiles/soul_bolt/soul_bolt_" + (this.animation + 1) + ".png");
    }

    public void rotateToMatchMovement() {
        this.updateRotation();
    }

    public boolean hasTrail() {
        return this.trailPointer != -1;
    }

    public Vec3 getTrailPosition(int pointer, float partialTick) {
        if (this.isRemoved()) {
            partialTick = 1.0F;
        }
        int i = this.trailPointer - pointer & 63;
        int j = this.trailPointer - pointer - 1 & 63;
        Vec3 first = this.trailPositions[j];
        Vec3 delta = this.trailPositions[i].subtract(first);
        return first.add(delta.scale(partialTick));
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (this.level().isClientSide) {
            return;
        }
        Entity owner = this.getOwner();
        float damage = this.extraDamage;
        if (owner instanceof LivingEntity living) {
            if (living.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
                damage += (float) living.getAttributeValue(Attributes.ATTACK_DAMAGE);
            }
            result.getEntity().hurt(this.damageSources().indirectMagic(this, living), damage);
        } else {
            result.getEntity().hurt(this.damageSources().magic(), damage);
        }
        this.discard();
    }

    @Override
    protected void onHit(HitResult result) {
        if (result instanceof EntityHitResult entityHit) {
            this.onHitEntity(entityHit);
        }
        this.playSound(ModSounds.BOLT_IMPACT.get());
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            for (int p = 0; p < 32; ++p) {
                double d0 = (double) this.getX() + this.level().random.nextDouble();
                double d1 = (double) this.getY() + this.level().random.nextDouble();
                double d2 = (double) this.getZ() + this.level().random.nextDouble();
                serverLevel.sendParticles(ModParticleTypes.BULLET_EFFECT.get(), d0, d1, d2,
                        0, 0.45D, 0.45D, 0.45D, 0.5F);
            }
        }
        this.discard();
    }

    @Override
    public void tick() {
        if(level().isClientSide && initialSpeed==0)initialSpeed=getDeltaMovement().length();
        super.tick();
        // 父类 tick 会把速度按 power 字段重算（我们设不进去），这里拉回初速。
        if (this.initialSpeed > 1.0E-4D) {
            Vec3 motion = this.getDeltaMovement();
            double length = motion.length();
            if (length > 1.0E-6D && Math.abs(length - this.initialSpeed) > 1.0E-4D) {
                this.setDeltaMovement(motion.scale(this.initialSpeed / length));
            }
        }
        this.animation = (this.animation + 1) % 3;
        if (this.tickCount >= 200) {
            this.discard();
        }
        if (this.level().isClientSide || this.level().hasChunkAt(this.blockPosition())) {
            Vec3 movement = this.getDeltaMovement();
            this.level().addParticle(ParticleTypes.SOUL,
                    this.getX() - movement.x, this.getY() - movement.y, this.getZ() - movement.z,
                    0.0D, 0.0D, 0.0D);
        }
        Vec3 trailAt = this.position().add(0.0D, this.getBbHeight() / 2.0F, 0.0D);
        if (this.trailPointer == -1) {
            Arrays.fill(this.trailPositions, trailAt);
        }
        this.trailPointer = (this.trailPointer + 1) & 63;
        this.trailPositions[this.trailPointer] = trailAt;
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
