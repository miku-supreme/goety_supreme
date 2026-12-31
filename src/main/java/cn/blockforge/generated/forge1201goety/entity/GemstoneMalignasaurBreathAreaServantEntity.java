package cn.blockforge.generated.goetysupreme.entity;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import cn.blockforge.generated.goetysupreme.entity.AbstractJerotesServant;
import cn.blockforge.generated.goetysupreme.entity.GemstoneMalignasaurBreathAreaServantEntity;
import cn.blockforge.generated.goetysupreme.compat.JerotesCoreBridge;
import cn.blockforge.generated.goetysupreme.compat.JerotesElementBolt;
import cn.blockforge.generated.goetysupreme.compat.JerotesMagicDamage;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.entity.BreathAreaEntity;

public class GemstoneMalignasaurBreathAreaServantEntity extends Entity implements BreathAreaEntity {

    private static final int MAX_LIFE = 40;

    private static final int PARTICLE_COUNT = 160;

    private boolean rlyeh;
    public void enableRlyeh() { rlyeh = true; }

    public static final int HURT_TIME = 10;

    private static final double MAX_REACH = 27.0D;

    private static final float SPELL_ANGLE = 22.5F;

    private static final int COLOR_I = 0x0056B2;

    private static final int COLOR_II = 0x488FDB;

    private static final int COLOR_III = 0x003C72;

    private int lifeTick;

