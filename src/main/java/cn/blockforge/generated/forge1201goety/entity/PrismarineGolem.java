package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.config.GolemServantConfig;
import cn.blockforge.generated.goetysupreme.entity.goal.PrismarineGolemAttackGoal;
import cn.blockforge.generated.goetysupreme.entity.goal.PrismarineGolemRoarGoal;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.ServantFeedHeal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 海晶石巨像（用户 2026-12-08 需求）。
 *
 * <p>数值全部来自用户口径：400 血 / 25 攻 / 0.25 速 / 100% 击退抗性 / 12 护甲 / 4 韧性 /
 * 5.5 格高；攻击（半径 4，攻击力×1 + 5% 目标最大生命）、践踏（半径 3，攻击力×1.25 + 6%
 * 目标最大生命）、咆哮（半径 10，无视护甲物理伤害 攻击力×40%，4 秒虚弱 II + 8 秒缓慢 I，
 * 16 格内海晶石士兵 18 秒迅捷 II + 壁垒 I，自身 10 秒暴怒 II + 重振 II）。
 *
 * <p>动画全部来自用户提供的 {@code 巨像动画.java}（9 个定义），体型按监狱傀儡的方式
 * （碰撞箱 + 渲染缩放）拉到 5.5 格。
 */
public class PrismarineGolem extends AbstractGolemServant {

    /** 攻击动画长度（「攻击」2.0 秒 = 40 tick）。 */
    public static final int ATTACK_SWEEP_LENGTH = 40;
    /** 践踏动画长度（「踩踏攻击」1.5417 秒 ≈ 31 tick）。 */
    public static final int ATTACK_STOMP_LENGTH = 31;
    /** 攻击命中帧（用户口径：1.17 秒）。 */
    public static final int ATTACK_SWEEP_IMPACT = 23;
    /** 践踏命中帧（用户口径：0.71 秒）。 */
    public static final int ATTACK_STOMP_IMPACT = 14;

    public static final int ATTACK_VARIANT_SWEEP = 0;
    public static final int ATTACK_VARIANT_STOMP = 1;

    /** 攻击半径（用户口径）。 */
    public static final double SWEEP_RADIUS = 5.0D;
    /** 践踏半径（用户口径）。 */
    public static final double STOMP_RADIUS = 4.0D;
    /** 咆哮半径（用户口径）。 */
    public static final double ROAR_RADIUS = 10.0D;
    /** 咆哮给友军的半径（用户口径）。 */
    public static final double ROAR_ALLY_RADIUS = 16.0D;
    /** 攻击附加：目标最大生命的 5%。 */
    public static final float SWEEP_MAX_HEALTH_PERCENT = 0.05F;
    /** 践踏附加：目标最大生命的 6%。 */
    public static final float STOMP_MAX_HEALTH_PERCENT = 0.06F;
    /** 践踏攻击力倍率。 */
    public static final float STOMP_DAMAGE_MULTIPLIER = 1.25F;
    /** 咆哮伤害 = 攻击力 × 40%。 */
    public static final float ROAR_DAMAGE_SCALE = 0.4F;
    /** 咆哮伤害/音效从第几 tick 触发：咆哮动画 Head 在 0.9167s（≈18 tick）才甩下来「吼」，之前伤害会先于动作。 */
    public static final int ROAR_DAMAGE_TICK = 18;
    /** 用户确认：蓄力音效空间传播 48 格。 */
    public static final double THUNDER_CHARGE_SOUND_RANGE = 48.0D;
    /** 脱战多久后重新发现敌人才允许咆哮（用户口径：10 秒）。 */
    public static final int ROAR_OUT_OF_COMBAT_TICKS = 200;
    /** 战斗态纹理切换：有目标就切。 */
    private static final int COMBAT_FLAG = 4;

    private int attackVariant = ATTACK_VARIANT_SWEEP;
    private boolean attackImpactDone;
    /** 主骑手挥手（左键）的上升沿检测，避免一次挥动触发多次攻击（用户 2026-12-10）。 */
    private boolean lastRiderSwung;
    private int roarCooldown;
    private int outOfCombatTicks;
    private boolean roaredThisCombat;
    /** 咆哮计时：-1 = 没在咆哮，0 起递增，到 ROAR_DAMAGE_TICK 触发伤害/音效。 */
    private int roarTick = -1;

    /** 渲染/动画使用的状态。 */
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState stompAnimationState = new AnimationState();
    public final AnimationState roarAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();
    public final AnimationState activationAnimationState = new AnimationState();
    /** 用户附件：激活 2.375 秒，向上取整到完整游戏刻；死亡 3.25 秒。 */
    public static final int ACTIVATION_TICKS = (int) Math.ceil(2.375D * 20);
    public static final int DEATH_TICKS = (int) (3.25D * 20);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> DATA_ACTIVATION_TICKS =
            net.minecraft.network.syncher.SynchedEntityData.defineId(
                    PrismarineGolem.class, net.minecraft.network.syncher.EntityDataSerializers.INT);

    public boolean isActivating() {
        return this.entityData.get(DATA_ACTIVATION_TICKS) > 0;
    }

    public int getActivationElapsedTicks() {
        return ACTIVATION_TICKS - this.entityData.get(DATA_ACTIVATION_TICKS);
    }

    /** 只由建造入口调用；自然加载已有巨像不会重新苏醒。 */
    public void beginActivation() {
        this.entityData.set(DATA_ACTIVATION_TICKS, ACTIVATION_TICKS);
        this.getNavigation().stop();
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.isActivating();
    }

    private final class ActivationGoal extends net.minecraft.world.entity.ai.goal.Goal {
        private ActivationGoal() {
            // 照 MutantSnowGolemServant.SummoningGoal：只在苏醒期间占住动作控制。
            this.setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }
        @Override public boolean canUse() { return PrismarineGolem.this.isActivating(); }
        @Override public boolean canContinueToUse() { return this.canUse(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() { PrismarineGolem.this.getNavigation().stop(); }
    }

    /** 有主巨像材料掉落；范围来自用户口径，不叠加抢夺。 */
    @Override
    public void dropCustomDeathLoot(net.minecraft.world.damagesource.DamageSource source,
                                    int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (!this.level().isClientSide() && this.getOwnerId() != null) {
            this.spawnAtLocation(new ItemStack(Items.PRISMARINE, 8 + this.random.nextInt(9)), 0.3F);
            this.spawnAtLocation(new ItemStack(Items.PRISMARINE_BRICKS, 4 + this.random.nextInt(5)), 0.3F);
            this.spawnAtLocation(new ItemStack(GeneratedMod.PRISMARINE_CORE.get()), 0.3F);
        }
    }

    @Override
    public void tickDeath() {
        ++this.deathTime;
        // 事件 60 已被巨像咆哮占用，使用原版死亡粒子事件 20。
        if (this.deathTime >= DEATH_TICKS && !this.level().isClientSide() && !this.isRemoved()) {
            if (this.getOwnerId() != null) {
                ItemStack skull = new ItemStack(GeneratedMod.PRISMARINE_GOLEM_SKULL_ITEM.get());
                LivingEntity owner = this.getTrueOwner();
                cn.blockforge.generated.goetysupreme.item.PrismarineGolemSkullItem.setOwnerData(
                        skull, this.getOwnerId(), owner == null ? "" : owner.getDisplayName().getString());
                if (this.getCustomName() != null) {
                    cn.blockforge.generated.goetysupreme.item.PrismarineGolemSkullItem.setCustomName(
                            this.getCustomName().getString(), skull);
                }
                net.minecraft.world.entity.item.ItemEntity item = this.spawnAtLocation(skull);
                if (item != null) {
                    item.setExtendedLifetime();
                }
            }
            this.level().broadcastEntityEvent(this, (byte) 20);
            this.remove(net.minecraft.world.entity.Entity.RemovalReason.KILLED);
        }
    }


    public PrismarineGolem(EntityType<? extends PrismarineGolem> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    /**
     * 攻击击退强度。Goety 红石巨兽原值是 {@code RedstoneMonstrosity:147} 的 {@code 6.0D}，
     * 用户口径（2026-12-08）要求「稍微多一点就行」，改成 3.0。
     * {@code baseAttributes} 不带这个属性（{@code Mob.createMobAttributes()} 本身没有），
     * 不单独加的话属性值恒为 0，{@code RedstoneMonstrosity:1112} 的 {@code f1 > 0} 判定永远不会成立。
     */
    public static final double ATTACK_KNOCKBACK = 3.0D;

    public static AttributeSupplier.Builder registerAttributes() {
        return baseAttributes(GolemServantConfig.PRISMARINE)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_KNOCKBACK, ATTACK_KNOCKBACK);
    }

    @Override
    public GolemServantConfig.Section configSection() {
        return GolemServantConfig.PRISMARINE;
    }

    @Override
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new ActivationGoal());
        // 和监狱傀儡一样：先摘掉基类的近战 goal，换成本工程自己的（动画命中帧驱动 AOE），
        // 否则会出现「加了 MeleeAttackGoal 就没动作」的老问题。
        this.goalSelector.removeAllGoals(
                goal -> goal instanceof net.minecraft.world.entity.ai.goal.MeleeAttackGoal);
        this.goalSelector.addGoal(1, new PrismarineGolemAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(2, new PrismarineGolemRoarGoal(this));
        // 雷暴：和 SoarWingServant 一样用 isCasting() 全局互斥（不设 MOVE/LOOK flags，
        // 否则会被 priority 1 的近战 goal 长期占住而永远评估不到）。
        this.goalSelector.addGoal(0, new cn.blockforge.generated.goetysupreme.entity.goal
                .PrismarineGolemThunderGoal(this));
    }

