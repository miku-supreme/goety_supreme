package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ally.undead.PhantomServant;
import com.Polarice3.Goety.common.entities.neutral.SummonedFlying;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

/**
 * 凌翅（小 boss / 仆从共用本体），在 Goety {@link PhantomServant} 的基础上做：
 * 撕咬（1.5 倍伤害 + 强击飞）、召唤、飓风、哀嚎，以及仆从版的旗帜状态。
 *
 * <p>所有数值来自用户 2026-11-27 口径：125 血 / 护甲 4 / 击退抗性 0.75 / 攻击 12 / 飞行速度 0.8。
 */
public class SoarWingServant extends SoarWingBase
        implements cn.blockforge.generated.goetysupreme.api.SupremeChargeAuraHolder {

    /** 撞击伤害倍率（菈喵口径：基础攻击力 12 × 1.5 = 18）。 */
    // 俯冲撞击伤害倍率改由 SoarWingServantConfig.IMPACT_DAMAGE_MULTIPLIER 提供（用户 2026-12-08）。
    private static final java.util.UUID IMPACT_MODIFIER_ID =
            java.util.UUID.nameUUIDFromBytes("goety_supreme:soar_wing_impact".getBytes(java.nio.charset.StandardCharsets.UTF_8));

    /**
     * 击飞参数：直接复用 Goety 的 {@code MobUtil.mcd2Knockback}（MCD 那套带抛射角的击飞）。
     *
     * <p>4000 和「墓穴巨兽」的撞击一致（GraveMonstrosity:1316 用 4000 / 20°）。
     * 抛射角从 20° 提到 45°，因为用户口径是「不需要强击退，需要强击飞」：
     * 45° 时水平分量 4000/2000 × cos45° ≈ 1.41 格/刻（和原来的 1.1~1.45 相当），
     * 垂直分量 ≈ 1.41 格/刻（原来写死 0.42，顶点只有 1.1 格，几乎看不出「飞」）。</p>
     */
    private static final float LAUNCH_STRENGTH = 4000.0F;
    private static final float LAUNCH_ANGLE = 45.0F;

    /** 遮日半径（用户：12 格）。 */
    // 日影范围改由 SoarWingServantConfig.SHADE_RADIUS 提供（用户 2026-12-08）。

    /** 旗帜状态每秒回血量（用户：每秒 1 点）。 */
    private static final float BANNER_HEAL_PER_SECOND = 1.0F;

    /**
     * 哀嚎半径与持续时间（用户：半径 6 格、10 秒）。
     *
     * <p>半径的球心是<b>目标</b>，不是凌翅自己。凌翅按 {@code PhantomAttackStrategyGoal}
     * 的锚点在目标上方 20~40 格盘旋、水平再偏 5~15 格，3D 距离常态 20~45 格；
     * 以自己为球心 inflate(6) 的 AABB 里一个生物都没有，日志里三次哀嚎起手时
     * 目标距离分别是 27.1 / 38.4 / 48.7 格——侵蚀、衰弱、地面圈全空。
     * 改成以目标为球心后，6 格半径不变，只是「诅咒目标周围 6 格」。</p>
     */
    // 哀嚎半径与持续时间改由 SoarWingServantConfig.WAIL_RADIUS / WAIL_DURATION_TICKS 提供（用户 2026-12-08）。

    /** 三个技能的冷却（用户未给具体数值）。 */
    private static final int SUMMON_COOLDOWN_TICKS = 200;
    private static final int SUMMON_COOLDOWN_SPAN = 80;
    private static final int GALE_COOLDOWN_TICKS = 120;
    private static final int GALE_COOLDOWN_SPAN = 60;
    private static final int WAIL_COOLDOWN_TICKS = 240;
    private static final int WAIL_COOLDOWN_SPAN = 100;


    /** 仇恨记忆：Goety 的俯冲 goal 收尾时会清目标，凌翅要保留一段时间继续追。 */
    @Nullable
    private LivingEntity rememberedTarget;
    private int targetMemory;

    private void tickTargetMemory() {
        LivingEntity current = this.getTarget();
        if (current != null && current.isAlive()) {
            this.rememberedTarget = current;
            this.targetMemory = 120;
            return;
        }
        if (this.rememberedTarget != null && this.rememberedTarget.isAlive() && this.targetMemory > 0) {
            --this.targetMemory;
            if (this.getTarget() == null) {
                this.setTarget(this.rememberedTarget);
            }
        }
    }

    /** 同步到客户端的阶段序号（动画在客户端播，服务端的 phase 不同步的话客户端永远只看到飞行）。 */
    private static final net.minecraft.network.syncher.EntityDataAccessor<Byte> DATA_PHASE =
            net.minecraft.network.syncher.SynchedEntityData.defineId(SoarWingServant.class,
                    net.minecraft.network.syncher.EntityDataSerializers.BYTE);

    /** 同步到客户端的「正在放哪个技能」：-1 无，0 召唤/哀嚎，1 风刃。 */
    private static final net.minecraft.network.syncher.EntityDataAccessor<Byte> DATA_CAST =
            net.minecraft.network.syncher.SynchedEntityData.defineId(SoarWingServant.class,
                    net.minecraft.network.syncher.EntityDataSerializers.BYTE);

    /** 待命（旗帜）模式是否开启，客户端也要知道。 */
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DATA_BANNER =
            net.minecraft.network.syncher.SynchedEntityData.defineId(SoarWingServant.class,
                    net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    /** 撕咬动作的起始刻数（服务端 doHurtTarget 写入，客户端据此播 BITE）；-1 = 不在咬。 */
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> DATA_BITE_TICK =
            net.minecraft.network.syncher.SynchedEntityData.defineId(SoarWingServant.class,
                    net.minecraft.network.syncher.EntityDataSerializers.INT);

    private static final byte CAST_NONE = -1;
    private static final byte CAST_WAIL = 0;
    private static final byte CAST_WIND = 1;

    /** 凌翅自己的动作阶段：飞行 → 准备俯冲 → 俯冲 → 俯冲结束 → 爬升滑翔 → 飞行。 */
    public enum Phase {
        FLY, DIVE_PREPARE, DIVE, DIVE_END, GLIDE
    }

    /** Phase.values() 每次调用都会克隆数组，getPhase() 每 tick 被调十几次，这里缓存一份。 */
    private static final Phase[] PHASES = Phase.values();

    private Phase clientPhase = Phase.FLY;
    private int phaseTimer;
    private int diveCooldown;

    /** 起冲加速段的已用刻数（见 driveCharge 的 smoothstep）。 */
    private int diveRampTick;

    /** 起冲加速段总长（刻）：0.3 秒内把速度从 0 抬到全速，避免「悬停 → 全速」的顿挫。 */
    private static final int DIVE_RAMP_TICKS = 2;

    /** 客户端动画防抖：上一次确认的动画 state。 */
    private net.minecraft.world.entity.AnimationState lastAnimState;

    /** 俯冲锁定的方向（照 AbstractWitherServantBase.chargeDir：锁定后沿固定方向冲，不每 tick 重算）。 */
    private Vec3 chargeDir = Vec3.ZERO;

    /** 本次俯冲已命中的目标（照 ramHits），避免同一目标被重复结算。 */
    private final java.util.Set<UUID> diveHits = new java.util.HashSet<>();


    /** 死亡动画：CRASH_DEATH（1 秒，正好和基类 deathTime 20 刻对上）。 */
    @Override
    public void tickDeath() {
        if (deathTime==0 && !level().isClientSide && getOwnerId()!=null
                && getType()==cn.blockforge.generated.goetysupreme.util.ModEntityTypes.SOAR_WING_SERVANT.get()) {
            var soul=new net.minecraft.world.item.ItemStack(cn.blockforge.generated.goetysupreme.GeneratedMod.SOAR_WING_SOUL.get());
            com.Polarice3.Goety.common.items.revive.ReviveServantItem.setSummon(this,soul);
            com.Polarice3.Goety.common.items.revive.ReviveServantItem.setOwnerName(getTrueOwner(),soul);
            cn.blockforge.generated.goetysupreme.util.OwnerBoundLoot.deliver(this,soul);
        }
        super.tickDeath();
        if(level().isClientSide && lastAnimState!=deathAnimationState) {
            startOnlyAnimation(deathAnimationState);
            lastAnimState=deathAnimationState;
        }
    }

    /** 动作编号（照 AbstractGreenSmith 的 CAST_* 写法）。 */
    public static final int ANIM_NONE = 0;
    public static final int ANIM_DIVE_PREPARE = 1;
    public static final int ANIM_DIVE = 2;
    public static final int ANIM_DIVE_END = 3;
    public static final int ANIM_GLIDE = 4;
    public static final int ANIM_WIND_BLADE = 5;
    public static final int ANIM_WAIL = 6;
    public static final int ANIM_BANNER = 7;
    public static final int ANIM_DEATH = 8;
    public static final int ANIM_BITE = 9;
    public static final int ANIM_BANNER_COS = 10;
    public static final int ANIM_BANNER_RELEASE = 11;


    /**
     * 每个动画一个独立 AnimationState（照 NamelessWither）：切换动画时旧的 stop、新的 startIfStopped，
     * 保证非循环动画（俯冲准备/俯冲收尾/风刃/死亡）每次都从头播，不会被钳到末帧。
     * 模型对全部 state 都 animate，靠 startOnlyAnimation 决定谁在动。
     */
    public final net.minecraft.world.entity.AnimationState flyAnimationState =
            new net.minecraft.world.entity.AnimationState();
    public final net.minecraft.world.entity.AnimationState divePrepareAnimationState =
            new net.minecraft.world.entity.AnimationState();
    public final net.minecraft.world.entity.AnimationState diveAnimationState =
            new net.minecraft.world.entity.AnimationState();
    public final net.minecraft.world.entity.AnimationState diveEndAnimationState =
            new net.minecraft.world.entity.AnimationState();
    public final net.minecraft.world.entity.AnimationState glideAnimationState =
            new net.minecraft.world.entity.AnimationState();
    public final net.minecraft.world.entity.AnimationState windBladeAnimationState =
            new net.minecraft.world.entity.AnimationState();
    public final net.minecraft.world.entity.AnimationState wailAnimationState =
            new net.minecraft.world.entity.AnimationState();
    public final net.minecraft.world.entity.AnimationState bannerAnimationState =
            new net.minecraft.world.entity.AnimationState();
    public final net.minecraft.world.entity.AnimationState deathAnimationState =
            new net.minecraft.world.entity.AnimationState();
    public final net.minecraft.world.entity.AnimationState biteAnimationState =
            new net.minecraft.world.entity.AnimationState();
    public final net.minecraft.world.entity.AnimationState bannerCosAnimationState =
            new net.minecraft.world.entity.AnimationState();
    public final net.minecraft.world.entity.AnimationState bannerReleaseAnimationState =
            new net.minecraft.world.entity.AnimationState();

    private int summonTick = -1;
    private int galeTick = -1;
    /** 风刃起始时的 entity.tickCount，用它算真实经过的刻数（不依赖 goal 的 tick 频率）。 */
    private int galeStartTick;
    /** 两发风刃各自只发一次（避免 goal tick 跳刻时错过 30/50 那一下）。 */
    private boolean galeFired0;
    private boolean galeFired1;
    /** 客户端：上一 tick 的旗帜状态，用来检测进/出翻转并播 COS / RELEASE 过渡。 */
    private boolean lastBannerActive;
    /** 旗帜状态翻转后的目标值（true=进入，false=退出）。 */
    private boolean bannerFlippedTo;
    /** 旗帜状态翻转时的 tickCount；-1 = 没翻转。 */
    private int bannerFlipTick = -1;
    private int wailTick = -1;

    private int summonCooldown;
    private int galeCooldown;
    private int wailCooldown;

    /** 旗帜状态：待命时落地、回血、给友军加成。（真正的值同步在 DATA_BANNER） */
    private boolean bannerMode;
    private int bannerHealTimer;

    /** 俯冲时的动量穹顶（照炽背兽 / 强化红石巨兽那套 SupremeChargeAura）。 */
    private cn.blockforge.generated.goetysupreme.util.SupremeChargeAura chargeAura;

    /**
     * 俯冲冲刺时的穹顶特效。敌对版用蓝紫、仆从版用暗红（贴图主色），
     * 和 {@link #spawnSummonRoarWave} 的声纹配色保持一致。
     *
     * <p>{@code allowFlying = true}：SupremeChargeAura 默认会跳过所有 FlyingMob
     * （它原本是给地面冲刺单位做的，怕飞行的单位把穹顶穿进地里），凌翅是飞行生物，
     * 不开这个的话穹顶永远不显示。</p>
     */
    @Override
    public cn.blockforge.generated.goetysupreme.util.SupremeChargeAura supremeChargeAura() {
        if (this.chargeAura == null) {
            this.chargeAura = cn.blockforge.generated.goetysupreme.util.SupremeChargeAura.of(
                    this instanceof SoarWing
                            ? cn.blockforge.generated.goetysupreme.util.SupremeChargeAura.Theme.SOAR_WING
                            : cn.blockforge.generated.goetysupreme.util.SupremeChargeAura.Theme.SOAR_WING_SERVANT,
                    true);
        }
        return this.chargeAura;
    }

    public Phase getPhase() {
        if (this.level().isClientSide) {
            byte id = this.entityData.get(DATA_PHASE);
            return id >= 0 && id < PHASES.length ? PHASES[id] : Phase.FLY;
        }
        return this.clientPhase;
    }

    private void setPhase(Phase next) {
        this.clientPhase = next;
        this.entityData.set(DATA_PHASE, (byte) next.ordinal());
    }

    public boolean isBannerActive() {
        return this.level().isClientSide ? this.entityData.get(DATA_BANNER) : this.bannerMode;
    }

    public boolean isCastingWind() {
        return this.entityData.get(DATA_CAST) == CAST_WIND;
    }

    public boolean isCastingWail() {
        return this.entityData.get(DATA_CAST) == CAST_WAIL;
    }

    /** 是否正在放技能（照 AbstractGreenSmith.isCasting：cast != CAST_NONE）。技能 goal 统一用 !isCasting() 互斥。 */
    public boolean isCasting() {
        return this.entityData.get(DATA_CAST) != CAST_NONE;
    }

    private void setCast(byte cast) {
        this.entityData.set(DATA_CAST, cast);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_PHASE, (byte) 0);
        this.entityData.define(DATA_CAST, CAST_NONE);
        this.entityData.define(DATA_BANNER, false);
        this.entityData.define(DATA_BITE_TICK, -1);
    }

    public SoarWingServant(EntityType<? extends SummonedFlying> type, Level level) {
        super(type, level);
        this.setPhantomSize(1);
    }

    /** 处决前给予仆从 60 刻的警告宽限；宽限期内沿用 Summoned 的原处决行为。 */
    @Override
    public void tryKill(Player player) {
        if (this.level().isClientSide) {
            return;
        }
        if (this.getKillChance() <= 0) {
            this.warnKill(player);
            return;
        }
        super.tryKill(player);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.MAX_HEALTH.get())
                .add(Attributes.ARMOR, cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.ARMOR.get())
                .add(Attributes.ARMOR_TOUGHNESS, cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.ARMOR_TOUGHNESS.get())
                .add(Attributes.KNOCKBACK_RESISTANCE, cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.KNOCKBACK_RESISTANCE.get())
                .add(Attributes.ATTACK_DAMAGE, cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.ATTACK_DAMAGE.get())
                .add(Attributes.MOVEMENT_SPEED, cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.MOVEMENT_SPEED.get())
                .add(Attributes.FOLLOW_RANGE, cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.FOLLOW_RANGE.get());
    }

    /**
     * Goety 的 {@code PhantomServant.setConfigurableAttributes()} 会用 AttributesConfig
     * 把基础攻击力压成幻翼仆从的数值（默认 6），凌翅必须在这里改回自己的 12。
     */
    @Override
    public void setConfigurableAttributes() {
        net.minecraft.world.entity.ai.attributes.AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.MAX_HEALTH.get());
        }
        net.minecraft.world.entity.ai.attributes.AttributeInstance armor = this.getAttribute(Attributes.ARMOR);
        if (armor != null) {
            armor.setBaseValue(cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.ARMOR.get());
        }
        net.minecraft.world.entity.ai.attributes.AttributeInstance attack =
                this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) {
            attack.setBaseValue(cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.ATTACK_DAMAGE.get());
        }
    }


    @Override
    public boolean canStay() {
        return true;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    /** 遮日：自己不会被太阳灼烧（用户：太阳下不会自燃）。 */
    @Override
    public boolean isSunBurnTick() {
        return false;
    }

    @Override
    public boolean isSunSensitive() {
        return false;
    }

    @Override
    protected void registerGoals() {
        // 移动/盘旋/俯冲全部由 SoarWingBase 里复制来的幻翼三段 goal 负责，
        // 这里只额外挂三个技能 goal（不占 MOVE flag，不会抢飞行控制）。
        super.registerGoals();
        this.goalSelector.addGoal(0, new SummonFlightGoal());
        this.goalSelector.addGoal(0, new GaleGoal());
        this.goalSelector.addGoal(0, new WailGoal());
    }

    @Override
    public void aiStep() {
        // 待命切换必须早于本刻的导航和 travel，否则仍会沿上一刻的俯冲速度穿过地面。
        if (!level().isClientSide) this.setBannerMode(this.isStaying() && this.supportsBannerMode());
        else this.bannerMode=this.isBannerActive();
        if (!this.level().isClientSide) {
            // 阶段机与航向必须在本 tick 移动之前推进：super.aiStep() 内部会跑
            // goalSelector + MoveControl + travel，速度写在它之后的话本 tick 用不上
            // （位移永远慢一 tick，高速俯冲时看起来像在滑）。
            this.tickPhase();
            this.driveMovement();
        }
        super.aiStep();
        if (this.summonCooldown > 0) {
            --this.summonCooldown;
        }
        if (this.galeCooldown > 0) {
            --this.galeCooldown;
        }
        if (this.wailCooldown > 0) {
            --this.wailCooldown;
        }
        this.tickTargetMemory();
        // 旗帜状态翻转检测：客户端要靠它播 BANNER_COS（进入）/ BANNER_RELEASE（退出）过渡
        boolean bannerNow = this.isBannerActive();
        if (bannerNow != this.lastBannerActive) {
            this.lastBannerActive = bannerNow;
            this.bannerFlippedTo = bannerNow;
            this.bannerFlipTick = this.tickCount;
        }
        // 凌翅自带亡灵化（效果强度/时长照 Goety 的亡灵烛台：55 tick 一刷）
        if (!this.level().isClientSide) {
            this.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    com.Polarice3.Goety.common.effects.GoetyEffects.NECROSIS.get(), 55, 0, false, false));
        }
        if (!this.level().isClientSide) {
            this.tickShade();
            this.tickBanner();
            // 命中判定要看移动后的位置，所以放在 super.aiStep() 之后
            this.afterMovement();
        }
        if (this.level().isClientSide) {
            // 穹顶必须在客户端 tick：ChargeAura.startTick 是纯客户端状态（不同步），
            // 只有客户端自己调过 tick 才会 isVisible()。照 GraveMonstrosity:1124-1127
            // 和本工程 AbstractWitherServantBase:411-413 的写法，服务端不调。
            this.supremeChargeAura().tick(this, this.getPhase() == Phase.DIVE);
            this.tickClientAnimations();
        }
    }
    /**
     * 俯冲位移与悬停：必须放在 aiStep 末尾，晚于 goalSelector 和 PhantomMoveControl，
     * 否则速度会被盘旋控制每 tick 覆盖掉（表现就是「俯冲完全不动」）。
     * 俯冲照凋灵冲锋（AbstractWitherServantBase.doChargeDive）：方向在 DIVE_PREPARE 结束时锁定，
     * DIVE 阶段沿锁定的 chargeDir 直冲，不每 tick 重新瞄准（每 tick 重瞄才是「进游戏几百度旋转」的根因）。
     */
    private void driveMovement() {
        // 旗帜模式：位移完全交给 tickBanner()（缓缓落地 + 驻守），这里一个速度都不写。
        if (this.isBannerActive()) {
            return;
        }
        Phase phase = this.getPhase();
        // 准备俯冲播到 DIVE_LAUNCH_TICK（0.5 秒）就真正起冲——行为早于动作，
        // 动画仍然把 DIVE_PREPARE 剩下的部分播完。这样「准备 → 俯冲」的衔接里
        // 身体已经在移动，不会出现动画末帧前伸、位移还在原地的那一下停顿。
        if (phase == Phase.DIVE
                || (phase == Phase.DIVE_PREPARE && this.phaseTimer >= DIVE_LAUNCH_TICK)) {
            this.driveCharge();
            return;
        }
        if (phase == Phase.DIVE_PREPARE || this.isCastingWind()) {
            // 准备俯冲前段 / 风刃起手：原地悬停，只转朝向。
            // 俯仰交给动画（准备俯冲末帧本身已低头 45°），这里不写 XRot，否则会叠加过俯。
            this.setMoveTarget(this.position());
            this.setDeltaMovement(0.0D, 0.0D, 0.0D);
            LivingEntity aim = this.getTarget();
            if (aim != null && aim.isAlive()) {
                this.faceTowardsSmooth(aim.getEyePosition(), false);
            }
            return;
        }
        // DIVE_END / GLIDE：不写速度也不写朝向。
        // 照原版幻翼，命中后 attackPhase 已复位成 CIRCLE，盘旋 goal 把 moveTargetPoint 设到锚点上方，
        // MoveControl 每 tick 用 approachDegrees 抬头爬升 —— 这两个阶段只是不同动画，移动全交给它。
    }

    /**
     * 俯冲时补扇翅音效的间隔（刻）。原版 {@code SoarWingBase.tick()} 那个
     * {@code cos} 过零检测的周期是 {@code 360 / 7.448451 ≈ 48} 刻，
     * 俯冲一两秒就只听见一声。这里 4 刻补一声（每秒 5 次），音调 0.9~1.1 随机。
     */
    private static final int DIVE_FLAP_SOUND_INTERVAL = 4;

    /**
     * 沿锁定的 chargeDir 直冲（DIVE 全程 + DIVE_PREPARE 从 {@link #DIVE_LAUNCH_TICK} 起）。
     *
     * <p>凋灵系冲锋只有「接近目标」一个停止条件，目标一躲开就会一直往下钻到 60 刻超时
     * （表现就是没碰到人也怼着地面）。这里补三个收尾条件：冲过头、已经低于目标、撞地。
     * 每 4 tick 用 {@link #trackChargeDir()} 微调方向追踪目标，AABB 扫命中在
     * {@link #afterMovement()} 里做（要看移动后的位置）。</p>
     */
    private void driveCharge() {
        LivingEntity aim = this.getTarget();
        if (aim != null && aim.isAlive()) {
            Vec3 to = aim.position().add(0.0D, aim.getBbHeight() * 0.4D, 0.0D).subtract(this.position());
            if (to.dot(this.chargeDir) < 0.0D) {
                this.endDive("overshoot");
                return;
            }
            if (this.getY() < aim.getY() - 1.0D) {
                this.endDive("below-target");
                return;
            }
        }
        // 注意：SoarWingBase 是 noPhysics = true 的飞行实体，move() 不做碰撞检测，
        // onGround / verticalCollision 这两个字段压根不会更新（会一直保持 false/旧值）。
        // 原来这里用它们当收尾条件，一旦某次 onGround 残留为 true，刚起冲就 endDive，
        // 表现就是「准备俯冲结束 → 行为完全不动 → 卡一下」。noPhysics 本来就撞不到地，
        // 这两个条件对飞行单位没有意义，直接去掉。
        this.trackChargeDir();
        double speed = this.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)
                * cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.DIVE_SPEED_MULTIPLIER.get();
        // 起冲加速段：DIVE_PREPARE 前段是原地悬停（速度 0），到这里如果直接给全速，
        // 位移会在 1 tick 内从 0 跳到最大，视觉上就是「准备俯冲 → 顿一下再窜出去」。
        // 用 smoothstep 在 DIVE_RAMP_TICKS 内把速度从 0 抬到全速。
        if (this.diveRampTick < DIVE_RAMP_TICKS) {
            ++this.diveRampTick;
            double t = (double) this.diveRampTick / DIVE_RAMP_TICKS;
            speed *= t * t * (3.0D - 2.0D * t);
        }
        this.setDeltaMovement(this.chargeDir.scale(speed));
        this.faceDir(this.chargeDir);
        // 俯冲时翅膀扇得比盘旋勤：每 DIVE_FLAP_SOUND_INTERVAL 刻补一声。
        // playSound 走服务端广播，所有附近玩家都听得到。
        if (this.tickCount % DIVE_FLAP_SOUND_INTERVAL == 0) {
            this.playSound(SoundEvents.PHANTOM_FLAP, 1.5F,
                    0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    /**
     * 结束俯冲：进收尾、复位盘旋让回升 AI 接管。
     *
     * <p>速度不清零——照原版幻翼：PhantomSweepAttackGoal 撞到目标后只把 attackPhase 复位成
     * CIRCLE，俯冲动量原样保留，由 PhantomCircleAroundAnchorGoal 把 moveTargetPoint 设到
     * 锚点周围、PhantomMoveControl 每 tick 用 0.2 的插值把速度从「向下」拉成「向上」，
     * 视觉上就是「俯冲到底 → 拖着尾巴从下往上拉起来」。
     * 之前这里 setDeltaMovement(Vec3.ZERO) 等于当场把动量掐断，所以只会原地回正、不会上拖。</p>
     */
    private void endDive(String reason) {
        this.setPhase(Phase.DIVE_END);
        this.phaseTimer = 0;
        this.attackPhase = AttackPhase.CIRCLE;
        this.diveRampTick = 0;
        // 拉起姿态：只保留水平动量、把俯仰拉平。
        //
        // 俯冲结束时速度是朝下前方的，而接手拉升的 PhantomMoveControl 抬头只有 3°/刻。
        // 速度经它 0.2 的插值几刻就转向上，俯仰却要十几刻才转过来——中间那段就是
        // 「头朝下往上飞」，用户说的「尾巴先飞起来 / 直升机倒车起飞」。
        // 这里先把竖直分量清掉、俯仰归零，变成「撞完水平滑出去 → 再抬头爬升」，
        // 才是战斗机那种拉起。
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(v.x, 0.0D, v.z);
        this.setXRot(0.0F);
    }

    @Override
    protected boolean suppressMoveControl() {
        // 只有真正的俯冲冲刺阶段才由 driveMovement 接管速度。
        // DIVE_END 不锁：照原版幻翼，命中后 attackPhase 立刻复位 CIRCLE，
        // 由盘旋 goal + MoveControl 当刻就开始抬头回升，不能怼在原地停一秒。
        // 旗帜模式（待命）必须锁死：PhantomMoveControl 每刻会把速度往锚点（上方）拉，
        // 和 tickBanner() 的「缓缓落地」对着干，结果就是插着旗子还悬在半空飞。
        if (this.isBannerActive()) {
            return true;
        }
        Phase phase = this.getPhase();
        return phase == Phase.DIVE || phase == Phase.DIVE_PREPARE || this.isCastingWind();
    }

    /** 移动后判定：俯冲命中扫描（要看 super.aiStep() 之后的实际位置）。 */
    private void afterMovement() {
        // DIVE_PREPARE 从 DIVE_LAUNCH_TICK 起已经真正在冲了，这一段也要扫命中，
        // 否则「准备动作最后 0.35 秒已经撞到人」会漏掉。
        Phase phase = this.getPhase();
        if (phase == Phase.DIVE
                || (phase == Phase.DIVE_PREPARE && this.phaseTimer >= DIVE_LAUNCH_TICK)) {
            this.sweepDiveHits();
        }
    }

    /** 照 doChargeDive：每 4 tick 把锁定方向朝目标微调一点，目标移动也追得上。 */
    private void trackChargeDir() {
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && this.tickCount % 4 == 0) {
            Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.4D, 0.0D).subtract(this.position());
            if (to.lengthSqr() > 1.0E-6D) {
                this.chargeDir = this.chargeDir.add(to.normalize().scale(0.18D)).normalize();
            }
        }
    }

    /** 沿 chargeDir 冲撞时扫 AABB 命中（照 doChargeDive 的 sweep + 距离判定），命中/接近即切收尾。 */
    private void sweepDiveHits() {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        AABB sweep = this.getBoundingBox().inflate(1.0D);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, sweep)) {
            if (victim == this || !this.canAttackVictim(victim)) {
                continue;
            }
            if (this.diveHits.add(victim.getUUID())) {
                this.doHurtTarget(victim);
            }
        }
        // 照 doChargeDive 的 ramHitStopSqr：冲近目标就停，进收尾（不靠超时才停，那才叫抽象）
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && this.distanceToSqr(target) < 1.0D) {
            this.endDive("sweep-distance");
        }
    }

    /** 锁定冲锋方向（照 AbstractWitherServantBase.lockChargeDir），只在 DIVE_PREPARE 结束时调一次。 */
    private void lockChargeDir(@Nullable LivingEntity target) {
        Vec3 from = this.getEyePosition();
        Vec3 dir;
        if (target != null && target.isAlive()) {
            Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.4D, 0.0D);
            dir = to.subtract(from);
        } else {
            dir = this.getLookAngle();
        }
        if (dir.lengthSqr() < 1.0E-6D) {
            dir = new Vec3(0.0D, 0.0D, 1.0D);
        }
        this.chargeDir = dir.normalize();
        this.faceDir(this.chargeDir);
    }

    /**
     * 俯冲阶段的转向速率（度/刻）。
     *
     * <p>原来这里和盘旋共用 3.0，但 DIVE_PREPARE 只有 17 刻、其中第 10 刻就起冲了——
     * 朝向差 90° 时要 30 刻才转完，结果就是「身体已经沿 chargeDir 飞出去、头还朝着
     * 盘旋的切线方向」，用户说的「看起来像侧冲」。这里放到 12°/刻：90° 差 8 刻转完，
     * 正好在起冲前对准。盘旋那段用的是 MoveControl 自己的 2.0，不受影响。</p>
     */
    private static final float DIVE_FACE_DEGREES_PER_TICK = 12.0F;

    /**
     * 平滑转向（approachDegrees），避免瞬间转头导致「割裂/乱转」。
     *
     * @param includePitch false 时只转 yaw/body/head，不写 XRot —— 准备俯冲阶段要把俯仰
     *                     交给动画（动画末帧本身已低头 45°），再叠加实体 pitch 会过俯。
     */
    private void faceTowardsSmooth(Vec3 to, boolean includePitch) {
        Vec3 from = this.getEyePosition();
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        if (dx * dx + dz * dz < 1.0E-6D) {
            return;
        }
        float targetYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        // 幻翼渲染约定：XRot 负 = 低头（原版 PhantomMoveControl 用 -(atan2(-d1, d3))）
        float targetPitch = (float) Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        float yaw = net.minecraft.util.Mth.approachDegrees(this.getYRot(), targetYaw,
                DIVE_FACE_DEGREES_PER_TICK);
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.setYHeadRot(yaw);
        if (includePitch) {
            float pitch = net.minecraft.util.Mth.approachDegrees(this.getXRot(), targetPitch,
                    DIVE_FACE_DEGREES_PER_TICK);
            this.setXRot(pitch);
        }
    }

    /**
     * 朝向一个方向（俯冲用）。
     * 原版用 approachDegrees 每 tick 连续转；这里同样限速，避免每 tick 瞬转到位造成航向阶跃。
     * 俯仰同样按「负 = 低头」的幻翼约定。
     */
    private void faceDir(Vec3 dir) {
        double horizontal = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
        if (horizontal < 1.0E-6D) {
            return;
        }
        float targetYaw = net.minecraft.util.Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-dir.x, dir.z)));
        float targetPitch = (float) Math.toDegrees(Math.atan2(dir.y, horizontal));
        float yaw = net.minecraft.util.Mth.approachDegrees(this.getYRot(), targetYaw,
                DIVE_FACE_DEGREES_PER_TICK);
        float pitch = net.minecraft.util.Mth.approachDegrees(this.getXRot(), targetPitch,
                DIVE_FACE_DEGREES_PER_TICK);
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.setYHeadRot(yaw);
        this.setXRot(pitch);
    }


    /** 是否处于盘旋段（只看自己的动画阶段）。 */
    private boolean isCircling() {
        return this.getPhase() == Phase.FLY;
    }


    /**
     * 照 NamelessWither 的动画驱动：每个动画一个独立 AnimationState，每 tick 只让当前
     * 动画对应的 state 计时、其余全部 stop。切换动画时新 state 从 stop 状态 startIfStopped
     * 从头播，旧 state 被 stop 冻结 —— 这样非循环动画（俯冲准备/俯冲收尾/风刃/死亡）每次都
     * 从头走一遍，不会被时间轴钳到末帧（表现就是「只看到摆好姿势、看不到俯冲」）。
     */
    private void tickClientAnimations() {
        // 防抖：只在「目标动画真的变了」时才重置其它 state。
        // 原写法每 tick 都 startOnlyAnimation（把其它 state 全 stop），
        // 一旦 computeAnimation 在相邻 tick 抖动（biteActive / 相位同步晚一拍都会），
        // 当前动画就会被反复 stop→start，看起来就是「抽帧」。
        int bite=this.entityData.get(DATA_BITE_TICK);
        boolean newBite=bite!=lastBiteSignal && bite>=0;
        lastBiteSignal=bite;
        if(newBite && lastAnimState!=null && getPhase()==Phase.FLY) clientBiteStart=tickCount;
        net.minecraft.world.entity.AnimationState target = this.animState(this.computeAnimation());
        if(newBite && target==biteAnimationState) biteAnimationState.start(tickCount);
        if (target != this.lastAnimState) {
            this.startOnlyAnimation(target);
            this.lastAnimState = target;
        } else if (!target.isStarted()) {
            target.startIfStopped(this.tickCount);
        }
    }

    private net.minecraft.world.entity.AnimationState animState(int anim) {
        return switch (anim) {
            case ANIM_DIVE_PREPARE -> this.divePrepareAnimationState;
            case ANIM_DIVE -> this.diveAnimationState;
            case ANIM_DIVE_END -> this.diveEndAnimationState;
            case ANIM_GLIDE -> this.glideAnimationState;
            case ANIM_WIND_BLADE -> this.windBladeAnimationState;
            case ANIM_WAIL -> this.wailAnimationState;
            case ANIM_BANNER -> this.bannerAnimationState;
            case ANIM_DEATH -> this.deathAnimationState;
            case ANIM_BITE -> this.biteAnimationState;
            case ANIM_BANNER_COS -> this.bannerCosAnimationState;
            case ANIM_BANNER_RELEASE -> this.bannerReleaseAnimationState;
            default -> this.flyAnimationState;
        };
    }

    /** 当前应播放的动画 state（模型侧用它检测切换、做姿态过渡混合）。 */
    public net.minecraft.world.entity.AnimationState currentAnimState() {
        return lastAnimState!=null?lastAnimState:this.animState(this.computeAnimation());
    }

    /** 照 NamelessWither.startOnlyAnimation：只让目标 state 计时，其余全部停掉。 */
    private void startOnlyAnimation(net.minecraft.world.entity.AnimationState keep) {
        net.minecraft.world.entity.AnimationState[] all = {
                this.flyAnimationState, this.divePrepareAnimationState, this.diveAnimationState,
                this.diveEndAnimationState, this.glideAnimationState, this.windBladeAnimationState,
                this.wailAnimationState, this.bannerAnimationState, this.deathAnimationState,
                this.biteAnimationState, this.bannerCosAnimationState, this.bannerReleaseAnimationState
        };
        for (net.minecraft.world.entity.AnimationState state : all) {
            if (state == keep) {
                state.startIfStopped(this.tickCount);
            } else {
                state.stop();
            }
        }
    }

    private int computeAnimation() {
        if (this.deathTime > 0) {
            return ANIM_DEATH;
        }
        // 旗帜：进入过渡（BANNER_COS 20 刻）→ 维持（BANNER_REST 循环）→ 退出过渡（BANNER_RELEASE 20 刻）
        if (this.bannerFlipTick >= 0) {
            int since = this.tickCount - this.bannerFlipTick;
            if (since < 20) {
                return this.bannerFlippedTo ? ANIM_BANNER_COS : ANIM_BANNER_RELEASE;
            }
        }
        if (this.isBannerActive()) {
            return ANIM_BANNER;
        }
        // 技能动画优先于撕咬：三个技能共用同一套「普通/技能」槽位，不能被咬抢
        if (this.isCastingWind()) {
            return ANIM_WIND_BLADE;
        }
        if (this.isCastingWail()) {
            return ANIM_WAIL;
        }
        // 撕咬只在盘旋（飞行）时播，不抢俯冲收尾/滑翔的动画
        if (this.biteActive() && this.getPhase() == Phase.FLY) {
            return ANIM_BITE;
        }
        return switch (this.getPhase()) {
            case DIVE_PREPARE -> ANIM_DIVE_PREPARE;
            case DIVE -> ANIM_DIVE;
            case DIVE_END -> ANIM_DIVE_END;
            case GLIDE -> ANIM_GLIDE;
            default -> ANIM_NONE;
        };
    }

    /** 撕咬动作是否还在播（BITE 1.2083s ≈ 24 刻）。 */
    private int lastBiteSignal=-1,clientBiteStart=-1;
    private boolean biteActive() {
        int start = level().isClientSide?clientBiteStart:this.entityData.get(DATA_BITE_TICK);
        return start >= 0 && this.tickCount>=start && this.tickCount - start < 24;
    }

    /**
     * 阶段机只负责动画表现，盘旋移动交给基类复制来的幻翼 AI：
     * PhantomAttackStrategyGoal 维护盘旋高度（anchorPoint），
     * PhantomCircleAroundAnchorGoal 负责绕锚点盘旋；俯冲由本类的 DIVE 阶段自己驱动。
     */
    /** 俯冲撞目标的水平速度倍率（菈喵口径：1.2 倍）。 */
    // 俯冲移速倍率改由 SoarWingServantConfig.DIVE_SPEED_MULTIPLIER 提供（用户 2026-12-08）。

    /** 准备俯冲的总时长（刻）：DIVE_PREPARE 动画 0.8333s ≈ 16.67 刻，取整 17。 */
    private static final int DIVE_PREPARE_TICKS = 17;

    /**
     * 准备俯冲播到第几刻就真正起冲（行为早于动作，用户口径「第 0.5 秒就可以开始俯冲」）。
     * 0.5 秒 × 20 = 10 刻。从这里到第 17 刻之间，动画还在播 DIVE_PREPARE 的末段
     * （低头 + 身体前伸），但位移已经在沿 chargeDir 冲了。
     */
    private static final int DIVE_LAUNCH_TICK = 10;

    /**
     * 五段动作完全自己驱动：
     * 盘旋飞行（基类盘旋 goal 负责移动）→ 空中悬停摆好准备俯冲姿势 →
     * 以 1.2 倍速度直冲目标 → 撞到/到达后收尾 → 爬升滑翔 → 回到飞行。
     */
    private void tickPhase() {
        if (this.level().isClientSide) {
            return;
        }
        // PhantomAttackStrategyGoal 每 adjustedTickDelay((8+random(4))*20) = 80~110 刻
        // 会把 attackPhase 设成 SWOOP（它内部的计时器），而 PhantomCircleAroundAnchorGoal
        // 的 canUse() 只在 CIRCLE 时成立。这里每 tick 无条件压回 CIRCLE，保证盘旋 goal 永远可用；
        // Strategy 仍会照常更新 anchorPoint（盘旋高度靠它）。
        // 原版冲撞用的 PhantomSweepAttackGoal 已从 SoarWingBase.registerGoals() 移除：
        // 它每 4~5.5 秒会被 start 一次、下一 tick 被这里压回 CIRCLE 后立刻 stop()，
        // 而 stop() 里第一行是 setTarget(null) —— 目标会被反复清空，技能 goal 全部拿不到目标。
        this.attackPhase = AttackPhase.CIRCLE;
        LivingEntity target = this.getTarget();
        if (this.diveCooldown > 0) {
            --this.diveCooldown;
        }
        // 旗帜模式（待命）不跑阶段机：不盘旋、不俯冲、不放技能，也不允许卡在
        // DIVE / DIVE_END / GLIDE 里（否则插着旗子的实体还带着俯冲残留状态）。
        // 落地与驻守全部交给 tickBanner()。
        if (this.isBannerActive()) {
            if (this.getPhase() != Phase.FLY) {
                this.setPhase(Phase.FLY);
                this.phaseTimer = 0;
            }
            return;
        }
        switch (this.getPhase()) {
            case FLY -> {
                // 盘旋交给基类的 PhantomCircleAroundAnchorGoal，这里只在条件满足时起手。
                // 风刃/哀嚎（含召唤）期间不切俯冲，否则技能动作会被 DIVE_PREPARE 抢掉。
                // 距离限制保留：我们的俯冲是「锁定 chargeDir 直线冲」，不是原版那种
                // MoveControl 追着目标飞，DIVE 60 刻硬超时。速度 0.96 格/刻 × 60 刻 ≈ 57 格，
                // 32 格（1024）留了安全余量；目标更远时直线冲必然超时打空，
                // 还会把 FLY 期全耗掉、技能窗口一起消失（风刃是远程，不受这条限制）。
                ++this.phaseTimer;
                if (!this.isCasting()
                        && target != null && target.isAlive() && this.diveCooldown <= 0
                        && this.distanceToSqr(target) < 1024.0D) {
                    this.setPhase(Phase.DIVE_PREPARE);
                    this.phaseTimer = 0;
                }
            }
            case DIVE_PREPARE -> {
                ++this.phaseTimer;
                // 0.5 秒（DIVE_LAUNCH_TICK 刻）就锁定冲锋方向并真正起冲，
                // 动画仍把 DIVE_PREPARE 剩下的部分播完（行为早于动作）。
                if (this.phaseTimer == DIVE_LAUNCH_TICK) {
                    this.lockChargeDir(target);
                    this.diveHits.clear();
                }
                if (this.phaseTimer >= DIVE_PREPARE_TICKS) {
                    this.setPhase(Phase.DIVE);
                    this.phaseTimer = 0;
                }
            }
            case DIVE -> {
                if (target == null || !target.isAlive()) {
                    this.endDive("no-target");
                    return;
                }
                // 位移与命中在 aiStep 末尾 driveMovement 里做（晚于 MoveControl），这里只计时防卡死
                if (++this.phaseTimer >= 60) {
                    this.endDive("timeout");
                }
            }
            case DIVE_END -> {
                // 俯冲收尾动作 0.875s = 17.5 刻，取整 18 刻，让末帧的归零关键帧播完
                if (++this.phaseTimer >= 18) {
                    this.setPhase(Phase.GLIDE);
                    this.phaseTimer = 0;
                    // 回升交给原版幻翼：attackPhase 复位成 CIRCLE，
                    // PhantomCircleAroundAnchorGoal 才会接管、MoveControl 才会每 tick 平滑抬头爬升。
                    this.attackPhase = AttackPhase.CIRCLE;
                }
            }
            case GLIDE -> {
                // 爬升滑翔 1.75s ≈ 35 刻，然后回到飞行并进入俯冲冷却
                if (++this.phaseTimer >= 35) {
                    this.setPhase(Phase.FLY);
                    this.phaseTimer = 0;
                    this.diveCooldown = 60 + this.random.nextInt(80);
                }
            }
        }
    }

    // ===================== 遮日 =====================

    /** 半径 12 格内、高度比自己低的幻翼与亡灵仆从不会被太阳烧。 */
    private void tickShade() {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        AABB area = this.getBoundingBox().inflate(cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.SHADE_RADIUS.get(),
                cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.SHADE_RADIUS.get(),
                cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.SHADE_RADIUS.get());
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (living == this || living.getY() > this.getY()) {
                continue;
            }
            if (!(living instanceof PhantomServant) && !this.isShadedUndeadAlly(living)) {
                continue;
            }
            // 只挡太阳灼烧：白天、能看见天空、身上着火才清；不碰岩浆和普通火焰
            if (level.isDay() && living.isOnFire() && level.canSeeSky(living.blockPosition())) {
                living.setRemainingFireTicks(0);
            }
        }
    }

    /** 仆从版额外庇护 12 格内比自己低的亡灵仆从；boss 版（SoarWing）覆盖成只庇护幻翼。 */
    protected boolean isShadedUndeadAlly(LivingEntity living) {
        return living instanceof IServant && living.getMobType() == MobType.UNDEAD;
    }

    // ===================== 撕咬 =====================

    @Override
    public boolean doHurtTarget(Entity target) {
        // 撕咬动作：命中就播 BITE（1.2083s ≈ 24 刻），与俯冲/飞行动画互不占用槽位
        this.entityData.set(DATA_BITE_TICK, this.tickCount);
        // 幻翼咬合音：照原版 PhantomSweepAttackGoal.tick() 撞到目标后的
        // levelEvent(1039, blockPosition(), 0)（客户端播 SoundEvents.PHANTOM_BITE）。
        // 那个 goal 已经从 SoarWingBase.registerGoals() 移除，这一声必须自己补。
        this.level().levelEvent(1039, this.blockPosition(), 0);
        // 俯冲撞击：基础攻击力 × 1.5（12 → 18），命中后把目标击飞
        net.minecraft.world.entity.ai.attributes.AttributeInstance attack =
                this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        boolean boosted = false;
        if (attack != null) {
            attack.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    IMPACT_MODIFIER_ID, "soar_wing_impact",
                    cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.IMPACT_DAMAGE_MULTIPLIER.get() - 1.0D,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_BASE));
            boosted = true;
        }
        boolean hit = super.doHurtTarget(target);
        if (boosted && attack != null) {
            attack.removeModifier(IMPACT_MODIFIER_ID);
        }
        if (hit && target instanceof LivingEntity living) {
            this.launchTarget(living);
        }
        return hit;
    }

    /** Boss 级目标不吃击飞（凌翅自己、各条线的 Boss 都不被甩飞）。 */
    private static boolean isBossLike(LivingEntity living) {
        if (living instanceof SoarWing) {
            return true;
        }
        String name = living.getClass().getSimpleName();
        return name.contains("WitherWarlord") || name.contains("GreenSmith")
                || name.contains("NamelessWither") || name.contains("BlackGoldMarshal");
    }

    /**
     * 击飞：复用 Goety 的 {@code MobUtil.mcd2Knockback}（带抛射角、走击退抗性衰减），
     * 方向是「凌翅 → 目标」的水平方向，也就是它刚才俯冲的方向。
     *
     * <p>「控制好比自己低」的上限用<b>盘旋高度</b>（{@code anchorPoint}，目标上方
     * 20~40 格）而不是当前 Y：命中那一瞬凌翅已经冲到目标旁边、两者几乎同高，
     * 拿当前 Y 算出来的 maxUp 接近 0，竖直分量会被完全压平——表现就是
     * 「只有击退、没有击飞」。</p>
     */
    private void launchTarget(LivingEntity victim) {
        if (isBossLike(victim)) {
            return;
        }
        com.Polarice3.Goety.utils.MobUtil.mcd2Knockback(
                this, victim, LAUNCH_STRENGTH, LAUNCH_ANGLE);
        double ceilingY = Math.max(this.anchorPoint.getY(), this.getY());
        double ceiling = Math.max(0.0D, ceilingY - victim.getY() - 1.0D);
        double maxUp = Math.sqrt(2.0D * 0.08D * ceiling);
        Vec3 motion = victim.getDeltaMovement();
        if (motion.y > maxUp) {
            victim.setDeltaMovement(motion.x, maxUp, motion.z);
        }
    }

    // ===================== 召唤 =====================

    /** 朝天空嘶吼，召唤 3~4 只强效幻翼仆从（仅盘旋阶段）。 */
    private final class SummonFlightGoal extends Goal {

        SummonFlightGoal() {
            // 绝对不能占 MOVE：占了会把 PhantomCircleAroundAnchorGoal 锁死，
            // moveTargetPoint 停在 (0,0,0)，凌翅就会一直朝世界原点打转。
        }

        /**
         * Goal 默认 false，引擎就会对这个 goal 的 tick() 做减频（每 2 刻才调一次）。
         * 本 goal 的 summonTick 是 tick() 里 ++ 的，减频会让 WAIL_SUMMON 的 66 刻动作拖成
         * 132 刻（日志实测 tickCount 走 400、ticks 只走 200）。技能必须和实体刻同步。
         */
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean canUse() {
            if (SoarWingServant.this.summonCooldown > 0 || !SoarWingServant.this.isCircling()
                    || SoarWingServant.this.isBannerActive() || SoarWingServant.this.isCasting()) {
                return false;
            }
            // 照工程惯例（BurstGoal / FlyingWanderGoal）：每刻只有 1/N 的概率真正起手，
            // 同场多只才不会在同一刻整齐地放同一个技能。
            if (SoarWingServant.this.random.nextInt(40) != 0) {
                return false;
            }
            if (!(SoarWingServant.this.level() instanceof ServerLevel)) {
                return false;
            }
            LivingEntity target = SoarWingServant.this.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void start() {
            SoarWingServant self = SoarWingServant.this;
            self.summonCooldown = SUMMON_COOLDOWN_TICKS + self.random.nextInt(SUMMON_COOLDOWN_SPAN);
            self.summonTick = 0;
            self.setCast(CAST_WAIL);
            // 朝天空嘶吼：幻翼自己的环境音，音调压低（更沉重），音量拉到 4.0。
            // 可听半径 = volume × 16，3.0 只有 48 格，正好卡在凌翅 27~48 格的盘旋距离上，
            // 才会「有时候听得到有时候听不到」；4.0 = 64 格，稳定覆盖。
            self.playSound(SoundEvents.PHANTOM_AMBIENT, 4.0F, 0.6F);
            if (self.level() instanceof ServerLevel level) {
                self.spawnSummonRoarWave(level);
            }
        }

        @Override
        public void tick() {
            SoarWingServant self = SoarWingServant.this;
            if (self.summonTick >= 0) {
                self.summonTick++;
            }
            // WAIL_SUMMON 的嘶吼落到第 15 刻，这时才真正召唤
            if (self.summonTick == 15 && self.level() instanceof ServerLevel level) {
                // 凌翅自己的幻翼仆从上限为 6 只，召唤前先数一下附近已有的
                int existing = level.getEntitiesOfClass(PhantomServant.class,
                        self.getBoundingBox().inflate(32.0D)).size();
                int count = Math.min(3 + self.random.nextInt(2), Math.max(0, 6 - existing));
                for (int i = 0; i < count; i++) {
                    self.summonPhantom(level, i, count);
                }
            }
        }

        @Override
        public boolean canContinueToUse() {
            // WAIL_SUMMON 时长 3.2917s ≈ 66 刻，动作要播满
            return SoarWingServant.this.summonTick >= 0 && SoarWingServant.this.summonTick < 66;
        }

        @Override
        public void stop() {
            SoarWingServant.this.summonTick = -1;
            SoarWingServant.this.wailTick = -1;
            SoarWingServant.this.setCast(CAST_NONE);
        }
    }

    /**
     * 嘴部声纹（带颜色）：沿用工程 ROAR_WAVE 的形状，颜色由调用方指定。
     *
     * <p>走 {@link #sendParticlesLongDistance}：默认的 {@code sendParticles} 只发给方块
     * 32 格内的玩家，而凌翅平时在 27~48 格外盘旋，声纹就会「有时候有有时候没有」。</p>
     */
    private void spawnRoarWave(ServerLevel level, int red, int green, int blue) {
        Vec3 look = this.getLookAngle();
        Vec3 mouth = this.getEyePosition().add(look.scale(1.2D)).add(0.0D, -0.25D, 0.0D);
        this.sendParticlesLongDistance(level,
                new cn.blockforge.generated.goetysupreme.client.particles.TintedRoarWaveOption(
                        red, green, blue),
                mouth.x, mouth.y, mouth.z,
                24, 0.55D, 0.35D, 0.55D, 0.02D);
    }

    /**
     * 远距离粒子：1.20.1 的 {@code ServerLevel} 只有带 {@code ServerPlayer} 的
     * {@code sendParticles(player, type, longDistance, ...)} 重载，没有不带玩家的
     * {@code (type, longDistance, ...)} 版本，所以这里逐个玩家发。
     * {@code longDistance = true} 时服务端的距离判定是 512 格（否则 32 格）。
     */
    private void sendParticlesLongDistance(ServerLevel level,
            net.minecraft.core.particles.ParticleOptions option,
            double x, double y, double z,
            int count, double dx, double dy, double dz, double speed) {
        for (net.minecraft.server.level.ServerPlayer player : level.players()) {
            level.sendParticles(player, option, true, x, y, z, count, dx, dy, dz, speed);
        }
    }

    /** 召唤声纹颜色：敌对凌翅用蓝紫（soar_wing.png 主色），仆从用暗红（soar_wing_servant.png 主色）。 */
    private void spawnSummonRoarWave(ServerLevel level) {
        if (this instanceof SoarWing) {
            this.spawnRoarWave(level, 64, 80, 128);
        } else {
            this.spawnRoarWave(level, 144, 48, 48);
        }
    }

    /** 哀嚎声纹：统一灰色。 */
    private void spawnWailRoarWave(ServerLevel level) {
        this.spawnRoarWave(level, 140, 140, 140);
    }

    private void summonPhantom(ServerLevel level, int index, int count) {
        PhantomServant phantom = ModEntityType.PHANTOM_SERVANT.get().create(level);
        if (phantom == null) {
            return;
        }
        double angle = Math.PI * 2.0D * index / count;
        double radius = 2.5D;
        double x = this.getX() + Math.cos(angle) * radius;
        double z = this.getZ() + Math.sin(angle) * radius;
        // 和自己同一高度（照 Goety PhantomSpell 的召唤流程：先 moveTo，再 finalizeSpawn）
        phantom.moveTo(x, this.getY(), z, this.getYRot(), 0.0F);
        phantom.setTrueOwner(this);
        phantom.setOwnerId(this.getUUID());
        // finalizeSpawn 必须调：PhantomServant 的 anchorPoint 在构造时是 BlockPos.ZERO，
        // 不调的话没目标时 PhantomCircleAroundAnchorGoal 会朝世界原点飞。
        phantom.finalizeSpawn(level,
                level.getCurrentDifficultyAt(phantom.blockPosition()),
                net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED, null, null);
        // 照 Goety PhantomSpell.java:123（phantom.setLimitedLife(MobUtil.getSummonLifespan(worldIn) * duration)）：
        // 凌翅召唤的幻翼之前漏了寿命，会永久赖着不走。这里用同一套基数（不加 duration，凌翅没有法术时长概念）。
        phantom.setLimitedLife(com.Polarice3.Goety.utils.MobUtil.getSummonLifespan(level));
        // 「强效 N 附魔的幻散聚晶」在 Goety 里就是 setPhantomSize(N)：
        // PhantomSpell.java:124-126 是 if (potency > 0) phantom.setPhantomSize(potency)，
        // 强效等级直接当体型用，没有 -1。
        phantom.setPhantomSize(rollSummonAmplifier());
        // 复用本工程统一召唤特效：ExtraSummonWindup 的 NO_CIRCLE_TYPES 里已经有
        // goety("phantom_servant")，会走 AIR_IMMEDIATE 分支——
        // Goety 的环形 SUMMON 粒子 + GRAVE_GOLEM_ARM/死灵召唤音。
        cn.blockforge.generated.goetysupreme.util.ExtraSummonWindup.summon(
                level, phantom, new Vec3(x, this.getY(), z), this);
    }

    /**
     * 强效等级：25% 强效 3、50% 强效 2、25% 强效 1（用户口径：相当于强效 1 的幻散聚晶，
     * 50% 概率为强效 2，25% 概率为强效 3）。
     */
    private int rollSummonAmplifier() {
        double roll = this.random.nextDouble();
        if (roll < 0.25D) {
            return 3;
        }
        if (roll < 0.75D) {
            return 2;
        }
        return 1;
    }

    // ===================== 飓风 =====================

    /** 盘旋阶段扇翅发射 2 发风刃，命中给 10 秒失明。 */
    private final class GaleGoal extends Goal {

        GaleGoal() {
            // 同上：不占 MOVE，避免锁死幻翼的盘旋/俯冲 goal
        }

        /** 同 SummonFlightGoal：必须每刻 tick，否则 galeTick 与实体刻不同步。 */
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean canUse() {
            if (SoarWingServant.this.galeCooldown > 0 || !SoarWingServant.this.isCircling()
                    || SoarWingServant.this.isBannerActive() || SoarWingServant.this.isCasting()) {
                return false;
            }
            if (SoarWingServant.this.random.nextInt(30) != 0) {
                return false;
            }
            if (!(SoarWingServant.this.level() instanceof ServerLevel)) {
                return false;
            }
            // 不设距离限制：风刃弹体速度 2.0、寿命 40 刻，射程足够；原来卡 32 格，
            // 目标一远风刃就永远不触发（和俯冲那条限制是同一个自创条件）。
            LivingEntity target = SoarWingServant.this.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void start() {
            SoarWingServant self = SoarWingServant.this;
            self.galeStartTick = self.tickCount;
            self.galeTick = 0;
            self.galeFired0 = false;
            self.galeFired1 = false;
            self.setCast(CAST_WIND);
            self.playSound(SoundEvents.PHANTOM_FLAP, 2.5F, 0.8F);
            // 风刃不放声纹（菈喵口径）
        }

        @Override
        public void tick() {
            SoarWingServant self = SoarWingServant.this;
            // 用 entity.tickCount 的差值算真实经过刻数：goal 的 tick 频率被拖慢时，
            // 原来的 galeTick++ 会变成每 2 刻才走 1，导致 1.5s/2.5s 变成 3s/5s。
            self.galeTick = self.tickCount - self.galeStartTick;
            // 两次扇翅分别在 1.5s 与 2.5s（第 30 刻 / 第 50 刻），每次拍翅发一发。
            // 用 >= + 一次性标志，避免 tick 跳刻时正好错过 30/50。
            if (self.level() instanceof ServerLevel level) {
                if (!self.galeFired0 && self.galeTick >= 30) {
                    self.galeFired0 = true;
                    self.shootWindBlade(level, 0);
                }
                if (!self.galeFired1 && self.galeTick >= 50) {
                    self.galeFired1 = true;
                    self.shootWindBlade(level, 1);
                }
            }
        }

        @Override
        public boolean canContinueToUse() {
            return SoarWingServant.this.galeTick >= 0 && SoarWingServant.this.galeTick < 65;   // WIND_BLADE 3.25s ≈ 65 刻
        }

        @Override
        public void stop() {
            SoarWingServant self = SoarWingServant.this;
            self.galeTick = -1;
            // 冷却从动作播完才起算，避免刚播完冷却已过半、下一轮紧贴着再来两发
            self.galeCooldown = GALE_COOLDOWN_TICKS + self.random.nextInt(GALE_COOLDOWN_SPAN);
            self.setCast(CAST_NONE);
        }
    }

    /**
     * 风刃：照 Goety 风刃聚晶（RazorWindSpell.SpellResult）的发射流程，
     * 只把伤害换成凌翅的攻击力，命中后的 10 秒失明在 SoarWingWindBlade 里加。
     */
    private void shootWindBlade(ServerLevel level, int index) {
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        // 从眼位指向目标眼位，方向才和实际出手点一致
        Vec3 dir = target.getEyePosition().subtract(this.getEyePosition());
        if (dir.lengthSqr() < 1.0E-4D) {
            return;
        }
        dir = dir.normalize();
        double angle = Math.toRadians(index == 0 ? -6.0D : 6.0D);
        Vec3 spread = new Vec3(dir.x * Math.cos(angle) - dir.z * Math.sin(angle), dir.y,
                dir.x * Math.sin(angle) + dir.z * Math.cos(angle));
        SoarWingWindBlade blade = new SoarWingWindBlade(level, this,
                (float) this.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE));
        blade.setPos(this.getEyePosition());
        blade.slash(spread, 2.0D);
        level.addFreshEntity(blade);
        // 风刃射出音效：照 Goety RazorWindSpell.SpellResult 最后一行
        // this.playSound(worldIn, caster, ModSounds.WIND.get(), 2.0F, 1.5F)
        this.playSound(com.Polarice3.Goety.init.ModSounds.WIND.get(), 2.0F, 1.5F);
    }

    // ===================== 哀嚎 =====================

    /** 哀嚎：半径 6 格持续 10 秒，区域内生物每秒吃侵蚀 2 + 衰弱 1，幻翼仆从立刻攻击一次。 */
    private final class WailGoal extends Goal {

        private int ticks;

        WailGoal() {
            // 同上：不占 MOVE
        }

        /**
         * Goal 默认 false，引擎会把这个 goal 的 tick() 减频成每 2 刻一次。
         * 哀嚎的持续时间靠 tick() 里 ticks++ 计数，减频会让 WAIL_DURATION_TICKS=200
         * 变成实际 400 刻（20 秒）——日志实测：t=380 起手、t=780 结束，ticks 却只有 200。
         * 那 20 秒里 isCasting() 一直是 true，俯冲和另外两个技能全被堵住，
         * 表现就是「攻击频率好低」。必须每刻 tick。
         */
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean canUse() {
            if (SoarWingServant.this.wailCooldown > 0 || !SoarWingServant.this.isCircling()
                    || SoarWingServant.this.isBannerActive() || SoarWingServant.this.isCasting()) {
                return false;
            }
            if (SoarWingServant.this.random.nextInt(60) != 0) {
                return false;
            }
            if (!(SoarWingServant.this.level() instanceof ServerLevel)) {
                return false;
            }
            LivingEntity target = SoarWingServant.this.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void start() {
            SoarWingServant self = SoarWingServant.this;
            self.wailCooldown = WAIL_COOLDOWN_TICKS + self.random.nextInt(WAIL_COOLDOWN_SPAN);
            self.wailTick = 0;
            self.setCast(CAST_WAIL);
            this.ticks = 0;
            // 哀号：同一个幻翼环境音，音调拉高（更尖锐），音量同样 4.0（可听半径 64 格）。
            self.playSound(SoundEvents.PHANTOM_AMBIENT, 4.0F, 1.6F);
            if (self.level() instanceof ServerLevel level) {
                self.spawnWailRoarWave(level);
            }
        }

        @Override
        public boolean canContinueToUse() {
            // 哀嚎必须持续满 10 秒，目标暂时丢失也不中断
            return this.ticks < cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.WAIL_DURATION_TICKS.get();
        }

        @Override
        public void tick() {
            SoarWingServant self = SoarWingServant.this;
            this.ticks++;
            if (self.wailTick >= 0) {
                self.wailTick++;
            }
            if (!(self.level() instanceof ServerLevel level)) {
                return;
            }
            // 照 Goety rallying（AuraEffect.applyEffectTick）：效果每 tick 刷，
            // 圈每 19 tick（tickCount % 19 == 0）在脚下补一个。圈粒子寿命 20 tick，
            // 19 tick 一刷正好无缝衔接，哀嚎全程圈都在，不会只冒 2 秒。
            // 球心是目标（见 WAIL_RADIUS 注释）：凌翅在 20~45 格外盘旋，
            // 以自己为球心永远圈不到人。
            LivingEntity aim = self.getTarget();
            if (aim == null || !aim.isAlive()) {
                return;
            }
            AABB area = aim.getBoundingBox().inflate(cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.WAIL_RADIUS.get(),
                cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.WAIL_RADIUS.get(),
                cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.WAIL_RADIUS.get());
            for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area)) {
                if (victim == self || !self.canAttackVictim(victim)) {
                    continue;
                }
                victim.addEffect(new MobEffectInstance(GoetyEffects.SAPPED.get(), 200, 1, false, false));
                victim.addEffect(new MobEffectInstance(GoetyEffects.WANE.get(), 200, 0, false, false));
                self.commandPhantomsAttack(victim);
            }
            if (self.tickCount % 19 == 0) {
                self.spawnWailRing(level, aim);
            }
        }

        @Override
        public void stop() {
            this.ticks = 0;
            SoarWingServant.this.setCast(CAST_NONE);
        }
    }

    /** 让范围内的幻翼仆从一起扑向这个目标（哀嚎的「命令」效果）。 */
    private void commandPhantomsAttack(LivingEntity victim) {
        AABB area = this.getBoundingBox().inflate(cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.WAIL_RADIUS.get(),
                cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.WAIL_RADIUS.get(),
                cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.WAIL_RADIUS.get());
        for (PhantomServant phantom : this.level().getEntitiesOfClass(PhantomServant.class, area)) {
            if (phantom.getId() == this.getId()) {
                continue;
            }
            phantom.setTarget(victim);
        }
    }

    /** 哀嚎的可攻击目标：不是自己人。 */
    private boolean canAttackVictim(LivingEntity victim) {
        return victim != this && !this.isAlliedTo(victim) && this.canAttack(victim);
    }

    /**
     * 哀嚎粒子圈：复用 Goety 重振（RALLYING）的地面光环粒子，染黑边，围着目标画。
     *
     * <p>球心是 {@code aim}（哀嚎的目标），不是凌翅自己——凌翅在 20~45 格高空盘旋，
     * 圈画在自己脚下玩家根本看不到。{@code GroundAuraParticleOption} 里的 entityId
     * 只是给客户端粒子追踪谁用的，这里传的是每个受害者的 id，所以圈会贴着它自己转。</p>
     */
    private void spawnWailRing(ServerLevel level, LivingEntity aim) {
        AABB area = aim.getBoundingBox().inflate(cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.WAIL_RADIUS.get(),
                cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.WAIL_RADIUS.get(),
                cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.WAIL_RADIUS.get());
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (victim == this || !this.canAttackVictim(victim)) {
                continue;
            }
            this.sendParticlesLongDistance(level,
                    new com.Polarice3.Goety.client.particles.GroundAuraParticleOption(victim.getId(),
                            (float) cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.WAIL_RADIUS.get().doubleValue(), com.Polarice3.Goety.utils.ColorUtil.BLACK),
                    victim.getX(), victim.getY() + 0.25D, victim.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    // ===================== 旗帜状态 =====================

    /** 这个实体是否支持旗帜（待命）模式；boss 版（{@link SoarWing}）覆盖成 false。 */
    public boolean supportsBannerMode() {
        return true;
    }

    /** 旗帜模式不播循环扇翅音：实体已经落地成旗了，再「扑、扑」拍翅膀很出戏。 */
    @Override
    protected boolean shouldPlayFlapSound() {
        return !this.isBannerActive();
    }

    public boolean isBannerMode() {
        return this.bannerMode;
    }

    public void setBannerMode(boolean banner) {
        if (this.bannerMode == banner) {
            return;
        }
        this.bannerMode = banner;
        this.entityData.set(DATA_BANNER, banner);
        if (banner) {
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
        }
    }

    @Override public void travel(Vec3 input) {
        if (isBannerActive()) {
            noPhysics=false;
            if (!level().isClientSide) {
                // 使用实际碰撞箱下方的方块形状，包含下半砖；纯虚空没有支撑时原地驻守。
                var box=getBoundingBox();
                double bottom=level().getMinBuildHeight();
                boolean support=box.minY>bottom && (level().getBlockCollisions(this,box.move(0,-0.35D,0)).iterator().hasNext()
                        || level().getBlockCollisions(this,new net.minecraft.world.phys.AABB(
                                box.minX,bottom,box.minZ,box.maxX,box.minY,box.maxZ)).iterator().hasNext());
                setDeltaMovement(support ? new Vec3(0,-0.35D,0) : Vec3.ZERO);
            }
        }
        super.travel(input);
        if (isBannerActive() && verticalCollision) setDeltaMovement(Vec3.ZERO);
    }

    @Override public void tick() {
        if (supportsBannerMode() && (isBannerActive() || isStaying())) noPhysics=false;
        super.tick();
        // Goety 幻翼及凌翅基类都会在 super.tick() 后重新开启穿墙。
        if (supportsBannerMode()) noPhysics=!isBannerActive() && isUpgraded();
    }

    private void tickBanner() {
        if (!this.bannerMode) {
            return;
        }
        // 下落和碰撞已在 travel 中结算。
        if (++this.bannerHealTimer >= 20) {
            this.bannerHealTimer = 0;
            this.heal(BANNER_HEAL_PER_SECOND);
            this.addEffect(new MobEffectInstance(GoetyEffects.SHIELDING.get(), 200, 1, false, false));
            this.addEffect(new MobEffectInstance(GoetyEffects.NECROSIS.get(), 200, 0, false, false));
            this.shadeAlliesInBanner();
        }
    }

    /**
     * 旗帜状态庇护半径 12 格的友军：太阳庇护 + 亡灵化 + 20% 近战伤害。
     *
     * <p>攻击力那 20% 直接给 {@code RALLIED} 的 <b>2 级</b>（amplifier = 1）：
     * Goety 的 {@code RALLIED} 注册时是 {@code ATTACK_DAMAGE +0.1D MULTIPLY_TOTAL}，
     * 而 {@code MobEffect.getAttributeModifierValue(amplifier, modifier)} 算的是
     * {@code amount * (amplifier + 1)}，所以 2 级正好 +20%。</p>
     *
     * <p>不用 {@code RALLYING}：它同样只 +10%，而且和 {@code RALLIED} 不会叠成 20%
     * （用户实测口径）。</p>
     */
    private void shadeAlliesInBanner() {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        AABB area = this.getBoundingBox().inflate(cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.SHADE_RADIUS.get(),
                cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.SHADE_RADIUS.get(),
                cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.SHADE_RADIUS.get());
        for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (!this.isBannerAlly(ally)) {
                continue;
            }
            ally.clearFire();
            // 亡灵化只给「亡灵仆从」（isShadedUndeadAlly：IServant + MobType.UNDEAD）。
            // NECROSIS 会把目标变成亡灵——治疗药水反过来伤血、亡灵杀手附魔增伤，
            // 给玩家或非亡灵仆从挂上去就是纯伤害，用户口径明确只给附近的亡灵仆从。
            if (this.isShadedUndeadAlly(ally)) {
                ally.addEffect(new MobEffectInstance(GoetyEffects.NECROSIS.get(), 200, 0, false, false));
            }
            // RALLIED 2 级 = 攻击力 +20%
            ally.addEffect(new MobEffectInstance(GoetyEffects.RALLIED.get(), 200, 1, false, false));
        }
    }

    /**
     * 旗帜友军：凌翅自己（光环源）、所有仆从、以及主人（玩家）。
     *
     * <p>原来只认 {@code IServant}，玩家（主人）不是仆从，直接被排除在庇护之外，
     * 所以那 20% 近战伤害从来没落到玩家身上。</p>
     */
    protected boolean isBannerAlly(LivingEntity living) {
        return living == this || living instanceof IServant || living == this.getTrueOwner();
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (this.bannerMode && source.getEntity() instanceof LivingEntity) {
            // 旗帜状态照样能被打，只是不还手
            return super.hurt(source, amount);
        }
        return super.hurt(source, amount);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        // 旗帜模式闭嘴：插着旗子还在呜咽很出戏。
        return this.isBannerActive() ? null : SoundEvents.PHANTOM_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return SoundEvents.PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }

    @Override
    public int getSummonLimit(@Nullable LivingEntity owner) {
        return cn.blockforge.generated.goetysupreme.util.ServantLimits.limitFor(this.getType());
    }
}
