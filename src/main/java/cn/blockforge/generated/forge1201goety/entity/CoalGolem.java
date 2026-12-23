package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.client.particles.SmashParticleOption;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.entities.ModEntityType;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import com.Polarice3.Goety.common.entities.ally.golem.RaiderGolemServant;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.common.entities.projectiles.ScatterMine;
import com.Polarice3.Goety.common.entities.util.CameraShake;
import com.Polarice3.Goety.common.items.block.RedstoneGolemSkullItem;
import com.Polarice3.Goety.config.AttributesConfig;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.Polarice3.Goety.utils.SoundUtil;
import com.google.common.collect.ImmutableList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.Tags;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Stream;

public class CoalGolem extends RaiderGolemServant {
    protected static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(CoalGolem.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> ANIM_STATE = SynchedEntityData.defineId(CoalGolem.class, EntityDataSerializers.INT);

    /** 手炮发射动画（1.9167 秒）。 */
    public static final String HAND_CANNON = "hand_cannon";
    /** 待命三段：开始 / 循环 / 结束（用户口径 2026-11-14：主人下令待命时播开始，解除时播结束）。 */
    public static final String STAY_START = "stay_start";
    public static final String STAY_IDLE = "stay_idle";
    public static final String STAY_END = "stay_end";
    /** 待命三段各自的时长：0.75 秒 = 15 刻。 */
    private static final int STAY_TRANSITION_TICKS = 15;
    public static String ACTIVATE = "activate";
    public static String IDLE = "idle";
    public static String ATTACK = "attack";
    public static String SUMMON = "summon";
    public static String TO_SIT = "to_sit";
    public static String TO_STAND = "to_stand";
    public static String SIT = "sit";
    public static String NOVELTY = "novelty";
    public static String DEATH = "death";
    /** 重击（`重击` 动画 2.5833 秒）。 */
    public static String SMASH = "smash";
    /** 掀地板动画 `掀地板` 时长 3.0 秒，所以 summonTick 按 3 秒算。 */
    public static float SUMMON_SECONDS_TIME = 3.0F;
    /** 掀地板动画里「双手刚插入地板」的帧：0.9167 秒 = 第 18 刻。 */
    public static final int SLAM_HAND_IMPACT_TICK = 18;
    /** 掀地板动画里「掀起地震波」的帧：2.4167 秒 = 第 48 刻。 */
    public static final int SLAM_QUAKE_TICK = 48;
    /** 掀地板动画总长（刻）。 */
    public static final int SLAM_TOTAL_TICKS = 60;
    private int activateTick;
    private int idleTime;
    public int summonTick;
    private int summonCool;
    public int attackTick;
    public int postAttackTick;
    public int isSittingDown;
    public int isStandingUp;
    public float getGlow;
    public float glowAmount = 0.03F;
    public int noveltyTick;
    public int deathTime = 0;
    public DamageSource coalLastDamageSource;
    public long coalLastDamageStamp;
    public float deathRotation = 0.0F;
    public boolean markChanged = true;
    public boolean isNovelty = false;
    public boolean isPostAttack = false;
    public boolean isFlash = false;
    public AnimationState activateAnimationState = new AnimationState();
    public AnimationState idleAnimationState = new AnimationState();
    public AnimationState noveltyAnimationState = new AnimationState();
    public AnimationState attackAnimationState = new AnimationState();
    public AnimationState summonAnimationState = new AnimationState();
    public AnimationState toSitAnimationState = new AnimationState();
    public AnimationState toStandAnimationState = new AnimationState();
    public AnimationState sitAnimationState = new AnimationState();
    public AnimationState deathAnimationState = new AnimationState();
    /** 重击动画状态（`CoalGolemAnimations.重击`）。 */
    public AnimationState smashAnimationState = new AnimationState();
    public AnimationState handCannonAnimationState = new AnimationState();
    public AnimationState stayStartAnimationState = new AnimationState();
    public AnimationState stayIdleAnimationState = new AnimationState();
    public AnimationState stayEndAnimationState = new AnimationState();

    // ===== 掀地板（照强化红石巨兽的 wipe/quake）=====
    /** 连续多少次攻击没触发掀地板，达到 COAL_GOLEM_SLAM_GUARANTEE 就必定触发。 */
    private int slamStreak;
    /** 地震波剩余刻数。 */
    private int quakeTicks;
    /** 地震波已推进刻数。 */
    private int quakeAge;
    private double quakeOriginX;
    private double quakeOriginY;
    private double quakeOriginZ;
    private Vec3 quakeDir = Vec3.ZERO;
    private final java.util.Set<Integer> quakeHits = new java.util.HashSet<>();
    /** 本次掀地板是否已经结算过「双手插地」那一下。 */
    private boolean slamHandDone;

    // ===== 重击（照监狱傀儡 smash）=====
    private int smashStreak;
    /** 重击已播放刻数。 */
    private int smashTick;
    /** 本次重击是否已经结算过伤害。 */
    private boolean smashImpactDone;
    /** 重击的伤害帧：`重击` 动画在 1.4583 秒（第 29 刻）把手臂压到最低点，判定就落在这一刻。 */
    public static final int SMASH_IMPACT_TICK = 29;
    /** 重击动画总长：`重击` 2.5833 秒 ≈ 52 刻。 */
    public static final int SMASH_TOTAL_TICKS = 52;

    // ===== 手炮（用户口径 2026-11-14：敌人在 8 格外抬手射一发，伤害 = 攻击力，冷却 10 秒）=====
    /** 触发距离：目标超过这个距离才用手炮。 */
    public static final double HAND_CANNON_MIN_DISTANCE = 8.0D;
    /** 冷却：10 秒 = 200 刻。 */
    public static final int HAND_CANNON_COOLDOWN_TICKS = 200;
    /** 发射帧：`手炮发射` 里 downbody 后坐的关键帧在 1.0417~1.125 秒，取第 22 刻。 */
    public static final int HAND_CANNON_FIRE_TICK = 22;
    /** 动画总长：1.9167 秒 ≈ 39 刻。 */
    public static final int HAND_CANNON_TOTAL_TICKS = 39;
    /** 手炮已播放刻数；-1 表示没在放。 */
    private int handCannonTick = -1;
    /** 手炮剩余冷却。 */
    private int handCannonCooldown;
    /** 待命三段（开始/循环/结束）的过渡计时；-1 表示没有过渡在进行。 */
    private int stayTransitionTick = -1;

    // ===== 燃烧状态（照 FurnaceGolem 的机制，数值按用户口径）=====
    /** 煤炭燃料时长（MC 燃料表）。 */
    public static final int COAL_BURN_TICKS = 1600;
    /** 煤炭块燃料时长（MC 燃料表）。 */
    public static final int COAL_BLOCK_TICKS = 16000;
    /** 燃烧时长上限。 */
    public static final int MAX_BURN_TICKS = 72000;
    /** 燃烧时普通攻击附加的固定火焰伤害。 */
    public static final float BURN_ATTACK_FIRE_DAMAGE = 3.0F;
    /** 燃烧时重击附加的固定火焰伤害。 */
    public static final float BURN_SMASH_FIRE_DAMAGE = 5.0F;
    /** 燃烧时普通攻击点燃目标秒数。 */
    public static final int BURN_ATTACK_FIRE_SECONDS = 4;
    /** 燃烧贴图帧数与每帧刻数（照 FurnaceGolem）。 */
    public static final int BURN_FRAMES = 6;
    public static final int BURN_FRAME_TICKS = 2;

    private static final UUID BURN_SPEED_ID = UUID.fromString("7f3a1c2e-0001-4a2b-9c3d-1a2b3c4d5e01");
    private static final UUID BURN_DAMAGE_ID = UUID.fromString("7f3a1c2e-0002-4a2b-9c3d-1a2b3c4d5e02");
    private static final UUID BURN_ARMOR_ID = UUID.fromString("7f3a1c2e-0003-4a2b-9c3d-1a2b3c4d5e03");
    private static final UUID BURN_HEALTH_ID = UUID.fromString("7f3a1c2e-0004-4a2b-9c3d-1a2b3c4d5e04");

    private boolean burnHealthGranted;
    /** 已经补进当前生命的燃烧生命加成，用于「换档」时补差值（喂煤炭 → 喂煤炭块 时当前生命要跟上）。 */
    private double burnHealthBonusApplied;

    public CoalGolem(EntityType<? extends Owned> type, Level worldIn) {
        super(type, worldIn);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.UNPASSABLE_RAIL, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, 0.0F);
        this.moveControl = new MobUtil.noSpinControl(this);
    }

    /**
     * 敌对状态下是否要转换成敌对版。煤炭傀儡本体 true；
     * {@link HostileCoalGolem} 自己就是敌对版，必须返回 false，否则会无限转换。
     */
    protected boolean convertsWhenHostile() {
        return true;
    }

    protected void registerGoals() {
        super.registerGoals();
        // 不再用独立的 FloorSlamGoal / SmashGoal：
        // 照监狱傀儡 PrisonGolem#doHurtTarget，技能变体在「攻击命中」的那一刻 roll（见 doHurtTarget）。
        this.goalSelector.addGoal(2, new MeleeGoal());
        this.goalSelector.addGoal(5, new AttackGoal(1.2D));
    }

