package cn.blockforge.generated.goetysupreme.entity;

import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

import cn.blockforge.generated.goetysupreme.config.JerotesVillageServantConfig;
import cn.blockforge.generated.goetysupreme.util.ServantFaction;
import cn.blockforge.generated.goetysupreme.util.ServantTargetRules;

/**
 * 蛇龙弩台（仆从版）。
 *
 * <p>逐项对照 J 村 1.1.6 {@code SerponCrossbowTurretEntity}（{@code entity/Other/Machine/SerponCrossbowTurretEntity.java}）：
 * 固定不可移动（{@code MOVEMENT_SPEED = 0}）、乘客按左键蓄力、{@code loadTick >= 40} 发射、冷却到负数、
 * 快速装填加速、多重射击三连、穿透等级、发射速度 4.5，全部照搬。
 *
 * <p>与本体不同的两处（用户口径）：
 * <ol>
 *   <li><b>无自主 AI</b>：{@code goalSelector}/{@code targetSelector} 全清，不会自己找目标；</li>
 *   <li><b>活力核心激活索敌</b>：主人右键消耗 1 个 {@code goety:animation_core} 后进入「自主索敌」，
 *       每 10 刻在 24 格内挑一个敌对目标，然后按玩家驾驶的同一套蓄力/发射逻辑自动射击。
 *       只开启不关闭，重复右键只提示。</li>
 * </ol>
 */
public class SerponCrossbowTurretServant extends AbstractJerotesServant implements Saddleable, net.minecraft.world.entity.PlayerRideable {

    /** 主动攻击范围：按用户补充提升到 32 格。 */
    public static final double AUTO_TARGET_RANGE = 32.0D;

    private static final EntityDataAccessor<Float> LOAD_TICK =
            SynchedEntityData.defineId(SerponCrossbowTurretServant.class, EntityDataSerializers.FLOAT);

