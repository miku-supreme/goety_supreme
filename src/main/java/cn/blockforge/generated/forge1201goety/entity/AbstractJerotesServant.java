package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.ai.ServantHurtByTargetGoal;
import com.Polarice3.Goety.common.entities.ai.SummonTargetGoal;
import com.Polarice3.Goety.common.entities.ai.servant.ServantFollowOwnerGoal;
import com.Polarice3.Goety.common.entities.ai.servant.ServantPatrolGoal;
import com.Polarice3.Goety.utils.ModDamageSource;
import cn.blockforge.generated.goetysupreme.util.UnholyHellfireSupport;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;
import cn.blockforge.generated.goetysupreme.config.JerotesVillageServantConfig;
import cn.blockforge.generated.goetysupreme.ai.CommandPositionGoal;
import cn.blockforge.generated.goetysupreme.ai.FellSpearAttackGoal;
import cn.blockforge.generated.goetysupreme.ai.FollowOwnerGoal;
import cn.blockforge.generated.goetysupreme.ai.JerotesRangedWeaponGoal;
import cn.blockforge.generated.goetysupreme.ai.SerponOpenDoorServantGoal;
import cn.blockforge.generated.goetysupreme.ai.ServantOwnerTargetGoal;
import cn.blockforge.generated.goetysupreme.ai.ServantWanderGoal;
import cn.blockforge.generated.goetysupreme.entity.AbstractBulgeServant;
import cn.blockforge.generated.goetysupreme.entity.AbstractGolemServant;
import cn.blockforge.generated.goetysupreme.entity.AbstractJerotesServant;
import cn.blockforge.generated.goetysupreme.entity.AbstractSedimentServant;
import cn.blockforge.generated.goetysupreme.entity.DroughtWildfireServant;
import cn.blockforge.generated.goetysupreme.item.FellSpearItem;
import cn.blockforge.generated.goetysupreme.util.GoetyStaffGuard;
import cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat;
import cn.blockforge.generated.goetysupreme.compat.JvillageSpearGoals;
import cn.blockforge.generated.goetysupreme.util.RingServantGear;
import cn.blockforge.generated.goetysupreme.util.ServantFaction;
import cn.blockforge.generated.goetysupreme.util.ServantLimits;
import cn.blockforge.generated.goetysupreme.util.ServantMoveModes;
import cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper;
import cn.blockforge.generated.goetysupreme.entity.SnowGolemServant;

