package cn.blockforge.generated.goetysupreme.entity;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.fluids.FluidType;
import org.joml.Vector3f;

import cn.blockforge.generated.goetysupreme.config.JerotesVillageServantConfig;
import cn.blockforge.generated.goetysupreme.util.ServantFaction;

import com.Polarice3.Goety.api.entities.ally.IServant;

/**
 * 蛇龙战车（仆从版）。
 *
 * <p>逐项对照 J 村 1.1.6 {@code SerponChariotEntity}（{@code entity/Other/Machine/SerponChariotEntity.java}）：
 * 飞行移动、最多 3 人骑乘、撞击伤害、免摔落/火焰/仙人掌等，都不动。
 *
 * <p>与本体不同的只有一处（用户口径）：<b>无自主 AI</b>——{@code goalSelector} 与
 * {@code targetSelector} 全清，不索敌、不游荡、不跟随；移动完全由骑乘者控制，
 * 与 J 村「玩家放下后自己骑」的表现一致。
 */
public class SerponChariotServant extends AbstractJerotesServant implements Saddleable, net.minecraft.world.entity.PlayerRideable {

    private static final EntityDataAccessor<Integer> ATTACK_TICK =
            SynchedEntityData.defineId(SerponChariotServant.class, EntityDataSerializers.INT);

    /** 活力核心激活后的自主行动开关。 */
    private static final EntityDataAccessor<Boolean> AUTO_PILOT =
            SynchedEntityData.defineId(SerponChariotServant.class, EntityDataSerializers.BOOLEAN);

    /** 弩台上车的最远距离：用户口径 4 格。 */
    private static final double TURRET_MOUNT_RANGE = 4.0D;

    /** 撞击间隔：J 村 {@code setAttackTick(10)}（SerponChariotEntity.java:413）。 */
    private static final int ATTACK_TICK_TICKS = 10;

    /** 撞击判定范围：J 村 {@code inflate(2f, 0.2f, 2f)}（:396）。 */
    private static final double IMPACT_RANGE = 2.0D;

    /** 撞击所需的最小位移速度：J 村 {@code length() > 0.1f}（:394）。 */
    private static final double IMPACT_MIN_SPEED = 0.1D;

    /** 撞击击退强度：J 村 {@code knockback(0.40, ...)}（:409）。 */
    private static final double IMPACT_KNOCKBACK = 0.40D;

    private static final float RIDING_OFFSET = -1.6F;

    public SerponChariotServant(EntityType<? extends SerponChariotServant> entityType, Level level) {
        super(entityType, level);
        this.setMaxUpStep(2.1F);
        this.setPersistenceRequired();
        this.moveControl = new FlyingMoveControl(this, 20, true);
        // 用户口径：行为模式固定「待命」（只影响 Jade 显示，不影响下面 travel() 的骑乘移动）。
        this.setStaying(true);
    }