    private static final EntityDataAccessor<Integer> PIERCING_LEVEL =
            SynchedEntityData.defineId(SerponCrossbowTurretServant.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Integer> QUICK_CHARGE_LEVEL =
            SynchedEntityData.defineId(SerponCrossbowTurretServant.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Integer> MULTISHOT_LEVEL =
            SynchedEntityData.defineId(SerponCrossbowTurretServant.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Boolean> AUTO_TARGETING =
            SynchedEntityData.defineId(SerponCrossbowTurretServant.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Integer> ANIM_STATE =
            SynchedEntityData.defineId(SerponCrossbowTurretServant.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Integer> ANIM_TICK =
            SynchedEntityData.defineId(SerponCrossbowTurretServant.class, EntityDataSerializers.INT);

    /** 照 J 村：发射动画状态（客户端本地）。 */
    public final AnimationState fireAnimationState = new AnimationState();
    /** 照 J 村：蓄力动画状态（客户端本地）。 */
    public final AnimationState chargeAnimationState = new AnimationState();
    /** 照 J 村：平滑后的蓄力进度，给模型定帧用。 */
    public float attackAnimProgress;
    public float thisTickRenderTime;
    public float lastTickRenderTime = 6.0F;

    /** 蓄力上限：J 村 {@code Math.min(50, ...)}（:451）。 */
    private static final float MAX_LOAD_TICK = 50.0F;

    /** 发射门限：J 村 {@code getLoadTick() >= 40}（:495）。 */
    private static final float SHOOT_LOAD_TICK = 40.0F;

    /** 发射后冷却：J 村 {@code Math.min(-5, quickCharge*5 - 30)}（:497）。 */
    private static final float SHOOT_COOLDOWN = -5.0F;

    /** 箭速：J 村 {@code shoot(..., 4.5f, 0)}（:540）。 */
    private static final float ARROW_SPEED = 4.5F;

    /** 索敌重扫间隔。 */
    private static final int TARGET_SCAN_INTERVAL = 10;

    private int soundTick;
    private int targetScanCooldown;

    public SerponCrossbowTurretServant(EntityType<? extends SerponCrossbowTurretServant> entityType, Level level) {
        super(entityType, level);
        this.setMaxUpStep(0.0F);
        this.setPersistenceRequired();
        // 用户口径：行为模式固定「待命」（只影响 Jade 显示，不影响活力核心激活后的自动射击）。
        this.setStaying(true);
    }

    /** 魔杖左键切换自主索敌。 */
    @Override
    public void updateMoveMode(Player player) {
        if (this.level().isClientSide || player == null || this.getTrueOwner() != player) {
            return;
        }
        boolean enabled = !this.isAutoTargeting();
        this.setAutoTargeting(enabled);
        this.playSound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED, 1.0F, 1.0F);
        player.displayClientMessage(Component.translatable(
                enabled ? "message.goety_supreme.serpon_crossbow_turret.autotarget_on"
                        : "message.goety_supreme.serpon_crossbow_turret.autotarget_off"), true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.MAX_HEALTH, 50.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, AUTO_TARGET_RANGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.7D);
    }

    @Override
    public String servantTexturePath() {
        return "textures/entity/serpon/serpon_crossbow_turret.png";
    }

    @Override
    public JerotesVillageServantConfig.Section configSection() {
        return JerotesVillageServantConfig.SERPON_CROSSBOW_TURRET;
    }

    @Override
    public void equipDefaultGear(RandomSource random) {
    }

    @Override
    public void registerCombatGoals() {
    }

    /**
     * 未用活力核心激活前<b>完全不索敌</b>：基类挂的 {@code SummonTargetGoal} 等也会在
     * 「主人被打 / 主人有目标」时自己锁目标，那不符合「无自主 AI」的设定，所以一并清掉。
     * 激活后由 {@link #attachAutoTargetGoal()} 挂回原版 {@code NearestAttackableTargetGoal}。
     */
    @Override
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(goal -> true);
        this.targetSelector.removeAllGoals(goal -> true);
    }

    /**
     * 活力核心激活后补一条主动索敌。
     *
     * <p>直接用 Goety 的 {@link com.Polarice3.Goety.common.entities.ai.SummonTargetGoal}——
     * 它本身就是 `NearestAttackableTargetGoal<LivingEntity>` 的子类，过滤条件是
     * `MobUtil.isOwnedTargetable(owner, candidate)`，也就是全部仆从共用的目标过滤；
     * 自己在外面写 `instanceof Enemy` 是错的（那会漏掉 Goety 认可的其它可攻击目标）。
     */
    private void attachAutoTargetGoal() {
        boolean attached = this.targetSelector.getAvailableGoals().stream()
                .anyMatch(wrapped -> wrapped.getGoal() instanceof com.Polarice3.Goety.common.entities.ai.SummonTargetGoal);
        if (attached) {
            return;
        }
        // 1) 主人打谁就打谁：Goety 现成的 Owned.OwnerHurtTargetGoal（Owned.java:447-471），
        //    读的是 owner.getLastHurtMob()，正是「我攻击的目标」。
        this.targetSelector.addGoal(1,
                new com.Polarice3.Goety.common.entities.neutral.Owned.OwnerHurtTargetGoal<>(this));
        // 2) 谁打主人就打谁：Owned.OwnerHurtByTargetGoal（Owned.java:481-508）。
        this.targetSelector.addGoal(2,
                new com.Polarice3.Goety.common.entities.neutral.Owned.OwnerHurtByTargetGoal<>(this));
        // 3) 再叠 Goety 的主动索敌。
        this.targetSelector.addGoal(3, new com.Polarice3.Goety.common.entities.ai.SummonTargetGoal(this));
    }

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(LOAD_TICK, 0.0F);
        this.entityData.define(QUICK_CHARGE_LEVEL, 0);
        this.entityData.define(PIERCING_LEVEL, 0);
        this.entityData.define(MULTISHOT_LEVEL, 0);
        this.entityData.define(AUTO_TARGETING, false);
        this.entityData.define(ANIM_STATE, 0);
        this.entityData.define(ANIM_TICK, 0);
    }

    public int getAnimTick() {
        return this.entityData.get(ANIM_TICK);
    }

    public void setAnimTick(int tick) {
        this.entityData.set(ANIM_TICK, tick);
    }

    public void setAnimationState(String animation) {
        this.entityData.set(ANIM_STATE, "fire".equals(animation) ? 1 : 0);
    }

    public void setAnimationState(int id) {
        this.entityData.set(ANIM_STATE, id);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        if (ANIM_STATE.equals(accessor) && this.level().isClientSide) {
            switch (this.entityData.get(ANIM_STATE)) {
                case 1 -> {
                    this.fireAnimationState.startIfStopped(this.tickCount);
                    this.chargeAnimationState.stop();
                }
                default -> {
                    this.fireAnimationState.stop();
                    this.chargeAnimationState.stop();
                }
            }
        }
        super.onSyncedDataUpdated(accessor);
    }

    public float getLoadTick() {
        return this.entityData.get(LOAD_TICK);
    }

    public void setLoadTick(float tick) {
        this.entityData.set(LOAD_TICK, tick);
    }

    public int getQuickChargeLevel() {
        return this.entityData.get(QUICK_CHARGE_LEVEL);
    }

    public void setQuickChargeLevel(int level) {
        this.entityData.set(QUICK_CHARGE_LEVEL, Math.max(0, level));
    }

    public int getPiercingLevel() {
        return this.entityData.get(PIERCING_LEVEL);
    }

    public void setPiercingLevel(int level) {
        this.entityData.set(PIERCING_LEVEL, Math.max(0, level));
    }

    public int getMultishotLevel() {
        return this.entityData.get(MULTISHOT_LEVEL);
    }

    public void setMultishotLevel(int level) {
        this.entityData.set(MULTISHOT_LEVEL, Math.max(0, level));
    }

    public boolean isAutoTargeting() {
        return this.entityData.get(AUTO_TARGETING);
    }

    public void setAutoTargeting(boolean auto) {
        this.entityData.set(AUTO_TARGETING, auto);
        if (this.level().isClientSide) {
            return;
        }
        if (auto) {
            this.attachAutoTargetGoal();
        } else {
            this.targetSelector.removeAllGoals(goal -> true);
            this.setTarget(null);
        }
    }

    @Override
    public boolean floats() {
        return false;
    }

    @Override
    public boolean opensDoors() {
        return false;
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new FlyingPathNavigation(this, level);
    }

    /**
     * 照 J 村 {@code SerponCrossbowTurretEntity.CrossbowTurretBodyRotationControl}（:244-252）：
     * {@code clientTick} 空实现——身体不跟着头转，底座就不会原地打转，
     * 只有模型里的 {@code add}（转台）跟 {@code netHeadYaw} 转。
     */
    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
            }
        };
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    public boolean canDrownInFluidType(FluidType type) {
        return type != ForgeMod.WATER_TYPE.get() && super.canDrownInFluidType(type);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void push(double x, double y, double z) {
        super.push(0.0D, 0.0D, 0.0D);
    }

    @Override
    public void knockback(double strength, double x, double z) {
        super.knockback(0.0D, 0.0D, 0.0D);
    }

    @Override
    public int getMaxHeadYRot() {
        return 360;
    }

    @Override
    public int getMaxHeadXRot() {
        return 360;
    }

    // ---------------------------------------------------------------- 禁移动

    /** 照 J 村 {@code SerponCrossbowTurretEntity#setDeltaMovement}（:171-179）：落地后完全锁死。 */
    @Override
    public void setDeltaMovement(Vec3 movement) {
        if (this.onGround()) {
            super.setDeltaMovement(Vec3.ZERO);
        } else {
            super.setDeltaMovement(new Vec3(0.0D, movement.y, 0.0D));
        }
    }

    /** 照 J 村 {@code travel}（:180-206）：只有骑乘者能改变朝向，位移恒为零。 */
    @Override
    public void travel(Vec3 input) {
        Entity first = this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
        if (this.isVehicle() && first instanceof LivingEntity rider) {
            this.setYHeadRot(rider.getYHeadRot());
            this.setXRot(rider.getXRot());
            this.setRot(rider.getYRot(), rider.getXRot());
            this.yHeadRot = rider.yHeadRot;
            this.yHeadRotO = rider.yHeadRotO;
            this.yBodyRot = rider.getYRot();
            this.setSpeed(0.0F);
            return;
        }
        if (!this.onGround()) {
            // 从战车上解除后不能停在半空：交回原版物理，让它自己掉到地面。
            this.setNoGravity(false);
            super.travel(input);
            return;
        }
        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);
    }