public abstract class AbstractJerotesServant extends Summoned implements IServant, OwnableEntity,
        cn.blockforge.generated.goetysupreme.data.SerponRelations.SummonTrust, MeleePathPolicy {

    @Override public boolean supremeHoldMelee() {
        return isCasting() || (isStaying() && !(getControllingPassenger() instanceof Player));
    }

    public static final int JEROTES_SERVANT_LIFESPAN_TICKS = 60 * 20;

    private static final int WANDERING_FLAG = 1;
    private static final int STAYING_FLAG = 2;
    private static final int NATURAL_FLAG = 4;
    // 只同步召唤来源，当前主人由 Goety 自己的同步 UUID 决定，换主人时不残留旧授权。
    private static final int TRUST_SUMMONER = 8;
    @Override public boolean trustsSummoner(UUID playerId) {
        return playerId != null && getFlag(TRUST_SUMMONER) && playerId.equals(getOwnerId());
    }

    private static final EntityDataAccessor<Byte> SERVANT_FLAGS =
            SynchedEntityData.defineId(AbstractJerotesServant.class, EntityDataSerializers.BYTE);

    private static final EntityDataAccessor<Integer> DATA_CAST_TICKS =
            SynchedEntityData.defineId(AbstractJerotesServant.class, EntityDataSerializers.INT);

    private static final double LOST_TARGET_DISTANCE = 32.0D;

    private static final int LOST_TARGET_TICKS = 200;

    private boolean hostile;

    private int lostTargetTicks;

    private int summonPotency;

    public AbstractJerotesServant(EntityType<? extends AbstractJerotesServant> entityType, Level level) {
        super(entityType, level);
        setMaxUpStep(1.0F);
        setHostile(false);
    }

    public int getSummonPotency() {
        return summonPotency;
    }

    public void setSummonPotency(int potency) {
        this.summonPotency = Math.max(0, potency);
    }

    @Override
    public int getSummonLimit(LivingEntity owner) {
        return ServantLimits.limitFor(getType());
    }

    /**
     * 骑乘高度。
     *
     * <p>1.20.1 的乘客位置只有一个公式（{@code Entity.positionRider}）：
     * {@code 坐骑.getY() + 坐骑.getPassengersRidingOffset() + 骑手.getMyRidingOffset()}。
     * {@code LivingEntity} 的默认 {@code getMyRidingOffset()} 是 0.0，而 Goety 给每个
     * 人形仆从都覆盖了它——{@code ZombieServant:192-194} 是 {@code -0.45D}，
     * {@code AbstractSkeletonServant:297-299} 是 {@code -0.6D}。我们的 J 村仆从一直没给，
     * 所以骑上去整个高出一截（悬空）。这里照 Goety 僵尸仆从的值补上。
     */
    @Override
    public double getMyRidingOffset() {
        return this.isBaby() ? 0.0D : -0.45D;
    }

    private int spellBurstTicks;

    private LivingEntity spellBurstTarget;

    private java.util.function.Consumer<LivingEntity> spellBurstShot;

    public final void startSpellBurst(int castingTicks, LivingEntity target,
            java.util.function.Consumer<LivingEntity> shot) {
        this.spellBurstTicks = castingTicks;
        this.spellBurstTarget = target;
        this.spellBurstShot = shot;
    }

    public final void tickSpellBurst() {
        if (this.spellBurstTicks <= 0 || this.spellBurstShot == null) {
            return;
        }
        --this.spellBurstTicks;
        if (this.spellBurstTicks <= 0 || this.spellBurstTicks % 5 != 0) {
            return;
        }
        LivingEntity target = this.spellBurstTarget;
        if (target == null || !target.isAlive()) {
            target = getTarget();
        }
        if (target != null && target.isAlive()) {
            this.spellBurstShot.accept(target);
        }
    }

    public static int burstCastingTicks(int spellLevel) {
        return (spellLevel * 3 - 1) * 5 + 4;
    }

    public final void cancelSpellBurst() {
        this.spellBurstTicks = 0;
        this.spellBurstTarget = null;
        this.spellBurstShot = null;
    }

    public static ItemStack jerotesItem(String path) {
        Item item = ForgeRegistries.ITEMS.getValue(
                ResourceLocation.fromNamespaceAndPath("jerotesvillage", path));
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    public static SoundEvent jerotesSound(String path, SoundEvent fallback) {
        SoundEvent event = ForgeRegistries.SOUND_EVENTS.getValue(
                ResourceLocation.fromNamespaceAndPath("jerotesvillage", path));
        return event == null ? fallback : event;
    }

    public static SoundEvent jerotesCoreSound(String path, SoundEvent fallback) {
        SoundEvent event = ForgeRegistries.SOUND_EVENTS.getValue(
                ResourceLocation.fromNamespaceAndPath("jerotes", path));
        return event == null ? fallback : event;
    }

    public static boolean isJerotesEffect(MobEffectInstance instance, String path) {
        if (instance == null) {
            return false;
        }
        ResourceLocation id = ForgeRegistries.MOB_EFFECTS.getKey(instance.getEffect());
        return id != null && "jerotes".equals(id.getNamespace()) && id.getPath().equals(path);
    }

    public static MobEffect jerotesVillageEffect(String path) {
        return ForgeRegistries.MOB_EFFECTS.getValue(
                ResourceLocation.fromNamespaceAndPath("jerotesvillage", path));
    }

    public static MobEffect jerotesCoreEffect(String path) {
        return ForgeRegistries.MOB_EFFECTS.getValue(
                ResourceLocation.fromNamespaceAndPath("jerotes", path));
    }

    public static ParticleOptions jerotesParticle(String path, ParticleOptions fallback) {
        Object type = ForgeRegistries.PARTICLE_TYPES.getValue(
                ResourceLocation.fromNamespaceAndPath("jerotesvillage", path));
        return type instanceof SimpleParticleType simple ? simple : fallback;
    }

    public static ParticleOptions jerotesCoreParticle(String path, ParticleOptions fallback) {
        Object type = ForgeRegistries.PARTICLE_TYPES.getValue(
                ResourceLocation.fromNamespaceAndPath("jerotes", path));
        return type instanceof SimpleParticleType simple ? simple : fallback;
    }

    public void castFeedback(String soundPath, SoundEvent fallbackSound,
            String displayParticlePath, ParticleOptions fallbackParticle) {
        if (!isSilent()) {
            playSound(jerotesSound(soundPath, fallbackSound), 1.0F, 1.0F);
        }
        showSpellDisplay(displayParticlePath, fallbackParticle);
    }

    public void castFeedback(String soundPath, SoundEvent fallbackSound,
            String displayParticlePath, ParticleOptions fallbackParticle, int spellLevel) {
        castFeedback(soundPath, fallbackSound, displayParticlePath, fallbackParticle);
        showSpellLevelDisplay(spellLevel);
    }

    public void showSpellDisplay(String displayParticlePath, ParticleOptions fallbackParticle) {
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(jerotesParticle(displayParticlePath, fallbackParticle),
                    getX(), getBoundingBox().maxY + 0.5D, getZ(), 0, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    public void showSpellLevelDisplay(int spellLevel) {
        if (spellLevel <= 0 || !(level() instanceof ServerLevel serverLevel)) {
            return;
        }
        String path = "spell_level_" + Math.min(spellLevel, 9);
        serverLevel.sendParticles(jerotesCoreParticle(path, ParticleTypes.ENCHANT),
                getX(), getBoundingBox().maxY + 1.0D, getZ(), 0, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    private static final int FIRE_ABSORPTION_SPELL_COOLDOWN_TICKS = 5;

    private static final String FIRE_ABSORPTION_SPELL_TICK = "GoetySupremeFireAbsorptionTick";
    private static final String FIRE_ABSORPTION_SPELL_DAMAGE = "GoetySupremeFireAbsorptionDamage";

    /** 由狱火友军分支调用；只有本身拥有火焰吸收能力的子类覆写。 */
    public boolean absorbFriendlyHellfire(DamageSource source, float amount) {
        return false;
    }

    public void castFireAbsorption(DamageSource source, float amount, float percentage) {
        if (amount <= 0.0F || level().isClientSide() || !isAbsorptionFireDamage(this, source)) {
            return;
        }
        CompoundTag data = getPersistentData();
        long now = level().getGameTime();
        boolean hasLast = data.contains(FIRE_ABSORPTION_SPELL_DAMAGE);
        long lastTick = data.getLong(FIRE_ABSORPTION_SPELL_TICK);
        float lastDamage = data.getFloat(FIRE_ABSORPTION_SPELL_DAMAGE);
        if (hasLast && now - lastTick < FIRE_ABSORPTION_SPELL_COOLDOWN_TICKS
                && amount <= lastDamage) {
            return;
        }
        data.putLong(FIRE_ABSORPTION_SPELL_TICK, now);
        data.putFloat(FIRE_ABSORPTION_SPELL_DAMAGE, amount);
        heal(amount * (percentage / 100.0F));
        if (level() instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 2; ++i) {
                serverLevel.sendParticles(jerotesCoreParticle("flame", ParticleTypes.FLAME),
                        getRandomX(1.0D), getY(), getRandomZ(1.0D), 0, 0.0D, 0.0D, 0.0D, 0.0D);
            }
            if (!isInvisible()) {
                serverLevel.sendParticles(
                        jerotesCoreParticle("fire_absorption_display", ParticleTypes.FLAME),
                        getX(), getBoundingBox().maxY + 0.5D, getZ(), 0, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        if (!isSilent()) {
            playSound(jerotesCoreSound("magic_fire_absorption", SoundEvents.FIRECHARGE_USE), 1.0F, 1.0F);
        }
    }

    public static boolean isAbsorptionFireDamage(LivingEntity target, DamageSource source) {
        return UnholyHellfireSupport.isAbsorptionFireDamage(target, source);
    }

    private static final int COLD_ABSORPTION_SPELL_COOLDOWN_TICKS = 5;

    private static final String COLD_ABSORPTION_SPELL_TICK = "GoetySupremeColdAbsorptionTick";
    private static final String COLD_ABSORPTION_SPELL_DAMAGE = "GoetySupremeColdAbsorptionDamage";

    public void castColdAbsorption(DamageSource source, float amount, float percentage) {
        if (amount <= 0.0F || level().isClientSide() || !source.is(DamageTypeTags.IS_FREEZING)) {
            return;
        }
        CompoundTag data = getPersistentData();
        long now = level().getGameTime();
        boolean hasLast = data.contains(COLD_ABSORPTION_SPELL_DAMAGE);
        long lastTick = data.getLong(COLD_ABSORPTION_SPELL_TICK);
        float lastDamage = data.getFloat(COLD_ABSORPTION_SPELL_DAMAGE);
        if (hasLast && now - lastTick < COLD_ABSORPTION_SPELL_COOLDOWN_TICKS
                && amount <= lastDamage) {
            return;
        }
        data.putLong(COLD_ABSORPTION_SPELL_TICK, now);
        data.putFloat(COLD_ABSORPTION_SPELL_DAMAGE, amount);
        heal(amount * (percentage / 100.0F));
        if (level() instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 2; ++i) {
                serverLevel.sendParticles(jerotesCoreParticle("frost", ParticleTypes.SNOWFLAKE),
                        getRandomX(1.0D), getY(), getRandomZ(1.0D), 0, 0.0D, 0.0D, 0.0D, 0.0D);
            }
            if (!isInvisible()) {
                serverLevel.sendParticles(
                        jerotesCoreParticle("cold_absorption_display", ParticleTypes.SNOWFLAKE),
                        getX(), getBoundingBox().maxY + 0.5D, getZ(), 0, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        if (!isSilent()) {
            playSound(jerotesCoreSound("magic_cold_absorption", SoundEvents.GLASS_BREAK), 2.0F, 1.0F);
        }
    }

    public void equipJerotes(EquipmentSlot slot, String itemPath) {
        ItemStack stack = jerotesItem(itemPath);
        if (!stack.isEmpty()) {
            setItemSlot(slot, stack);
        }
    }

    public static boolean isGiveableWeapon(ItemStack stack) {
        if (stack == null || stack.isEmpty() || GoetyStaffGuard.isGoetyStaff(stack)) {
            return false;
        }
        if (JerotesRangedWeaponGoal.isRangedWeapon(stack)) {
            return true;
        }
        return stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES)
                || stack.getAttributeModifiers(EquipmentSlot.MAINHAND)
                        .containsKey(Attributes.ATTACK_DAMAGE);
    }

    public InteractionResult giveEquipmentFromOwner(Player player, InteractionHand hand, boolean allowRanged) {
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(this))return InteractionResult.CONSUME;
        if (player.isSpectator() || !isAlive()) {
            return null;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty() || !isOwnedThroughServants(player)) {
            return null;
        }
        EquipmentSlot slot = equipmentSlotForGiving(held, allowRanged);
        if (slot == null) {
            return null;
        }
        if (GoetyStaffGuard.blocksHandGift(slot, player.getOffhandItem())) {
            return null;
        }
        if (!level().isClientSide()) {
            ItemStack previous = getItemBySlot(slot).copy();
            float previousDropChance = getEquipmentDropChance(slot);
            setItemSlot(slot, held.copyWithCount(1));
            setGuaranteedDrop(slot);
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            RingServantGear.returnReplaced(player, previous, previousDropChance);
            Equipable equipable = Equipable.get(held);
            playSound(equipable == null ? SoundEvents.ARMOR_EQUIP_GENERIC : equipable.getEquipSound(),
                    1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    private static EquipmentSlot equipmentSlotForGiving(ItemStack held, boolean allowRanged) {
        Equipable equipable = Equipable.get(held);
        if (equipable != null) {
            EquipmentSlot slot = equipable.getEquipmentSlot();
            if (slot != null && slot.getType() == EquipmentSlot.Type.ARMOR) {
                return slot;
            }
        }
        if (!isGiveableWeapon(held)) {
            return null;
        }
        if (!allowRanged && JerotesRangedWeaponGoal.isRangedWeapon(held)) {
            return null;
        }
        return EquipmentSlot.MAINHAND;
    }

    public boolean isOwnedThroughServants(Player player) {
        LivingEntity owner = getTrueOwner();
        for (int depth = 0; owner != null && depth < 16; depth++) {
            if (owner == player) {
                return true;
            }
            owner = owner instanceof AbstractJerotesServant servant ? servant.getTrueOwner()
                    : owner instanceof OwnableEntity ownable ? ownable.getOwner() : null;
        }
        return false;
    }

    public static boolean isJerotesEntity(Entity entity, String path) {
        if (entity == null) {
            return false;
        }
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return id != null && "jerotesvillage".equals(id.getNamespace()) && id.getPath().equals(path);
    }

    public boolean holdsJerotesItem(String path) {
        ItemStack main = getMainHandItem();
        if (main.isEmpty()) {
            return false;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(main.getItem());
        return id != null && "jerotesvillage".equals(id.getNamespace()) && id.getPath().equals(path);
    }

    public boolean holdsJerotesReachWeapon() {
        if (FellSpearItem.isSpear(getMainHandItem())) {
            return true;
        }
        return holdsJerotesItem("ancient_second_rounder_warspear")
                || holdsJerotesItem("ancient_second_rounder_pike")
                || holdsJerotesItem("serpon_spear")
                || holdsJerotesItem("serpon_pike")
                || holdsJerotesItem("serpon_glaive");
    }

    @Override
    public double getMeleeAttackRangeSqr(LivingEntity target) {
        return holdsJerotesReachWeapon() ? 9.0D : super.getMeleeAttackRangeSqr(target);
    }

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SERVANT_FLAGS, (byte) 0);
        entityData.define(DATA_CAST_TICKS, 0);
    }

    public int getCastTicks() {
        return entityData.get(DATA_CAST_TICKS);
    }

    public void setCastTicks(int ticks) {
        entityData.set(DATA_CAST_TICKS, Math.max(0, ticks));
    }

    public boolean isCasting() {
        return getCastTicks() > 0;
    }

    public boolean floats() {
        return true;
    }

    @Override
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(goal ->
                goal instanceof ServantPatrolGoal || goal instanceof ServantFollowOwnerGoal);
        this.targetSelector.removeAllGoals(goal -> true);
        if (opensDoors()) {
            if (getNavigation() instanceof GroundPathNavigation groundNavigation) {
                groundNavigation.setCanOpenDoors(true);
            }
            this.goalSelector.addGoal(0, new OpenDoorGoal(this, true));
            this.goalSelector.addGoal(0, new SerponOpenDoorServantGoal(this, true));
        }
        if (floats()) {
            this.goalSelector.addGoal(0, new FloatGoal(this));
        }
        this.targetSelector.addGoal(1, new ServantOwnerTargetGoal.HurtBy<>(this));
        this.targetSelector.addGoal(2, new ServantOwnerTargetGoal.Hurt<>(this));
        this.targetSelector.addGoal(1, new ServantHurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new SummonTargetGoal(this));
        registerCombatGoals();
        if (this.getNavigation() instanceof FlyingPathNavigation) {
            this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.0D, 10.0F, 2.0F));
        } else {
            this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0D, 10.0F, 2.0F));
        }
        this.goalSelector.addGoal(7, new CommandPositionGoal(this, 1.15D));
        this.goalSelector.addGoal(8, new ServantWanderGoal(this, 1.0D, 0.00001F));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        if (JerotesVillageCompat.isJerotesSpearGoalLoadable()) {
            JvillageSpearGoals.attachIfEligible(this.goalSelector, this);
        }
        if (!FellSpearAttackGoal.isAttached(this.goalSelector)) {
            this.goalSelector.addGoal(0, new FellSpearAttackGoal(this));
        }
    }

    public abstract void registerCombatGoals();

    public boolean opensDoors() {
        return true;
    }

    public abstract String servantTexturePath();

    public abstract JerotesVillageServantConfig.Section configSection();

    @Override
    public void setConfigurableAttributes() {
        configSection().applyTo(this);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType spawnType, SpawnGroupData spawnData, CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, spawnData, tag);
        if (spawnType == MobSpawnType.MOB_SUMMONED) setFlag(TRUST_SUMMONER, true);
        setConfigurableAttributes();
        equipDefaultGear(random);
        setHealth(getMaxHealth());
        return result;
    }

    public abstract void equipDefaultGear(RandomSource random);

    @Override public void setItemSlot(EquipmentSlot slot,ItemStack stack){
        if(!level().isClientSide && getItemBySlot(slot)!=stack)
            cn.blockforge.generated.goetysupreme.util.RitualGear.replaced(this,slot);
        super.setItemSlot(slot,stack);
    }

    @Override protected void dropCustomDeathLoot(net.minecraft.world.damagesource.DamageSource source,int looting,boolean hit){
        cn.blockforge.generated.goetysupreme.util.RitualGear.settle(this,source);
        super.dropCustomDeathLoot(source,looting,hit);
    }

    @Override
    public void convertNewEquipment(Entity original) {
        setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
        setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        equipDefaultGear(getRandom());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        UUID owner = getOwnerId();
        tag.putBoolean("SupremeTrustSummoner",getFlag(TRUST_SUMMONER));
        if (owner != null) {
            tag.putUUID("Owner", owner);
            // J 系列背包在客户端调用 saveWithoutId，读取根级 Trusted，不读取 ForgeData。
            if (trustsSummoner(owner)) {
                var trusted=tag.getList("Trusted",net.minecraft.nbt.Tag.TAG_INT_ARRAY);
                var uuid=NbtUtils.createUUID(owner);
                if (!trusted.contains(uuid)) trusted.add(uuid);
                tag.put("Trusted",trusted);
            }
        }
        tag.putBoolean("wandering", isWandering());
        tag.putBoolean("staying", isStaying());
        tag.putInt("SummonPotency", summonPotency);
        tag.putInt("commandTick", commandTick);
        if (commandPos != null) {
            tag.put("commandPos", NbtUtils.writeBlockPos(commandPos));
        }
        if (boundPos != null) {
            tag.put("boundPos", NbtUtils.writeBlockPos(boundPos));
            tag.putString("boundDim", boundDim);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            setOwnerId(tag.getUUID("Owner"));
        }
        setFlag(TRUST_SUMMONER,tag.getBoolean("SupremeTrustSummoner"));
        setWandering(tag.getBoolean("wandering"));
        setStaying(tag.getBoolean("staying"));
        summonPotency = tag.contains("SummonPotency") ? Math.max(0, tag.getInt("SummonPotency")) : 0;
        commandTick = tag.contains("commandTick") ? tag.getInt("commandTick") : Integer.MAX_VALUE;
        setHealth(Math.min(getHealth(), getMaxHealth()));
        if (tag.contains("commandPos", 10)) {
            commandPos = NbtUtils.readBlockPos(tag.getCompound("commandPos")).immutable();
        }
        if (tag.contains("boundPos", 10)) {
            boundPos = NbtUtils.readBlockPos(tag.getCompound("boundPos")).immutable();
            boundDim = tag.contains("boundDim")
                    ? tag.getString("boundDim") : level().dimension().location().toString();
        }
    }

    @Override
    public UUID getOwnerUUID() {
        return getOwnerId();
    }

    @Override
    public void checkHostility() {
        hostile = false;
    }

    @Override
    public void setHostile(boolean hostile) {
        this.hostile = false;
    }

    @Override
    public boolean isHostile() {
        return hostile;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return target != null && target != this && !isAlliedTo(target) && super.canAttack(target);
    }

    @Override
    public void setTarget(LivingEntity target) {
        super.setTarget(target != null && canAttack(target) ? target : null);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        // 统一走 ServantFaction.isAllyOf，六个类不再各抄一份
        return ServantFaction.isAllyOf(this, entity) || super.isAlliedTo(entity);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            tickTargetWatch();
        }
        if (!level().isClientSide && getCastTicks() > 0) {
            setCastTicks(getCastTicks() - 1);
        }
        updateCommand();
        updateGuardPosition();
        if (supremeHoldMelee() && getNavigation().getPath()!=null) {
            getNavigation().stop();
        }
        ServantTeleportHelper.tick(this);
    }

    private void tickTargetWatch() {
        LivingEntity target = getTarget();
        if (target == null) {
            lostTargetTicks = 0;
            return;
        }
        if (isTargetGone(target)) {
            releaseTarget();
            return;
        }
        if (distanceToSqr(target) > LOST_TARGET_DISTANCE * LOST_TARGET_DISTANCE
                && !getSensing().hasLineOfSight(target)) {
            if (++lostTargetTicks >= LOST_TARGET_TICKS) {
                releaseTarget();
            }
        } else {
            lostTargetTicks = 0;
        }
    }

    public boolean isTargetGone(LivingEntity target) {
        return target == null || target.isRemoved() || !target.isAlive()
                || target.level() != level()
                || (target instanceof Player player
                        && (player.isCreative() || player.isSpectator()));
    }

    public void releaseTarget() {
        lostTargetTicks = 0;
        setTarget(null);
        if (isUsingItem()) {
            UseAnim anim = getUseItem().getUseAnimation();
            boolean rangedInUse = getUseItem().getItem() instanceof BowItem
                    || getUseItem().getItem() instanceof CrossbowItem
                    || anim == UseAnim.BOW || anim == UseAnim.CROSSBOW || anim == UseAnim.SPEAR;
            if (rangedInUse) {
                stopUsingItem();
            }
        }
        getNavigation().stop();
    }

    /**
     * 上游 IServant.commandMode() 默认「isCommanded() 为真时 commandPos 一定非空」，
     * 而本类把 isCommanded 扩成了「commandPos 或 commandPosEntity 非空」。
     * 于是「命令某只仆从骑上另一只实体」时，只要 commandPos 被清空、commandPosEntity 还在，
     * 上游就会把 null 交进 isStableDestination -> getBlockState -> NPE（仆从一骑上马就崩）。
     * 这里先补一次坐标；补不出来就整体收工，保证不把 null 递给上游。
     */
    @Override
    public void commandMode() {
        if (isCommanded() && commandPos == null) {
            if (commandPosEntity != null && commandPosEntity.isAlive()) {
                commandPos = commandPosEntity.blockPosition();
            } else {
                commandPosEntity = null;
                commandTick = 0;
                return;
            }
        }
        // 命令聚晶与敕令聚晶最终都走 IServant 的实体命令状态；在公共入口接管战车目标，
        // 每个被下令的仆从独立校验空位/主人后上车，不动战车座位规则或弩台独占逻辑。
        if (!level().isClientSide && !isPassenger()
                && commandPosEntity instanceof SerponChariotServant chariot
                && chariot.level() == level() && chariot.isAlive() && !chariot.isRemoved()
                && chariot.canBeRidden(this) && isAbleToRide(chariot) && startRiding(chariot)) {
            // 这条分支不再进入上游 commandMode，安全清除实体和方块目标，避免留下旧导航点。
            setCommandPos(null);
            return;
        }
        super.commandMode();
    }

    private void updateCommand() {
        if (!isCommanded() || getTarget() != null) {
            return;
        }
        if (commandTick != Integer.MAX_VALUE && --commandTick <= 0) {
            commandPos = null;
            commandPosEntity = null;
            return;
        }
        if (commandPosEntity != null) {
            commandPos = commandPosEntity.blockPosition();
            if (distanceToSqr(commandPosEntity) <= 4.0D) {
                commandPos = null;
                commandPosEntity = null;
            }
        }
    }

    private void updateGuardPosition() {
        if (!isGuardingArea() || getTarget() == null || boundPos == null) {
            return;
        }
        if (getTarget().distanceToSqr(boundPos.getX() + 0.5D, boundPos.getY(), boundPos.getZ() + 0.5D)
                > (double) IServant.GUARDING_RANGE * IServant.GUARDING_RANGE * 4.0D) {
            releaseTarget();
        }
    }

    @Override
    public void setNatural(boolean natural) {
        setFlag(NATURAL_FLAG, natural);
    }

    @Override
    public boolean isNatural() {
        return getFlag(NATURAL_FLAG);
    }

    @Override
    public boolean isWandering() {
        return getFlag(WANDERING_FLAG);
    }

    @Override
    public void setWandering(boolean value) {
        setFlag(WANDERING_FLAG, value);
    }

    @Override
    public boolean isStaying() {
        return getFlag(STAYING_FLAG) && !isCommanded();
    }

    @Override
    public void setStaying(boolean value) {
        setFlag(STAYING_FLAG, value);
        if (value) {
            getNavigation().stop();
        }
    }

    @Override
    public boolean canUpdateMove() {
        return true;
    }

    @Override
    public void updateMoveMode(Player player) {
        ServantMoveModes.cycle(this, player);
    }

    @Override
    public void setCommandPos(BlockPos pos) {
        setCommandPos(pos, true);
    }

    @Override
    public void setCommandPos(BlockPos pos, boolean removeEntity) {
        if (removeEntity) {
            commandPosEntity = null;
        }
        commandPos = pos == null ? null : pos.immutable();
        commandTick = pos == null ? 0 : (removeEntity ? 200 : Integer.MAX_VALUE);
        setStaying(false);
    }

    @Override
    public BlockPos getCommandPos() {
        return commandPos;
    }

    @Override
    public void setCommandPosEntity(LivingEntity entity) {
        commandPosEntity = entity;
        if (entity != null) {
            commandPos = entity.blockPosition();
            commandTick = Integer.MAX_VALUE;
            // 两种聚晶都通过 IServant 的实体命令入口下达目标。机器仆从没有可走到目标旁的导航，
            // 收到战车目标时在服务端直接登车；战车自己的 canBeRidden 保留空座、主人和弩台限制。
            if (!level().isClientSide && entity instanceof SerponChariotServant chariot
                    && chariot.level() == level() && chariot.isAlive() && !chariot.isRemoved()
                    && !isPassenger() && chariot.canBeRidden(this) && startRiding(chariot)) {
                setCommandPos(null);
                return;
            }
        } else {
            // 只清「目标实体」，不要把命令点一起清空。
            // 崩溃现场（crash-2026-12-12_13.29.18-server）：
            // Goety 的 IServant.commandMode 在同一次调用里先 setCommandPosEntity(null)
            // （骑上载具之后那一步），紧接着继续走到 getBlockState(getCommandPos())
            // （IServant.java:637-638），commandPos 变 null 就直接 NPE。
            // 命令点交给 updateCommand 按 commandTick 归零后清理。
            commandTick = 0;
        }
        setStaying(false);
    }

    @Override
    public LivingEntity getCommandPosEntity() {
        return commandPosEntity;
    }

    @Override
    public int getCommandTick() {
        return commandTick;
    }

    @Override
    public void setCommandTick(int ticks) {
        commandTick = ticks;
    }

    @Override
    public boolean isCommanded() {
        // 与上游 Summoned.isCommanded() 完全一致：只看 commandPos。
        // 以前这里多判了 commandPosEntity，于是「命令骑上某实体」时会出现
        // isCommanded() = true 但 commandPos = null 的组合，
        // 上游 IServant.commandMode 会把 null 交给 getBlockState -> NPE（骑蜘蛛/骑马必崩）。
        return commandPos != null;
    }

    @Override
    public BlockPos getBoundPos() {
        return boundPos;
    }

    @Override
    public void setBoundPos(BlockPos pos) {
        boundPos = pos == null ? null : pos.immutable();
        if (boundPos != null) {
            boundDim = level().dimension().location().toString();
        }
    }

    @Override
    public String getBoundDim() {
        return boundDim;
    }

    @Override
    public void setBoundDim(String dimension) {
        boundDim = dimension == null ? level().dimension().location().toString() : dimension;
    }

    @Override
    public void tryKill(Player player) {
        if (!level().isClientSide) {
            hurt(ModDamageSource.getDamageSource(level(), ModDamageSource.DISMISSED), Float.MAX_VALUE);
        }
    }

    public void m_6472_(DamageSource source, float damage) {
        if (damage <= 0.0F) {
            return;
        }
        float reduced = Math.max(1.0F, damage / 4.0F);
        boolean fire = source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.ARMOR) {
                continue;
            }
            ItemStack stack = getItemBySlot(slot);
            if (fire && stack.getItem().isFireResistant()) {
                continue;
            }
            if (!(stack.getItem() instanceof net.minecraft.world.item.ArmorItem)) {
                continue;
            }
            int amount = (int) Math.min(reduced, Math.max(0, stack.getMaxDamage()));
            if (amount > 0) {
                stack.hurtAndBreak(amount, this, e -> e.broadcastBreakEvent(slot));
            }
        }
    }

    private boolean getFlag(int flag) {
        return (entityData.get(SERVANT_FLAGS) & flag) != 0;
    }

    private void setFlag(int flag, boolean value) {
        byte state = entityData.get(SERVANT_FLAGS);
        entityData.set(SERVANT_FLAGS, value ? (byte) (state | flag) : (byte) (state & ~flag));
    }
}