    @Override
    public void miscGoal() {
        // 【不要加 FloatGoal】照 Goety 的 RedstoneGolem#miscGoal（:114-119）—— 它故意只加 8/9/10，
        // 唯独没有 FloatGoal(0)。FloatGoal 会在水里不停 jump() 上浮，巨型傀儡会漂在水面上；
        // 红石傀儡、铁傀儡、墓灵巨像都没有它，所以它们在水里是沉的（用户口径 2026-11-14）。
        this.goalSelector.addGoal(8, new RaiderWanderGoal<>(this, 1.0D, 10));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_HEALTH.get())
                .add(Attributes.ARMOR, cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_ARMOR.get())
                .add(Attributes.MOVEMENT_SPEED, cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_SPEED.get())
                .add(Attributes.KNOCKBACK_RESISTANCE, cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_KNOCKBACK_RESISTANCE.get())
                .add(Attributes.ATTACK_KNOCKBACK, cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_ATTACK_KNOCKBACK.get())
                .add(ForgeMod.STEP_HEIGHT_ADDITION.get(), 1.0D)
                .add(Attributes.ATTACK_DAMAGE, cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_ATTACK.get())
                .add(Attributes.FOLLOW_RANGE, AttributesConfig.RedstoneGolemFollowRange.get());
    }

    public void setConfigurableAttributes(){
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH), cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_HEALTH.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_ARMOR.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE), cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_ATTACK.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.FOLLOW_RANGE), AttributesConfig.RedstoneGolemFollowRange.get());
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_FLAGS_ID, (byte)0);
        this.entityData.define(ANIM_STATE, 0);
        this.entityData.define(DATA_BURN_TICKS, 0);
        this.entityData.define(DATA_BURN_DURATION, 0);
        this.entityData.define(DATA_DORMANT, false);
        this.entityData.define(DATA_AWAKENING, false);
    }

    private static final EntityDataAccessor<Integer> DATA_BURN_TICKS =
            SynchedEntityData.defineId(CoalGolem.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Integer> DATA_BURN_DURATION =
            SynchedEntityData.defineId(CoalGolem.class, EntityDataSerializers.INT);

    /** 休眠标记：结构生成的煤炭傀儡初始为 true，玩家靠近后转 false。 */
    private static final EntityDataAccessor<Boolean> DATA_DORMANT =
            SynchedEntityData.defineId(CoalGolem.class, EntityDataSerializers.BOOLEAN);

    /** 苏醒动画进行中（从唤醒开始，播 20 刻结束）。 */
    private static final EntityDataAccessor<Boolean> DATA_AWAKENING =
            SynchedEntityData.defineId(CoalGolem.class, EntityDataSerializers.BOOLEAN);

    /** 苏醒动画专用计数器（4.25 秒 = 85 刻，和 CoalGolemAnimations.苏醒 的 withLength 对齐）。 */
    public static final int AWAKEN_TICKS = 85;
    /** 苏醒动作的关键时间点（对应动画关键帧 1.0F / 1.5F / 2.125F）。 */
    public static final int AWAKEN_STEP_TICK = 20;   // 起身站直
    public static final int AWAKEN_GRAB_TICK = 30;   // 手臂接上
    public static final int AWAKEN_ARM_TICK = 42;    // 转动手臂
    private int awakenTick;

    /** 休眠状态下玩家进入这个距离（格）就唤醒。 */
    public static final double DORMANT_WAKE_DISTANCE = 8.0D;

    /**
     * 是否处于休眠状态。
     *
     * <p>姿势保持 {@code STANDING}（不能用 {@code Pose.EMERGING} —— 那会改模型尺寸，
     * 看起来是「从地里钻出来」，不是苏醒动作的第一帧），只把动画冻结在 {@code ACTIVATE} 第 0 帧。
     */
    public boolean isDormant() {
        return this.entityData.get(DATA_DORMANT);
    }

    /** 是否正在播放苏醒动画（这段时间无敌、不显示血条、不索敌）。 */
    public boolean isAwakening() {
        return this.entityData.get(DATA_AWAKENING);
    }

    public void setDormant(boolean dormant) {
        this.entityData.set(DATA_DORMANT, dormant);
        if (dormant) {
            this.setPose(Pose.STANDING);
            this.activateTick = 0;
            this.awakenTick = 0;
            this.entityData.set(DATA_AWAKENING, false);
            // 休眠 = 苏醒动作的第 0 帧（不是待机 IDLE）
            this.setAnimationState(ACTIVATE);
        } else if (!this.level().isClientSide()) {
            // 唤醒：从头播一次完整的苏醒动画
            this.awakenTick = 0;
            this.entityData.set(DATA_AWAKENING, true);
            // 【必须先把状态清零再设回 ACTIVATE】
            // 客户端画动画靠 onSyncedDataUpdated：只有 ANIM_STATE 的「值发生变化」才会
            // activateAnimationState.start(tickCount)。休眠期间状态一直是 ACTIVATE，
            // 客户端那个 AnimationState 停在当初 start 的那一刻、早就播完了；
            // 不清零直接再设一次 ACTIVATE 值没变、不会重新 start，醒来就看不到苏醒动画。
            this.entityData.set(ANIM_STATE, 0);
            this.setAnimationState(ACTIVATE);
            // 激活瞬间发出一声呼吸（REDSTONE_GOLEM_AMBIENT），之后才恢复正常待机音效
            this.playSound(ModSounds.REDSTONE_GOLEM_AMBIENT.get(), this.getSoundVolume(), 1.0F);
        }
    }

    /** 是否处于燃烧状态。 */
    public boolean isBurning() {
        return this.entityData.get(DATA_BURN_TICKS) > 0;
    }

    public int getBurnTicks() {
        return this.entityData.get(DATA_BURN_TICKS);
    }

    private void setBurnTicks(int ticks) {
        this.entityData.set(DATA_BURN_TICKS, Math.max(0, Math.min(MAX_BURN_TICKS, ticks)));
    }

    private int fuelDuration() {
        return this.entityData.get(DATA_BURN_DURATION);
    }

    /** 喂的是煤炭块（而不是普通煤炭）—— 决定用哪一档加成。 */
    private boolean blockFuel() {
        return this.fuelDuration() >= COAL_BLOCK_TICKS;
    }

    private void tickBurning() {
        if (this.isInWaterOrBubble()) {
            this.setBurnTicks(0);
            this.entityData.set(DATA_BURN_DURATION, 0);
            this.burnHealthGranted = false;
        } else if (this.getBurnTicks() > 0) {
            this.setBurnTicks(this.getBurnTicks() - 1);
            if (this.getBurnTicks() == 0) {
                this.entityData.set(DATA_BURN_DURATION, 0);
                this.burnHealthGranted = false;
            }
        } else if (this.fuelDuration() != 0) {
            this.entityData.set(DATA_BURN_DURATION, 0);
        }
        this.updateBurnModifiers();
    }

    /** 燃烧加成：煤炭 2 攻 / 2 甲 / +15% 移速 / +15 血；煤炭块 5 攻 / 4 甲 / +30% 移速 / +30 血。 */
    private void updateBurnModifiers() {
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        var damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        var armor = this.getAttribute(Attributes.ARMOR);
        var health = this.getAttribute(Attributes.MAX_HEALTH);
        if (speed == null || damage == null || armor == null || health == null) {
            return;
        }
        removeBurnModifier(speed, BURN_SPEED_ID);
        removeBurnModifier(damage, BURN_DAMAGE_ID);
        removeBurnModifier(armor, BURN_ARMOR_ID);
        removeBurnModifier(health, BURN_HEALTH_ID);
        if (!this.isBurning()) {
            this.burnHealthGranted = false;
            this.burnHealthBonusApplied = 0.0D;
            return;
        }
        boolean block = this.blockFuel();
        double attackBonus = block ? 5.0D : 2.0D;
        double armorBonus = block ? 4.0D : 2.0D;
        double speedBonus = block ? 0.30D : 0.15D;
        double healthBonus = block ? 30.0D : 15.0D;
        damage.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                BURN_DAMAGE_ID, "Coal golem burning damage", attackBonus,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
        armor.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                BURN_ARMOR_ID, "Coal golem burning armor", armorBonus,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
        speed.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                BURN_SPEED_ID, "Coal golem burning speed", speedBonus,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_BASE));
        health.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                BURN_HEALTH_ID, "Coal golem burning health", healthBonus,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
        // 最大生命加了，当前生命也得跟着加 —— 而且换档（煤炭 → 煤炭块）时要补差值，
        // 不能只补第一次，否则「最大生命 30 但当前还是 15」就是经典老问题。
        if (healthBonus > this.burnHealthBonusApplied) {
            double delta = healthBonus - this.burnHealthBonusApplied;
            this.burnHealthBonusApplied = healthBonus;
            this.burnHealthGranted = true;
            this.setHealth(Math.min(this.getMaxHealth(), this.getHealth() + (float) delta));
        }
    }

    private static void removeBurnModifier(
            net.minecraft.world.entity.ai.attributes.AttributeInstance attribute, UUID id) {
        net.minecraft.world.entity.ai.attributes.AttributeModifier modifier = attribute.getModifier(id);
        if (modifier != null) {
            attribute.removeModifier(modifier);
        }
    }

    /**
     * 燃烧状态下的火焰附加伤害 —— 逐行照 {@code AbstractGolemServant#applyBonusDamage} 的核心：
     * 把目标的 {@code invulnerableTime} 清零再结算、之后恢复，也就是无视无敌帧（照熔炉傀儡）。
     */
    private void applyBurnFireDamage(LivingEntity target, float amount) {
        if (!this.isBurning() || target == null || !target.isAlive() || amount <= 0.0F) {
            return;
        }
        int invulnerable = target.invulnerableTime;
        target.invulnerableTime = 0;
        target.hurt(this.damageSources().onFire(), amount);
        target.invulnerableTime = Math.max(invulnerable, target.invulnerableTime);
        target.setSecondsOnFire(BURN_ATTACK_FIRE_SECONDS);
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this, this.hasPose(Pose.EMERGING) ? 1 : 0);
    }

    public void recreateFromPacket(ClientboundAddEntityPacket p_219420_) {
        super.recreateFromPacket(p_219420_);
        if (p_219420_.getData() == 1) {
            this.setPose(Pose.EMERGING);
        }

    }

    public void setAnimationState(String input) {
        this.setAnimationState(this.getAnimationState(input));
    }

    public void setAnimationState(int id) {
        this.entityData.set(ANIM_STATE, id);
    }

    public int getAnimationState(String animation) {
        if (Objects.equals(animation, ACTIVATE)){
            return 1;
        } else if (Objects.equals(animation, IDLE)){
            return 2;
        } else if (Objects.equals(animation, ATTACK)){
            return 3;
        } else if (Objects.equals(animation, SUMMON)){
            return 4;
        } else if (Objects.equals(animation, TO_SIT)){
            return 5;
        } else if (Objects.equals(animation, TO_STAND)){
            return 6;
        } else if (Objects.equals(animation, SIT)){
            return 7;
        } else if (Objects.equals(animation, NOVELTY)){
            return 8;
        } else if (Objects.equals(animation, DEATH)){
            return 9;
        } else if (Objects.equals(animation, SMASH)){
            return 10;
        } else if (Objects.equals(animation, HAND_CANNON)){
            return 11;
        } else if (Objects.equals(animation, STAY_START)){
            return 12;
        } else if (Objects.equals(animation, STAY_IDLE)){
            return 13;
        } else if (Objects.equals(animation, STAY_END)){
            return 14;
        } else {
            return 0;
        }
    }

    public void stopMostAnimation(AnimationState exception){
        for (AnimationState state : this.getAnimations()){
            if (state != exception){
                state.stop();
            }
        }
    }

    public int getCurrentAnimation(){
        return this.entityData.get(ANIM_STATE);
    }

    public boolean isCurrentAnimation(String animation) {
        return this.getCurrentAnimation() == this.getAnimationState(animation);
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> p_219422_) {
        if (ANIM_STATE.equals(p_219422_)) {
            if (this.level().isClientSide){
                switch (this.entityData.get(ANIM_STATE)){
                    case 0:
                        break;
                    case 1:
                        this.activateAnimationState.start(this.tickCount);
                        this.stopMostAnimation(this.activateAnimationState);
                        break;
                    case 2:
                        this.stopMostAnimation(this.idleAnimationState);
                        break;
                    case 3:
                        this.attackAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.attackAnimationState);
                        break;
                    case 4:
                        this.summonAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.summonAnimationState);
                        break;
                    case 5:
                        this.stopMostAnimation(this.toSitAnimationState);
                        this.toSitAnimationState.startIfStopped(this.tickCount);
                        break;
                    case 6:
                        this.stopMostAnimation(this.toStandAnimationState);
                        this.toStandAnimationState.startIfStopped(this.tickCount);
                        break;
                    case 7:
                        this.stopMostAnimation(this.sitAnimationState);
                        break;
                    case 8:
                        this.noveltyAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.noveltyAnimationState);
                        break;
                    case 9:
                        this.deathAnimationState.start(this.tickCount);
                        this.stopMostAnimation(this.deathAnimationState);
                        break;
                    case 10:
                        this.smashAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.smashAnimationState);
                        break;
                    case 11:
                        this.handCannonAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.handCannonAnimationState);
                        break;
                    case 12:
                        this.stayStartAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.stayStartAnimationState);
                        break;
                    case 13:
                        this.stayIdleAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.stayIdleAnimationState);
                        break;
                    case 14:
                        this.stayEndAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.stayEndAnimationState);
                        break;
                }
            }
        }

        super.onSyncedDataUpdated(p_219422_);
    }

    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putInt("ActivateTick", this.activateTick);
        pCompound.putInt("SummonTick", this.summonTick);
        pCompound.putInt("CoolDown", this.summonCool);
        pCompound.putInt("BurnTicks", this.getBurnTicks());
        pCompound.putInt("BurnDuration", this.fuelDuration());
        pCompound.putBoolean("Dormant", this.isDormant());
    }

    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        if (pCompound.contains("ActivateTick")) {
            this.activateTick = pCompound.getInt("ActivateTick");
        }
        if (pCompound.contains("SummonTick")) {
            this.summonTick = pCompound.getInt("SummonTick");
        }
        if (pCompound.contains("CoolDown")){
            this.summonCool = pCompound.getInt("CoolDown");
        }
        this.setBurnTicks(pCompound.getInt("BurnTicks"));
        this.entityData.set(DATA_BURN_DURATION,
                Math.min(COAL_BLOCK_TICKS, Math.max(0, pCompound.getInt("BurnDuration"))));
        if (pCompound.getBoolean("Dormant")) {
            this.setDormant(true);
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor pLevel, DifficultyInstance pDifficulty, MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData, @Nullable CompoundTag pDataTag) {
        if (pReason == MobSpawnType.STRUCTURE && this instanceof HostileCoalGolem) {
            // 废弃矿坑靠 spawn_overrides 生成敌对煤炭傀儡（照凶兆 heretic_shack 的写法），
            // 这条路径拿不到数据标记，所以在这里补上「初始休眠」——
            // 遗迹里的傀儡必须是雕像状态，等玩家靠近 8 格才播苏醒动画。
            this.setDormant(true);
        }
        if (pReason == MobSpawnType.MOB_SUMMONED){
            // 模具召唤 / 头骨+熔炉复活都走 MOB_SUMMONED。
            // 【不能再用 Pose.EMERGING】那条路径在 tick() 里 activateTick > 20 就 setPose(STANDING)，
            // 苏醒动画（ACTIVATE，4.25 秒 = 85 刻）才播 20 刻就被 AI 顶成 IDLE。
            // 改成 setDormant(false) 会走 DATA_AWAKENING 的完整 85 刻苏醒（awakenTick > AWAKEN_TICKS 才收尾）。
            this.setDormant(false);
        }
        return super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData, pDataTag);
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return ModSounds.REDSTONE_GOLEM_AMBIENT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        // 休眠中（遗迹里没被唤醒）不播待机呼吸声，只有被激活后才有
        if (this.isDormant()) {
            return null;
        }
        return ModSounds.REDSTONE_GOLEM_AMBIENT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource p_21239_) {
        return ModSounds.REDSTONE_GOLEM_HURT.get();
    }

    @Override
    protected void playStepSound(BlockPos p_20135_, BlockState p_20136_) {
        this.playSound(ModSounds.REDSTONE_GOLEM_STEP.get());
        CameraShake.cameraShake(this.level(), this.position(), 10.0F, 0.01F, 5, 0);
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.REDSTONE_GOLEM_DEATH.get();
    }

    private boolean getGolemFlag(int mask) {
        int i = this.entityData.get(DATA_FLAGS_ID);
        return (i & mask) != 0;
    }

    private void setGolemFlags(int mask, boolean value) {
        int i = this.entityData.get(DATA_FLAGS_ID);
        if (value) {
            i = i | mask;
        } else {
            i = i & ~mask;
        }

        this.entityData.set(DATA_FLAGS_ID, (byte)(i & 255));
    }

    public boolean isMeleeAttacking() {
        return this.getGolemFlag(1);
    }

    public void setMeleeAttacking(boolean attacking) {
        this.setGolemFlags(1, attacking);
        this.attackTick = 0;
        this.level().broadcastEntityEvent(this, (byte) 5);
    }

    protected boolean isImmobile() {
        return super.isImmobile() || this.isSummoning() || this.isActivating() || this.isDormant();
    }

    public boolean hasLineOfSight(Entity p_149755_) {
        return this.summonTick <= 0 && !this.isActivating() && super.hasLineOfSight(p_149755_);
    }

    @Override
    public int getSummonLimit(net.minecraft.world.entity.LivingEntity owner) {
        return cn.blockforge.generated.goetysupreme.util.ServantLimits.limitFor(this.getType());
    }

    public boolean isSummoning(){
        return this.summonTick > 0;
    }

    /**
     * 正在释放技能（掀地板 / 重击）时，普通近战必须让路。
     * 照监狱傀儡 {@code PrisonGolem.PrisonMeleeGoal.canUse()} 的 {@code !golem.isAttackAnimating()} 写法：
     * 技能播放期间把普通攻击的 goal 全部挡掉，否则技能会被平A打断（老问题）。
     */
    public boolean isPerformingSkill() {
        // 照监狱傀儡 PrisonGolem#isAttackAnimating() 的思路：看独立计数器，不看动画状态。
        // 动画状态随时会被别的分支改写，计数器只有 tick 能推进，这才是可靠的状态标志。
        return this.isSummoning() || this.smashTick > 0 || this.handCannonTick >= 0;
    }

    public boolean isSitting(){
        return this.isStaying() && !this.isMeleeAttacking() && !this.isSummoning() && !this.isMoving();
    }

    public List<AnimationState> getAnimations(){
        List<AnimationState> animationStates = new ArrayList<>();
        animationStates.add(this.activateAnimationState);
        animationStates.add(this.attackAnimationState);
        animationStates.add(this.idleAnimationState);
        animationStates.add(this.noveltyAnimationState);
        animationStates.add(this.summonAnimationState);
        animationStates.add(this.toSitAnimationState);
        animationStates.add(this.toStandAnimationState);
        animationStates.add(this.sitAnimationState);
        animationStates.add(this.deathAnimationState);
        animationStates.add(this.smashAnimationState);
        animationStates.add(this.handCannonAnimationState);
        animationStates.add(this.stayStartAnimationState);
        animationStates.add(this.stayIdleAnimationState);
        animationStates.add(this.stayEndAnimationState);
        return animationStates;
    }

    public void setStaying(boolean staying){
        // 取旧值：基类在「跟随 / 闲逛 / 警戒」之间切换时也会反复调 setStaying(false)，
        // 若不加这个判断，每次模式切换都会误播一遍「待命结束」动画。
        boolean wasStaying = this.isStaying();
        super.setStaying(staying);
        if (!this.level().isClientSide && wasStaying != staying) {
            // 主人下令待命 → 播「待命开始」；解除待命 → 播「待命结束」（用户口径 2026-11-14）
            this.stayTransitionTick = 0;
            this.setAnimationState(staying ? STAY_START : STAY_END);
            // 12/13 事件（音效/粒子）同样只在真变化时发：模式切换时基类会反复调
            // setStaying(false)，不拦的话每次切换都会重播一遍。
            if (staying) {
                this.level().broadcastEntityEvent(this, (byte) 12);
            } else if (this.isFollowing()) {
                this.level().broadcastEntityEvent(this, (byte) 13);
            }
        }
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        // 休眠中 + 苏醒动画过程中都无法受击
        if (!this.level().isClientSide() && (this.isDormant() || this.isActivating())) {
            return false;
        }
        return super.hurt(source, amount);
    }

    /**
     * 有主人的煤炭傀儡掉落固定材料（照 {@code PrisonGolem#dropCustomDeathLoot} 的写法）。
     *
     * <p>{@code spawnAtLocation(new ItemStack(...))} 这条路径不接收 looting 参数，
     * 所以天然不受抢夺影响；{@code getTrueOwner() == null} 就是「有主人」的判据。
     */
    @Override
    public void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (this.getTrueOwner() == null) {
            return;
        }
        this.spawnAtLocation(new ItemStack(net.minecraft.world.item.Items.COBBLESTONE,
                6 + this.random.nextInt(7)), 0.3F);
        this.spawnAtLocation(new ItemStack(net.minecraft.world.item.Items.COAL,
                3 + this.random.nextInt(3)), 0.3F);
    }

    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= 30) {
            this.spawnAnim();
            // 煤炭傀儡掉自己的头骨（照 RedstoneGolem 掉红石头骨的逻辑，只换物品）
            ItemStack itemStack = new ItemStack(cn.blockforge.generated.goetysupreme.GeneratedMod.COAL_GOLEM_SKULL_ITEM.get());
            if (this.getTrueOwner() != null){
                cn.blockforge.generated.goetysupreme.item.CoalGolemSkullItem.setOwner(this.getTrueOwner(), itemStack);
                if (this.getCustomName() != null){
                    cn.blockforge.generated.goetysupreme.item.CoalGolemSkullItem.setCustomName(this.getCustomName().getString(), itemStack);
                }
                ItemEntity itemEntity = this.spawnAtLocation(itemStack);
                if (itemEntity != null){
                    itemEntity.setExtendedLifetime();
                }
            } else if (this.level().random.nextFloat() <= 0.11F){
                this.spawnAtLocation(itemStack);
            }
            this.remove(RemovalReason.KILLED);
        }
        this.hurtTime = 1;
        this.setYRot(this.deathRotation);
        this.setYBodyRot(this.deathRotation);
    }

    public void die(DamageSource p_21014_) {
        this.setAnimationState(DEATH);
        this.deathRotation = this.getYRot();
        super.die(p_21014_);
    }

    public boolean canAnimateMove(){
        return this.isCurrentAnimation(IDLE) || this.isCurrentAnimation(ATTACK) || this.isCurrentAnimation(SUMMON);
    }

    public void handleDamageEvent(DamageSource p_270229_) {
        this.invulnerableTime = 20;
        this.hurtDuration = 10;
        this.hurtTime = this.hurtDuration;
        SoundEvent soundevent = this.getHurtSound(p_270229_);
        if (soundevent != null) {
            this.playSound(soundevent, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
        }

        this.hurt(this.damageSources().generic(), 0.0F);
        this.coalLastDamageSource = p_270229_;
        this.coalLastDamageStamp = this.level().getGameTime();
    }

    public EntityDimensions getDimensions(Pose p_29531_) {
        if (this.isSitting()) {
            return super.getDimensions(p_29531_).scale(1.0F, 0.85F);
        } else {
            return super.getDimensions(p_29531_);
        }
    }

    public boolean isActivating() {
        // 召唤时的钻地动画（EMERGING）+ 遗迹傀儡的苏醒动画，两者都算「正在激活」
        return this.hasPose(Pose.EMERGING) || this.isAwakening();
    }

    public void tick() {
        super.tick();
        if (this.isDeadOrDying()){
            this.setYRot(this.deathRotation);
            this.setYBodyRot(this.deathRotation);
        }
        //Nobody constantly calls refreshDimensions(). Only calls them once if there's certain changes. No idea why, probably for performance
        if (this.isSitting() && this.markChanged){
            this.refreshDimensions();
            this.markChanged = false;
        } else if (!this.isSitting() && !this.markChanged){
            this.refreshDimensions();
            this.markChanged = true;
        }
        // 照 Goety RedstoneGolem.tick：钻地动画（EMERGING）20 刻后自动恢复站立。
        // 这段之前漏了，activateTick 从不递增 → EMERGING 永不清 → isActivating() 永远 true
        // → hurt() 永远返回 false，表现就是「用头骨复活的煤炭傀儡无敌、kill 也杀不掉」。
        if (this.hasPose(Pose.EMERGING)) {
            ++this.activateTick;
            this.setAnimationState(ACTIVATE);
            if (this.activateTick > 20) {
                this.setPose(Pose.STANDING);
            }
        }
        if (this.isDormant()) {
            // 休眠 = 苏醒动作冻结在第 0 帧
            this.setAnimationState(ACTIVATE);
            if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
                Player nearby = serverLevel.getNearestPlayer(this, DORMANT_WAKE_DISTANCE);
                if (nearby != null && !nearby.isSpectator()) {
                    this.setDormant(false);
                }
            }
        } else if (this.isAwakening()) {
            // 苏醒动画：播满 85 刻（4.25 秒），和动画长度一致
            ++this.awakenTick;
            this.setAnimationState(ACTIVATE);
            // 按动画关键帧配音：起身 / 接手 / 转动手臂
            if (!this.level().isClientSide()) {
                if (this.awakenTick == AWAKEN_STEP_TICK) {
                    this.playSound(ModSounds.REDSTONE_GOLEM_STEP.get(), 1.0F, 0.9F);
                } else if (this.awakenTick == AWAKEN_GRAB_TICK) {
                    this.playSound(ModSounds.REDSTONE_GOLEM_ATTACK.get(), 1.0F, 0.8F);
                } else if (this.awakenTick == AWAKEN_ARM_TICK) {
                    this.playSound(
                            cn.blockforge.generated.goetysupreme.GeneratedMod.COAL_GOLEM_AWAKEN_ARM.get(),
                            1.0F, 1.0F);
                }
            }
            if (this.awakenTick > AWAKEN_TICKS) {
                this.entityData.set(DATA_AWAKENING, false);
            }
        }
        if (this.isHostile() && this.convertsWhenHostile()) {
            if (MobsConfig.RedstoneGolemHostileConvert.get()) {
                if (this.tickCount % 10 == 0) {
                    Mob mob = this.convertTo(ModEntityTypes.HOSTILE_COAL_GOLEM.get(), false);
                    if (mob != null) {
                        mob.setXRot(this.getXRot());
                        mob.setYRot(this.getYRot());
                        mob.setYBodyRot(this.getYRot());
                        mob.setYHeadRot(this.getYHeadRot());
                    }
                }
            }
        }
        if (this.level().isClientSide()) {
            if (this.isAlive() && !this.isActivating()) {
                // 休眠：把苏醒动作死死冻在第 0 帧 —— 每刻重新 start(tickCount)，
                // 让 activateAnimationState 的内部 tick 永远等于当前刻，播不出第二帧。
                if (this.isDormant()) {
                    this.activateAnimationState.start(this.tickCount);
                }
                this.idleAnimationState.animateWhen(!this.walkAnimation.isMoving() && this.isCurrentAnimation(IDLE), this.tickCount);
                this.sitAnimationState.animateWhen(!this.walkAnimation.isMoving() && this.isCurrentAnimation(SIT), this.tickCount);
                if (!this.isSummoning()){
                    this.glow();
                }
                if (this.summonTick > 0) {
                    this.isFlash = this.summonTick < 60 && this.summonTick > 55 || this.summonTick < 52 && this.summonTick > 47 || this.summonTick < 45 && this.summonTick > 40 || this.summonTick < 38 && this.summonTick > 20;
                    --this.summonTick;
                } else {
                    this.isFlash = false;
                }
            }
        }
        // 休眠 / 苏醒动画期间完全跳过服务端 AI：否则 idle/后摇/技能这些分支会不停
        // 把 ANIM_STATE 改成 IDLE，表现为傀儡在「苏醒态」和「待机」之间来回抽搐。
        if (!this.level().isClientSide && !this.isDormant() && !this.isAwakening()){
            if (!this.isDeadOrDying()) {
                // 重击播放期间绝不能走「回 IDLE」这条分支：
                // startSmash() 会把 isMeleeAttacking 设成 false，此时 summonTick 也是 0，
                // 若这里只判断那两个条件，重击的 ANIM_STATE 会在下一 tick 被顶成 IDLE，
                // 于是 isCurrentAnimation(SMASH) 恒 false、smashTick 永不递增 —— 这就是重击「永远吞」的真因。
                if (!this.isActivating() && !this.isMeleeAttacking() && !this.isPerformingSkill()) {
                    // 【TO_SIT / SIT / TO_STAND 动画还没做完，暂时不切】用户口径 2026-11-13
                    // 待命与警戒都直接用待机动画，isSittingDown / isStandingUp 计数器保留（体型缩放等功能不变）
                    if (this.isStaying()) {
                        this.isStandingUp = MathHelper.secondsToTicks(1);
                        if (this.isSittingDown > 0) {
                            --this.isSittingDown;
                        }
                        // 待命三段：主人下令时 setStaying 已经播了「待命开始」，这里 15 刻后切到循环「待命」；
                        // 解除待命时同理播「待命结束」，播完回待机（用户口径 2026-11-14）。
                        if (this.stayTransitionTick >= 0) {
                            ++this.stayTransitionTick;
                            if (this.stayTransitionTick > STAY_TRANSITION_TICKS) {
                                this.stayTransitionTick = -1;
                                this.setAnimationState(STAY_IDLE);
                            }
                        } else if (!this.isCurrentAnimation(STAY_IDLE)) {
                            this.setAnimationState(STAY_IDLE);
                        }
                    } else {
                        this.isSittingDown = MathHelper.secondsToTicks(1);
                        if (this.isStandingUp > 0) {
                            --this.isStandingUp;
                        }
                        if (this.stayTransitionTick >= 0) {
                            ++this.stayTransitionTick;
                            if (this.stayTransitionTick > STAY_TRANSITION_TICKS) {
                                this.stayTransitionTick = -1;
                                this.setAnimationState(IDLE);
                            }
                        } else if (this.isCurrentAnimation(STAY_IDLE) || this.isCurrentAnimation(STAY_START)) {
                            this.setAnimationState(IDLE);
                        } else if (!this.isPostAttack && !this.isNovelty && !this.isPerformingSkill()
                                && !this.isCurrentAnimation(HAND_CANNON)) {
                            this.setAnimationState(IDLE);
                        }
                    }
                }
                if (this.isAlive() && !this.isActivating()) {
                    if (this.isNovelty) {
                        this.jumping = false;
                        this.xxa = 0.0F;
                        this.zza = 0.0F;
                        ++this.noveltyTick;
                        // 【不要播 REDSTONE_GOLEM_CHEST】那是红石傀儡「打开胸口放地雷」的音效，
                        // 煤炭傀儡闲置时播它，听起来就像凭空放地雷。用户口径 2026-11-13 删掉。
                        if (this.noveltyTick == 42) {
                            this.playSound(ModSounds.REDSTONE_GOLEM_GROWL.get());
                            this.gameEvent(GameEvent.ENTITY_ROAR, this);
                        }
                        if (this.noveltyTick >= 92 || this.getTarget() != null || this.hurtTime > 0) {
                            this.isNovelty = false;
                        }
                    } else {
                        this.noveltyTick = 0;
                    }
                    if (!this.isMeleeAttacking() && !this.isPerformingSkill() && !this.isMoving() && !this.isStaying()) {
                        ++this.idleTime;
                        if (this.level().random.nextFloat() <= 0.05F && this.hurtTime <= 0 && (this.getTarget() == null || this.getTarget().isDeadOrDying()) && !this.isNovelty && this.idleTime >= MathHelper.minutesToTicks(1)) {
                            this.idleTime = 0;
                            this.isNovelty = true;
                            this.setAnimationState(NOVELTY);
                        }
                    } else {
                        this.idleTime = 0;
                        this.isNovelty = false;
                    }
                    this.tickBurning();
                    FurnaceGolem.tickBurningHeal(this,isBurning());
                    if (this.summonTick > 0) {
                        --this.summonTick;
                    }
                    if (this.summonCool > 0) {
                        --this.summonCool;
                    }
                    // 手炮：目标在 8 格外时抬手射一发（冷却 10 秒）
                    this.tickHandCannon();
                    if (this.isMeleeAttacking()) {
                        ++this.attackTick;
                    }
                    // ===== 重击：照监狱傀儡 AbstractGolemServant#attackAnimationTick 的做法 =====
                    // 用独立字段 smashTick 驱动整个生命周期，不再拿 ANIM_STATE 当状态标志 ——
                    // 动画状态随时可能被上面的「回 IDLE」分支顶掉，但独立计数器不会。
                    // 这就是监狱傀儡重击从不被吞、而我们之前一直被吞的根本差别。
                    if (this.smashTick > 0) {
                        ++this.smashTick;
                        // 视觉兜底：万一 ANIM_STATE 被别的分支改掉，这里每刻补回 SMASH
                        if (!this.isCurrentAnimation(SMASH)) {
                            this.setAnimationState(SMASH);
                        }
                        if (this.smashTick == SMASH_IMPACT_TICK) {
                            this.doSmashImpact();
                        }
                        if (this.smashTick > SMASH_TOTAL_TICKS) {
                            this.smashTick = 0;
                            this.setAnimationState(IDLE);
                        }
                    }
                    if (this.isPostAttack) {
                        ++this.postAttackTick;
                    }
                    if (this.postAttackTick >= 13) {
                        // 重击播放期间不能把动画顶成 IDLE，否则重击会被后摇逻辑吃掉（重击看不到的真因）
                        if (!this.isPerformingSkill()) {
                            this.setAnimationState(IDLE);
                        }
                        this.postAttackTick = 0;
                        this.isPostAttack = false;
                    }
                    if (this.isSummoning()) {
                        // ===== 掀地板（照强化红石巨兽的 wipe + quake，动画 3.0 秒 = 60 刻）=====
                        if (this.level() instanceof ServerLevel serverLevel) {
                            // 火焰特效从「背后高炉」喷出来：
                            // core 部件在模型坐标 (0, -40, +6)（1/16 格）→ 上方 2.5 格、身后 0.375 格，
                            // 模型 +z 是背后（-z 才是正面）。
                            float fYaw = this.yBodyRot * Mth.DEG_TO_RAD;
                            double furnaceX = this.getX() + Mth.sin(fYaw) * 0.375D;
                            double furnaceZ = this.getZ() - Mth.cos(fYaw) * 0.375D;
                            double furnaceY = this.getY() + 2.5D;
                            for (int i = 0; i < 2; ++i) {
                                double d0 = serverLevel.random.nextGaussian() * 0.01D;
                                double d1 = serverLevel.random.nextGaussian() * 0.01D;
                                double d2 = serverLevel.random.nextGaussian() * 0.01D;
                                serverLevel.sendParticles(ParticleTypes.FLAME,
                                        furnaceX + (serverLevel.random.nextDouble() - 0.5D) * 0.6D,
                                        furnaceY + (serverLevel.random.nextDouble() - 0.5D) * 0.6D,
                                        furnaceZ + (serverLevel.random.nextDouble() - 0.5D) * 0.6D,
                                        0, d0, d1, d2, 0.02F);
                            }
                            if (serverLevel.random.nextInt(3) == 0) {
                                serverLevel.sendParticles(ParticleTypes.SMOKE,
                                        furnaceX, furnaceY + 0.4D, furnaceZ,
                                        1, 0.0D, 0.02D, 0.0D, 0.01D);
                            }
                            int slamStart = (int) (MathHelper.secondsToTicks(SUMMON_SECONDS_TIME) + 5);
                            int elapsed = slamStart - this.summonTick;
                            // 0.9167 秒 = 第 18 刻：双手刚插入地板
                            if (!this.slamHandDone && elapsed >= SLAM_HAND_IMPACT_TICK) {
                                this.slamHandDone = true;
                                this.doSlamHandImpact();
                            }
                            // 2.4167 秒 = 第 48 刻：双手掀起，地震波启动
                            if (elapsed >= SLAM_QUAKE_TICK && this.quakeTicks <= 0) {
                                this.beginQuake();
                            }
                        }
                    } else {
                        if (this.isCurrentAnimation(SUMMON)){
                            this.setAnimationState(IDLE);
                        }
                    }
                    // 地震波每刻推进（与技能状态无关，独立跑完）
                    this.tickQuake();
                }
            }
        }
    }

    // ===================== 手炮（照强化红石巨兽的防空炮，去掉追踪） =====================

    /**
     * 手炮驱动：目标超过 8 格、冷却好了就播 `手炮发射`，第 {@link #HAND_CANNON_FIRE_TICK} 刻发射，
     * 全部播完进 10 秒冷却（用户口径 2026-11-14）。
     */
    private void tickHandCannon() {
        if (this.handCannonCooldown > 0) {
            --this.handCannonCooldown;
        }
        if (this.handCannonTick < 0) {
            if (this.handCannonCooldown <= 0 && this.canUseHandCannon()) {
                this.handCannonTick = 0;
                this.setAnimationState(HAND_CANNON);
            }
            return;
        }
        ++this.handCannonTick;
        // 视觉兜底：别被「回 IDLE」分支顶掉
        if (!this.isCurrentAnimation(HAND_CANNON)) {
            this.setAnimationState(HAND_CANNON);
        }
        if (this.handCannonTick == HAND_CANNON_FIRE_TICK) {
            this.fireHandCannon();
        }
        if (this.handCannonTick > HAND_CANNON_TOTAL_TICKS) {
            this.handCannonTick = -1;
            this.handCannonCooldown = HAND_CANNON_COOLDOWN_TICKS;
            this.setAnimationState(IDLE);
        }
    }

    private boolean canUseHandCannon() {
        if (this.isDormant() || this.isAwakening() || this.isStaying() || this.isPerformingSkill()
                || this.isMeleeAttacking() || this.isPostAttack || this.isActivating()) {
            return false;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        return this.distanceToSqr(target) > HAND_CANNON_MIN_DISTANCE * HAND_CANNON_MIN_DISTANCE && hasLineOfSight(target);
    }

    /**
     * 发射一发炮弹。弹体与强化红石巨兽防空炮同一个 {@link ScatterBomb}，
     * 但不带追踪：不写 ANTIAIR_HOMING 标签、重力照常、速度 1.0、抬升 {@code flat * 0.25}
     * （照 GoetyRedstoneMonstrosityRagingMixin#goetySupreme$fireScatterBomb 的非追踪分支）。
     * 伤害由 {@code GoetyScatterBombCoalDamageMixin} 从「攻击力 / 2」改成本体攻击力。
     */
    private void fireHandCannon() {
        CoalCannonShell bomb = new CoalCannonShell(this, this.level());
        Vec3 eye = cn.blockforge.generated.goetysupreme.util.CannonPalm.coal(this);
        bomb.setPos(eye.x, eye.y, eye.z);
        // 照 Goety 的 GraveGolem.shootProjectile（:696-720）：有目标就瞄目标，
        // 没目标就朝自己的视线方向射 —— 绝不会因为「发射那一刹那目标刚好丢了」而射不出来。
        // 之前写成 `if (target == null) return;`，表现就是抬手了却不出弹。
        LivingEntity target = this.getTarget();
        Vec3 aim;
        if (target != null && target.isAlive()) {
            Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D).subtract(eye);
            double flat = Math.sqrt(to.x * to.x + to.z * to.z);
            // 炮弹重力只有 ScatterBomb 的五分之一（0.006），抬升按同样比例缩小。
            double lift = flat * 0.05D;
            aim = new Vec3(to.x, to.y + lift, to.z);
        } else {
            aim = this.getLookAngle().scale(8.0D);
        }
        double length = aim.length();
        if (length < 1.0E-4D) {
            aim = this.getLookAngle();
            length = Math.max(aim.length(), 1.0E-4D);
        }
        bomb.setDeltaMovement(aim.scale(1.0D / length));
        // 发射音：照 Goety 墓地傀儡 GraveGolem.java:719 的 `playSound(GRAVE_GOLEM_BLAST, 1.0F, 1.0F)`
        this.playSound(ModSounds.GRAVE_GOLEM_BLAST.get(), 1.0F, 1.0F);
        this.level().addFreshEntity(bomb);
    }

    // ===================== 掀地板（照强化红石巨兽 wipe / quake） =====================

    /** 地震波扇面采样数、扩散角（照 GoetyRedstoneMonstrosityRagingMixin）。 */
    private static final int QUAKE_SAMPLES = 9;
    private static final double QUAKE_SPREAD = Math.PI * 0.6D;

    /**
     * 双手刚插入地板（动画第 18 刻）：在双手位置各造一个半径 = {@code hand_damage_radius} 的伤害区，
     * 固定 {@code hand_damage} 点伤害。粒子照 {@code tearGround}。
     */
    private void doSlamHandImpact() {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        double radius = cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_SLAM_HAND_RADIUS.get();
        // 用户口径（2026-11-13）：掀地板双手插进地板的伤害 = 1 + 攻击力 × 0.125
        float handAttackDamage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float damage = 1.0F + handAttackDamage * 0.125F;
        float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
        Vec3 look = new Vec3(-Mth.sin(yawRad), 0.0D, Mth.cos(yawRad));
        Vec3 right = new Vec3(look.z, 0.0D, -look.x);
        double halfWidth = this.getBbWidth() * 0.5D;
        for (int side = -1; side <= 1; side += 2) {
            Vec3 hand = this.position().add(right.scale(halfWidth * side)).add(look.scale(0.6D));
            AABB box = new AABB(hand.x - radius, this.getY() - 0.5D, hand.z - radius,
                    hand.x + radius, this.getY() + 2.5D, hand.z + radius);
            for (LivingEntity victim : server.getEntitiesOfClass(LivingEntity.class, box)) {
                if (victim == this || !victim.isAlive() || victim.isAlliedTo(this) || !this.canAttack(victim)) {
                    continue;
                }
                victim.hurt(this.damageSources().mobAttack(this), damage);
            }
            BlockPos pos = BlockPos.containing(hand.x, this.getY() - 0.2D, hand.z);
            BlockState state = server.getBlockState(pos);
            if (state.isAir()) {
                state = server.getBlockState(pos.below());
            }
            if (!state.isAir()) {
                server.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, state),
                        hand.x, this.getY() + 0.15D, hand.z, 8, 0.2D, 0.1D, 0.2D, 0.02D);
                // 双手插地时也把脚下方块掀起来，照强化红石巨兽 tearGround（初速压到一半）
                server.addFreshEntity(new FlungBlockEntity(server, hand.x, this.getY() + 0.1D, hand.z,
                        state, 0.1F + this.getRandom().nextFloat() * 0.12F));
            }
        }
        // 手插进地板那一声：用户提供的 mp3 里约 1 秒处的重击（已裁成 coal_golem_slam.ogg）
        this.playSound(cn.blockforge.generated.goetysupreme.GeneratedMod.COAL_GOLEM_SLAM.get(),
                this.getSoundVolume() * 0.8F, 1.0F);
        CameraShake.cameraShake(this.level(), this.position(), 10.0F, 0.15F, 0, 20);
    }

    /** 掀起（动画第 48 刻）：启动地震波，照 {@code beginWipeQuake}。 */
    private void beginQuake() {
        if (this.level().isClientSide()) {
            return;
        }
        // 用 yBodyRot（身体朝向）而不是 getYRot（头部朝向），否则地震波会歪
        float yawRad = this.yBodyRot * Mth.DEG_TO_RAD;
        this.quakeDir = new Vec3(-Mth.sin(yawRad), 0.0D, Mth.cos(yawRad));
        this.quakeOriginX = this.getX();
        this.quakeOriginZ = this.getZ();
        this.quakeOriginY = this.getY();
        this.quakeAge = 0;
        this.quakeTicks = cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_SLAM_QUAKE_TICKS.get();
        this.quakeHits.clear();
        this.playSound(net.minecraft.sounds.SoundEvents.BLAZE_SHOOT, this.getSoundVolume() * 1.5F, 0.55F);
        this.playSound(net.minecraft.sounds.SoundEvents.FIRECHARGE_USE, this.getSoundVolume() * 1.2F, 0.6F);
        this.playSound(ModSounds.DIRT_DEBRIS.get(), this.getSoundVolume() * 1.2F, 0.5F);
        CameraShake.cameraShake(this.level(), this.position(), 22.5F, 0.3F, 0, 30);
    }

    /** 地震波每刻推进，照 {@code tickQuake}；范围按体型 1.6/4.0 = 0.4 缩放。 */
    private void tickQuake() {
        if (this.quakeTicks <= 0) {
            return;
        }
        this.quakeTicks--;
        if (!(this.level() instanceof ServerLevel server)) {
            this.quakeTicks = 0;
            return;
        }
        double start = cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_SLAM_QUAKE_START.get();
        double speed = cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_SLAM_QUAKE_SPEED.get();
        double columnHalf = cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_SLAM_QUAKE_COLUMN.get();
        float multiplier = cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_SLAM_QUAKE_MULTIPLIER.get().floatValue();
        double knockback = cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_SLAM_QUAKE_KNOCKBACK.get();
        float attackDamage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        Vec3 dir = this.quakeDir;
        double front = start + speed * this.quakeAge;
        for (int i = 0; i < QUAKE_SAMPLES; i++) {
            double ratio = QUAKE_SAMPLES <= 1 ? 0.0D : (double) i / (QUAKE_SAMPLES - 1) - 0.5D;
            double angle = ratio * QUAKE_SPREAD;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            double sampleX = dir.x * cos - dir.z * sin;
            double sampleZ = dir.x * sin + dir.z * cos;
            double px = this.quakeOriginX + sampleX * front;
            double pz = this.quakeOriginZ + sampleZ * front;
            double ground = this.groundAt(px, pz, this.quakeOriginY);
            BlockPos pos = BlockPos.containing(px, ground - 0.15D, pz);
            BlockState state = server.getBlockState(pos);
            if (state.isAir()) {
                state = server.getBlockState(pos.below());
            }
            if (!state.isAir()) {
                server.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, state),
                        px, ground + 0.2D, pz, 5, 0.28D, 0.18D, 0.28D, 0.08D);
                server.sendParticles(ParticleTypes.CLOUD, px, ground + 0.15D, pz,
                        1, 0.18D, 0.06D, 0.18D, 0.02D);
                // 照强化红石巨兽的擦桌子：一半概率把地面方块掀飞出去（煤炭傀儡体型小，初速压到一半）
                if (this.getRandom().nextInt(2) == 0) {
                    server.addFreshEntity(new FlungBlockEntity(server, px, ground + 0.1D, pz,
                            state, 0.15F + this.getRandom().nextFloat() * 0.2F));
                }
            }
            AABB column = new AABB(px - columnHalf, ground - 2.0D, pz - columnHalf,
                    px + columnHalf, ground + 3.0D, pz + columnHalf);
            for (LivingEntity victim : server.getEntitiesOfClass(LivingEntity.class, column)) {
                if (victim == this || !victim.isAlive() || victim.isAlliedTo(this) || !this.canAttack(victim)) {
                    continue;
                }
                if (!this.quakeHits.add(victim.getId())) {
                    continue;
                }
                if (!victim.hurt(this.damageSources().mobAttack(this), attackDamage * multiplier)) {
                    this.quakeHits.remove(victim.getId());
                    continue;
                }
                victim.push(sampleX * knockback, 0.45D, sampleZ * knockback);
                if (victim.getBbWidth() <= 1.0F) {
                    victim.push(0.0D, 0.35D, 0.0D);
                }
            }
        }
        if (this.quakeAge % 3 == 0) {
            server.playSound(null, this.quakeOriginX + dir.x * front, this.getY(),
                    this.quakeOriginZ + dir.z * front, ModSounds.DIRT_DEBRIS.get(),
                    net.minecraft.sounds.SoundSource.HOSTILE, this.getSoundVolume(),
                    0.55F + this.getRandom().nextFloat() * 0.12F);
        }
        this.quakeAge++;
    }

    /** 找地面高度（照 {@code groundAt}）。 */
    private double groundAt(double x, double z, double refY) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        pos.set(Mth.floor(x), Mth.floor(refY), Mth.floor(z));
        for (int i = 0; i < 8; i++) {
            if (!this.level().getBlockState(pos).isAir()) {
                return pos.getY() + 1.0D;
            }
            pos.move(0, -1, 0);
        }
        return refY;
    }

    private void glow() {
        this.getGlow = Mth.clamp(this.getGlow + this.glowAmount, 0, 1);
        if (this.getGlow == 0 || this.getGlow == 1) {
            this.glowAmount *= -1;
        }
    }

    public void handleEntityEvent(byte pId) {
        if (pId == 4){
            this.playSound(ModSounds.REDSTONE_GOLEM_SUMMON.get());
            this.summonTick = (int) (MathHelper.secondsToTicks(SUMMON_SECONDS_TIME) + 5);
            this.getGlow = 1.0F;
        } else if (pId == 5){
            this.attackTick = 0;
        } else if (pId == 6){
            this.playSound(ModSounds.REDSTONE_GOLEM_ATTACK.get());
        } else if (pId == 7){
            this.deathRotation = this.getYRot();
            this.playSound(ModSounds.REDSTONE_GOLEM_DEATH.get(), 1.0F, 1.0F);
        } else if (pId == 12){
            this.isSittingDown = MathHelper.secondsToTicks(1);
        } else if (pId == 13){
            this.isStandingUp = MathHelper.secondsToTicks(1);
        } else {
            super.handleEntityEvent(pId);
        }
    }

    public double getAttackReachSqr(LivingEntity enemy) {
        return (double)(this.getBbWidth() * 6.0F + enemy.getBbWidth()) + 1.0D;
    }

    /**
     * 攻击命中判定点 —— 完全照监狱傀儡 {@code PrisonGolem#doHurtTarget}：
     * 每次攻击这一刻 roll 一次变体（掀地板 → 重击 → 普通平A），roll 中了就直接切成对应动画。
     * roll 点是「攻击命中」而不是独立 goal，所以不需要额外距离判断，也没有独立冷却。
     */
    public boolean doHurtTarget(Entity entityIn) {
        if (!this.level().isClientSide && !this.isMeleeAttacking() && !this.isPerformingSkill()) {
            int variant = this.rollAttackVariant();
            if (variant == VARIANT_SLAM) {
                this.startFloorSlam();
            } else if (variant == VARIANT_SMASH) {
                this.startSmash();
            } else {
                this.playSound(ModSounds.REDSTONE_GOLEM_PRE_ATTACK.get(), 1.5F, 1.0F);
                this.setMeleeAttacking(true);
            }
        }
        return true;
    }

    private static final int VARIANT_NORMAL = 0;
    private static final int VARIANT_SLAM = 1;
    private static final int VARIANT_SMASH = 2;

    /** roll 本次攻击的变体：掀地板冷却好了就必放（10 秒），否则 roll 重击（30%、保底 3）。 */
    private int rollAttackVariant() {
        // 掀地板：用户口径改成「10 秒冷却到了必定放」，不再参与概率 roll，
        // 这样它不会和重击抢 roll 名额，重击才有机会出场。
        if (this.summonCool <= 0) {
            return VARIANT_SLAM;
        }

        double smashChance = cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_SMASH_CHANCE.get();
        int smashGuarantee = cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_SMASH_GUARANTEE.get();
        boolean smash = this.smashStreak >= smashGuarantee
                || this.getRandom().nextDouble() * 100.0D < smashChance;
        this.smashStreak = smash ? 0 : this.smashStreak + 1;
        return smash ? VARIANT_SMASH : VARIANT_NORMAL;
    }

    /** 启动掀地板（原 FloorSlamGoal.start 的搬移）。 */
    private void startFloorSlam() {
        this.setMeleeAttacking(false);
        this.attackTick = 0;
        this.isPostAttack = false;
        this.postAttackTick = 0;
        this.playSound(net.minecraft.sounds.SoundEvents.BLAZE_SHOOT, this.getSoundVolume(), 0.75F);
        this.setAnimationState(SUMMON);
        this.summonTick = (int) (MathHelper.secondsToTicks(SUMMON_SECONDS_TIME) + 5);
        // 用户口径：掀地板改成「10 秒冷却的一次性技能，冷却到了必定放」
        this.summonCool = (int) MathHelper.secondsToTicks(10 + SUMMON_SECONDS_TIME);
        this.slamHandDone = false;
        this.quakeTicks = 0;
    }

    /** 启动重击（原 SmashGoal.start 的搬移）。 */
    private void startSmash() {
        this.setMeleeAttacking(false);
        this.attackTick = 0;
        this.isPostAttack = false;
        this.postAttackTick = 0;
        this.playSound(ModSounds.REDSTONE_GOLEM_ATTACK.get(), this.getSoundVolume(), 0.7F);
        this.setAnimationState(SMASH);
        this.smashImpactDone = false;
        this.smashTick = 1;
    }

    @Override
    public void tryKill(Player player) {
        if (this.killChance <= 0){
            this.warnKill(player);
        } else {
            super.tryKill(player);
        }
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (!(target instanceof Player) && target != null && this.getTarget() != target && this.summonCool <= 0){
            this.summonCool = MathHelper.secondsToTicks(SUMMON_SECONDS_TIME);
        }
        super.setTarget(target);
    }

    public InteractionResult mobInteract(Player pPlayer, InteractionHand p_230254_2_) {
        if (!this.level().isClientSide) {
            ItemStack itemstack = pPlayer.getItemInHand(p_230254_2_);
            // 喂燃料：照 FurnaceGolem#mobInteract，任何熔炉燃料都能点着，并播放点燃音效
            if (net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.isFuel(itemstack)) {
                int duration = net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity
                        .getFuel().getOrDefault(itemstack.getItem(), 0);
                if (duration > 0) {
                    if (!pPlayer.getAbilities().instabuild) {
                        itemstack.shrink(1);
                    }
                    this.setBurnTicks(Math.min(MAX_BURN_TICKS, this.getBurnTicks() + duration));
                    this.entityData.set(DATA_BURN_DURATION,
                            Math.max(this.fuelDuration(), Math.min(COAL_BLOCK_TICKS, duration)));
                    this.playSound(net.minecraft.sounds.SoundEvents.FLINTANDSTEEL_USE, 1.0F, 1.0F);
                    this.playSound(net.minecraft.sounds.SoundEvents.FURNACE_FIRE_CRACKLE, 1.0F, 1.0F);
                    if (this.level() instanceof ServerLevel server) {
                        server.sendParticles(ParticleTypes.FLAME, this.getX(),
                                this.getY() + this.getBbHeight() * 0.6D, this.getZ(),
                                8, 0.35D, 0.5D, 0.35D, 0.02D);
                    }
                    return InteractionResult.SUCCESS;
                }
            }
            if (this.getTrueOwner() != null && pPlayer == this.getTrueOwner()) {
                // 铁锭回血：固定 25 点（用户口径）
                if (itemstack.is(net.minecraft.world.item.Items.IRON_INGOT)
                        && this.getHealth() < this.getMaxHealth()) {
                    if (!pPlayer.getAbilities().instabuild) {
                        itemstack.shrink(1);
                    }
                    this.heal(25.0F);
                    this.playSound(SoundEvents.IRON_GOLEM_REPAIR, 1.0F, 1.5F);
                    if (this.level() instanceof ServerLevel serverLevel) {
                        for (int i = 0; i < 7; ++i) {
                            double d0 = serverLevel.random.nextGaussian() * 0.02D;
                            double d1 = serverLevel.random.nextGaussian() * 0.02D;
                            double d2 = serverLevel.random.nextGaussian() * 0.02D;
                            serverLevel.sendParticles(DustParticleOptions.REDSTONE,
                                    this.getRandomX(1.0D), this.getRandomY(), this.getRandomZ(1.0D),
                                    0, d0, d1, d2, 0.5F);
                        }
                    }
                    return InteractionResult.SUCCESS;
                }
                if ((itemstack.is(ModBlocks.REINFORCED_REDSTONE_BLOCK.get().asItem())
                        || itemstack.is(Tags.Items.STORAGE_BLOCKS_REDSTONE)
                        || itemstack.is(Tags.Items.DUSTS_REDSTONE))
                        && this.getHealth() < this.getMaxHealth()) {
                    if (!pPlayer.getAbilities().instabuild) {
                        itemstack.shrink(1);
                    }
                    if (itemstack.is(ModBlocks.REINFORCED_REDSTONE_BLOCK.get().asItem())){
                        this.heal(this.getMaxHealth() / 2.0F);
                        this.playSound(SoundEvents.IRON_GOLEM_REPAIR, 1.0F, 1.5F);
                    } else if (itemstack.is(Tags.Items.STORAGE_BLOCKS_REDSTONE)){
                        this.heal(this.getMaxHealth() / 4.0F);
                        this.playSound(SoundEvents.IRON_GOLEM_REPAIR, 1.0F, 1.25F);
                    } else {
                        this.heal((this.getMaxHealth() / 4.0F) / 8.0F);
                        this.playSound(SoundEvents.IRON_GOLEM_REPAIR, 0.25F, 1.0F);
                    }
                    if (this.level() instanceof ServerLevel serverLevel) {
                        for (int i = 0; i < 7; ++i) {
                            double d0 = serverLevel.random.nextGaussian() * 0.02D;
                            double d1 = serverLevel.random.nextGaussian() * 0.02D;
                            double d2 = serverLevel.random.nextGaussian() * 0.02D;
                            serverLevel.sendParticles(DustParticleOptions.REDSTONE, this.getRandomX(1.0D), this.getRandomY(), this.getRandomZ(1.0D), 0, d0, d1, d2, 0.5F);
                        }
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
    }

    /**
     * Attack and Melee Goals based of @Infamous-Misadventures codes to make animation sync up: <a href="https://github.com/Infamous-Misadventures/Dungeons-Mobs/blob/1.19/src/main/java/com/infamous/dungeons_mobs/entities/redstone/CoalGolemEntity.java#L92">...</a>
     */
    class AttackGoal extends MeleeAttackGoal {
        private final double moveSpeed;
        private int delayCounter;

        public AttackGoal(double moveSpeed) {
            super(CoalGolem.this, moveSpeed, true);
            this.moveSpeed = moveSpeed;
        }

        @Override
        public boolean canUse() {
            return !CoalGolem.this.isPerformingSkill()
                    && CoalGolem.this.getTarget() != null && CoalGolem.this.getTarget().isAlive();
        }

        @Override
        public void start() {
            CoalGolem.this.setAggressive(true);
            this.delayCounter = 0;
        }

        @Override
        public void stop() {
            CoalGolem.this.getNavigation().stop();
            if (CoalGolem.this.getTarget() == null) {
                CoalGolem.this.setAggressive(false);
            }
        }

        @Override
        public void tick() {
            LivingEntity livingentity = CoalGolem.this.getTarget();
            if (livingentity == null) {
                return;
            }

            CoalGolem.this.getLookControl().setLookAt(livingentity, CoalGolem.this.getMaxHeadYRot(), CoalGolem.this.getMaxHeadXRot());

            if (--this.delayCounter <= 0) {
                this.delayCounter = 10;
                CoalGolem.this.getNavigation().moveTo(livingentity, this.moveSpeed);
            }

            this.checkAndPerformAttack(livingentity, CoalGolem.this.distanceToSqr(livingentity.getX(), livingentity.getY(), livingentity.getZ()));
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity enemy, double distToEnemySqr) {
            if (CoalGolem.this.targetClose(enemy, distToEnemySqr) && !CoalGolem.this.isPostAttack
                    && !CoalGolem.this.isPerformingSkill()) {
                CoalGolem.this.doHurtTarget(enemy);
            }
        }

    }

    class MeleeGoal extends Goal {
        public MeleeGoal() {
            this.setFlags(EnumSet.of(Flag.LOOK, Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return CoalGolem.this.getTarget() != null && CoalGolem.this.isMeleeAttacking()
                    && !CoalGolem.this.isPerformingSkill();
        }

        /**
         * Is short so that the golem can immediately move after attacking, else it would stay in place until animation is finished.
         * 煤炭傀儡的 `攻击` 动画在 0.375 秒（第 8 刻）才把手砸到最低点，判定帧必须等到这一刻，
         * 所以这里比红石傀儡的 5 刻要放宽。
         */
        @Override
        public boolean canContinueToUse() {
            // `攻击` 动画 0.9167 秒 = 18.3 刻；goal 到第 9 刻放手（判定帧 8 已经过），
            // 剩下 13 刻交给下面的后摇，合计 22 刻 = 1.1 秒。
            // 另外一旦切到技能（掀地板 / 重击），这个 goal 必须立刻放手，
            // 否则它还会在 attackTick==1 时把动画覆盖成 ATTACK —— 这就是重击看不到的真因。
            return CoalGolem.this.attackTick < 9 && !CoalGolem.this.isPerformingSkill();
        }

        @Override
        public void start() {
            CoalGolem.this.setMeleeAttacking(true);
        }

        /**
         * Using Post Attack Tick to ensure that attack animation is stopped properly.
         */
        @Override
        public void stop() {
            CoalGolem.this.setMeleeAttacking(false);
            CoalGolem.this.isPostAttack = true;
        }

        @Override
        public void tick() {
            if (CoalGolem.this.getTarget() != null && CoalGolem.this.getTarget().isAlive()) {
                LivingEntity livingentity = CoalGolem.this.getTarget();
                double d0 = CoalGolem.this.distanceToSqr(livingentity.getX(), livingentity.getY(), livingentity.getZ());
                CoalGolem.this.getLookControl().setLookAt(livingentity, CoalGolem.this.getMaxHeadYRot(), CoalGolem.this.getMaxHeadXRot());
                if (CoalGolem.this.targetClose(livingentity, d0)){
                    CoalGolem.this.setYBodyRot(CoalGolem.this.getYHeadRot());
                    if (CoalGolem.this.attackTick == 1) {
                        CoalGolem.this.playSound(ModSounds.REDSTONE_GOLEM_ATTACK.get());
                        CoalGolem.this.setAnimationState(ATTACK);
                    }
                    if (CoalGolem.this.attackTick == 8) {
                        if (CoalGolem.this.targetClose(livingentity, d0)) {
                            this.hurtTarget(livingentity);
                            this.massiveSweep(CoalGolem.this, livingentity, 3.0D, 100.0D);
                        }
                    }
                }
            }
        }

        public void hurtTarget(Entity target) {
            float f = (float)CoalGolem.this.getAttributeValue(Attributes.ATTACK_DAMAGE);
            float f1 = (float)CoalGolem.this.getAttributeValue(Attributes.ATTACK_KNOCKBACK);

            boolean flag = target.hurt(CoalGolem.this.getServantAttack(), f);
            if (flag) {
                if (f1 > 0.0F && target instanceof LivingEntity livingEntity) {
                    if (livingEntity.getBoundingBox().getSize() > CoalGolem.this.getBoundingBox().getSize()){
                        livingEntity.knockback((double)(f1 * 0.5F), (double)Mth.sin(CoalGolem.this.getYRot() * ((float)Math.PI / 180F)), (double)(-Mth.cos(CoalGolem.this.getYRot() * ((float)Math.PI / 180F))));
                    } else {
                        MobUtil.forcefulKnockBack(livingEntity, (double)(f1 * 0.5F), (double)Mth.sin(CoalGolem.this.getYRot() * ((float)Math.PI / 180F)), (double)(-Mth.cos(CoalGolem.this.getYRot() * ((float)Math.PI / 180F))), 0.5D);
                    }
                    CoalGolem.this.setDeltaMovement(CoalGolem.this.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
                }

                CoalGolem.this.doEnchantDamageEffects(CoalGolem.this, target);
                CoalGolem.this.setLastHurtMob(target);
                // 燃烧状态：普通攻击固定附加火焰伤害（无视无敌帧）
                if (target instanceof LivingEntity fireVictim) {
                    CoalGolem.this.applyBurnFireDamage(fireVictim, BURN_ATTACK_FIRE_DAMAGE);
                }
            }
        }

        public void massiveSweep(LivingEntity source, LivingEntity exempt, double range, double arc){
            List<LivingEntity> hits = MobUtil.getAttackableLivingEntitiesNearby(source, range, 1.0F, range, range);
            for (LivingEntity target : hits) {
                float targetAngle = (float) ((Math.atan2(target.getZ() - source.getZ(), target.getX() - source.getX()) * (180 / Math.PI) - 90) % 360);
                float attackAngle = source.yBodyRot % 360;
                if (targetAngle < 0) {
                    targetAngle += 360;
                }
                if (attackAngle < 0) {
                    attackAngle += 360;
                }
                float relativeAngle = targetAngle - attackAngle;
                float hitDistance = (float) Math.sqrt((target.getZ() - source.getZ()) * (target.getZ() - source.getZ()) + (target.getX() - source.getX()) * (target.getX() - source.getX())) - target.getBbWidth() / 2f;
                if (target != exempt) {
                    if (hitDistance <= range && (relativeAngle <= arc / 2 && relativeAngle >= -arc / 2) || (relativeAngle >= 360 - arc / 2 || relativeAngle <= -360 + arc / 2)) {
                        this.hurtTarget(target);
                    }
                }
            }
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
    }


    /** 重击落点判定：照监狱傀儡 {@code slamAttackBox} —— 身体朝向前方 2 格为中心、半径 3 的立方体。 */
    public void doSmashImpact() {
        if (this.smashImpactDone || !(this.level() instanceof ServerLevel server)) {
            return;
        }
        this.smashImpactDone = true;
        double radius = cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_SMASH_RADIUS.get();
        double knockback = cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig.COAL_GOLEM_SMASH_KNOCKBACK.get();
        float attackDamage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        // 用户口径（2026-11-13）：双手下砸伤害 = 攻击力 × 1.5（原来的「攻击力 + bonus(5)」作废）
        float smashDamage = attackDamage * 1.5F;
        java.util.List<LivingEntity> hits = new java.util.ArrayList<>();
        AABB box = this.smashAttackBox(radius, hits);
        for (LivingEntity victim : hits) {
            if (victim == this || !victim.isAlive() || victim.isAlliedTo(this) || !this.canAttack(victim)) {
                continue;
            }
            if (victim.hurt(this.damageSources().mobAttack(this), smashDamage)) {
                // 燃烧状态：重击固定附加 5 点火焰伤害（掀地板不加，所以只挂在这里）
                this.applyBurnFireDamage(victim, BURN_SMASH_FIRE_DAMAGE);
                double dx = victim.getX() - this.getX();
                double dz = victim.getZ() - this.getZ();
                double len = Math.sqrt(dx * dx + dz * dz);
                if (len < 1.0E-4D) {
                    dx = 0.0D;
                    dz = 1.0D;
                    len = 1.0D;
                }
                victim.push(dx / len * knockback, 0.4D, dz / len * knockback);
            }
        }
        BlockState below = server.getBlockState(this.blockPosition().below());
        if (!below.isAir()) {
            for (int i = 0; i < 16; i++) {
                double ox = (this.getRandom().nextDouble() - 0.5D) * radius * 2.0D;
                double oz = (this.getRandom().nextDouble() - 0.5D) * radius * 2.0D;
                server.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, below),
                        this.getX() + ox, this.getY() + 0.15D, this.getZ() + oz, 1, 0.1D, 0.05D, 0.1D, 0.05D);
            }
        }
        // 重击特效：整段照监狱傀儡 PrisonGolem#spawnShockwave（PrisonGolem.java:491-518），
        // 唯一差别是颜色由 0xE8452A 换成白色（用户口径「用监狱傀儡的重击然后换成白色的就行」）。
        float smashYawRad = this.yBodyRot * Mth.DEG_TO_RAD;
        double smashLookX = -Mth.sin(smashYawRad);
        double smashLookZ = Mth.cos(smashYawRad);
        double shockX = this.getX() + smashLookX * 2.0D;
        double shockY = this.getY() + 0.15D;
        double shockZ = this.getZ() + smashLookZ * 2.0D;
        BlockParticleOption shockBlockParticles =
                new BlockParticleOption(ParticleTypes.BLOCK, below.isAir()
                        ? this.level().getBlockState(this.blockPosition().below(2)) : below);
        ColorUtil shockColor = new ColorUtil(0xFFFFFF);
        server.sendParticles(new SmashParticleOption(shockColor, 2.5F, 8),
                shockX, shockY + 0.05D, shockZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        server.sendParticles(new SmashParticleOption(shockColor, 4.0F, 10),
                shockX, shockY + 0.05D, shockZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        server.sendParticles(new SmashParticleOption(shockColor, 5.5F, 12),
                shockX, shockY + 0.05D, shockZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        ServerParticleUtil.windShockwaveParticle(server, shockColor, (float) radius, 0.0F, 12,
                new Vec3(shockX, shockY, shockZ));
        for (int i = 0; i < 8; i++) {
            ServerParticleUtil.circularParticles(server, shockBlockParticles, shockX, shockY, shockZ,
                    (float) radius);
        }
        // 砸地声：仍用红石巨兽的 smash，但显式走 HOSTILE 通道并提一点音量 ——
        // smash.ogg 本身只有 4991 字节（约 0.2 秒），原来走 NEUTRAL + 0.6 低 pitch，很容易被环境音盖掉。
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                ModSounds.REDSTONE_MONSTROSITY_SMASH.get(), net.minecraft.sounds.SoundSource.HOSTILE,
                this.getSoundVolume() * 1.2F, 0.7F);
        // 再叠一声爆炸：照监狱傀儡 PrisonGolem#spawnShockwave 的重击音（GENERIC_EXPLODE, 1.2F, 0.6F）
        this.playSound(SoundEvents.GENERIC_EXPLODE, 1.2F, 0.6F);
        CameraShake.cameraShake(this.level(), this.position(), 12.5F, 0.175F, 0, 20);
    }

    /** 照 {@code AbstractGolemServant.attackBox}：身体朝向前方 2 格为中心，半径 = horizontal 的立方体。 */
    private AABB smashAttackBox(double horizontalRadius, java.util.List<LivingEntity> out) {
        float yawRad = this.yBodyRot * Mth.DEG_TO_RAD;
        double lookX = -Mth.sin(yawRad);
        double lookZ = Mth.cos(yawRad);
        double centerX = this.getX() + lookX * 2.0D;
        double centerZ = this.getZ() + lookZ * 2.0D;
        AABB box = new AABB(
                centerX - horizontalRadius, this.getY() - 3.5D, centerZ - horizontalRadius,
                centerX + horizontalRadius, this.getY() + 3.5D, centerZ + horizontalRadius);
        out.addAll(this.level().getEntitiesOfClass(LivingEntity.class, box));
        return box;
    }

    public Crackiness getCrackiness() {
        return Crackiness.byFraction(this.getHealth() / this.getMaxHealth());
    }

    public enum Crackiness {
        NONE(1.0F),
        LOW(0.75F),
        MEDIUM(0.5F),
        HIGH(0.25F);

        private static final List<Crackiness> BY_DAMAGE = Stream.of(values()).sorted(Comparator.comparingDouble((p_28904_) -> {
            return (double)p_28904_.fraction;
        })).collect(ImmutableList.toImmutableList());
        private final float fraction;

        Crackiness(float p_28900_) {
            this.fraction = p_28900_;
        }

        public static Crackiness byFraction(float p_28902_) {
            for(Crackiness irongolem$crackiness : BY_DAMAGE) {
                if (p_28902_ < irongolem$crackiness.fraction) {
                    return irongolem$crackiness;
                }
            }

            return NONE;
        }
    }

}
