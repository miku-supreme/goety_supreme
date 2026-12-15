package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.config.WitherServantConfig;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PlayerRideable;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HorseArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.UUID;
import cn.blockforge.generated.goetysupreme.ai.FellSpearAttackGoal;
import cn.blockforge.generated.goetysupreme.entity.AbstractGreenSmith;
import cn.blockforge.generated.goetysupreme.item.FellSpearItem;
import cn.blockforge.generated.goetysupreme.entity.HorseServantArmorLayer;
import cn.blockforge.generated.goetysupreme.model.HorseServantModel;
import cn.blockforge.generated.goetysupreme.compat.JerotesItems;
import cn.blockforge.generated.goetysupreme.util.MountReachBonus;
import cn.blockforge.generated.goetysupreme.util.RingServantGear;
import cn.blockforge.generated.goetysupreme.util.ServantFeedHeal;
import cn.blockforge.generated.goetysupreme.entity.SkeletonHorseServant;
import cn.blockforge.generated.goetysupreme.renderer.SkeletonHorseServantRenderer;
import cn.blockforge.generated.goetysupreme.entity.WitherSkeletonHorseServant;
import cn.blockforge.generated.goetysupreme.mixin.GoetyMountReachMixin;

public class SkeletonHorseServant extends Summoned
        implements PlayerRideable, PlayerRideableJumping {

    /**
     * 照 Goety 的仆从坐骑口径：{@code IServant.isAbleToRide} 的最后一条分支是
     * {@code servant.canBeRidden(rider)}，默认返回 false，所以自家的其它仆从
     * （比如玩家生物仆从）用命令聚晶点它时永远骑不上去。这里放开：同主人 / 玩家都可以骑。
     */
    @Override
    public boolean canBeRidden(net.minecraft.world.entity.LivingEntity rider) {
        if (this.getFirstPassenger() != null) {
            return false;
        }
        if (rider instanceof net.minecraft.world.entity.player.Player) {
            return true;
        }
        return rider instanceof com.Polarice3.Goety.api.entities.IOwned owned
                && owned.getTrueOwner() != null
                && owned.getTrueOwner() == this.getTrueOwner();
    }

    @Override
    public int getSummonLimit(net.minecraft.world.entity.LivingEntity owner) {
        return cn.blockforge.generated.goetysupreme.util.ServantLimits.limitFor(this.getType());
    }

    @Override
    public java.util.function.Predicate<net.minecraft.world.entity.Entity> summonPredicate() {
        return e -> e.getType() == cn.blockforge.generated.goetysupreme.util.ModEntityTypes.SKELETON_HORSE_SERVANT.get()
                || e.getType() == cn.blockforge.generated.goetysupreme.util.ModEntityTypes.WITHER_SKELETON_HORSE_SERVANT.get();
    }

    private static final EntityDataAccessor<ItemStack> DATA_HORSE_ARMOR =
            SynchedEntityData.defineId(SkeletonHorseServant.class, EntityDataSerializers.ITEM_STACK);

    private static final EntityDataAccessor<Boolean> DATA_NETHERITE_ARMOR =
            SynchedEntityData.defineId(SkeletonHorseServant.class, EntityDataSerializers.BOOLEAN);

    public static final double NETHERITE_HORSE_ARMOR_PROTECTION = 15.0D;

    public static final double NETHERITE_HORSE_ARMOR_TOUGHNESS = 6.0D;

    private static final UUID ARMOR_MODIFIER_ID = UUID.fromString("8a2e3b41-6c1d-4f57-9b0a-2f7d5e6c1a33");

    private static final UUID TOUGHNESS_MODIFIER_ID = UUID.fromString("c9f1d7a4-3e52-4b08-9d6c-5a8f2e1b7c40");

    private static final UUID KNOCKBACK_MODIFIER_ID = UUID.fromString("5b7c9d1e-2a34-4f68-8c0b-1d9e3f5a7b62");

    private static final float BONE_HEAL = 2.0F;

    public SkeletonHorseServant(EntityType<? extends SkeletonHorseServant> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 5;
        this.setMaxUpStep(1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, WitherServantConfig.SKELETON_HORSE_MAX_HEALTH.get())
            .add(Attributes.MOVEMENT_SPEED, WitherServantConfig.SKELETON_HORSE_MOVEMENT_SPEED.get())
            .add(Attributes.ATTACK_DAMAGE, WitherServantConfig.SKELETON_HORSE_ATTACK_DAMAGE.get())
            .add(Attributes.FOLLOW_RANGE, WitherServantConfig.SKELETON_HORSE_FOLLOW_RANGE.get())
            // 原版马的跳跃强度属性；基础值只是占位，finalizeSpawn 里照 AbstractHorse 的
            // generateJumpStrength 公式（0.4 + 3×rand×0.2）随机覆盖。
            .add(Attributes.JUMP_STRENGTH, 0.7D);
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    public ItemStack getHorseArmor() {
        return this.entityData.get(DATA_HORSE_ARMOR);
    }

    public void setHorseArmor(ItemStack stack) {
        this.entityData.set(DATA_HORSE_ARMOR, stack);
        if (!this.level().isClientSide) {
            this.updateHorseArmorModifier();
        }
    }

    private void clearHorseArmor() {
        this.entityData.set(DATA_HORSE_ARMOR, ItemStack.EMPTY);
    }

    public boolean hasNetheriteArmor() {
        return this.entityData.get(DATA_NETHERITE_ARMOR);
    }

    public void setNetheriteArmor(boolean value) {
        this.entityData.set(DATA_NETHERITE_ARMOR, value);
        if (!this.level().isClientSide) {
            this.updateHorseArmorModifier();
        }
    }

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_HORSE_ARMOR, ItemStack.EMPTY);
        this.entityData.define(DATA_NETHERITE_ARMOR, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        ItemStack armor = this.getHorseArmor();
        if (!armor.isEmpty()) {
            tag.put("HorseArmor", armor.save(new CompoundTag()));
        }
        if (this.hasNetheriteArmor()) {
            tag.putBoolean("NetheriteHorseArmor", true);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HorseArmor", 10)) {
            this.setHorseArmor(ItemStack.of(tag.getCompound("HorseArmor")));
        }
        if (tag.getBoolean("NetheriteHorseArmor")) {
            this.setNetheriteArmor(true);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof HorseArmorItem) {
            if (this.hasNetheriteArmor()) {
                return super.mobInteract(player, hand);
            }
            if (!this.level().isClientSide) {
                ItemStack old = this.getHorseArmor();
                this.setHorseArmor(stack.copyWithCount(1));
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                if (!old.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(old);
                }
                this.playSound(SoundEvents.HORSE_ARMOR, 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (stack.is(Items.BONE) && player == this.getTrueOwner() && this.isAlive()
                && ServantFeedHeal.feed(this, player, stack, BONE_HEAL)) {
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (stack.isEmpty() && player.isSecondaryUseActive()) {
            if (!this.getHorseArmor().isEmpty()) {
                if (!this.level().isClientSide) {
                    ItemStack old = this.getHorseArmor();
                    this.clearHorseArmor();
                    this.updateHorseArmorModifier();
                    player.getInventory().placeItemBackInInventory(old);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
        }
        if (stack.isEmpty() && !player.isSecondaryUseActive()
                && this.getFirstPassenger() == null && this.getTrueOwner() == player) {
            if (!this.level().isClientSide && player.startRiding(this)) {
                return InteractionResult.CONSUME;
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    /**
     * 原版 Mob.getControllingPassenger()（1.20.1 Mob.java:321-325）只认 Mob 乘客；
     * 原版 AbstractHorse.getControllingPassenger()（1049-1059）先认 Mob、再认坐鞍的 Player。
     * 我们的马玩家和仆从都要能骑，所以两边都认：
     *   Player -> LivingEntity.aiStep 走 travelRidden（getRiddenInput / getRiddenSpeed）；
     *   Mob    -> Mob.updateControlFlags 关掉本体的 MOVE/JUMP/LOOK，移动交给下面的 travel。
     */
    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        if (this.isNoAi()) {
            return null;
        }
        Entity first = this.getFirstPassenger();
        if (first instanceof Player player) {
            return player;
        }
        return first instanceof Mob mob ? mob : null;
    }


    @Override
    public void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (!this.level().isClientSide) {
            MountReachBonus.applyToRider(passenger, MountReachBonus.bonusFor(this));
        }
    }

    @Override
    public void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.level().isClientSide) {
            MountReachBonus.applyToRider(passenger, 0.0D);
        }
    }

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
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    // ===================== 玩家骑乘：长按空格蓄力跳（照原版 AbstractHorse）=====================

    /** 蓄力系数 0.4~1.0，由 onPlayerJump 按 power/90 算（照原版字节码）。 */
    private float playerJumpPendingScale;

    private boolean jumping;

    // ===== 照抄 AbstractHorse 的站立（抬前腿）状态 =====
    // 站立不用 shared flag：Entity 的 DATA_SHARED_FLAGS_ID 是 byte，0~7 位已被
    // 着火/潜行/疾跑/游泳/隐身/发光/滑翔占满，写进去会被 updateGlowing 等每 tick 重算清掉，
    // 导致 standAnim 只涨 1 tick。改用本类字段，两端各自维护（客户端 onPlayerJump 本地也会调）。
    private boolean standing;
    private int standCounter;
    private boolean allowStandSliding;
    private float standAnim;
    private float standAnimO;

    public boolean isStanding() {
        return this.standing;
    }

    public void setStanding(boolean value) {
        this.standing = value;
    }

    protected boolean canPerformRearing() {
        return true;
    }

    public void standIfPossible() {
        // 原版有 isEffectiveAi() 限制；这里去掉，让客户端本地也能抬腿（否则只有服务端在涨）。
        if (this.canPerformRearing()) {
            this.standCounter = 1;
            this.setStanding(true);
        }
    }

    public float getStandAnim(float partialTick) {
        return Mth.lerp(partialTick, this.standAnimO, this.standAnim);
    }

    /** 照抄 AbstractHorse 的 standAnim 每 tick 增减。 */
    private void tickStandAnim() {
        if (this.standCounter > 0 && ++this.standCounter > 20) {
            this.standCounter = 0;
            this.setStanding(false);
        }
        this.standAnimO = this.standAnim;
        if (this.isStanding()) {
            this.standAnim += (1.0F - this.standAnim) * 0.4F + 0.05F;
            if (this.standAnim > 1.0F) {
                this.standAnim = 1.0F;
            }
        } else {
            this.standAnim += (0.8F * this.standAnim * this.standAnim * this.standAnim - this.standAnim) * 0.6F - 0.05F;
            if (this.standAnim < 0.0F) {
                this.standAnim = 0.0F;
            }
        }
    }

    /** 给模型用：0=落足，>0=蓄力/滞空姿态比例（蓄力走 playerJumpPendingScale，滞空直接 1）。 */
    public float getJumpPoseProgress() {
        return this.jumping ? 1.0F : this.playerJumpPendingScale;
    }

    /** 照抄 AbstractHorse#isSaddled（原版读鞍标志）。我们的马不需要鞍，等价于永远有鞍。 */
    public boolean isSaddled() {
        return true;
    }

    /** 照抄 AbstractHorse#onPlayerJump。 */
    @Override
    public void onPlayerJump(int power) {
        if (this.isSaddled()) {
            if (power < 0) {
                power = 0;
            } else {
                this.allowStandSliding = true;
                this.standIfPossible();
            }
            if (power >= 90) {
                this.playerJumpPendingScale = 1.0F;
            } else {
                this.playerJumpPendingScale = 0.4F + 0.4F * power / 90.0F;
            }
        }
    }

    /** 照抄 AbstractHorse#canJump。 */
    @Override
    public boolean canJump() {
        return this.isSaddled();
    }

    /** 照抄 AbstractHorse#handleStartJump（standIfPossible 是马的站立视觉，本类没有该动画，略去）。 */
    @Override
    public void handleStartJump(int power) {
        this.allowStandSliding = true;
        this.standIfPossible();
        this.playJumpSound();
    }

    /** 照抄 AbstractHorse#handleStopJump（空）。 */
    @Override
    public void handleStopJump() {
    }

    protected void playJumpSound() {
        this.playSound(SoundEvents.HORSE_JUMP, 0.4F, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        this.tickStandAnim();
        // 照抄 AbstractHorse#tick：两端都执行。客户端 onPlayerJump 是本地直接调用的
        // （LocalPlayer.aiStep 里 invokeinterface onPlayerJump + sendRidingJump），
        // 如果这里加了 isClientSide 判断，客户端就只记蓄力、永远不跳。
        if (this.isAlive() && this.onGround()) {
            this.jumping = false;
            if (this.playerJumpPendingScale > 0.0F && !this.jumping) {
                this.executeRidersJump(this.playerJumpPendingScale);
            }
            this.playerJumpPendingScale = 0.0F;
        }
    }

    /** 照原版 AbstractHorse#executeRidersJump：y 速度 = 跳跃强度 × 蓄力 × 方块跳跃系数 + 跳跃提升。 */
    private void executeRidersJump(float scale) {
        double jump = this.getAttributeValue(Attributes.JUMP_STRENGTH) * (double) scale
                * (double) this.getBlockJumpFactor();
        jump += this.getJumpBoostPower();
        Vec3 movement = this.getDeltaMovement();
        this.setDeltaMovement(movement.x, jump, movement.z);
        this.jumping = true;
    }

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(
            net.minecraft.world.level.ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty,
            net.minecraft.world.entity.MobSpawnType spawnType,
            net.minecraft.world.entity.SpawnGroupData spawnData, CompoundTag tag) {
        net.minecraft.world.entity.SpawnGroupData result =
                super.finalizeSpawn(level, difficulty, spawnType, spawnData, tag);
        // 照原版 AbstractHorse#generateJumpStrength：0.4 + rand*0.2 + rand*0.2 + rand*0.2。
        AttributeInstance jump = this.getAttribute(Attributes.JUMP_STRENGTH);
        if (jump != null) {
            jump.setBaseValue(0.4D + this.random.nextDouble() * 0.2D
                    + this.random.nextDouble() * 0.2D + this.random.nextDouble() * 0.2D);
        }
        return result;
    }

    @Override
    public void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        this.setYRot(player.getYRot());
        this.yRotO = this.getYRot();
        this.yHeadRot = this.getYRot();
        this.yBodyRot = this.getYRot();
    }

    private void updateHorseArmorModifier() {
        AttributeInstance armor = this.getAttribute(Attributes.ARMOR);
        AttributeInstance toughness = this.getAttribute(Attributes.ARMOR_TOUGHNESS);
        AttributeInstance knockback = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (armor == null) {
            return;
        }
        armor.removeModifier(ARMOR_MODIFIER_ID);
        if (toughness != null) {
            toughness.removeModifier(TOUGHNESS_MODIFIER_ID);
        }
        if (knockback != null) {
            knockback.removeModifier(KNOCKBACK_MODIFIER_ID);
        }
        boolean netherite = this.hasNetheriteArmor();
        if (netherite) {
            armor.addTransientModifier(new AttributeModifier(ARMOR_MODIFIER_ID, "Netherite horse armor bonus",
                    NETHERITE_HORSE_ARMOR_PROTECTION, AttributeModifier.Operation.ADDITION));
            if (toughness != null) {
                toughness.addTransientModifier(new AttributeModifier(TOUGHNESS_MODIFIER_ID,
                        "Netherite horse armor toughness", NETHERITE_HORSE_ARMOR_TOUGHNESS,
                        AttributeModifier.Operation.ADDITION));
            }
        } else {
            ItemStack stack = this.getHorseArmor();
            if (stack.getItem() instanceof HorseArmorItem armorItem && armorItem.getProtection() > 0) {
                armor.addTransientModifier(new AttributeModifier(ARMOR_MODIFIER_ID, "Horse armor bonus",
                        armorItem.getProtection(), AttributeModifier.Operation.ADDITION));
            }
        }
        double knockbackResistance = netherite ? this.netheriteHorseArmorKnockbackResistance() : 0.0D;
        if (knockback != null && knockbackResistance > 0.0D) {
            knockback.addTransientModifier(new AttributeModifier(KNOCKBACK_MODIFIER_ID,
                    "Netherite horse armor knockback resistance", knockbackResistance,
                    AttributeModifier.Operation.ADDITION));
        }
    }

    public double netheriteHorseArmorKnockbackResistance() {
        return 0.0D;
    }

    @Override
    public void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        ItemStack armor = this.getHorseArmor();
        if (!armor.isEmpty()) {
            // 戒指给的马铠（带 RING_GEAR_TAG）不死亡掉落，和护甲/武器的「戒指装备不掉」口径一致。
            if (!RingServantGear.isRingGear(armor)) {
                this.spawnAtLocation(armor);
            }
            this.clearHorseArmor();
        }
    }

    @Override
    public SoundEvent getAmbientSound() {
        return this.isInWater() ? SoundEvents.SKELETON_HORSE_AMBIENT_WATER
                : SoundEvents.SKELETON_HORSE_AMBIENT;
    }

    @Override
    public SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SKELETON_HORSE_HURT;
    }

    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_HORSE_DEATH;
    }

    @Override
    public void playStepSound(BlockPos pos, BlockState state) {
        SoundType soundType = state.getSoundType(this.level(), pos, this);
        this.playSound(SoundEvents.HORSE_STEP, soundType.getVolume() * 0.15F, soundType.getPitch());
    }
}