    private static final EntityDataAccessor<Integer> DATA_CASTER_ID =
            SynchedEntityData.defineId(GemstoneMalignasaurBreathAreaServantEntity.class,
                    EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SPELL_LEVEL =
            SynchedEntityData.defineId(GemstoneMalignasaurBreathAreaServantEntity.class,
                    EntityDataSerializers.INT);
    private int spellLevel = 5;
    private LivingEntity caster;

    public GemstoneMalignasaurBreathAreaServantEntity(
            EntityType<? extends GemstoneMalignasaurBreathAreaServantEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public GemstoneMalignasaurBreathAreaServantEntity(Level level, LivingEntity caster) {
        this(ModEntityTypes.GEMSTONE_MALIGNASAUR_BREATH_AREA.get(), level);
        this.caster = caster;
        this.entityData.set(DATA_CASTER_ID, caster.getId());
    }

    public void setSpellLevel(int level) {
        this.spellLevel = Math.max(1, level);
        this.entityData.set(DATA_SPELL_LEVEL, this.spellLevel);
    }

    @Override
    public int getSpellLevel() {
        return this.spellLevel;
    }

    @Override
    public int getLifeTick() {
        return this.lifeTick;
    }

    @Override
    public float getMaxReach() {
        return (float) reach();
    }

    @Override
    public float getSpellAngle() {
        return angleDegrees();
    }

    /** 范围（RANGE）附魔：每级 +1 格作用距离。 */
    private float extraReach;

    /** 半径（RADIUS）附魔：每级 +0.5 格锥形横向半径。 */
    private float extraRadius;

    /** 由聚晶按附魔等级调用。 */
    public void setFocusModifiers(float extraReach, float extraRadius) {
        this.extraReach = Math.max(0.0F, extraReach);
        this.extraRadius = Math.max(0.0F, extraRadius);
    }

    /** 锥形吐息的最远作用距离（基础 {@link #MAX_REACH} + 范围附魔）。 */
    private double reach() {
        return MAX_REACH + Math.max(0.0F, this.extraReach);
    }

    /** 锥形在最远处的横向半径（基础按 {@link #SPELL_ANGLE} 换算，再加半径附魔）。 */
    private float baseRadius() {
        float base = (float) (reach() * Math.tan(Math.toRadians(SPELL_ANGLE * 0.5D)));
        return base + Math.max(0.0F, this.extraRadius);
    }

    /** 实际锥形角度（度）：由「横向半径 / 距离」反算，半径附魔会让角度一并变宽。 */
    private float angleDegrees() {
        double reach = reach();
        if (reach <= 1.0E-4D) {
            return SPELL_ANGLE;
        }
        double halfRadians = Math.atan(baseRadius() / reach);
        return (float) Math.toDegrees(Math.max(0.0D, Math.min(Math.toRadians(89.0D), halfRadians)) * 2.0D);
    }

    /** 判定用余弦阈值：横向半径变大 → 角度变大 → 余弦变小。 */
    private double cosLimit() {
        return Math.cos(Math.toRadians(angleDegrees() * 0.5D));
    }

    @Override
    public int beamLightI() {
        return COLOR_I;
    }

    @Override
    public int beamLightII() {
        return COLOR_II;
    }

    @Override
    public int beamLightIII() {
        return COLOR_III;
    }

    public LivingEntity getCaster() {
        return this.caster;
    }

    @Override
    public LivingEntity getOwner() {
        return this.caster;
    }

    @Override
    public void defineSynchedData() {
        this.entityData.define(DATA_CASTER_ID, -1);
        this.entityData.define(DATA_SPELL_LEVEL, 5);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        ++this.lifeTick;
        if (this.caster == null) {
            Entity resolved = this.level().getEntity(this.entityData.get(DATA_CASTER_ID));
            if (resolved instanceof LivingEntity living) {
                this.caster = living;
            }
        }
        if (this.level().isClientSide) {
            if (this.spellLevel != this.entityData.get(DATA_SPELL_LEVEL)) {
                this.spellLevel = this.entityData.get(DATA_SPELL_LEVEL);
            }
            int stripeStart = this.getBallStopStripeStart();
            if (this.lifeTick >= stripeStart && this.lifeTick < this.getStripeStop()) {
                spawnConeParticles(this.lifeTick);
            }
            if (this.lifeTick == stripeStart || this.lifeTick == stripeStart + 1
                    || this.lifeTick == stripeStart + 2 || this.lifeTick == stripeStart + 3) {
                spawnBoltParticles();
            }
            return;
        }
        if (this.lifeTick == HURT_TIME && this.caster != null && this.level() instanceof ServerLevel server) {
            coneAttack(server);
        }
        if (this.lifeTick > MAX_LIFE) {
            this.discard();
        }
    }

    private void coneAttack(ServerLevel server) {
        LivingEntity owner = this.caster;
        Vec3 origin = owner.position();
        Vec3 look = owner.getViewVector(1.0F);
        if (look.lengthSqr() < 1.0E-6D) {
            return;
        }
        look = look.normalize();
        double cosLimit = this.cosLimit();
        Set<LivingEntity> alreadyHit = new HashSet<>();
        for (Entity entity : server.getEntitiesOfClass(Entity.class,
                owner.getBoundingBox().inflate(reach()))) {
            LivingEntity victim;
            if (entity instanceof LivingEntity living) {
                victim = living;
            } else if (entity instanceof PartEntity<?> part && part.getParent() instanceof LivingEntity parent) {
                victim = parent;
            } else {
                continue;
            }
            if (victim == owner || owner.isAlliedTo(victim) || !alreadyHit.add(victim)) {
                continue;
            }
            if (!owner.canAttack(victim)) {
                continue;
            }
            if (owner.distanceTo(victim) > reach()) {
                continue;
            }
            Vec3 to = victim.position().add(0.0D, victim.getBbHeight() * 0.5D, 0.0D).subtract(origin);
            if (to.lengthSqr() < 1.0E-6D) {
                dealDamageTo(victim);
                continue;
            }
            if (look.dot(to.normalize()) < cosLimit) {
                continue;
            }
            if (!owner.hasLineOfSight(victim)) {
                continue;
            }
            dealDamageTo(victim);
        }
    }

    private boolean dealDamageTo(LivingEntity victim) {
        if (!victim.isAlive() || victim.isInvulnerable()) {
            return false;
        }
        float damageScale = victim.isSensitiveToWater() ? 3.0F : 1.0F;
        if (victim.hasEffect(MobEffects.WATER_BREATHING) || victim.hasEffect(MobEffects.CONDUIT_POWER)) {
            damageScale /= 3.0F;
        }
        boolean saved = JerotesCoreBridge.savingSpellThrow(victim);
        float dice = rollDice(this.spellLevel * 2, 6);
        float damage = saved ? dice / 2.0F * damageScale : dice * damageScale;
        boolean hit = victim.hurt(JerotesMagicDamage.drownMagic(this, this.caster), damage);
        if (hit && rlyeh) cn.blockforge.generated.goetysupreme.util.RlyehCast.sap(victim);
        if (hit && !this.isSilent()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    AbstractJerotesServant.jerotesCoreSound("spell", SoundEvents.WITCH_THROW),
                    SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
        return true;
    }

    private void spawnConeParticles(int lifeTick) {
        LivingEntity owner = this.caster;
        if (owner == null) {
            return;
        }
        Vec3 casterPos = owner.position();
        Vec3 forward = owner.getViewVector(1.0F);
        if (forward.lengthSqr() < 1.0E-6D) {
            forward = new Vec3(0.0D, 0.0D, 1.0D);
        }
        forward = forward.normalize();
        Vec3 worldUp = new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = forward.cross(worldUp);
        if (right.lengthSqr() < 1.0E-6D) {
            right = new Vec3(1.0D, 0.0D, 0.0D);
        }
        right = right.normalize();
        Vec3 up = right.cross(forward).normalize();
        Vec3 origin = casterPos.add(0.0D, owner.getBbHeight() * 0.7D, 0.0D).add(forward.scale(0.4D));
        float range = (float) reach();
        float baseRadius = baseRadius();
        int start = this.getBallStopStripeStart();
        int stop = this.getStripeStop();
        float progress = (float) (lifeTick - start) / (float) Math.max(1, stop - start);
        ParticleOptions particle = AbstractJerotesServant.jerotesParticle("ocean_current_breath",
                ParticleTypes.BUBBLE);
        float speedScale = 0.02F + this.spellLevel * 0.005F;
        for (int i = 0; i < PARTICLE_COUNT; ++i) {
            float depth = Mth.clamp(progress + (this.random.nextFloat() - 0.5F) * 0.3F, 0.0F, 1.0F);
            float radiusAtDepth = baseRadius * depth;
            float angleRad = this.random.nextFloat() * 2.0F * (float) Math.PI;
            float distFromCenter = radiusAtDepth * (float) Math.sqrt(this.random.nextFloat());
            Vec3 radialDir = right.scale(Math.cos(angleRad)).add(up.scale(Math.sin(angleRad)));
            Vec3 point = origin.add(forward.scale(depth * range)).add(radialDir.scale(distFromCenter));
            this.level().addParticle(particle, point.x, point.y, point.z,
                    (this.random.nextFloat() - 0.5F) * speedScale,
                    (this.random.nextFloat() - 0.5F) * speedScale * 0.5F,
                    (this.random.nextFloat() - 0.5F) * speedScale);
        }
    }

    private void spawnBoltParticles() {
        JerotesElementBolt.spawnFan(this.level(), this.caster, (float) reach(), angleDegrees(),
                COLOR_I, COLOR_II, COLOR_III, PARTICLE_COUNT / 4, this.random);
    }

    private float rollDice(int count, int sides) {
        int total = 0;
        for (int i = 0; i < Math.max(1, count); ++i) {
            total += this.random.nextInt(sides) + 1;
        }
        return total;
    }
}
