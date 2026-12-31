package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.api.entities.IShielded;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MobUtil;
import cn.blockforge.generated.goetysupreme.util.MagicDamage;
import cn.blockforge.generated.goetysupreme.util.ScorchbackCombatMath;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractBulwarkGuard extends Summoned implements IShielded {
    // 基础属性与战斗数值改由 BulwarkGuardServantConfig 提供（用户 2026-12-08）：
    // max_health / attack_damage / movement_speed / armor / armor_toughness /
    // knockback_resistance / follow_range / shield_health / attack_knockback /
    // target_speed_multiplier / charge_speed_multiplier / charge_cooldown_ticks /
    // charge_max_ticks / attack_range / charge_attack_range /
    // charge_damage_multiplier / scaling_base_attack_damage
    private static final int ATTACK_HIT_TICK = 7;
    private static final int ATTACK_ANIMATION_TICKS = 18;
    private static final int ATTACK_BROKEN_ANIMATION_TICKS = 20;
    private static final int CHARGE_END_ANIMATION_TICKS = 18;
    private static final int SHIELD_BREAK_TICKS = 30;
    private static final int CHARGE_PURSUIT_TICKS = 200;
    private static final double CHARGE_MIN_DISTANCE = 10.0D;
    private static final UUID OLD_TARGET_SPEED_UUID =
            UUID.fromString("9c2f4a71-3d58-4e6b-8a17-5b0d2c4e9f31");
    private static final EntityDataAccessor<Boolean> DATA_SHIELD =
            SynchedEntityData.defineId(AbstractBulwarkGuard.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_SHIELD_HEALTH =
            SynchedEntityData.defineId(AbstractBulwarkGuard.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_CHARGING =
            SynchedEntityData.defineId(AbstractBulwarkGuard.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_CHARGE_YAW =
            SynchedEntityData.defineId(AbstractBulwarkGuard.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> DATA_ACTION =
            SynchedEntityData.defineId(AbstractBulwarkGuard.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> DATA_COMBAT =
            SynchedEntityData.defineId(AbstractBulwarkGuard.class, EntityDataSerializers.BOOLEAN);
    public static final byte ACTION_NONE = 0;
    public static final byte ACTION_ATTACK = 1;
    public static final byte ACTION_BREAK = 2;
    public static final byte ACTION_CHARGE = 3;
    public static final byte ACTION_CHARGE_END = 4;
    public final AnimationState walkAnimation = new AnimationState();
    public final AnimationState walkBrokenAnimation = new AnimationState();
    public final AnimationState idleAnimation = new AnimationState();
    public final AnimationState idleBrokenAnimation = new AnimationState();
    public final AnimationState idleCombatAnimation = new AnimationState();
    public final AnimationState idleCombatBrokenAnimation = new AnimationState();
    public final AnimationState attackAnimation = new AnimationState();
    public final AnimationState attackBrokenAnimation = new AnimationState();
    public final AnimationState shieldBreakAnimation = new AnimationState();
    public final AnimationState chargeAnimation = new AnimationState();
    public final AnimationState chargeEndAnimation = new AnimationState();
    public final AnimationState stayAnimation = new AnimationState();
    public final AnimationState stayBrokenAnimation = new AnimationState();
    private static final byte BREAK_ELBOW = 5, ATTACK_ELBOW = 6, SPIN = 7, SPIN_STAB = 8;
    public final AnimationState breakElbowAnimation = new AnimationState();
    public final AnimationState attackElbowAnimation = new AnimationState();
    public final AnimationState spinAnimation = new AnimationState();
    public final AnimationState spinStabAnimation = new AnimationState();
    private final java.util.Set<UUID> swept = new java.util.HashSet<>();
    private boolean spinCharge;
    private Vec3 breakthrough;
    private double clearDistance;
    private double glide;

    private boolean shieldGuard() {
        return this instanceof HeartlessBulwarkGuard || this instanceof HeartlessBulwarkGuardServant;
    }

    private Vec3 forwardXZ() {
        double yaw = Math.toRadians(getYRot());
        return new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
    }

    private void lockLine() {
        breakthrough = forwardXZ();
        entityData.set(DATA_CHARGE_YAW, getYRot());
    }

    // 地面摩擦在 travel 内已执行；收势按上一次主动推进速度衰减，避免重复乘摩擦。
    private void coast() {
        stopActionMovement();
        if (horizontalCollision || isPassenger() || isStaying() || isCommanded()) glide = 0;
        if (breakthrough != null && glide > 0) {
            glide *= 0.86D;
            move(net.minecraft.world.entity.MoverType.SELF, breakthrough.scale(glide));
            if (horizontalCollision) glide = 0;
        }
    }

    private void resetLine() {
        breakthrough = null;
        clearDistance = glide = 0;
        swept.clear();
    }

    private void swingSpear() { playSound(ModSounds.VANGUARD_SPEAR.get()); }

    private void closeVisor() {
        if (shieldGuard()) playSound(SoundEvents.ARMOR_EQUIP_NETHERITE);
    }
    private int spinTick = -1;

    private double chargeSpeed() {
        return getAttributeValue(Attributes.MOVEMENT_SPEED)
                * cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.CHARGE_SPEED_MULTIPLIER.get();
    }

    // 第12帧起转，第24帧开始判伤。前摇期间沿地面接近，碰到障碍不瞬移。
    private void approachDuringSpin() {
        LivingEntity target = getTarget();
        if (!canChain(target) || isPassenger() || !hasLineOfSight(target)) return;
        Vec3 delta = new Vec3(target.getX() - getX(), 0, target.getZ() - getZ());
        double dy = target.getY() - getY();
        double range = meleeRange();
        // 距离按 float 同步，收在判定线内一个浮点单位，避免斜向舍入导致挥空。
        double stop = Math.nextDown((float)Math.sqrt(Math.max(0, range * range - dy * dy)));
        double step = Math.min(chargeSpeed(), delta.length() - stop);
        if (step > 0) move(net.minecraft.world.entity.MoverType.SELF, delta.normalize().scale(step));
    }
    private AnimationState lastAnim;

    private static int frame(int index) {
        return (index * 20 + 23) / 24;
    }

    private boolean spinning() {
        return getAction() == SPIN || getAction() == SPIN_STAB;
    }

    private double meleeRange() {
        return cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_RANGE.get();
    }

    private boolean canChain(LivingEntity target) {
        return isAlive() && !hasShield() && !isCommanded() && !isStaying()
                && target != null && canHarm(target);
    }

    private boolean inReach(LivingEntity target) {
        return canChain(target) && distanceToSqr(target) <= meleeRange() * meleeRange() && hasLineOfSight(target);
    }

    private void elbow() {
        if (!isAlive() || hasShield() || isCommanded() || isStaying()) return;
        // 平刺第35→36帧、破盾第39→40帧左腿前踏；服务端按碰撞后的落点判定肘击。
        if (!isPassenger()) {
            double yaw = Math.toRadians(getYRot());
            move(net.minecraft.world.entity.MoverType.SELF, new Vec3(-Math.sin(yaw), 0.0D, Math.cos(yaw)));
        }
        boolean hit = false;
        Vec3 forward = forwardXZ();
        for (LivingEntity target : level().getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(2.0D, 0, 2.0D), this::canHarm)) {
            Vec3 offset = new Vec3(target.getX() - getX(), 0, target.getZ() - getZ());
            // 水平半径 2，夹角 ±60°；贴身重叠允许命中。
            if (offset.lengthSqr() > 4.0D || forward.dot(offset) < offset.length() * 0.5D
                    || !hasLineOfSight(target)) continue;
            double dy = target.getDeltaMovement().y;
            if (!target.hurt(getServantAttack(), (float)(getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5D))) continue;
            hit = true;
            target.knockback(2.5D, getX() - target.getX(), getZ() - target.getZ());
            Vec3 velocity = target.getDeltaMovement();
            target.setDeltaMovement(velocity.x, dy, velocity.z);
            target.hurtMarked = true;
        }
        if (hit) playSound(SoundEvents.ANVIL_LAND, 1.4F, 0.7F);
    }

    private List<LivingEntity> sweepTargets() {
        double range = meleeRange();
        return level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(range),
                e -> distanceToSqr(e) <= range * range && canHarm(e) && hasLineOfSight(e));
    }

    private void beginSpin() {
        chargeTick = -1;
        setCharging(false);
        stopActionMovement();
        swept.clear();
        spinTick = frame(12) - 1; // 本刻 goal 结束后 aiStep 还会推进一次。
        setAction(SPIN);
    }

    private void tickSpin() {
        stopActionMovement();
        if (!isCommanded() && !isStaying() && !hasShield()) {
            ++spinTick;
            if (spinTick < frame(24)) approachDuringSpin();
            if (spinTick == frame(24)) {
                lockLine();
                if (inReach(getTarget()) && random.nextBoolean()) setAction(SPIN_STAB);
                if (shieldGuard()) playSound(ModSounds.OBSIDIAN_CLAYMORE_SWING.get(), 2.0F, 1.0F);
            }
            if (spinTick > frame(31) && breakthrough != null) {
                coast();
                if (getAction() == SPIN_STAB && spinTick >= frame(36)) {
                    resetLine();
                    faceAttackTarget();
                }
            }
            if (spinTick >= frame(24) && spinTick <= frame(31)) {
                if (breakthrough != null && !isPassenger()) {
                    glide = chargeSpeed();
                    move(net.minecraft.world.entity.MoverType.SELF, breakthrough.scale(glide));
                    if (horizontalCollision) glide = 0;
                }
                boolean hit = false;
                for (LivingEntity victim : sweepTargets()) {
                    if (swept.add(victim.getUUID()) && victim.hurt(getServantAttack(), (float)getAttributeValue(Attributes.ATTACK_DAMAGE))) {
                        onBulwarkHit(victim);
                        hit = true;
                    }
                }
                if (hit) playSound(ModSounds.PIKER_PIKE.get(), 1.0F, 0.9F);
            }
            if (getAction() == SPIN_STAB && spinTick == frame(44)) swingSpear();
            if (getAction() == SPIN_STAB && spinTick == frame(47) && inReach(getTarget())) performStab();
            if (spinTick < frame(getAction() == SPIN_STAB ? 60 : 48)) return;
        }
        resetLine();
        spinTick = -1;
        setAction(ACTION_NONE);
    }

    private void chainCharge() {
        LivingEntity target = getTarget();
        if (canChain(target) && (getAction() != ACTION_BREAK || hasLineOfSight(target))) {
            beginCharge();
        } else {
            if (isStaying() || isCommanded()) chargeAfterShieldBreak = false;
            setAction(ACTION_NONE);
        }
    }
    private int attackTick = -1;
    private int breakTick = -1;
    private int chargeTick = -1;
    private int chargeEndTick = -1;
    private int chargeCooldown;
    private int chargePursuitTicks;
    private LivingEntity chargePursuitTarget;
    private boolean chargeAfterShieldBreak;
    private float shieldDamageRemainder;

    protected AbstractBulwarkGuard(EntityType<? extends AbstractBulwarkGuard> type, Level level) {
        super(type, level);
        this.setMaxUpStep(1.0F);
        this.setPersistenceRequired();
        this.xpReward = 15;
    }

    @Override
    public double getFollowSpeed() {
        return cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.TARGET_SPEED_MULTIPLIER.get();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.MAX_HEALTH.get())
                .add(Attributes.ARMOR,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ARMOR.get())
                .add(Attributes.ARMOR_TOUGHNESS,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ARMOR_TOUGHNESS.get())
                .add(Attributes.MOVEMENT_SPEED,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.MOVEMENT_SPEED.get())
                .add(Attributes.ATTACK_DAMAGE,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_DAMAGE.get())
                .add(Attributes.ATTACK_KNOCKBACK,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_KNOCKBACK.get())
                .add(Attributes.KNOCKBACK_RESISTANCE,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.KNOCKBACK_RESISTANCE.get())
                .add(Attributes.FOLLOW_RANGE,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.FOLLOW_RANGE.get());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SHIELD, true);
        this.entityData.define(DATA_SHIELD_HEALTH,
                cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.SHIELD_HEALTH.get());
        this.entityData.define(DATA_CHARGING, false);
        this.entityData.define(DATA_CHARGE_YAW, 0.0F);
        this.entityData.define(DATA_ACTION, ACTION_NONE);
        this.entityData.define(DATA_COMBAT, false);
    }

    @Override
    public boolean hasShield() {
        return this.entityData.get(DATA_SHIELD);
    }

    @Override
    public void setShield(boolean shield) {
        boolean repaired = shield && !this.hasShield();
        this.entityData.set(DATA_SHIELD, shield);
        if (shield) {
            this.chargePursuitTicks = 0;
            this.chargePursuitTarget = null;
            this.chargeAfterShieldBreak = false;
        }
        if (repaired && !this.level().isClientSide) {
            spinTick = -1;
            resetLine();
            this.attackTick = -1;
            this.breakTick = -1;
            this.chargeTick = -1;
            this.chargeEndTick = -1;
            this.setCharging(false);
            this.setAction(ACTION_NONE);
        }
        this.updateKnockbackResistance();
    }

    @Override
    public int getShieldHealth() {
        return this.entityData.get(DATA_SHIELD_HEALTH);
    }

    @Override
    public void setShieldHealth(int shieldHealth) {
        this.entityData.set(DATA_SHIELD_HEALTH, Mth.clamp(shieldHealth, 0, this.getMaxShieldHealth()));
        this.shieldDamageRemainder = 0.0F;
    }

    @Override
    public int getMaxShieldHealth() {
        return cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.SHIELD_HEALTH.get();
    }

    @Override
    public boolean isShieldRepair(ItemStack stack) {
        return stack.is(com.Polarice3.Goety.common.items.ModItems.CURSED_METAL_INGOT.get());
    }

    @Override
    public void addShieldedData(CompoundTag tag) {
        tag.putBoolean("HasShield", this.hasShield());
        tag.putInt("ShieldHealth", this.getShieldHealth());
        tag.putFloat("ShieldDamageRemainder", this.shieldDamageRemainder);
        tag.putInt("ChargeCooldown", this.chargeCooldown);
        tag.putBoolean("ChargeAfterShieldBreak", this.chargeAfterShieldBreak);
    }

    @Override
    public void readShieldedData(CompoundTag tag) {
        if (tag.contains("HasShield")) {
            this.setShield(tag.getBoolean("HasShield"));
        }
        if (tag.contains("ShieldHealth")) {
            this.setShieldHealth(tag.getInt("ShieldHealth"));
        }
        this.shieldDamageRemainder = Mth.clamp(tag.getFloat("ShieldDamageRemainder"), 0.0F, 1.0F);
        this.chargeCooldown = Math.max(0, tag.getInt("ChargeCooldown"));
        this.chargeAfterShieldBreak = !this.hasShield() && tag.getBoolean("ChargeAfterShieldBreak");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.addShieldedData(tag);
        tag.putInt("AttackTick", this.attackTick);
        tag.putByte("BulwarkAction", getAction());
        tag.putInt("BreakTick", this.breakTick);
        tag.putInt("ChargeTick", this.chargeTick);
        if (isCharging()) tag.putBoolean("BulwarkSpinCharge", spinCharge);
        if (isCharging() && breakthrough != null) {
            tag.putFloat("GuardLineYaw", entityData.get(DATA_CHARGE_YAW));
            tag.putDouble("GuardLineLeft", clearDistance);
            var hits = new net.minecraft.nbt.ListTag();
            for (UUID id : swept) hits.add(net.minecraft.nbt.NbtUtils.createUUID(id));
            tag.put("GuardLineHits", hits);
        }
        tag.putInt("ChargeEndTick", this.chargeEndTick);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.readShieldedData(tag);
        spinCharge = tag.getBoolean("BulwarkSpinCharge");
        ItemStack oldHead = getItemBySlot(EquipmentSlot.HEAD);
        if (!oldHead.isEmpty()) {
            if (!oldHead.is(Items.NETHERITE_HELMET) || oldHead.hasTag()) returnedHead = oldHead;
            super.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        }
        if (getAttribute(Attributes.ARMOR).getBaseValue() == 12.0D)
            getAttribute(Attributes.ARMOR).setBaseValue(cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ARMOR.get());
        if (getAttribute(Attributes.ARMOR_TOUGHNESS).getBaseValue() == 5.0D)
            getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ARMOR_TOUGHNESS.get());
        this.attackTick = tag.contains("AttackTick") ? tag.getInt("AttackTick") : -1;
        this.breakTick = tag.contains("BreakTick") ? tag.getInt("BreakTick") : -1;
        this.chargeTick = tag.contains("ChargeTick") ? tag.getInt("ChargeTick") : -1;
        this.chargeEndTick = tag.contains("ChargeEndTick") ? tag.getInt("ChargeEndTick") : -1;
        this.setCharging(!this.hasShield() && this.chargeTick >= 0);
        resetLine();
        if (isCharging() && !spinCharge && tag.contains("GuardLineYaw")) {
            setYRot(tag.getFloat("GuardLineYaw"));
            lockLine();
            clearDistance = tag.getDouble("GuardLineLeft");
            for (var id : tag.getList("GuardLineHits", net.minecraft.nbt.Tag.TAG_INT_ARRAY))
                swept.add(net.minecraft.nbt.NbtUtils.loadUUID(id));
        }
        this.setAction(this.isStunned() ? ACTION_BREAK : this.isCharging() ? ACTION_CHARGE
                : this.chargeEndTick >= 0 ? ACTION_CHARGE_END : this.attackTick >= 0 ? ACTION_ATTACK : ACTION_NONE);
        byte savedAction = tag.getByte("BulwarkAction");
        if (!hasShield() && ((breakTick >= 0 && savedAction == BREAK_ELBOW)
                || (attackTick >= 0 && savedAction == ATTACK_ELBOW))) setAction(savedAction);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(OLD_TARGET_SPEED_UUID);
        }
        this.updateKnockbackResistance();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || MagicDamage.isMagic(source) || source.is(DamageTypeTags.IS_FIRE) || !this.hasShield()) {
            return super.hurt(source, amount);
        }
        if (this.level().isClientSide || !this.isAlive() || !(amount > 0.0F)
                || this.isInvulnerableTo(source)) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (attacker != null && (attacker == this.getTrueOwner()
                || this.isAlliedTo(attacker) || attacker.isAlliedTo(this))) {
            return false;
        }
        if (attacker instanceof LivingEntity living && source.getDirectEntity() == attacker
                && (living.getMainHandItem().getItem() instanceof AxeItem
                || living.getOffhandItem().getItem() instanceof AxeItem)) {
            this.breakShieldNow();
            return false;
        }
        float reducedAmount = amount;
        if (!source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            reducedAmount = CombatRules.getDamageAfterAbsorb(amount,
                    (float) this.getArmorValue(),
                    (float) this.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
        }
        float accumulated = reducedAmount + this.shieldDamageRemainder;
        if (accumulated >= this.getShieldHealth()) {
            this.breakShieldNow();
        } else {
            int spent = Mth.floor(accumulated);
            this.setShieldHealth(this.getShieldHealth() - spent);
            this.shieldDamageRemainder = accumulated - spent;
            this.playSound(SoundEvents.SHIELD_BLOCK, 1.0F, 1.0F);
        }
        if (attacker instanceof LivingEntity living && this.canHarm(living)) {
            this.setLastHurtByMob(living);
        }
        return false;
    }

    public void breakShieldNow() {
        if (this.level().isClientSide || !this.hasShield()) {
            return;
        }
        this.setShield(false);
        this.setShieldHealth(0);
        this.attackTick = -1;
        this.chargeTick = -1;
        this.chargeEndTick = -1;
        this.setCharging(false);
        this.breakTick = 0;
        this.chargeAfterShieldBreak = true;
        this.getNavigation().stop();
        this.setAction(inReach(getTarget()) ? BREAK_ELBOW : ACTION_BREAK);
        this.playSound(ModSounds.SHIELD_BREAK.get(), 1.5F, 1.0F);
    }

    private void updateKnockbackResistance() {
        AttributeInstance resistance = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (resistance != null) {
            resistance.setBaseValue(this.hasShield() || this.isCharging() ? 1.0D
                    : cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.KNOCKBACK_RESISTANCE.get());
        }
    }

    @Override
    public void knockback(double strength, double x, double z) {
        if (!this.hasShield() && !this.isCharging()) {
            super.knockback(strength, x, z);
        }
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDeadOrDying();
    }

    public byte getAction() {
        return this.entityData.get(DATA_ACTION);
    }

    public void setAction(byte action) {
        this.entityData.set(DATA_ACTION, action);
    }

    public boolean isCharging() {
        return this.entityData.get(DATA_CHARGING);
    }

    public void setCharging(boolean charging) {
        this.entityData.set(DATA_CHARGING, charging);
        this.updateKnockbackResistance();
    }

    private boolean idleLookAllowed() {
        if (isFollowingOwner())
            return getAction() == ACTION_NONE && getTarget() == null;
        return getAction() == ACTION_NONE && getTarget() == null && getNavigation().isDone() && !isMoving();
    }

    private boolean isFollowingOwner() {
        return this instanceof HeartlessBulwarkGuardServant && getTrueOwner() != null && isFollowing();
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new BulwarkChargeGoal(this));
        this.goalSelector.addGoal(1, new BulwarkMeleeGoal(this));
        this.goalSelector.addGoal(4, new BulwarkApproachGoal(this));
        boolean servant = this instanceof HeartlessBulwarkGuardServant;
        if (servant) {
            this.goalSelector.addGoal(7, new cn.blockforge.generated.goetysupreme.ai.ServantWanderGoal(
                    this, 0.8D, 0.001F, () -> getAction() == ACTION_NONE && getTarget() == null
                            && !isFollowingOwner()));
        } else {
            this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        }
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, servant ? 16.0F : 8.0F,
                servant ? 1.0F : LookAtPlayerGoal.DEFAULT_PROBABILITY) {
            @Override public boolean canUse() { return idleLookAllowed() && super.canUse(); }
            @Override public boolean canContinueToUse() { return idleLookAllowed() && super.canContinueToUse(); }
        });
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this) {
            @Override public boolean canUse() { return !isFollowingOwner() && idleLookAllowed() && super.canUse(); }
            @Override public boolean canContinueToUse() { return !isFollowingOwner() && idleLookAllowed() && super.canContinueToUse(); }
        });
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            this.tickClientAnimations();
            return;
        }
        if (!this.isAlive()) {
            return;
        }
        this.updateChargePursuit();
        LivingEntity target = this.getTarget();
        this.entityData.set(DATA_COMBAT, target != null && target.isAlive());
        if (this.hasAttackFacing()) {
            this.faceAttackTarget();
        }
        if (this.chargeCooldown > 0) {
            --this.chargeCooldown;
        }
        if (spinning()) {
            tickSpin();
        } else if (this.breakTick >= 0) {
            this.stopActionMovement();
            ++this.breakTick;
            if (getAction() == ACTION_BREAK && breakTick <= frame(18) && inReach(target)) setAction(BREAK_ELBOW);
            boolean combo = getAction() == BREAK_ELBOW;
            if (combo && breakTick == frame(28)) closeVisor();
            if (combo && breakTick == frame(40)) elbow();
            if (breakTick >= (combo ? frame(52) : SHIELD_BREAK_TICKS)) {
                this.breakTick = -1;
                chainCharge();
            }
        } else if (this.chargeEndTick >= 0) {
            coast();
            if (++this.chargeEndTick >= CHARGE_END_ANIMATION_TICKS) {
                resetLine();
                this.chargeEndTick = -1;
                this.setAction(ACTION_NONE);
            }
        } else if (this.attackTick >= 0) {
            this.stopActionMovement();
            ++this.attackTick;
            if (attackTick == 1) swingSpear();
            if (this.attackTick == ATTACK_HIT_TICK) {
                this.performStab();
            }
            boolean combo = getAction() == ATTACK_ELBOW;
            if (combo && attackTick == frame(11)) closeVisor();
            if (combo && attackTick == frame(36)) elbow();
            int length = combo ? frame(48) : this.hasShield() ? ATTACK_ANIMATION_TICKS : ATTACK_BROKEN_ANIMATION_TICKS;
            if (this.attackTick >= length || (combo && (isStaying() || isCommanded()))) {
                this.attackTick = -1;
                if (combo) chainCharge();
                else this.setAction(ACTION_NONE);
            }
        }
    }

    private boolean hasAttackFacing() {
        byte action = this.getAction();
        return action == ACTION_ATTACK || action == ACTION_CHARGE || action == ACTION_CHARGE_END
                || action == BREAK_ELBOW || action == ATTACK_ELBOW || spinning();
    }

    private void faceAttackTarget() {
        if (breakthrough != null) {
            setYRot(entityData.get(DATA_CHARGE_YAW));
            return;
        }
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            MobUtil.instaLook(this, target);
            if (shieldGuard() && (getAction() == ACTION_ATTACK || getAction() == ATTACK_ELBOW
                    || (getAction() == SPIN_STAB && spinTick >= frame(36)))) {
                double dx = target.getX() - getX(), dz = target.getZ() - getZ();
                setXRot((float) -Math.toDegrees(Mth.atan2(target.getEyeY() - getEyeY(), Math.hypot(dx, dz))));
            }
            if (this.isCharging() && !this.level().isClientSide) {
                this.entityData.set(DATA_CHARGE_YAW, this.getYRot());
            }
        }
    }

    @Override
    public float tickHeadTurn(float yaw, float speed) {
        if (this.hasAttackFacing()) {
            if (this.isCharging()) {
                if (this.level().isClientSide) {
                    this.setYRot(this.entityData.get(DATA_CHARGE_YAW));
                } else {
                    this.faceAttackTarget();
                }
            }
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
            return speed;
        }
        float result = super.tickHeadTurn(yaw, speed);
        // 追击时由原版控制器决定实际方向；只平滑客户端身体的节点转角，不反写导航或服务端判定。
        if (level().isClientSide && entityData.get(DATA_COMBAT) && getAction() == ACTION_NONE
                && isAlive() && !isPassenger() && isMoving()) {
            yBodyRot = com.Polarice3.Goety.common.entities.ai.path.MonstrosityBodyRotControl.approach(
                    yBodyRot, yBodyRotO, getMaxHeadYRot());
        }
        return result;
    }

    @Override
    public void travel(Vec3 movement) {
        if (this.isCharging()) {
            if (!this.level().isClientSide) {
                this.faceAttackTarget();
            }
            super.travel(Vec3.ZERO);
        } else {
            super.travel(movement);
        }
    }

    private void stopActionMovement() {
        this.getNavigation().stop();
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(0.0D, motion.y, 0.0D);
        this.setSpeed(0.0F);
    }

    public boolean isStunned() {
        return this.breakTick >= 0;
    }

    private void updateChargePursuit() {
        LivingEntity target = this.getTarget();
        if (!this.isAlive() || this.hasShield() || this.isCharging() || this.isStunned()
                || spinning() || this.chargeEndTick >= 0 || this.isStaying() || this.isCommanded()
                || target == null || !this.canHarm(target)) {
            this.chargePursuitTicks = 0;
            this.chargePursuitTarget = null;
            return;
        }
        if (this.chargePursuitTarget != target) {
            this.chargePursuitTarget = target;
            this.chargePursuitTicks = 0;
        }
        if (this.chargePursuitTicks < CHARGE_PURSUIT_TICKS) {
            ++this.chargePursuitTicks;
        }
    }

    public boolean canStartCharge() {
        LivingEntity target = this.getTarget();
        return !this.hasShield() && this.getAction() == ACTION_NONE
                && (this.chargeAfterShieldBreak || this.chargeCooldown <= 0) && !this.isStunned() && !this.isCommanded()
                && !this.isStaying() && target != null && this.canHarm(target)
                && ((this.chargePursuitTarget == target && this.chargePursuitTicks >= CHARGE_PURSUIT_TICKS)
                        || ((this.chargeAfterShieldBreak || this.distanceTo(target) > CHARGE_MIN_DISTANCE)
                                && this.hasLineOfSight(target)));
    }

    public void startCharge() {
        if (!this.canStartCharge()) {
            return;
        }
        beginCharge();
    }

    private void beginCharge() {
        this.chargeCooldown =
                cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.CHARGE_COOLDOWN_TICKS.get();
        this.chargePursuitTicks = 0;
        this.chargePursuitTarget = null;
        this.chargeAfterShieldBreak = false;
        resetLine();
        spinCharge = random.nextBoolean();
        this.chargeTick = 0;
        this.getNavigation().stop();
        this.setCharging(true);
        this.setAction(ACTION_CHARGE);
        this.faceAttackTarget();
    }

    public void tickCharge() {
        if (!this.isCharging() || this.chargeTick < 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (!isAlive() || isStaying() || isCommanded() || isPassenger()
                || (chargeTick > 0 && horizontalCollision)
                || (breakthrough == null && (target == null || !canHarm(target)))) {
            glide = 0;
            endCharge();
            return;
        }
        if (chargeTick >= cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.CHARGE_MAX_TICKS.get()) {
            endCharge();
            return;
        }
        double speed = chargeSpeed();
        if (spinCharge && hasLineOfSight(target)
                && distanceTo(target) <= meleeRange() + speed * (frame(24) - frame(12))) {
            beginSpin();
            return;
        }
        ++chargeTick;
        faceAttackTarget();
        Vec3 direction = breakthrough == null ? forwardXZ() : breakthrough;
        double reach = cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.CHARGE_ATTACK_RANGE.get();
        if (!spinCharge && chargeTick == 1) swingSpear();
        if (!spinCharge) {
            // 以队列中最后一个新目标的实际位置为界，离开阵列才收势，不追赶已被撞飞的目标。
            boolean hit = false;
            for (LivingEntity living : level().getEntitiesOfClass(LivingEntity.class,
                    getBoundingBox().expandTowards(direction.scale(reach)), this::canHarm)) {
                Vec3 offset = living.position().subtract(position());
                double along = offset.dot(direction);
                double side = Math.abs(offset.x * direction.z - offset.z * direction.x);
                double halfWidth = (living.getBbWidth() + getBbWidth()) / 2.0D;
                // 斜向冲阵时剔除轴对齐包围盒的两个多余侧角。
                if (along < 0 || along > reach + halfWidth || side > halfWidth
                        || swept.contains(living.getUUID()) || !hasLineOfSight(living)) continue;
                swept.add(living.getUUID());
                if (breakthrough == null) lockLine();
                clearDistance = Math.max(clearDistance, along + halfWidth);
                if (living.hurt(this.getServantAttack(),
                        (float) (this.getAttributeValue(Attributes.ATTACK_DAMAGE)
                                * cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.CHARGE_DAMAGE_MULTIPLIER.get()))) {
                    hit = true;
                    onBulwarkHit(living);
                    Vec3 push = position().subtract(direction.scale(ScorchbackCombatMath.CHARGE_KNOCKBACK_ORIGIN))
                            .subtract(living.position());
                    MobUtil.forcefulKnockBack(living, getAttributeValue(Attributes.ATTACK_KNOCKBACK) * 0.5D,
                            push.x, push.z, 0.5D);
                }
            }
            if (hit) {
                this.playSound(ModSounds.PIKER_PIKE.get(), 1.0F, 0.9F);
            }
            if (breakthrough != null) {
                if (clearDistance <= 0) {
                    endCharge();
                    return;
                }
                clearDistance -= speed;
                glide = speed;
            }
        }
        setDeltaMovement(direction.x * speed, getDeltaMovement().y, direction.z * speed);
    }

    public void endCharge() {
        if (!this.isCharging()) {
            return;
        }
        this.chargeTick = -1;
        this.setCharging(false);
        this.stopActionMovement();
        this.chargeEndTick = 0;
        this.setAction(ACTION_CHARGE_END);
    }

    public void doBulwarkAttack() {
        if (this.getAction() != ACTION_NONE || this.isStunned()
                || this.chargeAfterShieldBreak || this.canStartCharge()) {
            return;
        }
        this.attackTick = 0;
        this.getNavigation().stop();
        this.setAction(!hasShield() && chargeCooldown <= 0 && canChain(getTarget()) && random.nextBoolean()
                ? ATTACK_ELBOW : ACTION_ATTACK);
        this.faceAttackTarget();
    }

    private float scaledDamage(float damage) {
        return (float) (damage * this.getAttributeValue(Attributes.ATTACK_DAMAGE)
                / cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.SCALING_BASE_ATTACK_DAMAGE.get());
    }

    private boolean canHarm(LivingEntity living) {
        return living != this && living.isAlive() && living.isPickable()
                && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(living)
                && living != this.getTrueOwner() && !this.isAlliedTo(living)
                && !living.isAlliedTo(this) && this.canAttack(living);
    }

    private List<LivingEntity> attackTargets(double range) {
        Vec3 look = this.getViewVector(1.0F);
        AABB area = this.getBoundingBox().expandTowards(look.scale(range));
        return this.level().getEntitiesOfClass(LivingEntity.class, area,
                living -> this.canHarm(living) && this.hasLineOfSight(living));
    }

    /** 原版凋灵骷髅近战命中效果。刺击和冲锋逐目标共用，不能在挥空时触发。 */
    protected void onBulwarkHit(LivingEntity target) {
        target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.WITHER,200),this);
    }

    private void performStab() {
        boolean hit = false;
        for (LivingEntity living : this.attackTargets(cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_RANGE.get())) {
            if (living.hurt(this.getServantAttack(), this.scaledDamage(12.0F))) {
                hit=true;
                onBulwarkHit(living);
            }
        }
        if (hit) {
            this.playSound(ModSounds.PIKER_PIKE.get(), 1.0F, 0.9F);
        }
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event == 4 || event == 5 || event == 6) {
            this.handleShieldedEvent(event);
        } else {
            super.handleEntityEvent(event);
        }
    }

    @Override
    public void animateAttack() {
        this.attackAnimation.stop();
        this.attackBrokenAnimation.stop();
        (this.hasShield() ? this.attackAnimation : this.attackBrokenAnimation).start(this.tickCount);
    }

    private int neutralTicks, flourishTicks;
    private boolean neutralShield;
    private boolean specialLeftArm;
    public boolean specialLeftArm() { return specialLeftArm; }

    public void tickClientAnimations() {
        boolean neutral = isAlive() && getAction()==ACTION_NONE && !isCharging() && !isMoving()
                && !isStaying() && !isPassenger() && !entityData.get(DATA_COMBAT);
        if (!neutral || neutralShield!=hasShield()) {
            neutralTicks=flourishTicks=0;
        } else if (flourishTicks>0) {
            --flourishTicks;
        } else if (++neutralTicks >= (hasShield()?45:50)) {
            neutralTicks=0;
            if (getRandom().nextInt(10)==0) {
                flourishTicks=90;
                specialLeftArm=!hasShield() && getType().builtInRegistryHolder().key().location().getNamespace().equals("goety_supreme")
                        && getRandom().nextInt(10)==0;
            }
        }
        neutralShield=hasShield();
        syncAnimationPose();
    }

    // 渲染前允许重新选择同步到客户端的持盾状态，不在渲染帧内重复掷概率。
    public void syncAnimationPose() {
        AnimationState target = this.isAlive() ? this.currentAnimState() : null;
        if (target != this.lastAnim) {
            for (AnimationState state : new AnimationState[]{this.walkAnimation, this.walkBrokenAnimation,
                    this.idleAnimation, this.idleBrokenAnimation, this.idleCombatAnimation,
                    this.idleCombatBrokenAnimation, this.attackAnimation, this.attackBrokenAnimation,
                    this.shieldBreakAnimation, this.chargeAnimation, this.chargeEndAnimation,
                    this.breakElbowAnimation, this.attackElbowAnimation, this.spinAnimation, this.spinStabAnimation,
                    this.stayAnimation, this.stayBrokenAnimation}) {
                state.stop();
            }
            if (target == spinAnimation) target.start(tickCount - frame(12));
            if (target == spinStabAnimation) target.start(tickCount - frame(24));
            if (target == breakElbowAnimation && lastAnim == shieldBreakAnimation) target.start(breakAnimationStart);
            if (target == shieldBreakAnimation) breakAnimationStart = tickCount;
            this.lastAnim = target;
        }
        if (target != null) {
            target.startIfStopped(this.tickCount);
        }
    }

    private int breakAnimationStart;
    public AnimationState currentAnimState() {
        if (getAction() == BREAK_ELBOW) return breakElbowAnimation;
        if (getAction() == ATTACK_ELBOW) return attackElbowAnimation;
        if (getAction() == SPIN) return spinAnimation;
        if (getAction() == SPIN_STAB) return spinStabAnimation;
        if (this.getAction() == ACTION_BREAK) {
            return this.shieldBreakAnimation;
        }
        if (this.isCharging()) {
            return this.chargeAnimation;
        }
        if (this.getAction() == ACTION_CHARGE_END) {
            return this.chargeEndAnimation;
        }
        if (this.getAction() == ACTION_ATTACK) {
            return this.hasShield() ? this.attackAnimation : this.attackBrokenAnimation;
        }
        if (this.isMoving()) {
            return this.hasShield() ? this.walkAnimation : this.walkBrokenAnimation;
        }
        if (this.isStaying() && !this.isPassenger()) {
            return this.hasShield() ? this.stayAnimation : this.stayBrokenAnimation;
        }
        if (this.entityData.get(DATA_COMBAT) || flourishTicks==0 || neutralShield!=hasShield()) {
            return this.hasShield() ? this.idleCombatAnimation : this.idleCombatBrokenAnimation;
        }
        return this.hasShield() ? this.idleAnimation : this.idleBrokenAnimation;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_SKELETON_AMBIENT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return SoundEvents.WITHER_SKELETON_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        this.playSound(SoundEvents.WITHER_SKELETON_STEP, 0.15F, 1.0F);
    }

    @Override
    public net.minecraft.sounds.SoundSource getSoundSource() {
        return net.minecraft.sounds.SoundSource.HOSTILE;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
        return effect.getEffect() != net.minecraft.world.effect.MobEffects.WITHER && super.canBeAffected(effect);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType spawnType, SpawnGroupData spawnGroupData, CompoundTag tag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData, tag);
        super.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        this.setShield(true);
        this.setShieldHealth(
                cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.SHIELD_HEALTH.get());
        this.updateKnockbackResistance();
        return data;
    }

    private ItemStack returnedHead = ItemStack.EMPTY;

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (!level().isClientSide && !returnedHead.isEmpty()) {
            spawnAtLocation(returnedHead);
            returnedHead = ItemStack.EMPTY;
        }
    }

    @Override
    public boolean canHoldItem(ItemStack stack) {
        return net.minecraft.world.entity.Mob.getEquipmentSlotForItem(stack) != EquipmentSlot.HEAD && super.canHoldItem(stack);
    }

    @Override
    public boolean canTakeItem(ItemStack stack) {
        return net.minecraft.world.entity.Mob.getEquipmentSlotForItem(stack) != EquipmentSlot.HEAD && super.canTakeItem(stack);
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.HEAD || stack.isEmpty()) super.setItemSlot(slot, stack);
    }

    static final class BulwarkMeleeGoal extends Goal {
        private final AbstractBulwarkGuard guard;

        BulwarkMeleeGoal(AbstractBulwarkGuard guard) {
            this.guard = guard;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            byte action = this.guard.getAction();
            return action == ACTION_ATTACK || action == ACTION_BREAK || action == ACTION_CHARGE_END
                    || action == BREAK_ELBOW || action == ATTACK_ELBOW || guard.spinning();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse() && this.guard.isAlive();
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }

        @Override
        public void tick() {
            this.guard.getNavigation().stop();
            LivingEntity target = this.guard.getTarget();
            if (target != null && target.isAlive()) {
                if (this.guard.hasAttackFacing()) {
                    this.guard.faceAttackTarget();
                } else {
                    this.guard.getLookControl().setLookAt(target,
                            this.guard.getMaxHeadYRot(), this.guard.getMaxHeadXRot());
                }
            }
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
    }

    static final class BulwarkApproachGoal extends MeleeAttackGoal {
        private final AbstractBulwarkGuard guard;

        BulwarkApproachGoal(AbstractBulwarkGuard guard) {
            super(guard, cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.TARGET_SPEED_MULTIPLIER.get(), true);
            this.guard = guard;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.guard.getTarget();
            return target != null && this.guard.canHarm(target) && !this.guard.isStunned()
                    && !this.guard.isCharging() && !guard.spinning() && this.guard.chargeEndTick < 0
                    && this.guard.attackTick < 0
                    && ((!this.guard.isCommanded() && !this.guard.isStaying())
                            || this.guard.attackTargets(cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_RANGE.get()).contains(target))
                    && !this.guard.canStartCharge() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.guard.getTarget();
            return target != null && this.guard.canHarm(target) && !this.guard.isStunned()
                    && !this.guard.isCharging() && !guard.spinning() && this.guard.chargeEndTick < 0
                    && this.guard.attackTick < 0
                    && ((!this.guard.isCommanded() && !this.guard.isStaying())
                            || this.guard.attackTargets(cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_RANGE.get()).contains(target))
                    && !this.guard.canStartCharge() && super.canContinueToUse();
        }

        @Override
        public void tick() {
            LivingEntity target = this.guard.getTarget();
            if (this.guard.isStaying() || this.guard.isCommanded()) {
                this.guard.getNavigation().stop();
                if (target != null) {
                    this.guard.getLookControl().setLookAt(target,
                            this.guard.getMaxHeadYRot(), this.guard.getMaxHeadXRot());
                    this.checkAndPerformAttack(target, this.guard.distanceToSqr(target));
                }
            } else {
                super.tick();
            }
        }

        @Override
        protected double getAttackReachSqr(LivingEntity target) {
            return cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_RANGE.get()
                    * cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_RANGE.get()
                    + target.getBbWidth();
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target, double distanceSquared) {
            if (this.isTimeToAttack() && !this.guard.chargeAfterShieldBreak
                    && this.guard.getAction() == ACTION_NONE
                    && this.guard.attackTargets(cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_RANGE.get()).contains(target)) {
                this.guard.doBulwarkAttack();
                this.resetAttackCooldown();
            }
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
    }

    static final class BulwarkChargeGoal extends Goal {
        private final AbstractBulwarkGuard guard;

        BulwarkChargeGoal(AbstractBulwarkGuard guard) {
            this.guard = guard;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.guard.isCharging() || this.guard.canStartCharge();
        }

        @Override
        public void start() {
            this.guard.startCharge();
        }

        @Override
        public void tick() {
            this.guard.tickCharge();
        }

        @Override
        public boolean canContinueToUse() {
            return this.guard.isCharging() && this.guard.isAlive();
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }

        @Override
        public void stop() {
            this.guard.endCharge();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
    }
}