    // ---------------------------------------------------------------- 骑乘

    @Override
    public boolean isSaddleable() {
        return this.isAlive();
    }

    @Override
    public boolean isSaddled() {
        return true;
    }

    @Override
    public void equipSaddle(SoundSource soundSource) {
    }

    @Override
    public LivingEntity getControllingPassenger() {
        Entity first = this.getFirstPassenger();
        if (this.isSaddled() && first instanceof Player player) {
            return player;
        }
        return super.getControllingPassenger();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    /** 用户口径：和 Goety 劫掠兽一样，本模组仆从也能骑上来当炮手。 */
    @Override
    public boolean canRide(Entity entity) {
        return true;
    }

    /**
     * 只能骑战车，别的载具一律拒绝。
     *
     * <p>命令聚晶可以把仆从指到任意实体上，走的是 {@code startRiding}；
     * 这里直接拦掉非战车的目标，弩台就不会去骑马、船、矿车之类的东西。
     */
    @Override
    public boolean startRiding(net.minecraft.world.entity.Entity vehicle, boolean force) {
        if (!(vehicle instanceof SerponChariotServant)) {
            return false;
        }
        return super.startRiding(vehicle, force);
    }

    /**
     * 照 Goety 的仆从坐骑口径：{@code IServant.isAbleToRide} 最后一条分支是
     * {@code servant.canBeRidden(rider)}，默认 false 骑不上来。弩台放开给主人方仆从。
     */
    @Override
    public boolean canBeRidden(LivingEntity rider) {
        if (rider instanceof Player) {
            return true;
        }
        if (rider instanceof com.Polarice3.Goety.api.entities.IOwned owned) {
            return owned.getTrueOwner() != null && owned.getTrueOwner() == this.getTrueOwner();
        }
        return false;
    }

    /** 让 Goety 的命令判定也认为「弩台可以骑上战车」。 */
    @Override
    public boolean isAbleToRide(LivingEntity target) {
        if (target instanceof SerponChariotServant) {
            return true;
        }
        return super.isAbleToRide(target);
    }

    /**
     * 命令聚晶让弩台上战车。
     *
     * <p>为什么要在这里直接坐上去：弩台的 {@code travel()} 恒为零位移（照 J 村锁死），
     * 所以 Goety 的 {@code commandMode} 靠导航把它挪到战车身边那一步永远走不完。
     * 命令一落下来就直接 {@code startRiding}，然后清掉命令目标。
     */
    @Override
    public void setCommandPosEntity(LivingEntity entity) {
        super.setCommandPosEntity(entity);
        if (entity instanceof SerponChariotServant chariot
                && chariot.level() == this.level()
                && chariot.isAlive()
                && !chariot.isRemoved()
                && chariot.canBeRidden(this)
                && !this.isPassenger()) {
            if (this.startRiding(chariot)) {
                this.setCommandPos(null);
            }
        }
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        Vec3 pos = this.getPassengerRidingPosition(passenger);
        moveFunction.accept(passenger, pos.x, pos.y + this.servantRidingOffset(), pos.z);
    }

    private float servantRidingOffset() {
        return (-1.7F + this.getXRot() / 80.0F) * this.getScale();
    }

    private Vec3 getPassengerRidingPosition(Entity passenger) {
        return new Vec3(this.servantAttachmentPoint(passenger, this.getDimensions(this.getPose()), this.getScale())
                .rotateY(-this.yHeadRot * Mth.DEG_TO_RAD)).add(this.position());
    }

    private Vector3f servantAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        float f = Math.abs(this.getXRot());
        float z = -1.2F + f / 120.0F;
        return new Vector3f(0.0F, dimensions.height, z);
    }