    // ---- 体型：碰撞箱 5.5 格高（监狱傀儡同款做法，渲染端再按 SCALE 放大） ----

    @Override
    public float getStandingEyeHeight(net.minecraft.world.entity.Pose pose,
            net.minecraft.world.entity.EntityDimensions dimensions) {
        return 5.0F;
    }

    // ---- 免疫 ----

    @Override
    public boolean fireImmune() {
        return true;
    }

    /** 走路音效：红石巨兽的脚步（用户 2026-12-08）。 */
    @Override
    public void playStepSound(net.minecraft.core.BlockPos pos,
            net.minecraft.world.level.block.state.BlockState state) {
        this.playSound(com.Polarice3.Goety.init.ModSounds.REDSTONE_MONSTROSITY_STEP.get());
    }

    @Override
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
        return super.canBeAffected(effect);
    }

    // ---- 免疫与减伤（照海晶石士兵，去掉格挡） ----

    /** 单次受伤上限（用户口径 2026-12-08）。 */
    public static final float DAMAGE_CAP = 25.0F;

    @Override
    public void actuallyHurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        // 走工程的限伤工具（照 WitherServant:1034 / NamelessWitherBase:626）。
        cn.blockforge.generated.goetysupreme.util.SupremeBossHurt.hurt(this, source, amount, DAMAGE_CAP);
    }

    /** 和海晶石士兵同款的元素减伤（魔法 50%；闪电与火焰改为无条件免疫）。 */
    private static final float ELEMENT_DAMAGE_RESISTANCE = 0.5F;

    /** 雷电强化后的魔法额外减免（照 PrismarineSoldier:264 的 EMPOWERED_MAGIC_CUT）。 */
    private static final float EMPOWERED_MAGIC_CUT = 0.25F;

    /** 强化后每次攻击的连锁闪电范围（用户 2026-12-09 口径：8 格）。 */
    public static final double CHAIN_LIGHTNING_RANGE = 8.0D;
    /** 连锁闪电伤害倍率（照 PrismarineSoldier:226-227 的雷雨/非雷雨两档）。 */
    public static final float CHAIN_LIGHTNING_STORM_MULT = 1.0F;
    public static final float CHAIN_LIGHTNING_CALM_MULT = 0.5F;

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_DROWNING)
                || source.is(net.minecraft.tags.DamageTypeTags.IS_FALL)) {
            return false;
        }
        if (this.level().isClientSide()) {
            return super.hurt(source, amount);
        }
        // 火焰与雷电：**无条件免疫**，不管有没有强化（用户 2026-12-09 口径，不是减免）。
        if (PrismarineSoldier.isLightningDamage(source)
                || source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) {
            return false;
        }
        float adjusted;
        if (cn.blockforge.generated.goetysupreme.util.MagicDamage.isMagic(source)) {
            adjusted = amount * (1.0F - ELEMENT_DAMAGE_RESISTANCE)
                    * (this.isLightningEmpowered() ? (1.0F - EMPOWERED_MAGIC_CUT) : 1.0F);
        } else {
            adjusted = amount;
        }
        return super.hurt(source, adjusted);
    }

    /**
     * 强化后「任何攻击」都会带出的连锁闪电（照 PrismarineSoldier:805-813 的同款写法，
     * 范围按用户口径改成 8 格；链式算法直接用 Goety 的 {@code WandUtil.chainLightning}，
     * 和粉碎者 {@code CrusherServant.chain:861-890} 是同一套底层）。
     */
    private void chainLightningOnHit(LivingEntity victim) {
        if (!this.isLightningEmpowered() || this.level().isClientSide() || victim == null) {
            return;
        }
        float multiplier = this.level().isThundering()
                ? CHAIN_LIGHTNING_STORM_MULT : CHAIN_LIGHTNING_CALM_MULT;
        float damage = (float) this.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * multiplier;
        com.Polarice3.Goety.utils.WandUtil.chainLightning(victim, this,
                CHAIN_LIGHTNING_RANGE, damage, false);
    }

    // ---- 雷电强化（照 PrismarineSoldier:156/369/372-386，抗性与减伤同款） ----

    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DATA_EMPOWERED =
            net.minecraft.network.syncher.SynchedEntityData.defineId(
                    PrismarineGolem.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    /** 每 5 tick 刷新一次充能效果，和海晶石士兵一致（PrismarineSoldier:222）。 */
    private static final int CHARGED_REFRESH_INTERVAL = 5;

    public boolean isLightningEmpowered() {
        return Boolean.TRUE.equals(this.entityData.get(DATA_EMPOWERED));
    }

    private void setLightningEmpowered(boolean empowered) {
        if (this.isLightningEmpowered() != empowered) {
            this.entityData.set(DATA_EMPOWERED, empowered);
        }
    }

    @Override
    public void thunderHit(net.minecraft.server.level.ServerLevel level,
            net.minecraft.world.entity.LightningBolt bolt) {
        super.thunderHit(level, bolt);
        this.setLightningEmpowered(true);
    }

    private void tickLightningEmpowerment() {
        if (!this.isLightningEmpowered()) {
            return;
        }
        if (this.tickCount % CHARGED_REFRESH_INTERVAL == 0
                && !this.hasEffect(com.Polarice3.Goety.common.effects.GoetyEffects.CHARGED.get())) {
            this.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    com.Polarice3.Goety.common.effects.GoetyEffects.CHARGED.get(),
                    -1, 0, false, false, false));
        }
    }

    // ---- 战斗态：有目标就切有眉毛纹理（必须走 synched data，客户端 getTarget 不可靠） ----

    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DATA_COMBAT =
            net.minecraft.network.syncher.SynchedEntityData.defineId(
                    PrismarineGolem.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_COMBAT, false);
        this.entityData.define(DATA_ACTIVATION_TICKS, 0);
        this.entityData.define(DATA_EMPOWERED, false);
        this.entityData.define(DATA_THUNDER_TICK, -1);
        this.entityData.define(DATA_CAST, CAST_NONE);
    }

    @Override
    public void setTarget(@org.jetbrains.annotations.Nullable LivingEntity target) {
        super.setTarget(target);
        if (!this.level().isClientSide()) {
            boolean combat = target != null && target.isAlive();
            if (this.entityData.get(DATA_COMBAT) != combat) {
                this.entityData.set(DATA_COMBAT, combat);
            }
        }
    }

    public boolean isCombatTexture() {
        return this.entityData.get(DATA_COMBAT);
    }

    // ---- 骑乘：右键上马，最多两位，左右手臂 ----

    @Override
    public net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        // 主骑手空手右键（包括右键点到巨像自己身上）→ 充能雷暴（用户 2026-12-10）。
        // 巨像体型 1.89 倍，骑在上面时视线很容易命中它自己，那种情况走不到 RightClickBlock/Item 事件，
        // 必须在这里也接一次，否则「空手右键放雷暴」会时灵时不灵。
        if (!this.level().isClientSide() && player == this.getControllingPassenger()
                && player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty()
                && this.tryRiderThunder()) {
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
        float heal = prismarineHealAmount(held);
        // 海晶石士兵同款回血：海晶碎片 3 / 海晶石 15 / 海晶石砖 35（用户 2026-12-09）。
        if (this.isAlive() && player == this.getTrueOwner() && heal > 0.0F
                && ServantFeedHeal.feed(this, player, held, heal)) {
            return net.minecraft.world.InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        if (!this.level().isClientSide() && !player.isSecondaryUseActive()
                && this.getPassengers().size() < 2 && !player.isPassenger()) {
            player.startRiding(this);
            return net.minecraft.world.InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        return super.mobInteract(player, hand);
    }

    private static float prismarineHealAmount(ItemStack held) {
        if (held.is(Items.PRISMARINE_SHARD)) {
            return 3.0F;
        }
        if (held.is(net.minecraft.world.level.block.Blocks.PRISMARINE.asItem())) {
            return 15.0F;
        }
        if (held.is(net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS.asItem())
                || held.is(net.minecraft.world.level.block.Blocks.DARK_PRISMARINE.asItem())) {
            return 35.0F;
        }
        return 0.0F;
    }

    @Override
    protected boolean canAddPassenger(net.minecraft.world.entity.Entity passenger) {
        return this.getPassengers().size() < 2;
    }

    /** 主骑手控制移动；第二位不控制（照 SkeletonHorseServant:236-245 的取法）。 */
    @Override
    @org.jetbrains.annotations.Nullable
    public LivingEntity getControllingPassenger() {
        if (this.isNoAi()) {
            return null;
        }
        net.minecraft.world.entity.Entity first = this.getFirstPassenger();
        return first instanceof Player player ? player : null;
    }

    /** 玩家骑乘时的输入（照 SkeletonHorseServant:265-271）。 */
    @Override
    public Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        float forward = player.zza;
        if (forward <= 0.0F) {
            forward *= 0.25F;
        }
        return new Vec3(player.xxa * 0.5F, 0.0D, forward);
    }

    @Override
    public float getRiddenSpeed(Player player) {
        return (float) this.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
    }

    /** 照 Goety 红石巨兽 RedstoneMonstrosity:210-212。 */
    @Override
    public boolean isControlledByLocalInstance() {
        return this.isEffectiveAi();
    }

    /**
     * 玩家骑乘时的移动。{@code Mob} 不像 {@code AbstractHorse} 那样自动走
     * {@code getRiddenInput}，必须自己覆盖 {@code travel} 用骑手的 {@code xxa/zza} 驱动
     * （照 Goety 红石巨兽 {@code RedstoneMonstrosity:227-259}）。
     */
    @Override
    public void travel(Vec3 travelVector) {
        if (!this.isAlive()) {
            return;
        }
        if (this.isActivating()) {
            super.travel(Vec3.ZERO);
            return;
        }
        LivingEntity rider = this.getControllingPassenger();
        if (this.isVehicle() && rider instanceof Player player) {
            // 转向必须跟骑手（照 RedstoneMonstrosity:234-239），否则 AI 的 lookControl 会把朝向锁死。
            this.setYRot(rider.getYRot());
            this.yRotO = this.getYRot();
            this.setRot(this.getYRot(), this.getXRot());
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.yBodyRot;
            float speed = this.getRiddenSpeed(player);
            float strafe = rider.xxa * speed;
            float forward = rider.zza * speed;
            if (forward <= 0.0F) {
                forward *= 0.25F;
            }
            super.travel(new Vec3(strafe, travelVector.y, forward));
            this.lerpSteps = 0;
            this.calculateEntityAnimation(false);
        } else {
            super.travel(travelVector);
        }
    }

    /** 「攻击」动画 Right Arm 根部 POSITION.y 的关键帧（秒 / 像素），照用户提供的动画数据。 */
    private static final float[] SWEEP_ARM_T =
            {0.0F, 0.25F, 0.4583F, 0.75F, 0.875F, 1.0F, 1.0833F, 1.25F, 1.5417F, 2.0F};
    private static final float[] SWEEP_ARM_Y =
            {0.0F, -2.0F, 3.0F, 3.0F, 3.0F, 2.0F, -1.0F, -3.0F, -1.0F, 0.0F};

    /** 「踩踏攻击」动画 Right Arm 根部 POSITION.y 的关键帧。 */
    private static final float[] STOMP_ARM_T =
            {0.0F, 0.25F, 0.4167F, 0.6667F, 0.8333F, 1.4583F};
    private static final float[] STOMP_ARM_Y =
            {0.0F, 1.0F, 1.0F, -1.0F, -2.0F, 0.0F};

    /** 分段线性采样。 */
    private static float sampleCurve(float[] times, float[] values, float t) {
        if (t <= times[0]) {
            return values[0];
        }
        for (int i = 1; i < times.length; i++) {
            if (t <= times[i]) {
                float f = (t - times[i - 1]) / Math.max(1.0E-6F, times[i] - times[i - 1]);
                return values[i - 1] + (values[i] - values[i - 1]) * f;
            }
        }
        return values[values.length - 1];
    }

    /** 左右手臂作为座位：第一个坐左臂、第二个坐右臂，且跟随身体转身。 */
    @Override
    protected void positionRider(net.minecraft.world.entity.Entity passenger,
            net.minecraft.world.entity.Entity.MoveFunction moveFunction) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        int index = this.getPassengers().indexOf(passenger);
        // 主骑手坐左肩膀（Left Arm 在模型 +X 侧），第二位坐右肩膀（用户 2026-12-08）。
        double side = index <= 0 ? 1.0D : -1.0D;
        // 必须用 yBodyRot（身体朝向）而不是 getYRot（头部朝向），否则转身时座位不跟。
        double yaw = this.yBodyRot * ((float) Math.PI / 180.0F);
        double ox = Math.cos(yaw) * side * 1.05D;
        double oz = Math.sin(yaw) * side * 1.05D;
        double height = 4.2D;
        // 右肩骑手高度完整跟随动画里 Right Arm 根部 POSITION.y 的整条曲线（含下降段）。
        // 数据来自用户提供的「巨像动画.java」：1px = 1/16 格，再乘模型缩放 1.89。
        if (index > 0 && this.isAttackAnimating()) {
            boolean stomp = this.attackVariant == ATTACK_VARIANT_STOMP;
            float duration = stomp ? 1.5417F : 2.0F;
            float progress = 1.0F - (float) this.getAttackAnimationTick()
                    / Math.max(1, this.getAttackAnimationTicks());
            float yPx = stomp
                    ? sampleCurve(STOMP_ARM_T, STOMP_ARM_Y, progress * duration)
                    : sampleCurve(SWEEP_ARM_T, SWEEP_ARM_Y, progress * duration);
            height += yPx * (1.0D / 16.0D) * 1.89D;
        }
        moveFunction.accept(passenger, this.getX() + ox, this.getY() + height, this.getZ() + oz);
    }

    // ---- 攻击 ----

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        if (this.isActivating() || !this.isAlive()) return false;
        boolean stomp = this.random.nextFloat() < 0.5F;
        this.attackVariant = stomp ? ATTACK_VARIANT_STOMP : ATTACK_VARIANT_SWEEP;
        this.attackImpactDone = false;
        this.startAttack(stomp ? AbstractGolemServant.ATTACK_SMASH : AbstractGolemServant.ATTACK_SWEEP,
                stomp ? ATTACK_STOMP_LENGTH : ATTACK_SWEEP_LENGTH);
        return true;
    }

    public int getAttackVariant() {
        return this.attackVariant;
    }

    // ---- 骑手控制（用户 2026-12-10）：主骑手左键平A、右键充能雷暴 ----

    /** 主骑手每挥一次手（左键）巨像就打一次；只认上升沿，一次挥动只触发一次。 */
    private void tickRiderControl() {
        net.minecraft.world.entity.LivingEntity rider = this.getControllingPassenger();
        if (rider instanceof net.minecraft.world.entity.player.Player player) {
            if (player.swinging && !this.lastRiderSwung) {
                this.startRiderAttack();
            }
            this.lastRiderSwung = player.swinging;
        } else {
            this.lastRiderSwung = false;
        }
    }

    /** 骑手左键平A：沿用 AI 的随机横扫/践踏，AOE 仍由 {@link #tickPrismarineAttack()} 按朝向前方结算。 */
    public boolean startRiderAttack() {
        if (!this.isAlive() || this.isActivating()
                || this.isAttackAnimating() || this.isThundering() || this.isCasting()) {
            return false;
        }
        boolean stomp = this.random.nextFloat() < 0.5F;
        this.attackVariant = stomp ? ATTACK_VARIANT_STOMP : ATTACK_VARIANT_SWEEP;
        this.attackImpactDone = false;
        this.startAttack(stomp ? AbstractGolemServant.ATTACK_SMASH : AbstractGolemServant.ATTACK_SWEEP,
                stomp ? ATTACK_STOMP_LENGTH : ATTACK_SWEEP_LENGTH);
        return true;
    }

    /** 骑手右键雷暴的前置：保留「雷电强化」口径，但不要求已经有近战目标（骑手自己挑时机）。 */
    public boolean canStartRiderThunder() {
        return this.isAlive() && !this.isActivating() && this.isLightningEmpowered()
                && this.thunderCooldown <= 0 && !this.isThundering()
                && !this.isCasting() && !this.isAttackAnimating();
    }

    public boolean tryRiderThunder() {
        if (!this.canStartRiderThunder()) {
            return false;
        }
        this.startThunderAttack();
        return true;
    }

    /** 由 aiStep 每 tick 调用：动画走到命中帧时结算 AOE。 */
    public void tickPrismarineAttack() {
        if (this.level().isClientSide() || this.attackImpactDone || !isAttackAnimating()) {
            return;
        }
        boolean stomp = this.attackVariant == ATTACK_VARIANT_STOMP;
        int impact = stomp ? ATTACK_STOMP_IMPACT : ATTACK_SWEEP_IMPACT;
        if (!attackReached(impact)) {
            return;
        }
        this.attackImpactDone = true;
        double radius = stomp ? STOMP_RADIUS : SWEEP_RADIUS;
        // 命中点必须和动作一致（用户口径）：
        //   攻击 = 双手砸在身前，判定中心在身前 2.5 格、离地 1 格起；
        //   践踏 = 双脚踩在脚下，判定中心在脚底。
        // 写法照 CoalGolem.smashAttackBox 的朝向推导（lookX = -sin(yaw)，lookZ = cos(yaw)）。
        double yaw = this.yBodyRot * ((float) Math.PI / 180.0F);
        double lookX = -Math.sin(yaw);
        double lookZ = Math.cos(yaw);
        net.minecraft.world.phys.AABB box;
        double hitX;
        double hitY;
        double hitZ;
        if (stomp) {
            // 践踏：命中点按用户口径改成身前 1 格，并溅起脚下方块（照 CoalGolem:1196-1208）。
            hitX = this.getX() + lookX * 1.0D;
            hitY = this.getY();
            hitZ = this.getZ() + lookZ * 1.0D;
            box = new net.minecraft.world.phys.AABB(
                    hitX - radius, hitY - 1.0D, hitZ - radius,
                    hitX + radius, hitY + 1.5D, hitZ + radius);
        } else {
            hitX = this.getX() + lookX * 2.5D;
            hitY = this.getY() + 1.0D;
            hitZ = this.getZ() + lookZ * 2.5D;
            box = new net.minecraft.world.phys.AABB(
                    hitX - radius, this.getY() - 1.0D, hitZ - radius,
                    hitX + radius, this.getY() + 4.5D, hitZ + radius);
        }
        // 命中特效 + 音效：位置跟着判定中心走，颜色换成海晶石青绿。
        if (this.level() instanceof net.minecraft.server.level.ServerLevel server) {
            com.Polarice3.Goety.utils.ColorUtil color = new com.Polarice3.Goety.utils.ColorUtil(0x6AB9AE);
            server.sendParticles(new com.Polarice3.Goety.client.particles.SmashParticleOption(
                            color, (float) radius * 0.6F, 8),
                    hitX, hitY + 0.05D, hitZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            server.sendParticles(new com.Polarice3.Goety.client.particles.SmashParticleOption(
                            color, (float) radius * 0.9F, 10),
                    hitX, hitY + 0.05D, hitZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            // 第 5 个参数是**绑定实体 id**，传正数会让风环跑到那个 id 的生物身上（用户 2026-12-09 实测
            // 风旋位置变成附近别的敌对生物）。传 -1 表示不绑定（照 Goety PotionEvents:492 的写法）。
            com.Polarice3.Goety.utils.ServerParticleUtil.windShockwaveParticle(server, color,
                    (float) radius, 0.0F, -1, new Vec3(hitX, hitY + 0.05D, hitZ));
            // 红石巨兽那种圆球扩散（SphereExplodeParticleOption），颜色换成海晶石青绿。
            server.sendParticles(new com.Polarice3.Goety.client.particles.SphereExplodeParticleOption(
                            0.42F, 0.73F, 0.68F, (float) radius, 1),
                    hitX, hitY + 0.05D, hitZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            // 复用现有 24 个采样和 FlungBlockEntity；不修改地形，不添加额外伤害。
            if (stomp) {
                for (int i = 0; i < 24; i++) {
                    double px = hitX + (this.random.nextDouble() - 0.5D) * radius * 2.0D;
                    double pz = hitZ + (this.random.nextDouble() - 0.5D) * radius * 2.0D;
                    double ground = this.stompGroundAt(px, pz, hitY);
                    net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(px, ground - 0.15D, pz);
                    net.minecraft.world.level.block.state.BlockState state = server.getBlockState(pos);
                    if (!state.isAir() && !state.getCollisionShape(server, pos).isEmpty()) {
                        server.sendParticles(new net.minecraft.core.particles.BlockParticleOption(
                                        net.minecraft.core.particles.ParticleTypes.BLOCK, state),
                                px, ground + 0.1D, pz, 1, 0, 0.25D, 0, 0.15D);
                        // GoetyRedstoneMonstrosityRagingMixin.tickQuake：大体型方块初速和一半概率。
                        if (this.random.nextInt(2) == 0) {
                            server.addFreshEntity(new FlungBlockEntity(server, px, ground + 0.1D, pz,
                                    state, 0.35F + this.random.nextFloat() * 0.4F));
                        }
                    }
                }
            }
        }
        this.level().playSound(null, hitX, hitY, hitZ,
                com.Polarice3.Goety.init.ModSounds.REDSTONE_MONSTROSITY_SMASH.get(),
                net.minecraft.sounds.SoundSource.HOSTILE,
                this.getSoundVolume() * 1.2F, 0.7F);
        this.playSound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 1.2F, 0.6F);
        float base = (float) this.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (stomp) {
            base *= STOMP_DAMAGE_MULTIPLIER;
        }
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, box, this::canAttack)) {
            if (victim == this || this.isAlliedTo(victim)) {
                continue;
            }
            float percent = stomp ? STOMP_MAX_HEALTH_PERCENT : SWEEP_MAX_HEALTH_PERCENT;
            float damage = base + victim.getMaxHealth() * percent;
            if (victim.hurt(this.damageSources().mobAttack(this), damage)) {
                this.onAttackHit(victim);
                // 强化后任何攻击都带连锁闪电（用户 2026-12-09）。
                this.chainLightningOnHit(victim);
                // 同款击退：照 Goety 红石巨兽 RedstoneMonstrosity:1105,1112-1118。
                float knockback = (float) this.getAttributeValue(
                        net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_KNOCKBACK);
                if (knockback > 0.0F) {
                    double strength = (double) (knockback * 0.5F);
                    double dirX = net.minecraft.util.Mth.sin(this.getYRot() * ((float) Math.PI / 180F));
                    double dirZ = -net.minecraft.util.Mth.cos(this.getYRot() * ((float) Math.PI / 180F));
                    if (victim.getBoundingBox().getSize() > this.getBoundingBox().getSize()) {
                        victim.knockback(strength, dirX, dirZ);
                    } else {
                        com.Polarice3.Goety.utils.MobUtil.forcefulKnockBack(victim, strength, dirX, dirZ, 0.5D);
                    }
                    this.setDeltaMovement(this.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
                }
            }
        }
    }

    // ---- 咆哮 ----

    public boolean canRoarNow() {
        return this.roarCooldown <= 0 && !this.roaredThisCombat;
    }

    /** 处决警告：照 PrisonGolem:780-789，第一次只警告、第二次才真正处决。 */
    @Override
    public void tryKill(Player player) {
        if (this.level().isClientSide()) {
            return;
        }
        if (this.getKillChance() <= 0) {
            this.warnKill(player);
            return;
        }
        this.hurt(com.Polarice3.Goety.utils.ModDamageSource.getDamageSource(
                this.level(), com.Polarice3.Goety.utils.ModDamageSource.DISMISSED), Float.MAX_VALUE);
    }

    /** 真正放咆哮。自动触发由 goal 的 canRoarNow 把关；R 键主动释放不受「一场一次」限制。 */
    public void performRoar() {
        if (this.level().isClientSide() || this.isActivating() || !this.isAlive()) {
            return;
        }
        // R 键可以连发：冷却没走完、或上一次咆哮还在播，就直接吞掉。
        // 以前 roarCooldown 只减不赋，永远等于 0，这里等于没有闸门（用户 2026-12-12 报的 R 键 bug）。
        if (this.roarCooldown > 0 || this.roarTick >= 0) {
            return;
        }
        this.roaredThisCombat = true;
        // 每次真正接受释放都记满 200 刻冷却，复用现成的 ROAR_OUT_OF_COMBAT_TICKS。
        // 自动咆哮的「一场一次」仍由 roaredThisCombat + outOfCombatTicks 把关，两者同长，不会互相抢。
        this.roarCooldown = ROAR_OUT_OF_COMBAT_TICKS;
        // 咆哮时原地不动（用户 2026-12-08）：停导航、清水平动量。
        this.getNavigation().stop();
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(0.0D, motion.y, 0.0D);
        // 咆哮动画必须广播到客户端，否则客户端根本不知道要播（用户 2026-12-08 实测「没动作」）。
        this.roarAnimationState.start(this.tickCount);
        this.level().broadcastEntityEvent(this, (byte) ROAR_EVENT);
        // 伤害/音效延迟到动画「吼」那一帧（ROAR_DAMAGE_TICK）才出，否则伤害先于动作（用户 2026-12-09）。
        this.roarTick = 0;
    }

    /** 咆哮真正生效：伤害 + 咆哮音效 + 嘴部声纹，全部对齐动画「吼」的那一帧。 */
    private void applyRoarEffects() {
        // 咆哮音效（用户 2026-12-09 提供的音效）。
        this.playSound(GeneratedMod.PRISMARINE_GOLEM_ROAR.get(), 2.0F, 1.0F);
        // 伤害：无视护甲的物理伤害，攻击力 × 40%
        float damage = (float) this.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * ROAR_DAMAGE_SCALE;
        var hurtBox = this.getBoundingBox().inflate(ROAR_RADIUS);
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, hurtBox, this::canAttack)) {
            if (victim == this || this.isAlliedTo(victim)) {
                continue;
            }
            victim.hurt(this.damageSources().mobAttack(this), damage);
            victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.WEAKNESS, 80, 1), this);
            victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 160, 0), this);
            // 强化后咆哮额外送 10 秒痉挛 II（用户 2026-12-09）。
            if (this.isLightningEmpowered()) {
                victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        com.Polarice3.Goety.common.effects.GoetyEffects.SPASMS.get(), 200, 1), this);
            }
        }
        // 16 格内海晶石士兵：迅捷 II + 壁垒 I
        var allyBox = this.getBoundingBox().inflate(ROAR_ALLY_RADIUS);
        for (PrismarineSoldier ally : this.level().getEntitiesOfClass(PrismarineSoldier.class, allyBox, e -> true)) {
            ally.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 360, 1, false, false, true), this);
            ally.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    com.Polarice3.Goety.common.effects.GoetyEffects.SHIELDED.get(), 360, 0, false, false, true), this);
        }
        // 自身：10 秒暴怒 II + 重振 II
        this.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                com.Polarice3.Goety.common.effects.GoetyEffects.RAMPAGE.get(), 200, 1, false, false, true), this);
        this.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                com.Polarice3.Goety.common.effects.GoetyEffects.RALLYING.get(), 200, 1, false, false, true), this);
        // 嘴部声纹：复用强化红石巨兽的 RoarWaveParticle
        PrismarineGolemRoarGoal.spawnRoarWave(this);
    }

    /** 照 CoalGolem.groundAt：向下最多检查 8 格，分别找每个采样点的地面。 */
    private double stompGroundAt(double x, double z, double refY) {
        net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();
        pos.set(net.minecraft.util.Mth.floor(x), net.minecraft.util.Mth.floor(refY), net.minecraft.util.Mth.floor(z));
        for (int i = 0; i < 8; i++) {
            if (!this.level().getBlockState(pos).isAir()) return pos.getY() + 1.0D;
            pos.move(0, -1, 0);
        }
        return refY;
    }

    // ---- 动画事件（子类自己接管时长） ----

    /** 待命三段的实体事件 id。 */
    public static final byte STAY_START_EVENT = 61;
    public static final byte STAY_END_EVENT = 62;

    /** 待命过渡/循环动画（对应 Goety 的 isStaying，照 CoalGolem 的 STAY_START / STAY_IDLE / STAY_END）。 */
    public final AnimationState stayStartAnimationState = new AnimationState();
    public final AnimationState stayIdleAnimationState = new AnimationState();
    public final AnimationState stayEndAnimationState = new AnimationState();
    /** 待命过渡剩余 tick（0.5 秒 = 10 tick）。 */
    public int stayTransitionTick;

    @Override
    public void setStaying(boolean staying) {
        boolean was = this.isStaying();
        super.setStaying(staying);
        // 基类在「跟随/闲逛/警戒」之间切换时会反复调 setStaying(false)，
        // 必须比旧值，否则每次模式切换都会重播一遍待命过渡（照 CoalGolem:730-747）。
        if (was != staying) {
            this.level().broadcastEntityEvent(this,
                    (byte) (staying ? STAY_START_EVENT : STAY_END_EVENT));
        }
    }

    /** 咆哮动画的实体事件 id。 */
    public static final byte ROAR_EVENT = 60;

    @Override
    public void handleEntityEvent(byte id) {
        if (id == ROAR_EVENT) {
            this.roarAnimationState.start(this.tickCount);
            return;
        }
        if (id == THUNDER_EVENT) {
            this.thunderStartAnimationState.start(this.tickCount);
            this.thunderChargeAnimationState.stop();
            this.thunderEndAnimationState.stop();
            return;
        }
        if (id == STAY_START_EVENT) {
            this.stayStartAnimationState.start(this.tickCount);
            this.stayTransitionTick = 10;
            return;
        }
        if (id == STAY_END_EVENT) {
            this.stayEndAnimationState.start(this.tickCount);
            this.stayTransitionTick = 10;
            return;
        }
        if (id >= ANIMATION_EVENT && id < ANIMATION_EVENT + ATTACK_LENGTHS.length) {
            int animation = id - ANIMATION_EVENT;
            if (animation == AbstractGolemServant.ATTACK_SWEEP) {
                this.applyAttackAnimationLocally(AbstractGolemServant.ATTACK_SWEEP, ATTACK_SWEEP_LENGTH);
                this.attackAnimationState.start(this.tickCount);
                return;
            }
            if (animation == AbstractGolemServant.ATTACK_SMASH) {
                this.applyAttackAnimationLocally(AbstractGolemServant.ATTACK_SMASH, ATTACK_STOMP_LENGTH);
                this.stompAnimationState.start(this.tickCount);
                return;
            }
        }
        super.handleEntityEvent(id);
    }

    @Override
    public float[] recoveryImpactTicks() {
        return null;
    }

    // ---- 雷暴攻击（雷电强化后解锁，用户 2026-12-08 口径） ----

    /** 客户端播雷暴动画的实体事件 id。 */
    public static final byte THUNDER_EVENT = 63;

    /** 蓄力总时长（约 5 秒）。 */
    public static final int THUNDER_CHARGE_TICKS = 100;
    /** 「开始」动画时长 0.9583s ≈ 19 tick。 */
    public static final int THUNDER_START_TICKS = 19;
    /** 「结束」动画时长 1.5833s ≈ 32 tick。 */
    public static final int THUNDER_END_TICKS = 32;
    /** 落雷从第几 tick 开始（照 ThunderstormSpell:74 的 {@code castTime >= 20}）。 */
    public static final int THUNDER_TRAP_START_TICK = 20;
    /** 单道落雷伤害（用户口径 8 点）。 */
    public static final float THUNDER_TRAP_DAMAGE = 8.0F;
    /** 落雷散布半径（照 ThunderstormSpell:82 的 ±16 格）。 */
    public static final int THUNDER_TRAP_SPREAD = 16;
    /** 落雷陷阱存活时长（照 ThunderstormSpell:93 的 {@code setDuration(40)}）。 */
    public static final int THUNDER_TRAP_DURATION = 40;
    /** 砸击伤害 = 攻击力 × 1.25 + 10 点雷电 + 10% 目标最大生命。 */
    public static final float THUNDER_SMASH_MULTIPLIER = 1.25F;
    public static final float THUNDER_SMASH_FLAT_DAMAGE = 10.0F;
    public static final float THUNDER_SMASH_MAX_HEALTH_PERCENT = 0.10F;
    /** 砸击半径（用户口径 5 格）。 */
    public static final double THUNDER_SMASH_RADIUS = 5.0D;
    /** 砸下那一帧相对「蓄力结束」的偏移：用户口径 0.75 秒 = 15 tick。 */
    public static final int THUNDER_SMASH_TICK = 15;
    /** 技能冷却（用户口径 10 秒）。 */
    public static final int THUNDER_COOLDOWN_TICKS = 200;
    /** 每 tick 使用概率 1/120（用户口径）。 */
    public static final int THUNDER_CHANCE = 120;

    public final AnimationState thunderStartAnimationState = new AnimationState();
    public final AnimationState thunderChargeAnimationState = new AnimationState();
    public final AnimationState thunderEndAnimationState = new AnimationState();

    /** 当前正在播的雷暴段（照 SoarWingServant.lastAnimState）。 */
    private AnimationState lastThunderAnimState;

    /** 切段：把其它两段停掉、只留目标那一段（照 SoarWingServant.startOnlyAnimation）。 */
    private void startOnlyThunderAnimation(AnimationState target) {
        if (this.thunderStartAnimationState != target) {
            this.thunderStartAnimationState.stop();
        }
        if (this.thunderChargeAnimationState != target) {
            this.thunderChargeAnimationState.stop();
        }
        if (this.thunderEndAnimationState != target) {
            this.thunderEndAnimationState.stop();
        }
        target.startIfStopped(this.tickCount);
    }

    // ---- 施法状态（照 SoarWingServant:114-118 / 282-289 的 DATA_CAST 模式） ----

    /**
     * 雷暴已过的 tick（-1 = 没在放）。**必须走 synched data**：
     * 客户端要按这个数切「开始 / 蓄力 / 结束」三段，靠 event 传一次是拿不到的
     * （用户 2026-12-08 实测「没看到蓄力」）。
     */
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> DATA_THUNDER_TICK =
            net.minecraft.network.syncher.SynchedEntityData.defineId(PrismarineGolem.class,
                    net.minecraft.network.syncher.EntityDataSerializers.INT);

    /** 施法互斥标志：技能 goal 统一用 {@code !isCasting()} 互斥。 */
    private static final net.minecraft.network.syncher.EntityDataAccessor<Byte> DATA_CAST =
            net.minecraft.network.syncher.SynchedEntityData.defineId(PrismarineGolem.class,
                    net.minecraft.network.syncher.EntityDataSerializers.BYTE);

    public static final byte CAST_NONE = -1;
    public static final byte CAST_THUNDER = 0;

    public int thunderCooldown;
    private boolean thunderImpactDone;
    /** 抽中了但还在忙（平A/别的施法），等空闲立刻起手。 */
    public boolean thunderQueued;
    /** 蓄力期间锁定的朝向，砸下那一下才允许转（用户 2026-12-09）。 */
    private float thunderLockedYaw;

    public int getThunderTick() {
        return this.entityData.get(DATA_THUNDER_TICK);
    }

    private void setThunderTick(int tick) {
        this.entityData.set(DATA_THUNDER_TICK, tick);
    }

    /** 是否正在放技能（照 {@code SoarWingServant.isCasting}）。 */
    public boolean isCasting() {
        return this.entityData.get(DATA_CAST) != CAST_NONE;
    }

    private void setCast(byte cast) {
        this.entityData.set(DATA_CAST, cast);
    }

    // ---- 右手手心世界坐标（由 PrismarineGolemHandFxLayer 在渲染时写回，照 GreenSmithStaffFxLayer） ----
    public double handFxX;
    public double handFxY;
    public double handFxZ;
    public boolean handFxReady;

    /** 客户端连续声源使用同一套同步技能时序，不再每秒接收一次播放包。 */
    public boolean isChargingThunder() {
        int tick = this.getThunderTick();
        return this.isAlive() && !this.isActivating()
                && tick >= THUNDER_START_TICKS && tick <= THUNDER_CHARGE_TICKS;
    }

    public boolean isThundering() {
        return this.getThunderTick() >= 0;
    }

    public boolean canStartThunder() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        // 只在近战距离内起手（用户 2026-12-09）。距离口径照 MeleeAttackGoal.getAttackReachSqr：
        // 自己碰撞箱宽 ×2 的平方 + 目标宽度。
        double reach = this.getBbWidth() * 2.0F * this.getBbWidth() * 2.0F + target.getBbWidth();
        if (this.distanceToSqr(target) > reach) {
            return false;
        }
        // 必须等平A 动画放完再起手，否则会打断平A（用户 2026-12-09）。
        // 抽中之后靠 thunderQueued 排队，空闲的第一时间就放，所以不会像之前那样撞不上。
        return this.isAlive() && !this.isActivating() && this.isLightningEmpowered()
                && this.thunderCooldown <= 0 && !this.isThundering()
                && !this.isCasting() && !this.isAttackAnimating();
    }

    /** 抽中雷暴（照 AbstractWildMage.flushQueuedCast:807-817 的排队思路：抽中就记下，空闲立刻放）。 */
    public void queueThunder() {
        this.thunderQueued = true;
    }

    public void startThunderAttack() {
        if (this.level().isClientSide()) {
            return;
        }
        this.setThunderTick(0);
        this.setCast(CAST_THUNDER);
        this.thunderImpactDone = false;
        this.thunderQueued = false;
        // 蓄力期间朝向锁死（用户 2026-12-09：蓄力时视角不移动，砸下才动）。
        this.thunderLockedYaw = this.getYRot();
        this.getNavigation().stop();
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(0.0D, motion.y, 0.0D);
        // tick 走 synched data 自动同步；但 AnimationState.start 必须靠事件触发一次。
        this.level().broadcastEntityEvent(this, THUNDER_EVENT);
    }

    private void tickThunderAttack() {
        int tick = this.getThunderTick();
        if (tick < 0) {
            return;
        }
        // 两端都推进：synched data 会把这个值同步给客户端，客户端靠它切三段动画。
        tick++;
        this.setThunderTick(tick);
        if (!this.level().isClientSide()) {
            // 蓄力期间落雷：照 ThunderstormSpell:74-101，每 tick 落一道带预警的魔法落雷。
            if (tick >= THUNDER_TRAP_START_TICK && tick <= THUNDER_CHARGE_TICKS) {
                this.spawnThunderTrap();
            }
            // 蓄力结束 + 12 tick 才真正砸下：动画「结束」段里 Waist 是在 0.625s（12 tick）
            // 从 -11° 猛转到 +35°，砸下判定要对齐那一帧（用户 2026-12-09：时机和动画不符）。
            if (tick == THUNDER_CHARGE_TICKS + 1 + THUNDER_SMASH_TICK && !this.thunderImpactDone) {
                this.thunderImpactDone = true;
                this.performThunderSmash();
            }
        } else if (this.handFxReady && tick >= THUNDER_START_TICKS) {
            // 客户端：能量在右手手心聚集。坐标由 PrismarineGolemHandFxLayer 写回，
            // 所以粒子跟着「雷暴攻击」动画里举起的手一起动（照 GreenSmithStaffFxLayer 的口径）。
            Vec3 hand = new Vec3(this.handFxX, this.handFxY, this.handFxZ);
            com.Polarice3.Goety.utils.ColorUtil handColor =
                    new com.Polarice3.Goety.utils.ColorUtil(0x6AB9AE);
            // 巨像体型大，粒子数按体积放过（用户 2026-12-09「蓄力粒子太少了」）。
            for (int i = 0; i < 14; i++) {
                double theta = this.random.nextDouble() * Math.PI * 2.0D;
                double phi = Math.acos(2.0D * this.random.nextDouble() - 1.0D);
                double radius = 0.8D + this.random.nextDouble() * 2.4D;
                this.level().addParticle(
                        new com.Polarice3.Goety.client.particles.GatherTrailParticleOption(handColor, hand),
                        hand.x + radius * Math.sin(phi) * Math.cos(theta),
                        hand.y + radius * Math.cos(phi),
                        hand.z + radius * Math.sin(phi) * Math.sin(theta),
                        0.0D, 0.0D, 0.0D);
            }
            for (int i = 0; i < 6; i++) {
                this.level().addParticle(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
                        hand.x + (this.random.nextDouble() - 0.5D) * 1.2D,
                        hand.y + (this.random.nextDouble() - 0.5D) * 1.2D,
                        hand.z + (this.random.nextDouble() - 0.5D) * 1.2D,
                        (this.random.nextDouble() - 0.5D) * 0.2D,
                        (this.random.nextDouble() - 0.5D) * 0.2D,
                        (this.random.nextDouble() - 0.5D) * 0.2D);
            }
            if (tick % 5 == 0) {
                this.level().addParticle(
                        new com.Polarice3.Goety.client.particles.SmashParticleOption(handColor, 2.2F, 10),
                        hand.x, hand.y, hand.z, 0.0D, 0.0D, 0.0D);
            }
        }
        // 「结束」动画播完收尾。
        if (tick > THUNDER_CHARGE_TICKS + 1 + THUNDER_END_TICKS) {
            this.setThunderTick(-1);
            this.setCast(CAST_NONE);
            if (!this.level().isClientSide()) {
                this.thunderCooldown = THUNDER_COOLDOWN_TICKS;
            }
            this.thunderStartAnimationState.stop();
            this.thunderChargeAnimationState.stop();
            this.thunderEndAnimationState.stop();
        }
    }

    /** 一道魔法落雷（照 ThunderstormSpell:77-100 的 MagicLightningTrap 用法）。 */
    private void spawnThunderTrap() {
        if (!(this.level() instanceof net.minecraft.server.level.ServerLevel server)) {
            return;
        }
        net.minecraft.core.BlockPos base = this.blockPosition();
        LivingEntity target = this.getTarget();
        // 照 ThunderstormSpell:79-81：前 40 tick 落点跟目标，之后跟施法者。
        if (this.getThunderTick() < 40 && target != null) {
            base = target.blockPosition();
        }
        net.minecraft.core.BlockPos spot = base.offset(
                server.random.nextInt(-THUNDER_TRAP_SPREAD, THUNDER_TRAP_SPREAD), 0,
                server.random.nextInt(-THUNDER_TRAP_SPREAD, THUNDER_TRAP_SPREAD));
        com.Polarice3.Goety.common.entities.util.MagicLightningTrap trap =
                new com.Polarice3.Goety.common.entities.util.MagicLightningTrap(
                        server, spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D);
        trap.setOwner(this);
        trap.setDuration(THUNDER_TRAP_DURATION);
        trap.setDamage(THUNDER_TRAP_DAMAGE);
        com.Polarice3.Goety.utils.MobUtil.moveDownToGround(trap);
        server.addFreshEntity(trap);
    }

    /** 砸下：攻击力 × 1.25 + 10 点雷电 + 10% 目标最大生命，半径 5 格。 */
    private void performThunderSmash() {
        // 落点在身体前面 1 格（用户 2026-12-09），不是脚下。
        Vec3 look = this.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0D, look.z);
        flat = flat.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 0.0D, 1.0D) : flat.normalize();
        double cx = this.getX() + flat.x * 1.0D;
        double cy = this.getY() + 1.0D;
        double cz = this.getZ() + flat.z * 1.0D;
        net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(
                cx - THUNDER_SMASH_RADIUS, cy - 3.0D, cz - THUNDER_SMASH_RADIUS,
                cx + THUNDER_SMASH_RADIUS, cy + 4.0D, cz + THUNDER_SMASH_RADIUS);
        float base = (float) this.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * THUNDER_SMASH_MULTIPLIER;
        if (this.level() instanceof net.minecraft.server.level.ServerLevel server) {
            com.Polarice3.Goety.utils.ColorUtil color = new com.Polarice3.Goety.utils.ColorUtil(0x6AB9AE);
            // 冲击波：和扫击/践踏同一套口径（Smash ×2 + 风环 + 青绿球爆）。
            var impact=new Vec3(cx,cy,cz);
            cn.blockforge.generated.goetysupreme.network.RamFx.thunder(impact,(float)THUNDER_SMASH_RADIUS).send(this);
            server.sendParticles(new com.Polarice3.Goety.client.particles.SmashParticleOption(
                            color, (float) THUNDER_SMASH_RADIUS * 0.6F, 8),
                    cx, cy, cz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            server.sendParticles(new com.Polarice3.Goety.client.particles.SmashParticleOption(
                            color, (float) THUNDER_SMASH_RADIUS * 0.9F, 10),
                    cx, cy, cz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            com.Polarice3.Goety.utils.ServerParticleUtil.windShockwaveParticle(server, color,
                    (float) THUNDER_SMASH_RADIUS, 0.0F, -1, new Vec3(cx, cy, cz));
            server.sendParticles(new com.Polarice3.Goety.client.particles.SphereExplodeParticleOption(
                            0.42F, 0.73F, 0.68F, (float) THUNDER_SMASH_RADIUS, 1),
                    cx, cy, cz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            // 从天而降的雷柱（照 MagicLightningTrap:162 的 SLightningBoltPacket 写法）。
            com.Polarice3.Goety.common.network.ModNetwork.sendToALL(
                    new com.Polarice3.Goety.common.network.server.SLightningBoltPacket(
                            new Vec3(cx, cy + 250.0D, cz), new Vec3(cx, cy, cz), color, 10));
            // 向四周炸开的电弧（照 MagicLightningTrap:170-176）。
            for (int i = 0; i < 16; i++) {
                int r1 = server.random.nextIntBetweenInclusive(-5, 5);
                int r2 = server.random.nextIntBetweenInclusive(-5, 5);
                Vec3 from = new Vec3(cx, cy + 1.0D, cz);
                Vec3 to = from.add(server.random.nextDouble() * r1,
                        server.random.nextDouble(), server.random.nextDouble() * r2);
                com.Polarice3.Goety.common.network.ModNetwork.sendToALL(
                        new com.Polarice3.Goety.common.network.server.SLightningPacket(from, to, color, 12));
            }
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
                    cx, cy, cz, 90, THUNDER_SMASH_RADIUS * 0.5D, 1.2D, THUNDER_SMASH_RADIUS * 0.5D, 0.22D);
            // 贴地放电：沿原雷暴范围采样实际碰撞面，悬空处断开，不生成真实闪电实体。
            for(int arm=0;arm<6;arm++) {
                Vec3 previous=null;
                for(int step=0;step<=THUNDER_SMASH_RADIUS;step++) {
                    double angle=arm*Math.PI/3 + (step%2==0?0:0.15);
                    Vec3 p=new Vec3(cx+Math.cos(angle)*step,cy,cz+Math.sin(angle)*step);
                    var hit=server.clip(new net.minecraft.world.level.ClipContext(p.add(0,1,0),p.add(0,-3,0),
                            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,this));
                    if(hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS){previous=null;continue;}
                    Vec3 surface=hit.getLocation().add(0,0.12,0);
                    if(previous!=null && Math.abs(surface.y-previous.y)<=1) {
                        var effect=new com.Polarice3.Goety.common.network.server.SLightningPacket(previous,surface,color,10);
                        com.Polarice3.Goety.common.network.ModNetwork.INSTANCE.send(
                                net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY.with(()->this),effect);
                    }
                    if(step==THUNDER_SMASH_RADIUS) server.sendParticles(new net.minecraft.core.particles.BlockParticleOption(
                            net.minecraft.core.particles.ParticleTypes.BLOCK,server.getBlockState(hit.getBlockPos())),
                            surface.x,surface.y,surface.z,5,0.28,0.18,0.28,0.08);
                    previous=surface;
                }
            }
        }
        this.level().playSound(null, cx, cy, cz,
                com.Polarice3.Goety.init.ModSounds.REDSTONE_MONSTROSITY_SMASH.get(),
                net.minecraft.sounds.SoundSource.HOSTILE,
                this.getSoundVolume() * 1.4F, 0.55F);
        this.playSound(net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_THUNDER, 2.0F, 0.7F);
        // 下砸位置补一道**无伤害**的原版闪电（用户 2026-12-09）：setVisualOnly(true) 就是
        // 原版给「只放视觉、不伤害不点燃」准备的开关。
        if (this.level() instanceof net.minecraft.server.level.ServerLevel server) {
            net.minecraft.world.entity.LightningBolt bolt =
                    net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(server);
            if (bolt != null) {
                bolt.moveTo(cx, cy, cz);
                bolt.setVisualOnly(true);
                server.addFreshEntity(bolt);
            }
        }
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, box, this::canAttack)) {
            if (victim == this || this.isAlliedTo(victim)) {
                continue;
            }
            float damage = base + THUNDER_SMASH_FLAT_DAMAGE
                    + victim.getMaxHealth() * THUNDER_SMASH_MAX_HEALTH_PERCENT;
            if (victim.hurt(this.damageSources().lightningBolt(), damage)) {
                this.onAttackHit(victim);
                // 砸下：额外 5 秒痉挛 II（用户 2026-12-09）+ 连锁闪电。
                victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        com.Polarice3.Goety.common.effects.GoetyEffects.SPASMS.get(), 100, 1), this);
                this.chainLightningOnHit(victim);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("LightningEmpowered", this.isLightningEmpowered());
        tag.putInt("ThunderCooldown", this.thunderCooldown);
        tag.putInt("ActivationTicks", this.entityData.get(DATA_ACTIVATION_TICKS));
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("LightningEmpowered")) {
            this.setLightningEmpowered(tag.getBoolean("LightningEmpowered"));
        }
        this.thunderCooldown = tag.getInt("ThunderCooldown");
        this.entityData.set(DATA_ACTIVATION_TICKS,
                net.minecraft.util.Mth.clamp(tag.getInt("ActivationTicks"), 0, ACTIVATION_TICKS));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.isActivating() || !this.isAlive()) return;
        this.tickPrismarineAttack();
        // 攻击/践踏动画播完必须 stop()：AnimationState 播完后不会自动结束，
        // animate() 会一直把最后一帧（腿外八）应用下去（用户 2026-12-08 实测）。
        // 雷暴期间也要强制停，否则起手那一瞬间残留的近战动画会和雷暴三段叠加。
        if (!this.isAttackAnimating() || this.isThundering()) {
            if (this.attackAnimationState.isStarted()) {
                this.attackAnimationState.stop();
            }
            if (this.stompAnimationState.isStarted()) {
                this.stompAnimationState.stop();
            }
        }
        this.tickThunderAttack();
        if (!this.level().isClientSide()) {
            // 排队起手：goal 只负责按 1/120 抽签，真正起手放在这里——
            // 抽中后一直等到平A 动画放完（canStartThunder 里的 !isAttackAnimating），
            // 所以既不会打断平A，也不会像纯概率那样几乎撞不上（照 AbstractWildMage.flushQueuedCast）。
            if (this.thunderQueued && this.canStartThunder()) {
                this.startThunderAttack();
            }
            // 读条期间原地锁 + 朝向锁死；砸下那一 tick（thunderImpactDone）起解锁，允许转向目标。
            if (this.isThundering()) {
                if (this.getNavigation().isInProgress()) {
                    this.getNavigation().stop();
                }
                Vec3 lockedMotion = this.getDeltaMovement();
                if (Math.abs(lockedMotion.x) > 1.0E-3D || Math.abs(lockedMotion.z) > 1.0E-3D) {
                    this.setDeltaMovement(0.0D, lockedMotion.y, 0.0D);
                }
                if (!this.thunderImpactDone) {
                    // 视角锁到「下砸动画开始」那一刻（用户 2026-12-09：下砸动画一开始就允许转向）。
                    boolean smashStarted = this.getThunderTick() > THUNDER_CHARGE_TICKS + 1;
                    if (!smashStarted) {
                        this.setYRot(this.thunderLockedYaw);
                        this.setYHeadRot(this.thunderLockedYaw);
                        this.yBodyRot = this.thunderLockedYaw;
                    }
                }
            }
            this.tickLightningEmpowerment();
            if (this.thunderCooldown > 0) {
                --this.thunderCooldown;
            }
        }
        if (!this.level().isClientSide()) {
            // 咆哮计时：到 ROAR_DAMAGE_TICK 才真正造成伤害/音效，跟动画「吼」那一帧对齐。
            if (this.roarTick >= 0) {
                if (++this.roarTick == ROAR_DAMAGE_TICK) {
                    this.applyRoarEffects();
                    this.roarTick = -1;
                }
            }
            if (this.getTarget() == null || !this.getTarget().isAlive()) {
                if (++this.outOfCombatTicks >= ROAR_OUT_OF_COMBAT_TICKS) {
                    this.roaredThisCombat = false;
                }
            } else {
                this.outOfCombatTicks = 0;
            }
            if (this.roarCooldown > 0) {
                --this.roarCooldown;
            }
        }
    }

    @Override
    public void tick() {
        if (this.isActivating()) {
            this.getNavigation().stop();
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(0, motion.y, 0);
            if (this.level().isClientSide() && !this.activationAnimationState.isStarted()) {
                int elapsed = ACTIVATION_TICKS - this.entityData.get(DATA_ACTIVATION_TICKS);
                this.activationAnimationState.start(this.tickCount - elapsed);
            }
        } else {
            this.activationAnimationState.stop();
        }
        super.tick();
        if (!this.level().isClientSide()) {
            this.tickRiderControl();
        }
        if (!this.level().isClientSide() && this.isActivating()) {
            this.entityData.set(DATA_ACTIVATION_TICKS, this.entityData.get(DATA_ACTIVATION_TICKS) - 1);
        }
        if (this.level().isClientSide()) {
            if (this.isDeadOrDying()) {
                this.deathAnimationState.startIfStopped(this.tickCount - this.deathTime);
            } else {
                this.deathAnimationState.stop();
            }
        }

        if (this.stayTransitionTick > 0) {
            --this.stayTransitionTick;
        }
        if (this.level().isClientSide()) {
            this.idleAnimationState.animateWhen(!this.isMoving() && !this.isStaying(), this.tickCount);
            if (this.isStaying() && this.stayTransitionTick <= 0) {
                this.stayIdleAnimationState.startIfStopped(this.tickCount);
            } else {
                this.stayIdleAnimationState.stop();
            }
            // 雷暴三段：完全照 SoarWingServant:686-694 的惯例——每 tick 只 start 该播的那一个，
            // 其余全部 stop；模型里对三个 state 都 animate，谁 start 谁动。
            AnimationState wantThunder = null;
            if (this.isThundering()) {
                int thunderTick = this.getThunderTick();
                if (thunderTick <= THUNDER_START_TICKS) {
                    wantThunder = this.thunderStartAnimationState;
                } else if (thunderTick <= THUNDER_CHARGE_TICKS + 1) {
                    wantThunder = this.thunderChargeAnimationState;
                } else {
                    wantThunder = this.thunderEndAnimationState;
                }
            }
            if (wantThunder != null) {
                if (wantThunder != this.lastThunderAnimState) {
                    this.startOnlyThunderAnimation(wantThunder);
                    this.lastThunderAnimState = wantThunder;
                } else if (!wantThunder.isStarted()) {
                    wantThunder.startIfStopped(this.tickCount);
                }
            } else if (this.lastThunderAnimState != null) {
                this.lastThunderAnimState.stop();
                this.lastThunderAnimState = null;
            }
        }
    }
}
