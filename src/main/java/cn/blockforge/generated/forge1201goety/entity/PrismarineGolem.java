package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.config.GolemServantConfig;
import cn.blockforge.generated.goetysupreme.entity.goal.PrismarineGolemAttackGoal;
import cn.blockforge.generated.goetysupreme.entity.goal.PrismarineGolemRoarGoal;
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
    /** 脱战多久后重新发现敌人才允许咆哮（用户口径：10 秒）。 */
    public static final int ROAR_OUT_OF_COMBAT_TICKS = 200;
    /** 战斗态纹理切换：有目标就切。 */
    private static final int COMBAT_FLAG = 4;

    private int attackVariant = ATTACK_VARIANT_SWEEP;
    private boolean attackImpactDone;
    private int roarCooldown;
    private int outOfCombatTicks;
    private boolean roaredThisCombat;

    /** 渲染/动画使用的状态。 */
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState stompAnimationState = new AnimationState();
    public final AnimationState roarAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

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
        // 和监狱傀儡一样：先摘掉基类的近战 goal，换成本工程自己的（动画命中帧驱动 AOE），
        // 否则会出现「加了 MeleeAttackGoal 就没动作」的老问题。
        this.goalSelector.removeAllGoals(
                goal -> goal instanceof net.minecraft.world.entity.ai.goal.MeleeAttackGoal);
        this.goalSelector.addGoal(1, new PrismarineGolemAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(2, new PrismarineGolemRoarGoal(this));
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

    /** 和海晶石士兵同款的元素减伤（闪电 / 魔法各减 50%）。 */
    private static final float ELEMENT_DAMAGE_RESISTANCE = 0.5F;

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_DROWNING)
                || source.is(net.minecraft.tags.DamageTypeTags.IS_FALL)) {
            return false;
        }
        if (this.level().isClientSide()) {
            return super.hurt(source, amount);
        }
        float adjusted;
        if (PrismarineSoldier.isLightningDamage(source)) {
            adjusted = amount * (1.0F - ELEMENT_DAMAGE_RESISTANCE);
        } else if (cn.blockforge.generated.goetysupreme.util.MagicDamage.isMagic(source)) {
            adjusted = amount * (1.0F - ELEMENT_DAMAGE_RESISTANCE);
        } else {
            adjusted = amount;
        }
        return super.hurt(source, adjusted);
    }

    // ---- 战斗态：有目标就切有眉毛纹理（必须走 synched data，客户端 getTarget 不可靠） ----

    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DATA_COMBAT =
            net.minecraft.network.syncher.SynchedEntityData.defineId(
                    PrismarineGolem.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_COMBAT, false);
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
        if (!this.level().isClientSide() && !player.isSecondaryUseActive()
                && this.getPassengers().size() < 2 && !player.isPassenger()) {
            player.startRiding(this);
            return net.minecraft.world.InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        return super.mobInteract(player, hand);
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
            com.Polarice3.Goety.utils.ServerParticleUtil.windShockwaveParticle(server, color,
                    (float) radius, 0.0F, 12, new Vec3(hitX, hitY + 0.05D, hitZ));
            // 红石巨兽那种圆球扩散（SphereExplodeParticleOption），颜色换成海晶石青绿。
            server.sendParticles(new com.Polarice3.Goety.client.particles.SphereExplodeParticleOption(
                            0.42F, 0.73F, 0.68F, (float) radius, 1),
                    hitX, hitY + 0.05D, hitZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            // 践踏：溅起脚下方块（照 CoalGolem:1196-1208 的 tearGround 写法）。
            if (stomp) {
                net.minecraft.world.level.block.state.BlockState state =
                        server.getBlockState(net.minecraft.core.BlockPos.containing(hitX, hitY - 0.2D, hitZ));
                if (state.isAir()) {
                    state = server.getBlockState(
                            net.minecraft.core.BlockPos.containing(hitX, hitY - 1.2D, hitZ));
                }
                if (!state.isAir()) {
                    for (int i = 0; i < 24; i++) {
                        server.sendParticles(new net.minecraft.core.particles.BlockParticleOption(
                                        net.minecraft.core.particles.ParticleTypes.BLOCK, state),
                                hitX + (this.random.nextDouble() - 0.5D) * radius * 2.0D,
                                hitY + 0.1D,
                                hitZ + (this.random.nextDouble() - 0.5D) * radius * 2.0D,
                                1, 0.0D, 0.25D, 0.0D, 0.15D);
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
        if (this.level().isClientSide()) {
            return;
        }
        this.roaredThisCombat = true;
        // 咆哮时原地不动（用户 2026-12-08）：停导航、清水平动量。
        this.getNavigation().stop();
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(0.0D, motion.y, 0.0D);
        // 咆哮动画必须广播到客户端，否则客户端根本不知道要播（用户 2026-12-08 实测「没动作」）。
        this.roarAnimationState.start(this.tickCount);
        this.level().broadcastEntityEvent(this, (byte) ROAR_EVENT);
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
        }
        // 16 格内海晶石士兵：迅捷 II + 壁垒 I
        var allyBox = this.getBoundingBox().inflate(ROAR_ALLY_RADIUS);
        for (PrismarineSoldier ally : this.level().getEntitiesOfClass(PrismarineSoldier.class, allyBox, e -> true)) {
            ally.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 360, 1), this);
            ally.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    com.Polarice3.Goety.common.effects.GoetyEffects.SHIELDED.get(), 360, 0), this);
        }
        // 自身：10 秒暴怒 II + 重振 II
        this.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                com.Polarice3.Goety.common.effects.GoetyEffects.RAMPAGE.get(), 200, 1), this);
        this.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                com.Polarice3.Goety.common.effects.GoetyEffects.RALLYING.get(), 200, 1), this);
        // 嘴部声纹：复用强化红石巨兽的 RoarWaveParticle
        PrismarineGolemRoarGoal.spawnRoarWave(this);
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

    @Override
    public void aiStep() {
        super.aiStep();
        this.tickPrismarineAttack();
        // 攻击/践踏动画播完必须 stop()：AnimationState 播完后不会自动结束，
        // animate() 会一直把最后一帧（腿外八）应用下去（用户 2026-12-08 实测）。
        if (!this.isAttackAnimating()) {
            if (this.attackAnimationState.isStarted()) {
                this.attackAnimationState.stop();
            }
            if (this.stompAnimationState.isStarted()) {
                this.stompAnimationState.stop();
            }
        }
        if (!this.level().isClientSide()) {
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
        super.tick();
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
        }
    }
}