    // ---------------------------------------------------------------- 蓄力 / 射击

    @Override
    public void tick() {
        super.tick();
        // 只在挂在战车上时无重力；被解除骑乘后要能掉回地面（此前这里恒为 true，于是悬空）。
        this.setNoGravity(this.isPassenger());
        this.clearFire();
        this.setJumping(false);
        if (!this.level().isClientSide) {
            this.goalSelector.setControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.JUMP, false);
            this.goalSelector.setControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.MOVE, false);
        } else {
            this.lastTickRenderTime = this.thisTickRenderTime;
            this.thisTickRenderTime = 0.0F;
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.chargeAnimationState.startIfStopped(this.tickCount);
        if (!this.level().isClientSide) {
            this.setAnimTick(Math.max(-1, this.getAnimTick() - 1));
            if (this.getAnimTick() == 0) {
                this.setAnimationState(0);
            }
        }
        if (this.level().isClientSide) {
            return;
        }
        if (this.getRandom().nextInt(900) == 1 && this.isAlive()) {
            this.heal(1.0F);
        }
        this.aimAtCurrentTarget();

        boolean hasRider = this.getFirstPassenger() instanceof LivingEntity;
        LivingEntity rider = hasRider ? (LivingEntity) this.getFirstPassenger() : this;
        boolean use;
        if (hasRider) {
            // 玩家骑乘时读取 J 村原样使用的原生挥手状态。
            use = this.getLoadTick() >= 0 && rider instanceof Player player && player.swinging;
            if (rider instanceof Mob mob && mob.getTarget() != null) {
                use = this.getLoadTick() >= 0;
            }
        } else {
            // 无人驾驶 + 活力核心索敌：有目标才蓄力（代替「乘客是 Mob」的分支，
            // 否则 passenger 退化成 this 时会读到自己的 target，变成对着空地空放）。
            use = this.getLoadTick() >= 0 && this.isAutoTargeting() && this.getTarget() != null;
        }

        // J 村原样（SerponCrossbowTurretEntity.java:445-447）：蓄力必须一直按着左键，松开就回落。
        if (this.getLoadTick() > 0 && !use
                && !(this.getLoadTick() > 30.0F && this.getVehicle() != null)) {
            this.setLoadTick(Math.max(0.0F, this.getLoadTick() - 0.25F));
        }
        float loadStep = Math.min(5.0F, this.getQuickChargeLevel() * 0.5F + 1.0F);
        if (use) {
            this.setLoadTick(Math.min(MAX_LOAD_TICK, this.getLoadTick() + loadStep));
        }
        if (this.getLoadTick() < 0) {
            this.setLoadTick(Math.min(0.0F, this.getLoadTick() + loadStep));
        }

        this.playLoadSounds();

        if (use && this.getLoadTick() >= SHOOT_LOAD_TICK) {
            this.shoot(rider);
            this.setLoadTick(Math.min(SHOOT_COOLDOWN, this.getQuickChargeLevel() * 5.0F - 30.0F));
        }
    }

    /**
     * 只负责「把本体转向当前目标」。
     *
     * <p>目标本身由仆从机制挑选（基类 {@code SummonTargetGoal} 等 + 激活后补的
     * {@link NearestAttackableTargetGoal}），这里不再自己扫实体。
     * 无人驾驶时的发射走 {@code shootFromRotation(this, getXRot(), getYHeadRot(), ...)}，
     * 所以必须把这两个角度对准目标。
     */
    private void aimAtCurrentTarget() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float pitch = (float) (-(Mth.atan2(target.getEyeY() - this.getEyeY(), horizontal) * (180.0D / Math.PI)));
        // 用户口径：底座不转，只转上半身——所以只改 yHeadRot / xRot，
        // 不动 yRot / yBodyRot；模型里的 add 跟 netHeadYaw 走，base 保持原朝向。
        this.setYHeadRot(yaw);
        this.setXRot(pitch);
    }

    /** 照 J 村三段上弦音效（:459-487）。 */
    private void playLoadSounds() {
        if (this.isSilent()) {
            return;
        }
        if (this.soundTick > 0) {
            this.soundTick--;
            return;
        }
        if (this.getLoadTick() >= 10 && this.getLoadTick() < 15) {
            this.soundTick = 5;
            this.playSound(this.getQuickChargeLevel() <= 0
                    ? SoundEvents.CROSSBOW_LOADING_START
                    : SoundEvents.CROSSBOW_QUICK_CHARGE_1, 3.0F, 1.0F);
        } else if (this.getLoadTick() >= 17 && this.getLoadTick() < 22) {
            this.soundTick = 5;
            this.playSound(this.getQuickChargeLevel() <= 0
                    ? SoundEvents.CROSSBOW_LOADING_MIDDLE
                    : SoundEvents.CROSSBOW_QUICK_CHARGE_2, 3.0F, 1.0F);
        } else if (this.getLoadTick() >= 25 && this.getLoadTick() < 30) {
            this.soundTick = 5;
            this.playSound(this.getQuickChargeLevel() <= 0
                    ? SoundEvents.CROSSBOW_LOADING_END
                    : SoundEvents.CROSSBOW_QUICK_CHARGE_3, 3.0F, 1.0F);
        }
    }

    /** 照 J 村 {@code shoot}（:523-583）：多重射击三连，其余单发，箭速 4.5。 */
    public void shoot(LivingEntity shooter) {
        if (this.level().isClientSide) {
            return;
        }
        this.setAnimTick(5);
        this.setAnimationState("fire");
        int shots = this.getMultishotLevel() > 0 ? 3 : 1;
        for (int i = 0; i < shots; i++) {
            SerponCrossbowTurretArrowServantEntity arrow = new SerponCrossbowTurretArrowServantEntity(
                    this.level(), shooter == null ? this : shooter);
            arrow.setPos(this.getX(), this.getEyeY() - 0.1D, this.getZ());
            arrow.setCritArrow(true);
            // J 村弩箭自带 basePierce = 8，穿透附魔在此之上叠加（取两者较大值）。
            arrow.setPierceLevel((byte) Math.max(8, this.getPiercingLevel()));
            arrow.setKnockback(5);
            float offset = shots == 3 ? -5.0F + i * 5.0F : 0.0F;
            if (shooter instanceof Player player) {
                Vec3 look = player.getLookAngle();
                if (offset != 0.0F) {
                    look = look.yRot(offset * Mth.DEG_TO_RAD);
                }
                arrow.shoot(look.x, look.y, look.z, ARROW_SPEED, 0.0F);
            } else {
                arrow.shootFromRotation(this, this.getXRot(), this.getYHeadRot() + offset, 0.0F,
                        ARROW_SPEED, 0.0F);
            }
            this.level().addFreshEntity(arrow);
        }
        this.playSound(SoundEvents.CROSSBOW_SHOOT, 5.0F, 1.0F);
    }

    // ---------------------------------------------------------------- 交互

    /** 活力核心 = Goety 的 {@code goety:animation_core}（用户口径）。 */
    private static boolean isVitalityCore(ItemStack stack) {
        var item = ForgeRegistries.ITEMS.getValue(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("goety", "animation_core"));
        return item != null && stack.is(item);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // 照 J 村（:588-622）：附魔书右键可以直接升级多重射击 / 快速装填 / 穿透。
        if (stack.getItem() == Items.ENCHANTED_BOOK) {
            boolean changed = false;
            var listTag = net.minecraft.world.item.EnchantedBookItem.getEnchantments(stack);
            var quickCharge = net.minecraft.world.item.enchantment.EnchantmentHelper
                    .getEnchantmentId(net.minecraft.world.item.enchantment.Enchantments.QUICK_CHARGE);
            var piercing = net.minecraft.world.item.enchantment.EnchantmentHelper
                    .getEnchantmentId(net.minecraft.world.item.enchantment.Enchantments.PIERCING);
            var multishot = net.minecraft.world.item.enchantment.EnchantmentHelper
                    .getEnchantmentId(net.minecraft.world.item.enchantment.Enchantments.MULTISHOT);
            for (int i = 0; i < listTag.size(); ++i) {
                CompoundTag tag = listTag.getCompound(i);
                var id = net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantmentId(tag);
                int level = net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantmentLevel(tag);
                if (id == null) {
                    continue;
                }
                if (id.equals(quickCharge) && level > this.getQuickChargeLevel()) {
                    this.setQuickChargeLevel(level);
                    changed = true;
                }
                if (id.equals(piercing) && level > this.getPiercingLevel()) {
                    this.setPiercingLevel(level);
                    changed = true;
                }
                if (id.equals(multishot) && level > this.getMultishotLevel()) {
                    this.setMultishotLevel(level);
                    changed = true;
                }
            }
            if (changed) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                return InteractionResult.SUCCESS;
            }
        }
        if (stack.is(net.minecraft.tags.ItemTags.create(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "ingots/serpon_alloy")))) {
            this.heal(this.getMaxHealth() / 8.0F);
            float pitch = 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
            this.playSound(this.jerotesSound("repair_mob", SoundEvents.IRON_GOLEM_REPAIR), 1.0F, pitch);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
        if (isVitalityCore(stack)) {
            if (this.getOwner() != player) {
                if (!this.level().isClientSide) {
                    player.displayClientMessage(
                            Component.translatable("message.goety_supreme.serpon_crossbow_turret.not_owner"), true);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            if (this.isAutoTargeting()) {
                if (!this.level().isClientSide) {
                    player.displayClientMessage(
                            Component.translatable("message.goety_supreme.serpon_crossbow_turret.already_active"), true);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            this.setAutoTargeting(true);
            if (!this.level().isClientSide) {
                player.displayClientMessage(
                        Component.translatable("message.goety_supreme.serpon_crossbow_turret.activated"), true);
            }
            this.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.0F, 1.0F);
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (this.getFirstPassenger() == player) {
            // 骑手交互事件已按 J 村做法触发主手 swing，AI 将在本 tick 读取 swinging。
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (this.getPassengers().isEmpty() && !player.isShiftKeyDown()) {
            if (!this.level().isClientSide) {
                if (this.getFirstPassenger() != null && this.getFirstPassenger() != player) {
                    this.ejectPassengers();
                }
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    // ---------------------------------------------------------------- 免伤 / 存档

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.is(DamageTypes.CACTUS)
                || source.is(DamageTypes.SWEET_BERRY_BUSH)
                || source.is(DamageTypes.THORNS)
                || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypes.DROWN)
                || source.is(DamageTypes.IN_WALL)
                || source.is(DamageTypeTags.IS_FIRE)) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance instance) {
        if (instance.getEffect() == MobEffects.POISON) {
            return false;
        }
        return super.canBeAffected(instance);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Faces", this.yHeadRot / 360.0F);
        tag.putFloat("LoadTick", this.getLoadTick());
        tag.putInt("QuickChargeLevel", this.getQuickChargeLevel());
        tag.putInt("PiercingLevel", this.getPiercingLevel());
        tag.putInt("MultishotLevel", this.getMultishotLevel());
        tag.putBoolean("AutoTargeting", this.isAutoTargeting());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Faces")) {
            float facing = tag.getFloat("Faces");
            float yaw = 0.0F;
            if (facing > 0.75F) {
                yaw = 90.0F;
            } else if (facing > 0.5F) {
                yaw = 180.0F;
            } else if (facing > 0.25F) {
                yaw = 270.0F;
            }
            this.setYRot(yaw);
            this.setYHeadRot(yaw);
            this.setYBodyRot(yaw);
            this.yBodyRotO = yaw;
        }
        this.setLoadTick(tag.getFloat("LoadTick"));
        this.setQuickChargeLevel(tag.getInt("QuickChargeLevel"));
        this.setPiercingLevel(tag.getInt("PiercingLevel"));
        this.setMultishotLevel(tag.getInt("MultishotLevel"));
        this.setAutoTargeting(tag.getBoolean("AutoTargeting"));
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        return false;
    }

    /** 照 J 村（:104-110）：受击和死亡都用弩台的专属音效。 */
    @Override
    public net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return this.jerotesSound("serpon_crossbow_turret_death", SoundEvents.IRON_GOLEM_HURT);
    }

    @Override
    public net.minecraft.sounds.SoundEvent getDeathSound() {
        return this.jerotesSound("serpon_crossbow_turret_death", SoundEvents.IRON_GOLEM_DEATH);
    }

    @Override
    public void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= 20 && !this.level().isClientSide && !this.isRemoved()) {
            this.remove(RemovalReason.DISCARDED);
        }
    }

    @Override
    public Pose getPose() {
        return Pose.STANDING;
    }
}