    /** 魔杖左键在自主跟随/战斗与待命间切换。 */
    @Override
    public void updateMoveMode(Player player) {
        if (this.level().isClientSide || player == null || this.getTrueOwner() != player) {
            return;
        }
        boolean enabled = !this.isAutoPilot();
        this.setAutoPilot(enabled);
        this.playSound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED, 1.0F, 1.0F);
        player.displayClientMessage(Component.translatable(
                enabled ? "message.goety_supreme.serpon_chariot.autopilot_on"
                        : "message.goety_supreme.serpon_chariot.autopilot_off"), true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.4D)
                .add(Attributes.FLYING_SPEED, 1.0D)
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.7D);
    }

    @Override
    public String servantTexturePath() {
        return "textures/entity/serpon/serpon_chariot.png";
    }

    @Override
    public JerotesVillageServantConfig.Section configSection() {
        return JerotesVillageServantConfig.SERPON_CHARIOT;
    }

    @Override
    public void equipDefaultGear(RandomSource random) {
    }

    @Override
    public void registerCombatGoals() {
    }

    /**
     * 无自主 AI：把基类挂上的跟随 / 命令 / 游荡 / 索敌 goal 全部清掉。
     * 战车的移动只来自 {@link #getRiddenInput} + {@link #travel(Vec3)}。
     */
    @Override
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(goal -> true);
        this.targetSelector.removeAllGoals(goal -> true);
    }

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ATTACK_TICK, 0);
        this.entityData.define(AUTO_PILOT, false);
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

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return true;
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
    public void push(double x, double y, double z) {
        super.push(0.0D, 0.0D, 0.0D);
    }

    @Override
    public void knockback(double strength, double x, double z) {
        super.knockback(0.0D, 0.0D, 0.0D);
    }

    // ---------------------------------------------------------------- 骑乘

    @Override
    public boolean isSaddleable() {
        return this.isAlive();
    }

    /** 仆从版永远是「玩家的战车」，不需要鞍。 */
    @Override
    public boolean isSaddled() {
        return true;
    }

    @Override
    public void equipSaddle(SoundSource soundSource) {
    }

    @Override
    public LivingEntity getControllingPassenger() {
        // 只有玩家驾驶战车；Mob 乘客不能取得车辆的 MOVE/JUMP/LOOK 控制权。
        // 否则原版 Mob#getNavigation()/getMoveControl() 会把战车控制器暴露给乘客
        // 的路径 AI，与战车自己的自动飞行和弩台瞄准同时写入移动/朝向，表现为原地转圈。
        return this.isSaddled() && this.getFirstPassenger() instanceof Player player ? player : null;
    }

    private int getMaxPassengers() {
        return 3;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        Vec3 pos = this.getPassengerRidingPosition(passenger);
        moveFunction.accept(passenger, pos.x, pos.y + this.servantRidingOffset(), pos.z);
    }

    private float servantRidingOffset() {
        return RIDING_OFFSET * this.getScale();
    }

    private Vec3 getPassengerRidingPosition(Entity passenger) {
        return new Vec3(this.servantAttachmentPoint(passenger, this.getDimensions(this.getPose()), this.getScale())
                .rotateY(-this.yBodyRot * Mth.DEG_TO_RAD)).add(this.position());
    }

    private Vector3f servantAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        float x = 0.0F;
        float z = 0.0F;
        if (this.getPassengers().size() > 1) {
            int index = this.getPassengers().indexOf(passenger);
            if (index == 1) {
                x = -0.6F;
                z = 0.45F;
            } else if (index == 2) {
                x = -0.6F;
                z = -0.45F;
            }
        }
        return new Vector3f(z, dimensions.height, x);
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        return new Vec3(0.0D, 0.0D, 1.0D);
    }

    /** 与 J 村原版一致：只有第一位乘客是玩家才作为驾驶者。 */
    private Player playerDriver() {
        return this.getFirstPassenger() instanceof Player player ? player : null;
    }

    /** 照 J 村 {@code SerponChariotEntity#travel}（:291-320）：由乘客输入驱动，飞行时用 FLYING_SPEED。 */
    @Override
    public void travel(Vec3 input) {
        Player player = this.playerDriver();
        if (this.isVehicle() && player != null) {
            this.setYRot(player.getYRot());
            this.yRotO = this.getYRot();
            this.setXRot(player.getXRot() * 0.5F);
            this.setRot(this.getYRot(), this.getXRot());
            this.yBodyRot = player.getYRot();
            this.yHeadRot = player.getYRot();
            this.setSpeed((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED));
            if (!this.onGround() && !this.isInWater()) {
                this.setSpeed((float) this.getAttributeValue(Attributes.FLYING_SPEED));
            }
            super.travel(new Vec3(0.0D, 0.0D, player.zza));
            double dx = this.getX() - this.xo;
            double dz = this.getZ() - this.zo;
            float f = (float) Math.sqrt(dx * dx + dz * dz) * 4.0F;
            if (f > 1.0F) {
                f = 1.0F;
            }
            this.walkAnimation.setSpeed(this.walkAnimation.speed() + (f - this.walkAnimation.speed()) * 0.4F);
            this.walkAnimation.position(this.walkAnimation.position() + this.walkAnimation.speed());
            this.calculateEntityAnimation(true);
            return;
        }
        if (this.isAutoPilot()) {
            // 目标与随机航点仅由服务端 AI 决定；客户端等待实体同步，避免两端各自抽取航点造成载员抖动。
            // 载员不能暂停这套控制：flyAutoPilot() 已区分载员战斗绕圈、主人跟随和悬停分支。
            if (!this.level().isClientSide) {
                this.flyAutoPilot();
            }
            return;
        }
        super.travel(input);
    }

    // ---------------------------------------------------------------- 撞击

    public int getAttackTick() {
        return this.entityData.get(ATTACK_TICK);
    }

    public void setAttackTick(int tick) {
        this.entityData.set(ATTACK_TICK, tick);
    }

    @Override
    public void tick() {
        this.updateAutopilotTarget();
        super.tick();
        if (this.isAutoPilot() && this.playerDriver() == null) {
            LivingEntity owner = this.getTrueOwner();
            if (owner != null && owner.isAlive() && owner.level() == this.level()
                    && (this.getPassengers().isEmpty() || this.getTarget() == null)) {
                // travel() 里的朝向会被原版 yBodyRot 平滑覆盖，这里在 super.tick() 之后
                // 再定一次；客户端也必须执行，否则客户端 yBodyRot 仍按旧朝向/移动方向渲染，
                // 服务端转了、玩家看到的仍是车屁股。
                this.faceOwnerHorizontally(owner);
            }
        }
        this.setNoGravity(true);
        this.clearFire();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            this.setAttackTick(Math.max(0, this.getAttackTick() - 1));
        }
        // 照 J 村（:423-437）：无人驾驶时缓慢下坠；玩家驾驶时按视线俯仰产生升降。
        Player player = this.playerDriver();
        if (!this.onGround() && this.getTarget() == null && this.getPassengers().isEmpty()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.1F, 0.0D));
        }
        if (player != null) {
            if (!(this.xOld == this.getX() && this.zOld == this.getZ())) {
                double dx = Math.abs(this.getX() - this.xOld);
                double dz = Math.abs(this.getZ() - this.zOld);
                if (dx >= 0.01D || dz >= 0.01D) {
                    if (this.getDeltaMovement().y < 1.0D && this.getDeltaMovement().y > -1.0D) {
                        float headXRot = player.getXRot();
                        this.setDeltaMovement(this.getDeltaMovement().add(0.0D, headXRot / 4.0F * -0.0015F, 0.0D));
                    }
                }
            }
        }
        // 照 J 村（:439-458）：贴身的蛇龙会自动上车，玩家驾驶时不抢座位。
        this.tickSerponBoarding();
        if (this.getAttackTick() > 0 || this.level().isClientSide) {
            return;
        }
        Player playerDriver = this.playerDriver();
        LivingEntity driver = playerDriver != null ? playerDriver
                : this.getPassengers().isEmpty() ? null
                        : this.getPassengers().get(0) instanceof LivingEntity living ? living : null;
        if (driver == null) {
            return;
        }
        double dx = this.getX() - this.xo;
        double dz = this.getZ() - this.zo;
        if (Math.sqrt(dx * dx + dz * dz) <= IMPACT_MIN_SPEED) {
            return;
        }
        List<LivingEntity> victims = this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(IMPACT_RANGE, 0.2D, IMPACT_RANGE),
                EntitySelector.pushableBy(this));
        boolean hitAny = false;
        for (LivingEntity victim : victims) {
            if (victim == this || this.getPassengers().contains(victim)) {
                continue;
            }
            if (!this.canHitWithChariot(victim)) {
                continue;
            }
            victim.hurt(this.damageSources().mobAttack(driver),
                    (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
            victim.knockback(IMPACT_KNOCKBACK, Mth.sin(this.getYRot() * 0.0175F),
                    -Mth.cos(this.getYRot() * 0.0175F));
            hitAny = true;
        }
        if (hitAny) {
            this.setAttackTick(ATTACK_TICK_TICKS);
        }
    }

    /**
     * 照 J 村 {@code SerponChariotEntity#aiStep} 里的上客段（:439-458）：
     * 贴身的蛇龙会自动坐上战车；玩家驾驶时不再拉人（J 村同一分支 `!(passenger instanceof Player)`）。
     * 阵营判定换成我们自己的 {@link AbstractSerpon}（J 村用的是 {@code OtherEntityFactionFind.isSerpon}）。
     */
    private void tickSerponBoarding() {
        if (this.level().isClientSide) {
            return;
        }
        boolean driverIsPlayer = this.playerDriver() != null;
        List<AbstractSerpon> nearby = this.level().getEntitiesOfClass(AbstractSerpon.class,
                this.getBoundingBox().inflate(0.2D, 0.0D, 0.2D), EntitySelector.pushableBy(this));
        for (AbstractSerpon serpon : nearby) {
            if (serpon.hasPassenger(this) || serpon.isVehicle() || serpon.isPassenger()) {
                continue;
            }
            if (driverIsPlayer) {
                continue;
            }
            if (this.getPassengers().size() >= this.getMaxPassengers()) {
                continue;
            }
            if (!hasEnoughSpaceFor(serpon)) {
                continue;
            }
            serpon.startRiding(this);
        }
    }

    /** 照 J 村 {@code hasEnoughSpaceFor}：只有比战车窄的实体才装得下。 */
    private boolean hasEnoughSpaceFor(net.minecraft.world.entity.Entity entity) {
        return entity.getBbWidth() < this.getBbWidth();
    }

    /** 战车不撞友军（战车阵营 = 蛇龙阵营 + 主人方）。 */    private boolean canHitWithChariot(LivingEntity victim) {
        if (victim instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        return !ServantFaction.isAllyOf(this, victim);
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("AttackTick", this.getAttackTick());
        tag.putBoolean("AutoPilot", this.isAutoPilot());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setAttackTick(tag.getInt("AttackTick"));
        this.setAutoPilot(tag.getBoolean("AutoPilot"));
    }

    // ---------------------------------------------------------------- 交互

    /** 用户口径：战车只能驮弩台——上面有弩台时不再接受任何其它乘客；玩家在车上时弩台也进不来。 */
    @Override
    protected boolean canAddPassenger(Entity passenger) {
        boolean carriesTurret = !this.getPassengers().isEmpty()
                && this.getPassengers().get(0) instanceof SerponCrossbowTurretServant;
        if (carriesTurret) {
            return false;
        }
        if (passenger instanceof SerponCrossbowTurretServant) {
            return this.getPassengers().isEmpty();
        }
        return this.getPassengers().size() < this.getMaxPassengers();
    }

    /**
     * 命令聚晶让弩台上战车（战车侧不需要处理，命令是下给弩台的）；
     * 这里只做一件事：如果被命令到战车上的目标不是弩台，就照常交给上游。
     */
    @Override
    public void setCommandPosEntity(LivingEntity entity) {
        super.setCommandPosEntity(entity);
    }

    @Override
    public boolean canBeRidden(LivingEntity rider) {
        if (rider == null || rider == this || !this.canAddPassenger(rider)) {
            return false;
        }
        if (rider instanceof Player) {
            return true;
        }
        if (rider instanceof com.Polarice3.Goety.api.entities.IOwned owned) {
            java.util.UUID vehicleOwner = this.getOwnerId();
            java.util.UUID riderOwner = owned.getOwnerId();
            return vehicleOwner != null && vehicleOwner.equals(riderOwner);
        }
        return false;
    }

    /** 活力核心 = Goety 的 {@code goety:animation_core}。 */
    private static boolean isVitalityCore(ItemStack stack) {
        var item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("goety", "animation_core"));
        return item != null && stack.is(item);
    }

    /** 用户口径：对战车用活力核心 → 开自主行动，像 J 村蛇龙人骑着战车那样自己飞。 */
    public boolean isAutoPilot() {
        return this.entityData.get(AUTO_PILOT);
    }

    public void setAutoPilot(boolean auto) {
        this.entityData.set(AUTO_PILOT, auto);
        if (this.level().isClientSide) {
            return;
        }
        if (auto) {
            this.attachAutoPilotGoals();
        } else {
            this.targetSelector.removeAllGoals(
                    goal -> goal instanceof com.Polarice3.Goety.common.entities.ai.SummonTargetGoal);
            this.setTarget(null);
            this.stationValid = false;
            this.travelTicks = 0;
            this.stationHoldTicks = 0;
            this.ownerFollowing = false;
        }
    }

    /** Autopilot target selection follows the owner/passenger only while the chariot is occupied. */
    private void attachAutoPilotGoals() {
        this.targetSelector.removeAllGoals(
                goal -> goal instanceof com.Polarice3.Goety.common.entities.ai.SummonTargetGoal);
    }

    private void updateAutopilotTarget() {
        if (this.level().isClientSide || !this.isAutoPilot()) {
            return;
        }
        if (this.getPassengers().isEmpty()) {
            if (this.getTarget() != null) {
                this.setTarget(null);
            }
            return;
        }

        LivingEntity candidate = null;
        LivingEntity owner = this.getTrueOwner();
        if (owner instanceof Mob ownerMob && isOwnedTarget(ownerMob.getTarget())) {
            candidate = ownerMob.getTarget();
        }
        if (candidate == null && owner != null && isOwnedTarget(owner.getLastHurtMob())) {
            candidate = owner.getLastHurtMob();
        }
        if (candidate == null) {
            for (Entity passenger : this.getPassengers()) {
                if (passenger instanceof Mob passengerMob && isOwnedTarget(passengerMob.getTarget())) {
                    candidate = passengerMob.getTarget();
                    break;
                }
            }
        }
        if (this.getTarget() != candidate) {
            this.setTarget(candidate);
        }
    }

    private boolean isOwnedTarget(LivingEntity candidate) {
        return candidate != null && candidate.isAlive() && candidate.level() == this.level()
                && com.Polarice3.Goety.utils.MobUtil.isOwnedTargetable(this, candidate);
    }

    private double hoverX;
    private double hoverY;
    private double hoverZ;
    private int travelTicks;
    private int stationHoldTicks;
    private boolean stationValid;
    private boolean ownerFollowing;
    private int ownerFollowRecalc;
    private Vec3 ownerFollowTarget;

    /**
     * 自主飞行，整套照本工程凋灵仆从的悬浮 AI：
     * {@code WitherServant#updateFlightAndSalvo}（:231-302）+ 它用的
     * {@code AbstractWitherServantBase#moveToward / hoverAtWaypoint / haltMoveControl}（:837-879）。
     *
     * <p>行为：目标周围 10~15 格随机绕圈，飞到点位后驻留 45~71 刻再换下一个点；
     * 撞墙时把水平推进换成竖直爬升（{@code horizontalCollision} 分支）。
     * 不再用「保持 15 格」的地面寻路。
     */
    private void flyAutoPilot() {
        haltAutoMoveControl();
        LivingEntity target = this.getTarget();
        if (isStaying()) {
            stationValid = ownerFollowing = false;
            travelTicks = stationHoldTicks = ownerFollowRecalc = 0;
            ownerFollowTarget = null;
            if (target != null) faceTowardsTarget(target);
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        // 空载 = 车上一个乘客都没有。空载时只跟随主人，不绕圈。
        // 非空载（比如驮着弩台）就是飞行坦克，绕圈走位正常保留。
        if (!this.getPassengers().isEmpty() && target != null) {
            if (!this.stationValid) {
                this.chooseCombatWaypoint(target);
            }
            if (this.travelTicks > 0) {
                --this.travelTicks;
                this.moveAutoToward(this.hoverX, this.hoverY, this.hoverZ, 0.68D);
                this.faceTowardsTarget(target);
                if (this.distanceToSqr(this.hoverX, this.hoverY, this.hoverZ) < 9.0D) {
                    this.travelTicks = 0;
                }
            } else {
                this.hoverAuto();
                this.faceTowardsTarget(target);
                if (this.stationHoldTicks <= 0) {
                    this.stationHoldTicks = 45 + this.random.nextInt(26);
                } else if (--this.stationHoldTicks == 0) {
                    this.chooseCombatWaypoint(target);
                }
            }
            this.autoMove();
            return;
        }
        this.stationValid = false;
        this.travelTicks = 0;
        this.stationHoldTicks = 0;
        LivingEntity owner = this.getTrueOwner();
        if (owner != null && owner.isAlive() && owner.level() == this.level()
                && this.followOwnerAuto(owner)) {
            this.autoMove();
            return;
        }
        this.ownerFollowing = false;
        this.hoverX = this.getX();
        this.hoverY = this.getY();
        this.hoverZ = this.getZ();
        this.hoverAuto();
        this.autoMove();
    }

    /** 凋灵式绕圈点位：目标周围 10~15 格随机方向，高度目标上方 2~6 格。 */
    private void chooseCombatWaypoint(LivingEntity target) {
        double angle = this.random.nextDouble() * Math.PI * 2.0D;
        double radius = 10.0D + this.random.nextDouble() * 5.0D;
        this.hoverX = target.getX() + Mth.cos((float) angle) * radius;
        this.hoverY = target.getY() + target.getBbHeight() + 2.0D + this.random.nextDouble() * 4.0D;
        this.hoverZ = target.getZ() + Mth.sin((float) angle) * radius;
        double distance = Math.sqrt(Math.max(1.0D, this.distanceToSqr(this.hoverX, this.hoverY, this.hoverZ)));
        this.travelTicks = Mth.clamp((int) (distance / 0.35D), 30, 140);
        this.stationValid = true;
        this.stationHoldTicks = 0;
    }

    private void autoMove() {
        this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
        this.resetFallDistance();
        this.calculateEntityAnimation(this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4D);
    }

    private void moveAutoToward(double x, double y, double z, double maxSpeed) {
        Vec3 offset = new Vec3(x - this.getX(), y - this.getY(), z - this.getZ());
        double distance = offset.length();
        if (distance < 0.25D) {
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }
        Vec3 desired = offset.scale(Math.min(maxSpeed, distance * 0.12D) / distance);
        if (this.horizontalCollision) {
            desired = new Vec3(0.0D, desired.length(), 0.0D);
        }
        this.setDeltaMovement(this.getDeltaMovement().scale(0.72D).add(desired.scale(0.28D)));
    }

    private void hoverAuto() {
        Vec3 correction = new Vec3(this.hoverX - this.getX(), this.hoverY - this.getY(), this.hoverZ - this.getZ());
        if (correction.lengthSqr() > 1.0D || this.horizontalCollision) {
            this.moveAutoToward(this.hoverX, this.hoverY, this.hoverZ, 0.36D);
            return;
        }
        // 到位就彻底停住。凋灵那边是每 tick 乘 0.58 再补 0.025 的微调，
        // 放在战车这种大体型上会变成高频抖动，这里不要。
        this.setDeltaMovement(Vec3.ZERO);
    }

    private void faceTowardsTarget(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double dy = target.getY() + target.getBbHeight() * 0.5D - this.getEyeY();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal > 1.0E-4D) {
            float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
        }
        if (horizontal > 1.0E-4D) {
            this.setXRot((float) (-(Mth.atan2(dy, horizontal) * (180.0D / Math.PI))));
        }
    }

    private void haltAutoMoveControl() {
        this.getNavigation().stop();
        this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
    }

    /**
     * 跟随主人，照 {@code AbstractWitherServantBase#followOwner / ownerFollowTick / ownerHoverPoint}
     * （:864-937）：距离 &gt; 10 起步追、&lt;= 5 收手，悬停在主人侧后方 4 格
     * （主人宽于 4 格时按 {@code bbWidth/2 + 2} 让开），高度在主人上下 -2~+4 之间缓慢起伏。
     */
    private boolean followOwnerAuto(LivingEntity owner) {
        double distanceSqr = this.distanceToSqr(owner);
        if (this.ownerFollowing) {
            if (distanceSqr <= 5.0D * 5.0D) {
                this.ownerFollowing = false;
            }
        } else if (distanceSqr > 10.0D * 10.0D) {
            this.ownerFollowing = true;
            this.ownerFollowRecalc = 0;
        }
        if (!this.ownerFollowing) {
            // 凋灵式跟随：停下后仍把车头转向主人，不再保留旧朝向（否则看着像车尾对着人）。
            this.faceOwnerHorizontally(owner);
            return false;
        }
        if (--this.ownerFollowRecalc <= 0 || this.ownerFollowTarget == null) {
            this.ownerFollowRecalc = 10;
            this.ownerFollowTarget = this.ownerHoverPoint(owner);
        }
        this.moveAutoToward(this.ownerFollowTarget.x, this.ownerFollowTarget.y,
                this.ownerFollowTarget.z, 0.75D);
        this.faceOwnerHorizontally(owner);
        return true;
    }

    private Vec3 ownerHoverPoint(LivingEntity owner) {
        double standoff = Math.max(4.0D, owner.getBbWidth() * 0.5D + 2.0D);
        // 照 AbstractWitherServantBase#ownerHoverPoint：优先按“车当前相对主人的方位”
        // 取主人后侧，只有二者重合成一点时才退回按主人朝向取点。
        double dx = this.getX() - owner.getX();
        double dz = this.getZ() - owner.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal < 1.0E-3D) {
            float yaw = owner.getYRot() * Mth.DEG_TO_RAD;
            dx = Mth.sin(yaw) * standoff;
            dz = -Mth.cos(yaw) * standoff;
        } else {
            dx = dx / horizontal * standoff;
            dz = dz / horizontal * standoff;
        }
        double hoverY = owner.getY() + owner.getBbHeight() * 0.5D;
        return new Vec3(owner.getX() + dx, hoverY, owner.getZ() + dz);
    }

    /** 跟随时车头水平朝向主人；只转 yaw，不让车身按主人高度俯仰。 */
    private void faceOwnerHorizontally(LivingEntity owner) {
        double dx = owner.getX() - this.getX();
        double dz = owner.getZ() - this.getZ();
        if (dx * dx + dz * dz <= 1.0E-4D) {
            return;
        }
        float wanted = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        // 与凋灵仆从 FollowOwner 的 LookControl 转向速度取同一值。
        float yaw = Mth.approachDegrees(this.getYRot(), wanted, 10.0F);
        this.setYRot(yaw);
        this.yRotO = yaw;
        this.yBodyRot = yaw;
        this.yBodyRotO = yaw;
        this.yHeadRot = yaw;
        this.yHeadRotO = yaw;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isVitalityCore(stack)) {
            if (this.isAutoPilot()) {
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            this.setAutoPilot(true);
            if (!this.level().isClientSide) {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.translatable(
                                "message.goety_supreme.serpon_chariot.activated"),
                        true);
            }
            this.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.0F, 1.0F);
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (this.canRideAbout(player)) {
            if (!this.level().isClientSide) {
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (stack.is(net.minecraft.tags.ItemTags.create(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "ingots/serpon_alloy")))) {
            this.heal(this.getMaxHealth() / 8.0F);
            float pitch = 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
            this.playSound(jerotesSound("repair_mob", SoundEvents.ANVIL_USE), 1.0F, pitch);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    /** 用户口径：必须空手右键才能骑上去（手里拿东西时走物品交互）。 */
    private boolean canRideAbout(Player player) {
        return this.isAlive()
                && this.canAddPassenger(player)
                && !player.isShiftKeyDown()
                && player.getMainHandItem().isEmpty()
                && player.getOffhandItem().isEmpty();
    }

    // ---------------------------------------------------------------- 免伤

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
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.RAVAGER_STEP, 0.15F, 1.0F);
    }

    @Override
    public SoundEvent getHurtSound(DamageSource source) {
        return jerotesSound("serpon_chariot_death", SoundEvents.RAVAGER_HURT);
    }

    @Override
    public SoundEvent getDeathSound() {
        return jerotesSound("serpon_chariot_death", SoundEvents.RAVAGER_DEATH);
    }

    @Override
    public void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= 20 && !this.level().isClientSide && !this.isRemoved()) {
            this.remove(RemovalReason.DISCARDED);
        }
    }

    @Override
    public void move(MoverType type, Vec3 movement) {
        super.move(type, movement);
    }

    @Override
    public Pose getPose() {
        return Pose.STANDING;
    }
}
