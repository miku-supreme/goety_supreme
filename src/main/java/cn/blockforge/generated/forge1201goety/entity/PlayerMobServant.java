package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.entity.BattleTrace;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.api.items.IPersist;
import com.Polarice3.Goety.api.items.ISoulRepair;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.ai.SummonTargetGoal;
import com.Polarice3.Goety.common.entities.projectiles.ScytheSlash;
import com.Polarice3.Goety.common.entities.projectiles.VoidSlash;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.neutral.Wartling;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.ModTiers;
import com.Polarice3.Goety.common.items.equipment.BladeOfEnderItem;
import com.Polarice3.Goety.common.items.equipment.DarkScytheItem;
import com.Polarice3.Goety.common.items.equipment.DeathScytheItem;
import com.Polarice3.Goety.common.items.revive.ReviveServantItem;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.ItemHelper;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.SEHelper;
import com.mojang.datafixers.util.Pair;
import java.util.function.Supplier;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.common.extensions.IForgeItemStack;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.ToolActions;
import cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig;
import cn.blockforge.generated.goetysupreme.ai.CommandPositionGoal;
import cn.blockforge.generated.goetysupreme.ai.FellSpearAttackGoal;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobBowAttackGoal;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobHazards;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobCrossbowAttackGoal;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobEnderPearlGoal;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobFocusFireEscapeGoal;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobMeleeAttackGoal;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobSakuraQiGoal;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobThrowAttackGoal;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobTrappedEscapeGoal;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobWandSpellGoal;
import cn.blockforge.generated.goetysupreme.ai.ServantWanderGoal;
import cn.blockforge.generated.goetysupreme.entity.AbstractJerotesServant;
import cn.blockforge.generated.goetysupreme.item.ArcaneScrollItem;
import cn.blockforge.generated.goetysupreme.util.BallisticAim;
import cn.blockforge.generated.goetysupreme.item.FellSpearItem;
import cn.blockforge.generated.goetysupreme.api.FellSpearPlayerLike;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.GoetyStaffGuard;
import cn.blockforge.generated.goetysupreme.item.GreenAppleItem;
import cn.blockforge.generated.goetysupreme.compat.JerotesItems;
import cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat;
import cn.blockforge.generated.goetysupreme.compat.JvillageSpearGoals;
import cn.blockforge.generated.goetysupreme.compat.JvillageThrownJavelin;
import cn.blockforge.generated.goetysupreme.compat.JvillageThrowShoot;
import cn.blockforge.generated.goetysupreme.util.OwnerBoundLoot;
import cn.blockforge.generated.goetysupreme.spell.PlayerMobFocusSpell;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.util.PlayerMobServantGoals;
import cn.blockforge.generated.goetysupreme.gui.PlayerMobServantInventoryMenu;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobStrafeMoveControl;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting;
import cn.blockforge.generated.goetysupreme.entity.PrismarineSoldier;
import cn.blockforge.generated.goetysupreme.util.RingServantGear;
import cn.blockforge.generated.goetysupreme.compat.SakuraGearCompat;
import cn.blockforge.generated.goetysupreme.event.ServantArrowDespawnEvents;
import cn.blockforge.generated.goetysupreme.event.ServantHandler;
import cn.blockforge.generated.goetysupreme.util.ServantMineAvoidance;
import cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper;
import cn.blockforge.generated.goetysupreme.entity.ServantThrownEnderpearl;
import cn.blockforge.generated.goetysupreme.entity.ServantThrownTrident;
import cn.blockforge.generated.goetysupreme.config.PlayerMobFocusConfig;

public class PlayerMobServant extends Summoned
        implements IServant, RangedAttackMob, CrossbowAttackMob, MenuProvider,
        FellSpearPlayerLike {

    /**
     * 骑乘高度：原版 {@code Player} 覆盖了 {@code getMyRidingOffset() = -0.35D}，
     * 所以玩家骑骷髅马时脚正好落在马背。{@link PlayerMobServant} 不是 {@code Player} 子类，
     * 拿的是 {@code LivingEntity} 的默认值 0.0D，于是整体高 0.35 格——悬空就是这么来的。
     * 这里补回玩家同款偏移。
     */
    @Override
    public double getMyRidingOffset() {
        return -0.45D;
    }

    /**
     * 照 Goety 的僵尸/骷髅仆从（{@code ZombieServant.isAbleToRide}:167-175）的写法：
     * 它们会覆盖 {@link IServant#isAbleToRide(LivingEntity)} 来补本家的坐骑。
     *
     * <p>Goety 默认实现只认 {@code PlayerRideable} / {@code servant_rideable} 标签 +
     * 「坐骑有主人且主人相同」，而我们的骷髅马仆从不是 {@code AbstractHorse}、
     * 战车/弩台也不是原版坐骑，默认实现直接掉到最后 {@code return false}，
     * 于是玩家生物仆从连骷髅马都骑不了。
     *
     * <p>这里把本家的三种坐骑直接认成「可骑」，并要求和 {@code canBeRidden} 一样的空座判定。
     */
    @Override
    public boolean isAbleToRide(net.minecraft.world.entity.LivingEntity target) {
        if (target instanceof SkeletonHorseServant
                || target instanceof WitherSkeletonHorseServant
                || target instanceof SerponChariotServant
                || target instanceof SerponCrossbowTurretServant) {
            return target.getFirstPassenger() == null;
        }
        return super.isAbleToRide(target);
    }

    private static final EntityDataAccessor<Boolean> AIMING_TRIDENT =
            SynchedEntityData.defineId(PlayerMobServant.class, EntityDataSerializers.BOOLEAN);
    public void setTridentRaised(boolean value){entityData.set(AIMING_TRIDENT,value);}
    public boolean tridentRaised(){return entityData.get(AIMING_TRIDENT);}
    private static final EntityDataAccessor<Boolean> CHARGING_CROSSBOW =
            SynchedEntityData.defineId(PlayerMobServant.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> MOB_NAME =
            SynchedEntityData.defineId(PlayerMobServant.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> DATA_SNEAK_CASTING =
            SynchedEntityData.defineId(PlayerMobServant.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Integer> FOOD_LEVEL =
            SynchedEntityData.defineId(PlayerMobServant.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> FOOD_SATURATION =
            SynchedEntityData.defineId(PlayerMobServant.class, EntityDataSerializers.FLOAT);

    private static final EntityDataAccessor<Boolean> CHASE_SPRINTING =
            SynchedEntityData.defineId(PlayerMobServant.class, EntityDataSerializers.BOOLEAN);

    static final EntityDataAccessor<Boolean> ARCANE_SCROLL =
            SynchedEntityData.defineId(PlayerMobServant.class, EntityDataSerializers.BOOLEAN);

    private int summonPotency;

    public static final float POTENCY_RANGED_DAMAGE_BONUS = 1.0F;

    public static final int STORAGE_SIZE = 15;

    public static final int ARCANE_STORAGE_SIZE = 20;

    public static final String NO_DROP_TAG = "GoetySupremeNoDrop";

    private static final String PLAYER_EXTERNAL_EQUIPMENT_MASK_TAG = "PlayerMobExternalEquipmentMask";
    private static final int EXTERNAL_SLOTS = (1 << 6)-1;
    private int playerExternalEquipmentMask;
    private int servantXpPickupDelay;
    private static final EntityDataAccessor<Boolean> XP_MAGNET=SynchedEntityData.defineId(PlayerMobServant.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FACE_COMBAT=SynchedEntityData.defineId(PlayerMobServant.class,EntityDataSerializers.BOOLEAN);
    private int combatIntent=-1;
    private float combatYaw;
    public void faceCombat(Entity target){
        if(level().isClientSide || target==null || isPassenger() || tactics.onCircuit() || tactics.retreating() && !isUsingShield())return;
        var point=PlayerMobMeleeAttackGoal.contact(getEyePosition(),target.getBoundingBox());
        Vec3 dir=point.subtract(getEyePosition());
        if(dir.horizontalDistanceSqr()<1.0E-6)dir=target.getBoundingBox().getCenter().subtract(getEyePosition());
        if(dir.horizontalDistanceSqr()<1.0E-6)return;
        combatIntent=tickCount;combatYaw=(float)Math.toDegrees(Math.atan2(dir.z,dir.x))-90F;
        setYRot(cn.blockforge.generated.goetysupreme.ai.PlayerMobRangedAim.toward(yRotO,combatYaw));
        setYHeadRot(cn.blockforge.generated.goetysupreme.ai.PlayerMobRangedAim.toward(yHeadRotO,combatYaw));
        yBodyRot=cn.blockforge.generated.goetysupreme.ai.PlayerMobRangedAim.toward(yBodyRotO,combatYaw);
    }
    public void alignCombatInput(){
        if(isPassenger() || tactics.onCircuit() || isCastingWand() || skills.active())return;
        if(isUsingShield() && getTarget()!=null && !tactics.guardingShot() && combatIntent!=tickCount
                && (isWithinCrouchRange(getTarget()) || closePursuit(getTarget()))) {
            float moving=getYRot();faceCombat(getTarget());setYRot(moving);
        }
        if(combatIntent!=tickCount)return;
        // 导航计算的是相对移动方向；转身时反变换输入，避免侧移变成贴脸前冲。
        float yaw=cn.blockforge.generated.goetysupreme.ai.PlayerMobRangedAim.toward(yRotO,combatYaw);
        Vec3 local=new Vec3(xxa,0,zza).yRot((yaw-getYRot())*net.minecraft.util.Mth.DEG_TO_RAD);
        setXxa((float)local.x);setZza((float)local.z);setYRot(yaw);
    }
    private boolean returningBody;
    @Override public float tickHeadTurn(float yaw,float speed){
        if(!level().isClientSide){
            boolean facing=!isPassenger() && (combatIntent==tickCount || isCastingWand() || skills.active() || isAggressive() && isUsingItem() && PlayerMobCombatProfile.ranged(getUseItem())
                    || isUsingShieldAnyHand() || swinging && isAggressive()) && !tactics.onCircuit()
                    && (!tactics.retreating() || isUsingShield()) && !(getNavigation() instanceof PlayerMobHazards nav && nav.escapingFire());
            entityData.set(FACE_COMBAT,facing);
        }
        if(!entityData.get(FACE_COMBAT) || isPassenger()){
            float result=super.tickHeadTurn(yaw,speed);
            if(returningBody && !isPassenger()){
                float desired=yBodyRot;
                yBodyRot=cn.blockforge.generated.goetysupreme.ai.PlayerMobRangedAim.toward(yBodyRotO,desired);
                returningBody=Math.abs(net.minecraft.util.Mth.wrapDegrees(desired-yBodyRot))>1.0E-4F;
            }else returningBody=false;
            return result;
        }
        returningBody=true;
        // 服务端与客户端都绕开原版行走时把躯干强制重置到行进方向的分支。
        float wanted=!level().isClientSide && combatIntent==tickCount && !isCastingWand() && !skills.active()?combatYaw:getYHeadRot();
        yBodyRot=cn.blockforge.generated.goetysupreme.ai.PlayerMobRangedAim.toward(yBodyRotO,wanted);
        return speed;
    }
    public boolean attractsExperience(){return level().isClientSide?entityData.get(XP_MAGNET):experience.eligible();}
    public final ServantExperience experience=new ServantExperience(this);
    public final PlayerMobTotems totems = new PlayerMobTotems(this);
    private int borrowedSlot=-1;
    private ItemStack borrowedWand=ItemStack.EMPTY, parkedHand=ItemStack.EMPTY;
    private boolean parkedExternal;
    private float parkedChance;
    boolean eatWeaponExternal;
    boolean eatReturnPending;

    public boolean borrowWand(ItemStack wand) {
        if(borrowedSlot>=0 || isUsingItem() || eatingBite || potions.busy() || isWandCasterSetup())return false;
        int slot=storage.findStorageIndex(s->s==wand);
        if(slot<0 || slot>=getActiveStorageSize() || !GoetyStaffGuard.isGoetyStaff(wand))return false;
        borrowedSlot=slot;
        parkedHand=getMainHandItem();
        parkedChance=getEquipmentDropChance(EquipmentSlot.MAINHAND);
        parkedExternal=wasExternalEquipment(EquipmentSlot.MAINHAND);
        borrowedWand=wand;
        servantStorage.setItem(slot,parkedHand);
        setItemSlot(EquipmentSlot.MAINHAND,wand);
        markEquipDropOnDeath(EquipmentSlot.MAINHAND);
        return true;
    }

    public void returnBorrowedWand() {
        if(borrowedSlot<0)return;
        // 玩家编辑过槽位时，不能用旧快照覆盖新物品。
        if(getMainHandItem()==borrowedWand && servantStorage.getItem(borrowedSlot)==parkedHand) {
            servantStorage.setItem(borrowedSlot,borrowedWand);
            setItemSlot(EquipmentSlot.MAINHAND,parkedHand);
            setDropChance(EquipmentSlot.MAINHAND,hasArcaneScroll()?0:parkedChance);
            if(parkedExternal)markExternalEquipment(EquipmentSlot.MAINHAND);
        }
        borrowedSlot=-1;
        borrowedWand=parkedHand=ItemStack.EMPTY;
    }

    private static int playerExternalEquipmentBit(EquipmentSlot slot) {
        return switch (slot) {
            case MAINHAND -> 1;
            case OFFHAND -> 1 << 1;
            case HEAD -> 1 << 2;
            case CHEST -> 1 << 3;
            case LEGS -> 1 << 4;
            case FEET -> 1 << 5;
        };
    }

    boolean wasExternalEquipment(EquipmentSlot slot) {
        return (this.playerExternalEquipmentMask & playerExternalEquipmentBit(slot)) != 0;
    }

    void markExternalEquipment(EquipmentSlot slot) {
        this.playerExternalEquipmentMask |= playerExternalEquipmentBit(slot);
    }

    private void clearExternalEquipment(EquipmentSlot slot) {
        this.playerExternalEquipmentMask &= ~playerExternalEquipmentBit(slot);
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        super.setItemSlot(slot, stack);
        clearExternalEquipment(slot);
    }

    @Override protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) {
        return new PlayerMobHazards(this, level);
    }

    public PlayerMobServant(EntityType<? extends PlayerMobServant> entityType, Level level) {
        super(entityType, level);
        setHostile(false);
        this.moveControl = new PlayerMobStrafeMoveControl(this);
    }

    public static AttributeSupplier.Builder createServantAttributes() {
        return Mob.createMobAttributes()
                .add(com.Polarice3.Goety.init.ModAttributes.SPELL_POTENCY.get())
                .add(com.Polarice3.Goety.init.ModAttributes.COOLDOWN_DISCOUNT.get())
                .add(Attributes.ATTACK_SPEED)
                .add(Attributes.MAX_HEALTH, PlayerMobServantConfig.MAX_HEALTH.get())
                .add(Attributes.FOLLOW_RANGE, PlayerMobServantConfig.FOLLOW_RANGE.get())
                .add(Attributes.MOVEMENT_SPEED, PlayerMobServantConfig.MOVEMENT_SPEED.get())
                .add(Attributes.ATTACK_DAMAGE, PlayerMobServantConfig.MELEE_DAMAGE.get())
                .add(Attributes.ARMOR, PlayerMobServantConfig.ARMOR.get())
                .add(Attributes.ARMOR_TOUGHNESS, PlayerMobServantConfig.ARMOR_TOUGHNESS.get())
                .add(Attributes.KNOCKBACK_RESISTANCE, PlayerMobServantConfig.KNOCKBACK_RESISTANCE.get())
                .add(ForgeMod.ENTITY_REACH.get(), 3.0D);
    }

    @Override
    public void setConfigurableAttributes() {
        setBaseAttribute(getAttribute(Attributes.MAX_HEALTH), PlayerMobServantConfig.MAX_HEALTH.get());
        setBaseAttribute(getAttribute(Attributes.MOVEMENT_SPEED), PlayerMobServantConfig.MOVEMENT_SPEED.get());
        setBaseAttribute(getAttribute(Attributes.ATTACK_DAMAGE), PlayerMobServantConfig.MELEE_DAMAGE.get());
        setBaseAttribute(getAttribute(Attributes.ARMOR), PlayerMobServantConfig.ARMOR.get());
        setBaseAttribute(getAttribute(Attributes.ARMOR_TOUGHNESS), PlayerMobServantConfig.ARMOR_TOUGHNESS.get());
        setBaseAttribute(getAttribute(Attributes.KNOCKBACK_RESISTANCE),
                PlayerMobServantConfig.KNOCKBACK_RESISTANCE.get());
        setBaseAttribute(getAttribute(Attributes.FOLLOW_RANGE), PlayerMobServantConfig.FOLLOW_RANGE.get());
    }

    @Override
    public boolean canWearArmor() {
        return true;
    }

    @Override
    public void healServant() {
        this.healing.healServant();
    }


    private static void setBaseAttribute(AttributeInstance attribute, double value) {
        if (attribute != null) {
            attribute.setBaseValue(value);
        }
    }

    private final PlayerMobServantHealing healing = new PlayerMobServantHealing(this);
    private final PlayerMobServantEquipment equipment = new PlayerMobServantEquipment(this);
    private final PlayerMobServantFood food = new PlayerMobServantFood(this);
    final PlayerMobServantStorage storage = new PlayerMobServantStorage(this);
    private final PlayerMobWeapons weapons = new PlayerMobWeapons(this);
    final PlayerMobPotions potions = new PlayerMobPotions(this);
    private final PlayerMobEnderPearl enderPearl = new PlayerMobEnderPearl(this);
    private final PlayerMobWandMode wandMode = new PlayerMobWandMode(this);
    private PlayerMobServantThreat threat;

    private PlayerMobServantThreat threat() {
        if (this.threat == null) {
            this.threat = new PlayerMobServantThreat(this);
        }
        return this.threat;
    }

    private int shieldDisableTicks;
    private int shieldBlockCount;

    private boolean fixedCustomName;

    final SimpleContainer servantStorage = new SimpleContainer(ARCANE_STORAGE_SIZE);
    private static final EntityDataAccessor<ItemStack> COMMAND_BANNER = SynchedEntityData.defineId(PlayerMobServant.class,EntityDataSerializers.ITEM_STACK);
    private final SimpleContainer commandBanner = new SimpleContainer(1){
        @Override public int getMaxStackSize(){return 1;}
        @Override public void setChanged(){
            super.setChanged();
            if(!PlayerMobServant.this.level().isClientSide){
                entityData.set(COMMAND_BANNER,getItem(0).copy());
                if(!isEmpty() && PlayerMobServant.this.isAddedToWorld())
                    cn.blockforge.generated.goetysupreme.data.Squads.promote(PlayerMobServant.this);
            }
        }
    };
    public SimpleContainer commandBannerSlot(){return commandBanner;}
    public ItemStack commandBanner(){return entityData.get(COMMAND_BANNER);}
    public void returnCommandBanner(){
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(this))return;
        var banner=commandBanner.removeItem(0,1);
        if(!banner.isEmpty())spawnAtLocation(banner);
    }
    final FoodData servantFood = new FoodData();
    boolean survivalInitialized;
    boolean starterFoodGiven;
    private boolean storageDropped;
    int hungerRegenTick;
    double lastExhaustX;
    double lastExhaustZ;




     public boolean eatingBite;
    ItemStack eatWeaponStash = ItemStack.EMPTY;
    int eatPendingNutrition;
    float eatPendingSaturationMod;
    int eatRestartCooldown;

    int eatWalkRepath;
    @Nullable
    Vec3 eatWalkDest;

    @Nullable
    PlayerMobEatMode pendingPlayerMobEatMode;

     public boolean fleeEatActive;

     public int fleeEatCooldown;

    final java.util.ArrayDeque<Integer> recentHurtTicks = new java.util.ArrayDeque<>();

    private boolean recoveringHealth;
    private boolean healingCast;
    public void setHealingCast(boolean value){healingCast=value;}
    public boolean healingCast(){return healingCast;}
    public boolean recoveryActive(){return recoveringHealth;}
    public boolean canRescueSelf(){return potions.canRescueSelf();}
    int traceDanger=-1;
    public int dangerLevel(){return traceDanger=threat().danger();}
    public boolean canRegenerate(){return hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION)
            || level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_NATURAL_REGENERATION) && servantFood.getFoodLevel()>=18;}

    int focusFireEscapeCooldown;

    int partingShotCooldown;

    public static final int FOCUS_FIRE_LONG_WINDOW_TICKS = 40;

    public static final float PANIC_ESCAPE_HP_FRACTION = 0.25F;

    public static final int FOCUS_FIRE_COOLDOWN_TICKS = 60;

    public static final int PARTING_SHOT_COOLDOWN_TICKS = 40;

    private static final double ATTACKER_SCAN_RADIUS = 16.0D;

    int attackerCacheTick = -1000;
    List<LivingEntity> attackerCache = new ArrayList<>();

    private int shieldToggleWindowTicks;
    private int shieldToggleCount;
    private boolean lastCrouchGuard;

    private int crouchGuardNoMeleeBlocks;

    private int forcedStandTicks;

    private int crossbowSpecialAmmo;

    int enderPearlCooldown;

    public final PlayerMobSkillUse skills=new PlayerMobSkillUse(this);


    private static final int SOUL_REPAIR_INTERVAL_TICKS = 20;

    private static final EquipmentSlot[] SOUL_REPAIR_SLOTS = {
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private int hazardEscapeCooldown;

    private final Map<String, Integer> wandFocusCooldowns = new HashMap<>();
    private int wandSummonCooldown;
    private final Map<String, List<String>> wandBuffEffects = new HashMap<>();
    private final Map<String, Set<String>> wandObservations = new HashMap<>();

    private boolean wandLongWindup;

    private boolean wandPartingShot;

    private LivingEntity escapePartingShotTarget;

    private boolean escapePartingShotInstant;

    boolean meleeWandMode;

    boolean meleeWandStashed;

    boolean weakeningInterlude;
    int weakeningInterludeTicks;

    boolean healInterlude;
    int healInterludeTicks;

    int healWandSwapSlot = -1;

    private static final EntityDataAccessor<Integer> CASTING_HAND =
            SynchedEntityData.defineId(PlayerMobServant.class, EntityDataSerializers.INT);

    static final double ENDER_PEARL_GRAVITY = 0.03D;
    static final double ENDER_PEARL_DRAG = 0.99D;

    static final double ENDER_PEARL_MIN_SPEED = 0.5D;
    static final double ENDER_PEARL_MAX_SPEED = 2.0D;

    static final double ENDER_PEARL_LANDING_RADIUS = 1.8D;

    static final int ENDER_PEARL_RETRY_TICKS = 10;

    public void populateDefaultWeapons(RandomSource random, DifficultyInstance difficulty) {
        this.equipment.populateDefaultWeapons(random, difficulty);
    }

    @Override
    public void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        if (this.equipment.isConfigured()) {
            return;
        }
        this.populateDefaultWeapons(random, difficulty);
    }

    public static void invalidateEquipmentTables() {
        PlayerMobServantEquipment.invalidate();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType spawnType, SpawnGroupData spawnData, CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, spawnData, tag);
        setConfigurableAttributes();
        setHealth(getMaxHealth());
        ensureMobName();
        populateDefaultEquipmentSlots(level.getRandom(), difficulty);
        initServantSurvival();
        setPersistenceRequired();
        setWandering(false);
        setStaying(false);
        return result;
    }

    public String getMobName() {
        return entityData.get(MOB_NAME);
    }

    /**
     * 名字牌 / 客户端显示用的名称：首字母大写。
     *
     * <p>只影响<b>客户端显示</b>：{@link #getMobName()}（真实 ID，同步数据 + 存档键）保持原样，
     * 皮肤解析（按 ID 找 <code>textures/skins/&lt;id 小写&gt;.png</code>）、UUID、存档匹配全部走原 ID，
     * 一个字符都不会变。玩家用命名牌起的自定义名（与 ID 不一致时）照原样显示，不做改动。
     */
    @Override
    public Component getDisplayName() {
        Component custom = this.getCustomName();
        String mobName = this.getMobName();
        if (custom == null || mobName.isEmpty()
                || !custom.getString().trim().equalsIgnoreCase(mobName)) {
            return super.getDisplayName();
        }
        if (this.level() != null && this.level().isClientSide) {
            return Component.literal(capitalizeFirst(mobName));
        }
        return super.getDisplayName();
    }

    private static String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) {
            return text == null ? "" : text;
        }
        char first = text.charAt(0);
        char upper = Character.toUpperCase(first);
        return upper == first ? text : upper + text.substring(1);
    }

    public int getSummonPotency() {
        return summonPotency;
    }

    public void setSummonPotency(int potency) {
        this.summonPotency = Math.max(0, potency);
    }

    public void setMobName(String name) {
        String normalized = name == null ? "" : name.trim();
        if (!PlayerMobServantConfig.isMobName(normalized)) {
            normalized = "";
        }
        fixedCustomName = false;
        entityData.set(MOB_NAME, normalized);
        if (!normalized.isEmpty() && getCustomName() == null) {
            setCustomName(Component.literal(normalized));
        }
    }

    public void setFixedCustomName(Component name) {
        if (name == null || name.getString().trim().isEmpty()) {
            return;
        }
        fixedCustomName = true;
        String plainName = name.getString().trim();
        entityData.set(MOB_NAME, PlayerMobServantConfig.isMobName(plainName) ? plainName : "");
        setCustomName(name);
        setCustomNameVisible(true);
    }

    public boolean isFixedCustomName() {
        return fixedCustomName;
    }

    private void ensureMobName() {
        if (level().isClientSide || fixedCustomName || !getMobName().isEmpty() || getCustomName() != null) {
            return;
        }
        List<String> names = PlayerMobServantConfig.mobNames();
        if (!names.isEmpty()) {
            setMobName(names.get(getRandom().nextInt(names.size())));
        }
    }

    @Override
    public void readServantData(CompoundTag tag) {
        super.readServantData(tag);
        loadWandCastingData(tag);
        if (tag.getBoolean("PlayerMobFixedName")) {
            fixedCustomName = true;
            String fixedMobName = tag.contains("PlayerMobFixedMobName")
                    ? tag.getString("PlayerMobFixedMobName") : "";
            if (PlayerMobServantConfig.isMobName(fixedMobName)) {
                entityData.set(MOB_NAME, fixedMobName);
            } else if (getCustomName() != null
                    && PlayerMobServantConfig.isMobName(getCustomName().getString().trim())) {
                entityData.set(MOB_NAME, getCustomName().getString().trim());
            } else {
                entityData.set(MOB_NAME, "");
            }
            if (getCustomName() != null) {
                setCustomNameVisible(true);
            }
            return;
        }
        if (tag.contains("PlayerMobName")) {
            setMobName(tag.getString("PlayerMobName"));
        } else if (getCustomName() != null) {
            String matched = PlayerMobServantConfig.matchMobName(getCustomName().getString());
            if (matched != null) {
                setMobName(matched);
            }
        }
    }

    @Override
    public void saveServantData(CompoundTag tag) {
        super.saveServantData(tag);
        saveWandCastingData(tag);
        if (fixedCustomName) {
            tag.putBoolean("PlayerMobFixedName", true);
            String fixedMobName = getMobName();
            if (PlayerMobServantConfig.isMobName(fixedMobName)) {
                tag.putString("PlayerMobFixedMobName", fixedMobName);
            }
            return;
        }
        if (!getMobName().isEmpty()) {
            tag.putString("PlayerMobName", getMobName());
        }
    }


    @Override
    public void registerGoals() {
        super.registerGoals();
        goalSelector.removeAllGoals(goal -> goal instanceof MeleeAttackGoal
                || goal instanceof RandomStrollGoal
                || goal instanceof LookAtPlayerGoal);
        targetSelector.removeAllGoals(goal -> goal instanceof NearestAttackableTargetGoal);

        goalSelector.addGoal(0, new PlayerMobTrappedEscapeGoal(this));
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PlayerMobFocusFireEscapeGoal(this));
        goalSelector.addGoal(1, new PlayerMobPotions.Rescue(this));
        goalSelector.addGoal(1, new PlayerMobServantGoals.PlayerMobFleeEatGoal(this));
        goalSelector.addGoal(1, new PlayerMobServantGoals.PlayerMobEatGoal(this));
        goalSelector.addGoal(2,new net.minecraft.world.entity.ai.goal.Goal(){
            {setFlags(java.util.EnumSet.of(Flag.MOVE,Flag.LOOK));}
            @Override public boolean canUse(){return tactics.regrouping() && getTrueOwner()!=null;}
            @Override public void tick(){
                LivingEntity owner=getTrueOwner();if(owner==null)return;
                setCombatChaseSprint(true);
                if(getNavigation().isDone() || tickCount%10==0)getNavigation().moveTo(owner,1.2D);
            }
            @Override public void stop(){getNavigation().stop();setCombatChaseSprint(false);}
        });
        goalSelector.addGoal(2, new cn.blockforge.generated.goetysupreme.ai.PlayerMobKiteGoal(this));
        goalSelector.addGoal(2, new PlayerMobEnderPearlGoal(this));
        goalSelector.addGoal(2, new PlayerMobWandSpellGoal(this));
        goalSelector.addGoal(2, new PlayerMobThrowAttackGoal(this));
        goalSelector.addGoal(2, new PlayerMobSakuraQiGoal(this));
        goalSelector.addGoal(3, new PlayerMobServantGoals.AdaptiveWeaponGoal(this, 1.0D));
        goalSelector.addGoal(3, new PlayerMobServantGoals.PlayerMobTridentAttackGoal(this));
        goalSelector.addGoal(4, new PlayerMobBowAttackGoal(this, 1.0D, 20, 20.0F));
        goalSelector.addGoal(4, new PlayerMobCrossbowAttackGoal(this, 1.0D, 15.0F));
        goalSelector.addGoal(6, new PlayerMobServantGoals.PlayerCommandPositionGoal(this, 1.0D));
        goalSelector.addGoal(7, new PlayerMobServantGoals.PlayerMobPickupGoal(this));
        goalSelector.addGoal(8, new ServantWanderGoal(this, 1.0D, 0.001F));
        goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(10, new RandomLookAroundGoal(this));

        targetSelector.addGoal(3, new SummonTargetGoal(this));
    }

    public boolean canSeekSupplies(){
        return getTarget()==null && !isCommanded() && !isStaying() && !isGuardingArea() && !isPatrolling()
                && !isPassenger() && !isLeashed() && !eatingBite && !potions.busy() && !isCastingWand() && !isUsingItem();
    }

    private final PlayerMobWeaponSwitch weaponSwitch = new PlayerMobWeaponSwitch(this);
    public final PlayerMobTacticalTargeting tactics = new PlayerMobTacticalTargeting(this);
    public final PlayerMobCombatReadiness readiness=new PlayerMobCombatReadiness(this);
    private final ServantTeleportHelper.StayReturn stayReturn = new ServantTeleportHelper.StayReturn();

    @Override
    public void aiStep() {
        if (!level().isClientSide) {
            stayReturn.tick(this);
            if (servantXpPickupDelay > 0) servantXpPickupDelay--;
            experience.tick();
            entityData.set(XP_MAGNET,experience.eligible());
            if(onGround())meleeTiming.landed();
            recoveringHealth=PlayerMobRisk.recovering(recoveringHealth,getHealth(),getMaxHealth()) || threatenedRecovery();
            readiness.sample();
            if(eatingBite && readiness.interruptSnack())cancelEatBite();
            if((readiness.needsEscape() || readiness.contact()!=null && tactics.profile().melee()) && !isCastingWand() && !eatingBite && isUsingItem() && PlayerMobCombatProfile.ranged(getUseItem())
                    && (readiness.contact()!=null || hasCastableHeal() || canRescueSelf() || hasFleeEatFood() || canRegenerate())){
                stopUsingItem();setChargingCrossbow(false);
            }
            tactics.tick();
            if(!skills.active() && !(getNavigation() instanceof PlayerMobHazards nav && nav.escapingFire())){
                if(readiness.contact()!=null)weaponSwitch.defend(readiness.contact());
                else if(readiness.cleaning())weaponSwitch.defend(getTarget());
                else if(readiness.drawFor()!=null)weaponSwitch.prepareSupport(readiness.drawFor());
                else if(!recoveringHealth && !tactics.retreating() && !readiness.movingShot())weaponSwitch.tick();
            }
            if(!cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(this))PlayerMobServantGoals.PlayerMobPickupGoal.passive(this);
            if(isAlive() && level() instanceof ServerLevel server) tickHealingCharm(server);
            ensureMobName();
            if (this.hasArcaneScroll()) {
                this.tickArcaneScroll();
            }
            tickServantSurvival();
            if (tickCount % 40 == 0 && !potions.busy()) {
                tickMeleeWandMode();
                if(getTarget()==null && !isUsingItem() && !isCastingWand())tryUpgradeGearFromStorage();
            }
            if (shieldDisableTicks > 0) {
                shieldDisableTicks--;
            }
            if (enderPearlCooldown > 0) {
                enderPearlCooldown--;
            }
            skills.tick();
            if (hazardEscapeCooldown > 0) {
                hazardEscapeCooldown--;
            }
            if (fleeEatCooldown > 0) {
                fleeEatCooldown--;
            }
            if (focusFireEscapeCooldown > 0) {
                focusFireEscapeCooldown--;
            }
            if (partingShotCooldown > 0) {
                partingShotCooldown--;
            }
            tickWandCastingState();
            if (!skills.active() && !potions.busy() && !eatingBite && !isCastingWand()) wandMode.updateSupport();
            if (!skills.active() && !tactics.profile().support() && !potions.busy() && !(isUsingItem() && getUseItem().is(Items.POTION))) {
                tickHealInterlude();
                tickWeakeningInterlude();
            }
            if (isUsingShield() && !canGuardWithShield(getTarget()) && !isWandInMainHand() && !tactics.guardingShot()) {
                stopShieldGuard();
            }
            if (shieldDisableTicks == 0 && (!isUsingItem() || !isShieldItem(getUseItem()))) {
                shieldBlockCount = 0;
                crouchGuardNoMeleeBlocks = 0;
            }
            tickSakuraGear();
            tickSoulRepair();
            keepEyesOnTargetWhileEating();
        }
        super.aiStep();
        updateCombatCrouch(getTarget());
        if (!level().isClientSide) {
            updateSneakSpeedModifier();
            updateCastFollowRange();
            updateShieldAntiAbuse();
        }
        if (!level().isClientSide) {
            if (getTarget() != null && !isValidCombatTargetForGoal(getTarget())) {
                setTarget(null);
            }
            if(getTarget()==null && !tactics.regrouping() && !tactics.retreating() && !tactics.onCircuit()
                    && !(getNavigation() instanceof PlayerMobHazards nav && nav.escapingFire())){
                setCombatChaseSprint(catchingOwner());
            }
        }
        ServantTeleportHelper.tick(this);
        if(BattleTrace.enabled(this)){
            if(BattleTrace.enabled(this))BattleTrace.note(this,"盾状态",shieldDisableTicks,forcedStandTicks,shieldBlockCount,crouchGuardNoMeleeBlocks,lastGuardContact,guardHoldSince,repositionGuard,shieldToggleCount);
            if(BattleTrace.enabled(this))BattleTrace.note(this,"体力与动作",eatingBite,fleeEatActive,recoveringHealth,meleeTiming.waiting(),getAttributeValue(Attributes.ATTACK_SPEED),getAttributeValue(Attributes.MOVEMENT_SPEED));
            tactics.traceState();BattleTrace.frame(this);
        }
    }

    public Player experienceOwner(){
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(this))return null;
        Player owner=getTrueOwner() instanceof Player p?p:getMasterOwner() instanceof Player p?p:null;
        return isAlive() && !isRemoved() && owner!=null && owner.level()==level() && !owner.isSpectator()
                && !owner.isRemoved() && owner.isAlive()?owner:null;
    }

    public void tryPickupMendingOrb(ExperienceOrb orb) {
        if (level().isClientSide || orb == null || orb.isRemoved() || servantXpPickupDelay > 0
                || !orb.getBoundingBox().intersects(getPickupBounds())) {
            return;
        }
        if(!experience.eligible() || orb.value<=0 || orb.value>Integer.MAX_VALUE-experience.balance())return;
        Player owner=experienceOwner();
        if (owner!=null && net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(
                new net.minecraftforge.event.entity.player.PlayerXpEvent.PickupXp(owner, orb))) {
            return;
        }
        if(orb.isRemoved() || !experience.collect(orb.value))return;
        servantXpPickupDelay=2;
        take(orb,1);
        consumePickedExperienceOrb(orb);
    }

    private AABB getPickupBounds() {
        return getBoundingBox().inflate(1.0D, 0.5D, 1.0D);
    }

    private static void consumePickedExperienceOrb(ExperienceOrb orb) {
        cn.blockforge.generated.goetysupreme.mixin.ExperienceOrbCountAccessor access =
                (cn.blockforge.generated.goetysupreme.mixin.ExperienceOrbCountAccessor) (Object) orb;
        int count = access.goetySupreme$getCount() - 1;
        access.goetySupreme$setCount(count);
        if (count <= 0) orb.discard();
    }

    private void tickHealingCharm(ServerLevel server) {
        // 和 Goety ICharmUser 一样只激活一件，对原栈推进冷却和扣魂，不把护符放到手里。
        for(int i=-2;i<getActiveStorageSize();i++) {
            ItemStack stack=i==-2?getMainHandItem():i==-1?getOffhandItem():servantStorage.getItem(i);
            if(stack.getItem() instanceof com.Polarice3.Goety.common.items.magic.SoulHealer charm) {
                charm.charmTick(stack);
                if(charm.mobShouldUse(server,this,stack)) charm.mobUse(server,this,stack);
                return;
            }
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(this))return InteractionResult.CONSUME;
        ItemStack held = player.getItemInHand(hand);
        if (PlayerMobWandCasting.isNamespace(held, "goetydelight")) {
            return InteractionResult.PASS;
        }
        if (held.isEmpty() && hand == InteractionHand.MAIN_HAND && !player.isSecondaryUseActive()
                && getOwnerId() != null && getOwnerId().equals(player.getUUID())) {
            if (!level().isClientSide) {
                if (player instanceof ServerPlayer serverPlayer) {
                    NetworkHooks.openScreen(serverPlayer, this, buf -> buf.writeInt(getId()));
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if(held.getItem() instanceof com.Polarice3.Goety.common.items.magic.SoulHealer && player.getUUID().equals(getOwnerId())) {
            if(!level().isClientSide) {
                int free=storage.findStorageIndex(ItemStack::isEmpty);
                if(free<0 || free>=getActiveStorageSize())return InteractionResult.FAIL;
                servantStorage.setItem(free,held.copyWithCount(1));
                if(!player.getAbilities().instabuild)held.shrink(1);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        EquipmentSlot slot = equipmentSlotForGift(held);
        if (slot == null || getOwnerId() == null || !getOwnerId().equals(player.getUUID())) {
            return super.mobInteract(player, hand);
        }
        if(!player.isCreative() && boundArmor(slot))return InteractionResult.FAIL;
        if (GoetyStaffGuard.blocksHandGift(slot, player.getOffhandItem())) {
            return super.mobInteract(player, hand);
        }

        if (!level().isClientSide) {
            if(slot.getType()==EquipmentSlot.Type.HAND) {
                if(eatingBite || potions.busy() || isCastingWand())return InteractionResult.FAIL;
                returnBorrowedWand();
            }
            ItemStack previous = getItemBySlot(slot).copy();
            boolean previousExternal = wasExternalEquipment(slot);
            float previousDropChance = getEquipmentDropChance(slot);
            int given = slot.getType() == EquipmentSlot.Type.ARMOR ? 1 : held.getCount();
            ItemStack equipped = held.copyWithCount(given);
            setItemSlot(slot, equipped);

            if (!player.getAbilities().instabuild) {
                held.shrink(given);
            }
            if (!isNoDrop(previous) && !RingServantGear.isRingGear(previous)) {
                if(previousExternal) player.getInventory().placeItemBackInInventory(previous);
                else RingServantGear.returnReplaced(player, previous, previousDropChance);
            }
            markEquipDropOnDeath(slot);

            Equipable equipable = Equipable.get(equipped);
            playSound(equipable == null ? SoundEvents.ITEM_PICKUP : equipable.getEquipSound(), 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    private static EquipmentSlot equipmentSlotForGift(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        if (GoetyStaffGuard.isGoetyStaff(stack)) {
            return null;
        }

        Equipable equipable = Equipable.get(stack);
        if (equipable != null) {
            EquipmentSlot slot = equipable.getEquipmentSlot();
            if (slot.getType() == EquipmentSlot.Type.ARMOR || slot == EquipmentSlot.OFFHAND) {
                return slot;
            }
        }

        Item item = stack.getItem();
        if (item instanceof ProjectileWeaponItem || isTridentLike(stack)
                || stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES)
                || stack.getAttributeModifiers(EquipmentSlot.MAINHAND).containsKey(Attributes.ATTACK_DAMAGE)) {
            return EquipmentSlot.MAINHAND;
        }
        return null;
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity == this || entity == getTrueOwner()) {
            return true;
        }
        if (entity instanceof LivingEntity living && isAllyWith(living)) {
            return true;
        }
        return super.isAlliedTo(entity);
    }

    private LivingEntity spellAim;
    /** 只在同步调用法术期间借用瞄准对象，不写入Mob仇恨和主人指令。 */
    public LivingEntity swapSpellAim(LivingEntity next){LivingEntity old=spellAim;spellAim=next;return old;}
    @Override public LivingEntity getTarget(){return spellAim!=null?spellAim:super.getTarget();}

    @Override
    public void setTarget(LivingEntity target) {
        super.setTarget(target != null && isValidCombatTargetForGoal(target) ? target : null);
    }

    @Override
    public boolean canFireProjectileWeapon(ProjectileWeaponItem weapon) {
        return weapon instanceof BowItem || weapon instanceof CrossbowItem;
    }

    @Override
    public ItemStack getProjectile(ItemStack weapon) {
        if (weapon.getItem() instanceof ProjectileWeaponItem projectileWeapon) {
            boolean crossbow = weapon.getItem() instanceof CrossbowItem;
            ItemStack special = findPreferredAmmo(crossbow);
            if (!special.isEmpty()) {
                crossbowSpecialAmmo = special.is(Items.TIPPED_ARROW) ? AMMO_TIPPED : AMMO_FIREWORK;
                return special;
            }
            crossbowSpecialAmmo = AMMO_PLAIN;
            ItemStack held = ProjectileWeaponItem.getHeldProjectile(this,
                    projectileWeapon.getSupportedHeldProjectiles());
            return net.minecraftforge.common.ForgeHooks.getProjectile(this, weapon,
                    held.isEmpty() ? new ItemStack(Items.ARROW) : held);
        }
        return net.minecraftforge.common.ForgeHooks.getProjectile(this, weapon, ItemStack.EMPTY);
    }

    private static final int AMMO_PLAIN = 0;

    private static final int AMMO_TIPPED = 1;

    private static final int AMMO_FIREWORK = 2;

    private ItemStack findPreferredAmmo(boolean allowFirework) {
        ItemStack off = getOffhandItem();
        if (off.is(Items.TIPPED_ARROW)) {
            return off;
        }
        for (int i = 0; i < getActiveStorageSize(); i++) {
            ItemStack stack = servantStorage.getItem(i);
            if (stack.is(Items.TIPPED_ARROW)) {
                return stack;
            }
        }
        if (allowFirework) {
            if (off.is(Items.FIREWORK_ROCKET)) {
                return off;
            }
            for (int i = 0; i < getActiveStorageSize(); i++) {
                ItemStack stack = servantStorage.getItem(i);
                if (stack.is(Items.FIREWORK_ROCKET)) {
                    return stack;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private void consumeSpecialAmmo(boolean tipped, boolean firework) {
        if (level().isClientSide) {
            return;
        }
        Predicate<ItemStack> match = tipped ? stack -> stack.is(Items.TIPPED_ARROW)
                : stack -> stack.is(Items.FIREWORK_ROCKET);
        if (!tipped && !firework) {
            return;
        }
        ItemStack off = getOffhandItem();
        if (match.test(off)) {
            off.shrink(1);
            return;
        }
        for (int i = 0; i < getActiveStorageSize(); i++) {
            ItemStack stack = servantStorage.getItem(i);
            if (match.test(stack)) {
                stack.shrink(1);
                return;
            }
        }
    }

    @Override
    public org.joml.Vector3f getProjectileShotVector(LivingEntity shooter, Vec3 ignored, float angle) {
        LivingEntity target = getTarget();
        Vec3 origin = getEyePosition();
        Vec3 aim = target != null && target.isAlive()
                ? target.getBoundingBox().getCenter()
                : origin.add(getViewVector(1.0F));
        Vec3 direction = aim.subtract(origin).normalize();
        org.joml.Vector3f shot = new org.joml.Vector3f((float) direction.x, (float) direction.y,
                (float) direction.z);
        shot.rotateY(angle * ((float) Math.PI / 180.0F));
        return shot;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        ItemStack weapon = getMainHandItem();
        if (weapon.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(weapon)) {
            performCrossbowAttack(this, 1.6F);
            crossbowSpecialAmmo = AMMO_PLAIN;
        } else if (weapon.getItem() instanceof BowItem) {
            ItemStack arrowStack = getProjectile(weapon);
            if (arrowStack.isEmpty()) {
                arrowStack = new ItemStack(net.minecraft.world.item.Items.ARROW);
            }
            AbstractArrow arrow = ProjectileUtil.getMobArrow(this, arrowStack, distanceFactor);
            markServantArrow(arrow);
            BallisticAim.Solution aim = BallisticAim.solveArrow(arrow.position(), target,
                    BallisticAim.ARROW_MIN_SPEED, ARROW_MAX_SPEED);
            Vec3 shot = aim.velocity();
            applyConfiguredArrowDamage(arrow, shot.length());
            arrow.shoot(shot.x, shot.y, shot.z, (float) shot.length(), 0.0F);
            playSound(SoundEvents.ARROW_SHOOT, 1.0F,
                    1.0F / (getRandom().nextFloat() * 0.4F + 0.8F));
            level().addFreshEntity(arrow);
            consumeBowAmmo(arrowStack);
            servantFood.addExhaustion(0.1F);
        }
    }

    private void consumeBowAmmo(ItemStack arrowStack) {
        if (level().isClientSide) {
            return;
        }
        if (arrowStack.is(Items.TIPPED_ARROW) || arrowStack.is(Items.FIREWORK_ROCKET)) {
            arrowStack.shrink(1);
        }
    }

    @Override
    public void setChargingCrossbow(boolean charging) {
        entityData.set(CHARGING_CROSSBOW, charging);
    }

    public boolean isChargingCrossbow() {
        return entityData.get(CHARGING_CROSSBOW);
    }

    @Override
    public boolean goetySupreme$useSpearAsPlayer() {
        return true;
    }

    @Override
    public void onCrossbowAttackPerformed() {
        noActionTime = 0;
    }

    @Override
    public void shootCrossbowProjectile(LivingEntity target, ItemStack crossbow, Projectile projectile,
            float projectileAngle) {
        markServantArrow(projectile);
        if (projectile instanceof net.minecraft.world.entity.projectile.FireworkRocketEntity) {
            Vec3 aim = target.getBoundingBox().getCenter().subtract(projectile.position());
            if (aim.lengthSqr() > 1.0E-6D) {
                aim = aim.normalize().scale(1.6D);
            }
            projectile.shoot(aim.x, aim.y, aim.z, (float) aim.length(), 0.0F);
        } else {
            BallisticAim.Solution aim = BallisticAim.solveArrow(projectile.position(), target,
                    BallisticAim.ARROW_MIN_SPEED, ARROW_MAX_SPEED);
            Vec3 shot = aim.velocity();
            if (projectileAngle != 0.0F) {
                shot = shot.yRot((float) Math.toRadians(projectileAngle));
            }
            applyConfiguredArrowDamage(projectile, shot.length());
            projectile.shoot(shot.x, shot.y, shot.z, (float) shot.length(), 0.0F);
        }
        if (crossbowSpecialAmmo == AMMO_TIPPED) {
            consumeSpecialAmmo(true, false);
        } else if (crossbowSpecialAmmo == AMMO_FIREWORK) {
            consumeSpecialAmmo(false, true);
        }
        servantFood.addExhaustion(0.1F);
    }

    static final double ARROW_MAX_SPEED = 3.0D;

    static final double ARROW_REFERENCE_SPEED = 1.6D;

    static final double TRIDENT_MAX_SPEED = 2.5D;

    private static void markServantArrow(Projectile projectile) {
        if (projectile instanceof AbstractArrow arrow) {
            arrow.getPersistentData().putBoolean(ServantArrowDespawnEvents.SERVANT_ARROW_TAG, true);
        }
    }

    private void applyConfiguredArrowDamage(Projectile projectile, double launchSpeed) {
        if (projectile instanceof AbstractArrow arrow) {
            double configured = PlayerMobServantConfig.BOW_DAMAGE.get()
                    + summonPotency * POTENCY_RANGED_DAMAGE_BONUS;
            double scale = launchSpeed > 1.0E-4D ? ARROW_REFERENCE_SPEED / launchSpeed : 1.0D;
            arrow.setBaseDamage(configured * scale + PlayerMobRangedWeaponEvaluator.power(getMainHandItem()));
        }
    }

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CHARGING_CROSSBOW, false);
        entityData.define(AIMING_TRIDENT,false);
        entityData.define(COMMAND_BANNER,ItemStack.EMPTY);
        entityData.define(MOB_NAME, "");
        entityData.define(FOOD_LEVEL, 20);
        entityData.define(FOOD_SATURATION, 4.0F);
        entityData.define(CHASE_SPRINTING, false);
        entityData.define(CASTING_HAND, -1);
        entityData.define(ARCANE_SCROLL, false);
        entityData.define(DATA_SNEAK_CASTING, false);
        entityData.define(XP_MAGNET,false);
        entityData.define(FACE_COMBAT,false);
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    private void hurtUsedShieldLikePlayer(float damage) {
        ItemStack shield = getUseItem();
        if (level().isClientSide || damage < 3.0F || shield.isEmpty()) {
            return;
        }
        InteractionHand hand = getUsedItemHand();
        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND
                ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        shield.hurtAndBreak(1 + Mth.floor(damage), this,
                entity -> entity.broadcastBreakEvent(hand));
        if (shield.isEmpty()) {
            setItemSlot(slot, ItemStack.EMPTY);
            stopUsingItem();
            stopShieldGuard();
            playSound(SoundEvents.SHIELD_BREAK, 0.8F,
                    0.8F + level().random.nextFloat() * 0.4F);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        return strike(target,target);
    }
    public boolean strikeReachablePart(LivingEntity target){
        Entity hit=PlayerMobMeleeAttackGoal.nearest(this,target);
        return PlayerMobMeleeAttackGoal.gapDistanceSqr(getBoundingBox(),hit.getBoundingBox())<=meleeAttackReachSqr()
                && PlayerMobMeleeAttackGoal.visible(this,target) && strike(target,hit);
    }
    private boolean strike(Entity target,Entity hit){
        if (!isValidCombatTargetForGoal(target) || skills.active()) {
            return false;
        }
        if(!isCastingWand() && !tactics.guardingShot())faceCombat(hit);
        // 普通主手攻击不重置副手已经积累的格挡时间。跳劈在实际挥击入口单独放盾。
        if(!isUsingShield() || !isShieldConfiguration() || JerotesItems.isTwoHanded(getMainHandItem()))stopShieldGuard();
        if (isUsingTridentAim()) {
            stopUsingItem();
        }
        boolean critical = !level().isClientSide && isPlayerCriticalHit(target);
        if (critical) {
            applyCritModifiers();
        }
        if(target instanceof LivingEntity living)skills.onStrike(living);
        int shieldBefore=getTicksUsingItem();
        boolean attacked = super.doHurtTarget(hit);
        if(BattleTrace.enabled(this))BattleTrace.event(this,"挥击盾龄",shieldBefore,getTicksUsingItem(),isBlocking(),critical);
        if(BattleTrace.enabled(this)){
            BattleTrace.hit(this,hit,attacked);
            BattleTrace.event(this,"暴击结算",hit.getId(),critical,attacked,fallDistance,isSprinting());
        }
        if (critical) {
            removeCritModifiers();
        }
        if(target instanceof LivingEntity foe && guardApproach(foe))startShieldGuard(target);
        if (attacked) {
            if(target==getTarget())lastGuardContact=tickCount;
            crouchGuardNoMeleeBlocks = 0;
            servantFood.addExhaustion(0.1F);
            if (target instanceof LivingEntity livingTarget) {
                ItemStack weapon = getMainHandItem();
                if (SakuraGearCompat.isHeavyWeapon(weapon) || skills.useHitHook(weapon)) {
                    weapon.getItem().hurtEnemy(weapon, livingTarget, this);
                }
            }
            if (critical) {
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_CRIT,
                        getSoundSource(), 1.0F, 1.0F);
                if (level() instanceof ServerLevel serverLevel) {
                    AABB box = target.getBoundingBox();
                    Vec3 center = box.getCenter();
                    serverLevel.sendParticles(ParticleTypes.CRIT, center.x, center.y, center.z,
                            8, box.getXsize() * 0.5D, box.getYsize() * 0.5D, box.getZsize() * 0.5D, 0.1D);
                }
                return true;
            }
            performSweepAttack(target);
        }
        return attacked;
    }

    private static final java.util.UUID CRIT_DAMAGE_MODIFIER_ID =
            java.util.UUID.nameUUIDFromBytes("goety_supreme:jump_crit_damage".getBytes(java.nio.charset.StandardCharsets.UTF_8));
    private static final java.util.UUID CRIT_KNOCKBACK_MODIFIER_ID =
            java.util.UUID.nameUUIDFromBytes("goety_supreme:jump_crit_knockback".getBytes(java.nio.charset.StandardCharsets.UTF_8));

    private static final java.util.UUID SNEAK_SPEED_MODIFIER_ID =
            java.util.UUID.nameUUIDFromBytes("goety_supreme:sneak_speed".getBytes(java.nio.charset.StandardCharsets.UTF_8));

    private static final double CAST_FOLLOW_RANGE = 48.0D;
    private static final java.util.UUID CAST_FOLLOW_RANGE_MODIFIER_ID =
            java.util.UUID.nameUUIDFromBytes("goety_supreme:cast_follow_range".getBytes(java.nio.charset.StandardCharsets.UTF_8));

    private boolean isPlayerCriticalHit(Entity target) {
        return fallDistance > 0.0F && !onGround() && !onClimbable() && !isInWater()
                && !hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS) && !isPassenger()
                && target instanceof LivingEntity && !isSprinting();
    }

    private void applyCritModifiers() {
        AttributeInstance damage = getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            damage.addTransientModifier(new AttributeModifier(CRIT_DAMAGE_MODIFIER_ID,
                    "jump_crit_damage", 0.5D, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
        AttributeInstance knockback = getAttribute(Attributes.ATTACK_KNOCKBACK);
        if (knockback != null) {
            knockback.addTransientModifier(new AttributeModifier(CRIT_KNOCKBACK_MODIFIER_ID,
                    "jump_crit_knockback", 2.0D, AttributeModifier.Operation.ADDITION));
        }
    }

    private void removeCritModifiers() {
        AttributeInstance damage = getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            damage.removeModifier(CRIT_DAMAGE_MODIFIER_ID);
        }
        AttributeInstance knockback = getAttribute(Attributes.ATTACK_KNOCKBACK);
        if (knockback != null) {
            knockback.removeModifier(CRIT_KNOCKBACK_MODIFIER_ID);
        }
    }

    public final cn.blockforge.generated.goetysupreme.ai.MeleeTiming meleeTiming=new cn.blockforge.generated.goetysupreme.ai.MeleeTiming();

    public boolean shouldAttemptJumpAttack(LivingEntity target) {
        return shouldAttemptJumpAttack(target,getMainHandItem());
    }

    boolean shouldAttemptJumpAttack(LivingEntity target,ItemStack weapon) {
        if (level().isClientSide || target == null || !target.isAlive()) {
            return false;
        }
        if (!onGround() || isPassenger() || isInWater() || onClimbable()) {
            return false;
        }
        return jumpWeapon(target,weapon);
    }
    private boolean jumpWeapon(LivingEntity target,ItemStack weapon){
        if (eatingBite || isUsingTridentAim()) {
            return false;
        }
        if(hasEffect(MobEffects.BLINDNESS) || isInLava() || isCastingWand())return false;
        if(PlayerMobMeleeAttackGoal.nearestBox(this,target).minY-getBoundingBox().maxY>1.5D)return false;
        if (weapon.isEmpty())return true;
        if (!isMeleeWeapon(weapon) && !isTridentLike(weapon)) {
            return false;
        }
        if (JerotesItems.isSpear(weapon) || JerotesItems.isPike(weapon)
                || FellSpearItem.isSpear(weapon)) {
            return false;
        }
        return !canSweepWith(weapon) || !hasRivalNearby(target);
    }
    public boolean airborneStrike(LivingEntity target){
        return !onGround() && !isPassenger() && !onClimbable() && !isInWater() && !isNoGravity()
                && !tactics.retreating() && !tactics.onCircuit() && jumpWeapon(target,getMainHandItem());
    }

    private void tickSakuraGear() {
        if ((tickCount & 1) != 0 || !SakuraGearCompat.isLoaded()) {
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || !isValidCombatTargetForGoal(target)) {
            return;
        }
        ItemStack weapon = getMainHandItem();
        if (SakuraGearCompat.isHeavyWeapon(weapon)) {
            SakuraGearCompat.tryEmpowerHeavy(this, weapon);
        }
    }

    boolean tryWeaponSlash(LivingEntity target,Vec3 look) {
        if(level().isClientSide)return false;
        ItemStack weapon = getMainHandItem();
        if (weapon.isEmpty()) {
            return false;
        }
        if (weapon.getItem() instanceof IPersist persist && persist.isBroken(weapon)) {
            return false;
        }
        if(weapon.getItem() instanceof cn.blockforge.generated.goetysupreme.item.HellfireSaberItem)
            return cn.blockforge.generated.goetysupreme.item.HellfireSaberItem.servantSlash(this,target);
        if (weapon.getItem() instanceof DeathScytheItem) {
            ScytheSlash slash = new ScytheSlash(weapon, level(),
                    getX() + look.x / 2.0D, getEyeY() - 0.2D, getZ() + look.z / 2.0D,
                    look.x, look.y, look.z);
            slash.setOwner(this);
            slash.setDamage(DarkScytheItem.getInitialDamage());
            slash.setTotalLife(300);
            if(!level().addFreshEntity(slash))return false;
            level().playSound(null,getX(),getY(),getZ(),SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.NEUTRAL,2F,.4F/(getRandom().nextFloat()*.4F+.8F));
            return true;
        } else if (weapon.getItem() instanceof BladeOfEnderItem) {
            float velocityBonus = 0.0F;
            float radiusBonus = 0.0F;
            if (weapon.isEnchanted()) {
                velocityBonus += EnchantmentHelper.getItemEnchantmentLevel(
                        ModEnchantments.VELOCITY.get(), weapon) / 3.0F;
                radiusBonus += EnchantmentHelper.getItemEnchantmentLevel(
                        ModEnchantments.RADIUS.get(), weapon) / 4.0F;
            }
            VoidSlash slash = new VoidSlash(weapon, level(), this);
            slash.moveTo(getX() + look.x / 2.0D, getEyeY() - 0.2D, getZ() + look.z / 2.0D);
            slash.setDamage(ItemConfig.BladeOfEnderDamage.get().floatValue());
            slash.setMaxLifeSpan(MathHelper.secondsToTicks(0.5F));
            slash.setRadius(slash.getRadius() + radiusBonus);
            slash.setMaxRadius(slash.getMaxRadius() + radiusBonus);
            slash.slash(look, 0.5D + velocityBonus);
            slash.setVoidLevel(1);
            if(!level().addFreshEntity(slash))return false;
            level().playSound(null,getX(),getY(),getZ(),com.Polarice3.Goety.init.ModSounds.OBSIDIAN_CLAYMORE_SWING.get(),SoundSource.PLAYERS,2F,getVoicePitch());
            return true;
        }
        return false;
    }

    private void tickSoulRepair() {
        if (level().isClientSide) {
            return;
        }
        LivingEntity owner = getTrueOwner();
        if (owner == null) {
            owner = getMasterOwner();
        }
        if (!(owner instanceof Player player) || player.isSpectator()) {
            return;
        }
        if (player.tickCount % SOUL_REPAIR_INTERVAL_TICKS != 0) {
            return;
        }
        for (EquipmentSlot slot : SOUL_REPAIR_SLOTS) {
            repairSoulItem(getItemBySlot(slot), player);
        }
        for (int i = 0; i < getActiveStorageSize(); i++) {
            repairSoulItem(servantStorage.getItem(i), player);
        }
    }

    private static void repairSoulItem(ItemStack stack, Player owner) {
        if (stack.isEmpty()) {
            return;
        }
        Item item = stack.getItem();
        if (item instanceof IPersist persist && persist.isBroken(stack)) {
            return;
        }
        if (item instanceof ISoulRepair soulRepair) {
            soulRepair.repairTick(stack, owner, false);
        } else if (item instanceof TieredItem tiered && tiered.getTier() == ModTiers.DARK) {
            ItemHelper.repairTick(stack, owner, false);
        }
    }

    static boolean canSweepWith(ItemStack weapon) {
        return !weapon.isEmpty()
                && ((IForgeItemStack) (Object) weapon).canPerformAction(ToolActions.SWORD_SWEEP);
    }

    private boolean hasRivalNearby(LivingEntity target) {
        AABB box = target.getBoundingBox().inflate(3.0D, 2.0D, 3.0D);
        for (LivingEntity entity : level().getEntitiesOfClass(LivingEntity.class, box,
                this::isValidCombatTargetForGoal)) {
            if (entity != target && entity.distanceToSqr(target) < 36.0D) {
                return true;
            }
        }
        return false;
    }

    public double meleeAttackReachSqr() {
        double reach = meleeReach();
        return reach * reach;
    }

    private double meleeReach() {
        double reach = Math.max(0.5D, PlayerMobServantConfig.MELEE_ATTACK_RANGE.get());
        AttributeInstance reachAttribute = getAttribute(ForgeMod.ENTITY_REACH.get());
        if (reachAttribute != null) {
            reach += Math.max(0.0D, reachAttribute.getValue() - 3.0D);
        }
        return reach;
    }

    public void jumpForCrit() {
        if(BattleTrace.enabled(this))BattleTrace.event(this,"跳劈起跳",getDeltaMovement().toString());
        meleeTiming.takeOff();
        servantFood.addExhaustion(.05F);
        setCombatChaseSprint(false);
        Vec3 motion = getDeltaMovement();
        setDeltaMovement(motion.x, cn.blockforge.generated.goetysupreme.ai.MeleeTiming.JUMP, motion.z);
        hasImpulse = true;
    }

    // Goety 跟随目标用 10 格启动、2 格停止；只为实际朝主人行进的跟随路径保留疾跑。
    public boolean catchingOwner(){
        if(getTarget()!=null || isStaying() || isPatrolling() || isGuardingArea() || isCommanded() || isWandering()
                || isPassenger() || isLeashed() || isUsingItem() || isCastingWand() || eatingBite || isNoAi())return false;
        LivingEntity owner=getTrueOwner();
        if(owner==null || !owner.isAlive() || owner.level()!=level() || distanceToSqr(owner)<(isSprinting()?4:100))return false;
        var path=getNavigation().getPath();
        if(path==null || path.isDone())return isSprinting() && !onGround();
        return owner.distanceToSqr(Vec3.atBottomCenterOf(path.getTarget()))<distanceToSqr(owner);
    }
    public float stridePower(){return getJumpPower();}
    public double estimatedLandingLoss(float distance){
        int raw=calculateFallDamage(distance,1.0F);
        return raw<=0?0:PlayerMobArmor.estimate(this,damageSources().fall(),raw);
    }
    private boolean sprintAirInput;
    @Override protected float getFlyingSpeed(){
        return sprintAirInput?PlayerMobStrafeMoveControl.SPRINT_AIR:super.getFlyingSpeed();
    }
    @Override public void travel(Vec3 input){
        Vec3 actual=!level().isClientSide && moveControl instanceof PlayerMobStrafeMoveControl control?control.airInput(input):input;
        sprintAirInput=actual!=input;
        try{
            if(BattleTrace.enabled(this) && !onGround())BattleTrace.note(this,"空中输入",sprintAirInput,input.x,input.z,actual.x,actual.z,getFlyingSpeed());
            super.travel(actual);
        }finally{sprintAirInput=false;}
    }
    public float strideFriction(){
        var ground=getBlockPosBelowThatAffectsMyMovement();
        return level().getBlockState(ground).getFriction(level(),ground,this);
    }
    @Override public void jumpFromGround(){
        if(!level().isClientSide && moveControl instanceof PlayerMobStrafeMoveControl controller && controller.vetoVanillaJump())return;
        Vec3 before=getDeltaMovement();boolean sprint=isSprinting();super.jumpFromGround();if(BattleTrace.enabled(this))BattleTrace.jump(this,sprint,before);
        if(!level().isClientSide && moveControl instanceof PlayerMobStrafeMoveControl control)control.launched();
        if(!level().isClientSide)servantFood.addExhaustion(isSprinting()?.2F:.05F);
    }
    public boolean canRunJump(){return servantFood.getFoodLevel()>6 && !eatingBite && (!isUsingItem() || isUsingShield() && !isCrouchGuarding() && !tactics.guardingShot())
            && !isCastingWand() && !isShiftKeyDown() && !isPassenger() && !isStaying() && !meleeTiming.waiting();}

    private int sprintWriteTick=-1;
    public void setCombatChaseSprint(boolean wantSprint) {
        if (level().isClientSide) {
            return;
        }
        boolean active = wantSprint && !isPassenger() && !eatingBite && servantFood.getFoodLevel()>6
                && !isCrouchGuarding() && !isDaggerSneaking();
        if (isSprinting() != active) {
        if(BattleTrace.enabled(this)){
            BattleTrace.event(this,"疾跑变化",wantSprint,active,BattleTrace.caller());
            if(sprintWriteTick==tickCount)BattleTrace.note(this,"同刻疾跑反向请求",active,BattleTrace.caller());
            sprintWriteTick=tickCount;
        }
            setSprinting(active);
        }
        if (entityData.get(CHASE_SPRINTING) != active) {
            entityData.set(CHASE_SPRINTING, active);
        }
    }

    public boolean isSpearChasing() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        ItemStack main = this.getMainHandItem();
        if (!JerotesItems.isSpear(main) && !JerotesItems.isPike(main)
                && !FellSpearItem.isSpear(main)) {
            return false;
        }
        return PlayerMobMeleeAttackGoal.gapDistanceSqr(this,target) > this.meleeAttackReachSqr();
    }

    @Override
    public boolean canSpawnSprintParticle() {
        if (level().isClientSide) {
            return entityData.get(CHASE_SPRINTING) && !isInWater() && !isSpectator()
                    && !isCrouching() && !isInLava() && isAlive() && !isInFluidType();
        }
        return super.canSpawnSprintParticle();
    }

    private void performSweepAttack(Entity target) {
        if (level().isClientSide || !onGround()) {
            return;
        }
        ItemStack weapon = getItemInHand(InteractionHand.MAIN_HAND);
        if (!canSweepWith(weapon)) {
            return;
        }
        float sweepDamage = 1.0F + EnchantmentHelper.getSweepingDamageRatio(this);
        AttributeInstance reachAttribute = getAttribute(ForgeMod.ENTITY_REACH.get());
        double reachSqr = Mth.square(reachAttribute == null ? 3.0D : reachAttribute.getValue());
        AABB box = target.getBoundingBox().inflate(1.0D, 0.25D, 1.0D);
        double deltaX = target.getX() - getX();
        double deltaZ = target.getZ() - getZ();
        double dirX;
        double dirZ;
        if (deltaX * deltaX + deltaZ * deltaZ > 1.0E-6D) {
            double length = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
            dirX = deltaX / length;
            dirZ = deltaZ / length;
        } else {
            dirX = -Mth.sin(getYRot() * Mth.DEG_TO_RAD);
            dirZ = Mth.cos(getYRot() * Mth.DEG_TO_RAD);
        }
        for (LivingEntity entity : level().getEntitiesOfClass(LivingEntity.class, box)) {
            if (entity == this || entity == target || isAlliedTo(entity)) {
                continue;
            }
            if (entity instanceof ArmorStand armorStand && armorStand.isMarker()) {
                continue;
            }
            if (distanceToSqr(entity) >= reachSqr) {
                continue;
            }
            entity.knockback(0.4D, -dirX, -dirZ);
            entity.hurt(damageSources().mobAttack(this), sweepDamage);
        }
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_SWEEP,
                getSoundSource(), 1.0F, 1.0F);
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, getX() + dirX, getY(0.5D),
                    getZ() + dirZ, 0, dirX, 0.0D, dirZ, 0.0D);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean shieldUp = !level().isClientSide && amount > 0.0F && isUsingShieldAnyHand();
        boolean blocking = shieldUp && isDamageSourceBlocked(source);
        if(BattleTrace.enabled(this))BattleTrace.block(this,blocking);if(BattleTrace.enabled(this))BattleTrace.event(this,"受击判定",source.getMsgId(),BattleTrace.id(source.getEntity()),amount,shieldUp,blocking,getTicksUsingItem(),isCrouchGuarding(),source.is(DamageTypeTags.BYPASSES_SHIELD),String.valueOf(source.getSourcePosition()),getLookAngle().toString());
        if (blocking){potions.blocked();lastGuardContact=tickCount;
            if(source.getDirectEntity() instanceof LivingEntity attacker){lastMeleeBlock=tickCount;blockedFoe=attacker.getId();}
        }
        if (blocking && canDisableShield(source)) {
            disableShieldFor(PlayerMobServantConfig.SHIELD_BREAK_DISABLE_TICKS.get());
            float before = getHealth();
            boolean broke = super.hurt(source, amount);
            if (broke && before > getHealth())rememberHit(source);
            if (broke && before > getHealth()) PlayerMobHazards.remember(this, source, HAZARD_ESCAPE_COOLDOWN_TICKS);
            if (broke && source.getEntity() != null) {
                recordHurt(before - getHealth());
            }
            return broke;
        }
        // 保留直接穿盾攻击的破盾规则。无实体跳伤、药水及间接魔法只扣血，不刷新禁盾。
        if(BattleTrace.enabled(this))BattleTrace.note(this,"穿盾来源",source.getMsgId(),BattleTrace.id(source.getDirectEntity()),source.is(DamageTypeTags.BYPASSES_SHIELD));
        if(shieldUp && !blocking && source.is(DamageTypeTags.BYPASSES_SHIELD)
                && source.getDirectEntity()!=null && source.getDirectEntity()!=this
                && !source.is(net.minecraft.world.damagesource.DamageTypes.WITHER)
                && !source.is(net.minecraft.world.damagesource.DamageTypes.MAGIC)
                && !source.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC)
                && !(source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.ThrownPotion)
                && !(source.getDirectEntity() instanceof net.minecraft.world.entity.AreaEffectCloud)){
            disableShieldFor(PlayerMobServantConfig.SHIELD_BREAK_DISABLE_TICKS.get());
        }
        float before = getHealth();
        boolean hurt = super.hurt(source, amount);
        if (hurt && before > getHealth())rememberHit(source);
        if (hurt && before > getHealth()) PlayerMobHazards.remember(this, source, HAZARD_ESCAPE_COOLDOWN_TICKS);
        // 只记「有实体来源」的伤害：debuff（毒/凋零/着火）与环境掉血无来源，不触发逃跑判定
        if (hurt && source.getEntity() != null) {
            recordHurt(before - getHealth());
        }
        if (blocking) {
            if (!hurt) {
                registerShieldBlock();
                hurtUsedShieldLikePlayer(amount);
            } else if (isCrouchGuarding()) {
                Vec3 motion = getDeltaMovement();
                setDeltaMovement(motion.x * 0.05D, motion.y, motion.z * 0.05D);
            }
        }
        return hurt;
    }

    @Override
    public SoundEvent getHurtSound(DamageSource source) {
        if (isUsingShieldAnyHand() && !source.is(DamageTypeTags.BYPASSES_SHIELD)) {
            return SoundEvents.SHIELD_BLOCK;
        }
        return super.getHurtSound(source);
    }

    private void rememberHit(DamageSource source){
        tactics.hit(source.getEntity());
        if(source.getDirectEntity() instanceof LivingEntity e && source.getEntity()==e && !source.is(DamageTypeTags.IS_PROJECTILE)
                && !source.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC) && !source.is(net.minecraft.world.damagesource.DamageTypes.MAGIC))readiness.record(e);
    }
    private boolean canDisableShield(DamageSource source) {
        Entity attackerEntity = source.getDirectEntity();
        if (!(attackerEntity instanceof LivingEntity attacker)) {
            return false;
        }
        ItemStack attackerStack = attacker.getMainHandItem();
        ItemStack shieldStack = getUseItem();
        if (attackerStack.isEmpty() || !isShieldItem(shieldStack)) {
            return false;
        }
        return ((IForgeItemStack) (Object) attackerStack).canDisableShield(shieldStack, this, attacker);
    }

    private void registerShieldBlock() {
        shieldBlockCount++;
        if (isCrouchGuarding()) {
            crouchGuardNoMeleeBlocks++;
            if (crouchGuardNoMeleeBlocks >= PlayerMobServantConfig.SHIELD_CROUCH_FORCE_STAND_BLOCKS.get()) {
                forceStandShield();
            }
        } else {
            crouchGuardNoMeleeBlocks = 0;
        }
        int limit = isCrouchGuarding()
                ? Math.max(1, PlayerMobServantConfig.SHIELD_CROUCH_BLOCK_LIMIT.get())
                : Math.max(0, PlayerMobServantConfig.SHIELD_BLOCK_LIMIT.get());
        if (shieldBlockCount > limit) {
            disableShieldFor(PlayerMobServantConfig.SHIELD_BLOCK_DISABLE_TICKS.get());
        }
    }

    private void updateShieldAntiAbuse() {
        if (forcedStandTicks > 0) {
            forcedStandTicks--;
        }
        if (!isUsingShield()) {
            shieldToggleCount = 0;
            shieldToggleWindowTicks = 0;
            lastCrouchGuard = false;
            crouchGuardNoMeleeBlocks = 0;
            return;
        }
        boolean crouchGuard = isCrouchGuarding();
        if (crouchGuard != lastCrouchGuard) {
            registerShieldToggle();
            lastCrouchGuard = crouchGuard;
        }
        if (shieldToggleWindowTicks > 0) {
            shieldToggleWindowTicks--;
            if (shieldToggleWindowTicks == 0) {
                shieldToggleCount = 0;
            }
        }
    }

    private void registerShieldToggle() {
        if (shieldToggleWindowTicks <= 0) {
            shieldToggleWindowTicks = PlayerMobServantConfig.SHIELD_TOGGLE_WINDOW_TICKS.get();
            shieldToggleCount = 0;
        }
        shieldToggleCount++;
        if (shieldToggleCount > PlayerMobServantConfig.SHIELD_TOGGLE_LIMIT.get()) {
            forceStandShield();
        }
    }

    private void forceStandShield() {
        if (level().isClientSide) {
            return;
        }
        setShiftKeyDown(false);
        updateShieldPose();
        forcedStandTicks = Math.max(forcedStandTicks, PlayerMobServantConfig.FORCED_STAND_TICKS.get());
        shieldToggleCount = 0;
        shieldToggleWindowTicks = 0;
        crouchGuardNoMeleeBlocks = 0;
        lastCrouchGuard = false;
    }

    private void disableShieldFor(int ticks) {
        boolean wasGuarding = isUsingShieldAnyHand();
        if(BattleTrace.enabled(this))BattleTrace.event(this,"禁盾",ticks,shieldBlockCount,BattleTrace.caller());
        shieldDisableTicks = Math.max(shieldDisableTicks, Math.max(0, ticks));
        shieldBlockCount = 0;
        stopShieldGuard();
        if (wasGuarding) {
            playShieldBreakLikeHauntedArmor();
        }
    }

    private void playShieldBreakLikeHauntedArmor() {
        if (!level().isClientSide) {
            level().broadcastEntityEvent(this, (byte) 30);
        }
    }

    public void warlordBreakShield(int ticks) {
        if (level().isClientSide) {
            return;
        }
        if (isUsingShield()) {
            disableShieldFor(ticks);
        } else {
            shieldBlockCount = 0;
        }
    }

    private void updateShieldPose() {
        boolean crouching = isShiftKeyDown();
        if (crouching && getPose() != Pose.CROUCHING) {
            setPose(Pose.CROUCHING);
        } else if (!crouching && getPose() == Pose.CROUCHING) {
            setPose(Pose.STANDING);
        }
    }

     public void updateCombatCrouch(LivingEntity target) {
        if (level().isClientSide) {
            return;
        }
        boolean want = isSneakCasting() || skills.saberPose() && !tactics.onCircuit() && !tactics.retreating();
        if(target!=guardFoe || target==null || !target.isAlive() || !facingAttack(target))guardFoe=null;
        if (!eatingBite && forcedStandTicks <= 0 && target != null && target.isAlive()) {
            if (isUsingShield() && heavyGuard(target)) {
                want = true;
            } else if (JerotesItems.isDagger(getMainHandItem()) && !tactics.kiting()
                    && !(getNavigation() instanceof PlayerMobHazards nav && nav.escapingFire())) {
                want = true;
            }
        }
        if (isShiftKeyDown() != want) {
        if(BattleTrace.enabled(this))BattleTrace.event(this,"蹲姿变化",want,isUsingShield(),forcedStandTicks);
            setShiftKeyDown(want);
        }
        updateShieldPose();
    }

    public boolean isDaggerSneaking() {
        return isShiftKeyDown() && JerotesItems.isDagger(getMainHandItem());
    }

    private void updateSneakSpeedModifier() {
        AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        speed.removeModifier(SNEAK_SPEED_MODIFIER_ID);
        if (isShiftKeyDown()) {
            double multiplier = PlayerMobServantConfig.SNEAK_SPEED_MULTIPLIER.get();
            speed.addTransientModifier(new AttributeModifier(SNEAK_SPEED_MODIFIER_ID,
                    "goety_supreme:sneak_speed", multiplier - 1.0D,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    private void updateCastFollowRange() {
        AttributeInstance follow = getAttribute(Attributes.FOLLOW_RANGE);
        if (follow == null) {
            return;
        }
        follow.removeModifier(CAST_FOLLOW_RANGE_MODIFIER_ID);
        if (!isCastingWand()) {
            return;
        }
        double bonus = CAST_FOLLOW_RANGE - follow.getValue();
        if (bonus > 0.0D) {
            follow.addTransientModifier(new AttributeModifier(CAST_FOLLOW_RANGE_MODIFIER_ID,
                    "goety_supreme:cast_follow_range", bonus, AttributeModifier.Operation.ADDITION));
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 29) {
            level().playLocalSound(getX(), getY(), getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS,
                    1.0F, 0.8F + getRandom().nextFloat() * 0.4F, false);
            return;
        }
        if (id == 30) {
            level().playLocalSound(getX(), getY(), getZ(), SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS,
                    0.8F, 0.8F + getRandom().nextFloat() * 0.4F, false);
            return;
        }
        super.handleEntityEvent(id);
    }

    private boolean nonMeleePhase(LivingEntity target){
        return target instanceof net.minecraft.world.entity.monster.warden.Warden warden && (target.getPose()==Pose.ROARING
                || warden.getBrain().hasMemoryValue(net.minecraft.world.entity.ai.memory.MemoryModuleType.SONIC_BOOM_SOUND_DELAY));
    }
    private boolean facingAttack(LivingEntity target){
        if(!(target instanceof Mob foe) || foe.getTarget()!=this || !foe.hasLineOfSight(this))return false;
        if(nonMeleePhase(foe))return false;
        if(foe.isWithinMeleeAttackRange(this) || isWithinCrouchRange(foe))return true;
        // 原版盾牌要五刻生效：沿相对速度预测接近，不能等对方已经挥到脸上再举盾。
        Vec3 delta=PlayerMobMeleeAttackGoal.nearestBox(this,foe).getCenter().subtract(getBoundingBox().getCenter());
        double closing=Math.max(0,getDeltaMovement().subtract(foe.getDeltaMovement()).dot(delta.normalize()));
        double range=PlayerMobServantConfig.SHIELD_APPROACH_RANGE.get()+5*closing;
        return PlayerMobMeleeAttackGoal.gapDistanceSqr(this,foe)<=range*range;
    }
    private int lastGuardContact=-1,guardHoldSince=-1;
    private int lastMeleeBlock=-1,blockedFoe=-1;
    public int projectileDangerUntil=-1;
    public boolean threatenedRecovery(){return tactics.pursuingBoss()!=null && threat().lethalRepeat();}
    public boolean jumpUnsafe(LivingEntity target){
        if(moveControl instanceof PlayerMobStrafeMoveControl control)control.forecastBeforeJump();
        if(projectileDangerUntil>=tickCount || tactics.guardingShot() || tactics.retreating() || recoveryActive() || dangerLevel()>=2 || isTrappedInHazard())return true;
        if(nonMeleePhase(target) || !canGuardWithShield(target))return false;
        boolean counter=blockedFoe==target.getId() && tickCount-lastMeleeBlock<cn.blockforge.generated.goetysupreme.ai.MeleeTiming.interval(getAttributeValue(Attributes.ATTACK_SPEED));
        if(BattleTrace.enabled(this))BattleTrace.note(this,"跳劈防御",counter,target.swinging,blockedFoe,tickCount-lastMeleeBlock);
        // 体型及攻击属性只描述潜在伤害，不描述正在出手。已格挡完这一击时允许反击。
        boolean immediate=target.swinging && (facingAttack(target) || CombatObservations.areaThreat(target) || PlayerMobBattlefield.heavy(target));
        return immediate && !counter;
    }
    private LivingEntity guardFoe;
    public boolean repositionGuard;
    public boolean braceForHit(LivingEntity target){
        if(!canGuardWithShield(target) || nonMeleePhase(target))return false;
        if(tactics.guardingShot())return true;
        boolean near=isWithinCrouchRange(target) || PlayerMobMeleeAttackGoal.gapDistanceSqr(this,target)<=meleeAttackReachSqr();
        // 重击也会波及副目标，不能仅因敌人锁定了队友就贸然跳劈。
        return (near || facingAttack(target)) && (PlayerMobBattlefield.heavy(target) || dangerLevel()>=2
                || CombatObservations.areaThreat(target) || CombatObservations.powerful(target));
    }
    private int restoredJumpShield=-1;
    public void restoreJumpShield(LivingEntity target){
        if(!isAlive() || eatingBite || isCastingWand() || isUsingItem() && !isUsingShield() || !isShieldConfiguration()
                || !canGuardWithShield(target))return;
        restoredJumpShield=tickCount;
        startShieldGuard(target);
        if(BattleTrace.enabled(this))BattleTrace.event(this,"跳劈重举",isUsingShield(),getTicksUsingItem(),shieldDisableTicks);
    }
    public boolean closePursuit(LivingEntity threat){
        return threat instanceof Mob enemy && enemy.isAlive() && enemy.getTarget()==this && !nonMeleePhase(enemy)
                && (enemy.isWithinMeleeAttackRange(this) || isWithinCrouchRange(threat)) && enemy.hasLineOfSight(this);
    }
    public void retreatGuard(LivingEntity threat){
        if(closePursuit(threat) && !pearlFlying() && !eatingBite && !isCastingWand() && !skills.active()
                && !isUsingItem() && isShieldConfiguration())startShieldGuard(threat);
        else if(isUsingShield() && !closePursuit(threat))stopShieldGuard();
    }
    private boolean heavyGuard(LivingEntity target){
        if(!facingAttack(target) || tactics.onCircuit() || tactics.retreating() || repositionGuard || !onGround()
                || PlayerMobMeleeAttackGoal.gapDistanceSqr(this,target)>meleeAttackReachSqr())return false;
        if(guardFoe!=target){guardFoe=target;guardHoldSince=tickCount;}
        if(tickCount-Math.max(lastGuardContact,guardHoldSince)>=PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL && !target.swinging)return false;
        var damage=target.getAttribute(Attributes.ATTACK_DAMAGE);
        return PlayerMobBattlefield.heavy(target) || dangerLevel()>=2 || damage!=null &&
                PlayerMobArmor.estimate(this,damageSources().mobAttack(target),(float)damage.getValue())>=getMaxHealth()*.2F;
    }
    public boolean guardApproach(LivingEntity target){
        if(restoredJumpShield==tickCount && isUsingShield() && canGuardWithShield(target))return true;
        if(meleeTiming.waiting() && isUsingShield() && canGuardWithShield(target))return true;
        if(target==null || skills.active() || eatingBite || isCastingWand() || meleeTiming.waiting() || tactics.kiting()
                || isUsingItem() && !isUsingShield() && !isUsingTwoHandedBlock())return false;
        if(!canGuardWithShield(target))return false;
        if(tactics.guardingShot())return true;
        if(nonMeleePhase(target))return false;
        if(facingAttack(target))return true;
        // 举盾不等于蹲盾。追赶背对自己的目标时保留正常导航和跳跃。
        return !repositionGuard && (isWithinCrouchRange(target) || target.swinging || dangerLevel()>0
                || PlayerMobMeleeAttackGoal.gapDistanceSqr(this,target)<=meleeAttackReachSqr());
    }

     public boolean canGuardWithShield(Entity target) {
        if (tactics.onCircuit() || tactics.retreating() && (!(target instanceof LivingEntity foe) || !closePursuit(foe))
                || !Boolean.TRUE.equals(PlayerMobServantConfig.SHIELD_ENABLED.get())
                || shieldDisableTicks > 0 || !(target instanceof LivingEntity living)
                || !isValidCombatTargetForGoal(living)
                || !(isShieldConfiguration() || isTwoHandedBlockConfiguration())) {
            return false;
        }
        return true;
    }

    public boolean isCrouchGuarding() {
        return isUsingShield() && isShiftKeyDown();
    }

     public void startShieldGuard(Entity target) {
        if(BattleTrace.enabled(this))BattleTrace.note(this,"请求举盾",BattleTrace.id(target),shieldDisableTicks);
        if (level().isClientSide || !canGuardWithShield(target)) {
            return;
        }
        if (isTwoHandedBlockConfiguration()) {
            if (!isUsingTwoHandedBlock()) {
                if (isUsingItem()) {
                    stopUsingItem();
                }
                startUsingItem(InteractionHand.MAIN_HAND);
            }
        } else if (!isUsingShield()) {
            startUsingItem(InteractionHand.OFF_HAND);
        }
        updateCombatCrouch(getTarget());
    }

    private boolean isWithinCrouchRange(Entity target) {
        double range = Math.max(0.0D, PlayerMobServantConfig.SHIELD_APPROACH_RANGE.get());
        return PlayerMobMeleeAttackGoal.gapDistanceSqr(this,target) <= range * range;
    }

     public void stopShieldGuard() {
        if(isUsingShield())if(BattleTrace.enabled(this))BattleTrace.event(this,"放盾",getTicksUsingItem(),BattleTrace.caller());
        if (isUsingShield() || isUsingTwoHandedBlock()) {
            stopUsingItem();
        }
        setShiftKeyDown(false);
        updateShieldPose();
    }

    public boolean isUsingShield() {
        return isUsingItem() && getUsedItemHand() == InteractionHand.OFF_HAND && isShieldItem(getUseItem());
    }

    public boolean isUsingShieldAnyHand() {
        return isUsingItem() && isShieldItem(getUseItem());
    }

    public void startWandShield(InteractionHand hand) {
        if (level().isClientSide || shieldDisableTicks > 0 || !isShieldItem(getItemInHand(hand))) {
            return;
        }
        if (isUsingItem()) {
            if (getUsedItemHand() == hand && isShieldItem(getUseItem())) {
                return;
            }
            stopUsingItem();
        }
        startUsingItem(hand);
    }

    public void stopWandShield() {
        if (isUsingItem() && isShieldItem(getUseItem())) {
            stopUsingItem();
        }
    }

    public int getShieldDisableTicks() {
        return shieldDisableTicks;
    }

    public cn.blockforge.generated.goetysupreme.compat.LadderCannon.Clock activeCannon;
    public final cn.blockforge.generated.goetysupreme.compat.LadderPassives ladderPassives=new cn.blockforge.generated.goetysupreme.compat.LadderPassives();
    public ItemStack cannonWand=ItemStack.EMPTY;
    @Override public void onRemovedFromWorld(){
        ladderPassives.closeAll(this);
        cn.blockforge.generated.goetysupreme.compat.LadderCannon.close(this);
        super.onRemovedFromWorld();
    }
    public void tickWandCastingState() {
        if(activeCannon!=null && cn.blockforge.generated.goetysupreme.util.PlayerMobSoulAccount.owner(this)==null)
            cn.blockforge.generated.goetysupreme.compat.LadderCannon.close(this);
        if (wandSummonCooldown > 0) {
            wandSummonCooldown--;
        }
        if (!wandFocusCooldowns.isEmpty()) {
            wandFocusCooldowns.entrySet().removeIf(entry -> {
                int remaining = entry.getValue() - 1;
                entry.setValue(remaining);
                return remaining <= 0;
            });
        }
    }

    public boolean isWandFocusOnCooldown(String itemId) {
        return itemId != null && !itemId.isEmpty() && wandFocusCooldowns.getOrDefault(itemId, 0) > 0;
    }

    public int getWandFocusCooldown(String itemId) {
        return itemId == null || itemId.isEmpty() ? 0 : wandFocusCooldowns.getOrDefault(itemId, 0);
    }

    public void addWandFocusCooldown(String itemId, int ticks) {
        if (itemId != null && !itemId.isEmpty() && ticks > 0) {
            wandFocusCooldowns.put(itemId, ticks);
        }
    }

    public int getWandSummonCooldown() {
        return wandSummonCooldown;
    }

    public void setWandSummonCooldown(int ticks) {
        wandSummonCooldown = Math.max(0, ticks);
    }

    public List<String> getWandBuffEffects(String itemId) {
        if (itemId == null || itemId.isEmpty()) {
            return List.of();
        }
        return wandBuffEffects.getOrDefault(itemId, List.of());
    }

    public void rememberWandBuffEffects(String itemId, Set<String> effectIds) {
        if (itemId == null || itemId.isEmpty() || effectIds == null || effectIds.isEmpty()) {
            return;
        }
        // 仅接受连续两次自然释放都出现的效果。观察数据不决定法术的主要用途。
        Set<String> previous=wandObservations.put(itemId,Set.copyOf(effectIds));
        if(previous==null)return;
        var common=new HashSet<>(previous);
        common.retainAll(effectIds);
        if(common.isEmpty())wandBuffEffects.remove(itemId);
        else wandBuffEffects.put(itemId,List.copyOf(common));
    }

    public void setCastingHand(int hand) {
        entityData.set(CASTING_HAND, hand);
    }

    public int getCastingHand() {
        return entityData.get(CASTING_HAND);
    }

    public boolean isCastingWand() {
        return getCastingHand() >= 0;
    }

    public void setWandSneakCast(boolean value) {
        if (!this.level().isClientSide) {
            this.entityData.set(DATA_SNEAK_CASTING, value);
        }
    }

    public boolean isSneakCasting() {
        return this.entityData.get(DATA_SNEAK_CASTING);
    }

    public void setWandLongWindup(boolean value) {
        this.wandLongWindup = value;
    }

    public boolean isCastingLongWandWindup() {
        return wandLongWindup && isCastingWand();
    }

    public void setWandPartingShot(boolean value) {
        this.wandPartingShot = value;
    }

    public boolean isCastingPartingShot() {
        return wandPartingShot && isCastingWand();
    }

    public LivingEntity escapePartingShotTarget() {
        return escapePartingShotTarget;
    }

    public boolean escapePartingShotInstant() {
        return escapePartingShotInstant;
    }

    public void requestEscapePartingShot(LivingEntity target, boolean instantOnly) {
        this.escapePartingShotTarget = target;
        this.escapePartingShotInstant = instantOnly;
    }

    public void clearForcedPartingShot() {
        this.escapePartingShotTarget = null;
        this.escapePartingShotInstant = false;
    }

    private void saveWandCastingData(CompoundTag tag) {
        tag.putBoolean("MeleeWandMode", meleeWandMode);
        tag.putBoolean("MeleeWandStashed", meleeWandStashed);
        if (!wandFocusCooldowns.isEmpty()) {
            CompoundTag cooldowns = new CompoundTag();
            wandFocusCooldowns.forEach(cooldowns::putInt);
            tag.put("WandFocusCooldowns", cooldowns);
        }
        if(activeCannon instanceof com.Polarice3.Goety.api.magic.ISpell spell){
            var cooldowns=tag.getCompound("WandFocusCooldowns");
            cooldowns.putInt(cn.blockforge.generated.goetysupreme.compat.LadderCannon.ID,spell.defaultSpellCooldown());
            tag.put("WandFocusCooldowns",cooldowns);
        }
        ladderPassives.saveCooldowns(tag);
        if (wandSummonCooldown > 0) {
            tag.putInt("WandSummonCooldown", wandSummonCooldown);
        }
        if (!wandBuffEffects.isEmpty()) {
            CompoundTag buffs = new CompoundTag();
            wandBuffEffects.forEach((focusId, effectIds) -> {
                ListTag list = new ListTag();
                for (String effectId : effectIds) {
                    list.add(StringTag.valueOf(effectId));
                }
                buffs.put(focusId, list);
            });
            tag.put("WandBuffEffects", buffs);
            tag.putInt("WandObservationVersion",1);
        }
    }

    private void loadWandCastingData(CompoundTag tag) {
        wandFocusCooldowns.clear();
        wandSummonCooldown = 0;
        wandBuffEffects.clear();
        wandObservations.clear();
        meleeWandMode = tag.getBoolean("MeleeWandMode");
        meleeWandStashed = tag.getBoolean("MeleeWandStashed");
        weakeningInterlude = false;
        weakeningInterludeTicks = 0;
        healInterlude = false;
        healInterludeTicks = 0;
        healWandSwapSlot = -1;
        CompoundTag cooldowns = tag.getCompound("WandFocusCooldowns");
        for (String key : cooldowns.getAllKeys()) {
            wandFocusCooldowns.put(key, cooldowns.getInt(key));
        }
        wandSummonCooldown = Math.max(0, tag.getInt("WandSummonCooldown"));
        CompoundTag buffs = tag.getCompound("WandBuffEffects");
        for (String key : buffs.getAllKeys()) {
            ListTag list = buffs.getList(key, Tag.TAG_STRING);
            List<String> effectIds = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                effectIds.add(list.getString(i));
            }
            if (!effectIds.isEmpty()) {
                wandObservations.put(key,Set.copyOf(effectIds));
                if(tag.getInt("WandObservationVersion")==1)wandBuffEffects.put(key,effectIds);
            }
        }
    }

    public boolean canStrikeWhileGuarding(){
        return isUsingShield() && getUsedItemHand()==InteractionHand.OFF_HAND && isShieldConfiguration() && !JerotesItems.isTwoHanded(getMainHandItem());
    }
    private boolean isShieldConfiguration() {
        ItemStack main = getMainHandItem();
        return (main.isEmpty() || isMeleeWeapon(main) || isTridentLike(main)) && isShieldItem(getOffhandItem());
    }

    boolean isTwoHandedBlockConfiguration() {
        return getOffhandItem().isEmpty() && JerotesItems.isTwoHanded(getMainHandItem());
    }

    public boolean isUsingTwoHandedBlock() {
        return isUsingItem() && getUsedItemHand() == InteractionHand.MAIN_HAND
                && !getUseItem().isEdible() && isTwoHandedBlockConfiguration();
    }

    static boolean isShieldItem(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ShieldItem;
    }

    public boolean isWandInMainHand() {
        return GoetyStaffGuard.isGoetyStaff(getMainHandItem());
    }

    public boolean isWandCasterSetup() {
        return isWandInMainHand() || GoetyStaffGuard.isGoetyStaff(getOffhandItem());
    }

    public boolean isPureWandCasterSetup() {
        if (isWandInMainHand()) {
            return true;
        }
        if (!GoetyStaffGuard.isGoetyStaff(getOffhandItem())) {
            return false;
        }
        return !isMainHandOffensiveWeapon();
    }

    private boolean isMainHandOffensiveWeapon() {
        ItemStack main = getMainHandItem();
        return isMeleeWeapon(main) || isTridentLike(main)
                || main.getItem() instanceof ProjectileWeaponItem
                || JerotesItems.isSpear(main) || JerotesItems.isPike(main);
    }

    public boolean canUseMeleeAi() {
        return this.weapons.canUseMeleeAi();
    }

    public static boolean isTridentLike(ItemStack stack) {
        return PlayerMobWeapons.isTridentLike(stack);
    }

    public static boolean isMeleeWeapon(ItemStack stack) {
        return PlayerMobWeapons.isMeleeWeapon(stack);
    }

    public static boolean isThrowMeleeWeapon(ItemStack stack) {
        return PlayerMobWeapons.isThrowMeleeWeapon(stack);
    }

    public static double tridentMeleeRangeSqr() {
        return PlayerMobWeapons.tridentMeleeRangeSqr();
    }

    public boolean isTridentRangedEngagement() {
        return this.weapons.isTridentRangedEngagement();
    }

    public void throwTridentCopy(LivingEntity target) {
        this.weapons.throwTridentCopy(target);
    }

    public boolean isUsingTridentAim() {
        return this.weapons.isUsingTridentAim();
    }

    public boolean isThrowableStack(ItemStack stack) {
        return this.weapons.isThrowableStack(stack);
    }

    public InteractionHand throwHand() {
        return this.weapons.throwHand();
    }

    public boolean isThrowEngagement() {
        return this.weapons.isThrowEngagement();
    }

    public boolean isThrowEscapeEngagement() {
        return this.weapons.isThrowEscapeEngagement();
    }

    public boolean performThrowAttack(LivingEntity target) {
        return this.weapons.performThrowAttack(target);
    }

    public boolean throwDuringWandGap(LivingEntity target) {
        return !level().isClientSide && isWandInMainHand() && isValidCombatTargetForGoal(target)
                && weapons.throwHeld(target,InteractionHand.OFF_HAND);
    }

    public boolean hasThrowSolution(LivingEntity target) {
        return potions.attackSlot(target) != PlayerMobPotions.NONE;
    }

    public boolean approachForPotion(LivingEntity target) {
        return potions.approach(target);
    }


    public boolean isEnderPearlEngagement() {
        return this.enderPearl.isEnderPearlEngagement();
    }

    public boolean throwEnderPearlAt(LivingEntity target) {
        return this.enderPearl.throwEnderPearlAt(target);
    }

    private static final int HAZARD_ESCAPE_COOLDOWN_TICKS = 30;

    private static final double HAZARD_ESCAPE_MAX_RADIUS = 20.0D;

    public static final double HAZARD_ESCAPE_MIN_RADIUS = 4.0D;

    public boolean pearlFlying() { return enderPearl.flying(); }

    public boolean tryRetreat(Vec3 dir,double travel,@Nullable LivingEntity threat,String source) {
        if(isStaying() || level().isClientSide || pearlFlying() || !isAlive() || isPassenger())return false;
        // 空背包或位移失败不应反复清零已建立的格挡；真正使用物品时才让出手。
        if(!isUsingShield() || !closePursuit(threat))stopShieldGuard();
        if(isUsingItem() && PlayerMobCombatProfile.ranged(getUseItem())) {stopUsingItem();setChargingCrossbow(false);}
        boolean moved=skills.backstep(threat,dir) || PlayerMobWandSpellGoal.tryBurst(this,dir,travel,source) || enderPearl.retreat(dir,travel,threat);
        if(moved && isUsingShield())stopShieldGuard();
        return moved;
    }

    public boolean isTrappedInHazard() {
        if (level().isClientSide || isPassenger() || getVehicle() != null) {
            return false;
        }
        if (getNavigation() instanceof PlayerMobHazards hazards && hazards.trapped()) return true;
        if (isInLava()) {
            return true;
        }
        AABB box = getBoundingBox().inflate(0.05D);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Mth.floor(box.minX); x <= Mth.floor(box.maxX); x++) {
            for (int y = Mth.floor(box.minY); y <= Mth.floor(box.maxY); y++) {
                for (int z = Mth.floor(box.minZ); z <= Mth.floor(box.maxZ); z++) {
                    pos.set(x, y, z);
                    if (isHazardBlock(level().getBlockState(pos))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isHazardBlock(BlockState state) {
        return state.is(Blocks.COBWEB) || state.is(Blocks.SWEET_BERRY_BUSH)
                || state.is(Blocks.POWDER_SNOW);
    }

    public boolean isHazardEscapeReady() {
        return hazardEscapeCooldown <= 0;
    }

    public static final double HAZARD_RUN_SPEED = 1.4D;

    public int tryEscapeHazard() {
        Vec3 spot = findHazardEscapeSpot();
        if (spot == null) return 0;
        if (tryEscapeDisplacement(spot)>0 && !pearlFlying())return 0;
        if (getNavigation().moveTo(spot.x, spot.y, spot.z, HAZARD_RUN_SPEED)) hazardEscapeCooldown = HAZARD_ESCAPE_COOLDOWN_TICKS;
        return 0;
    }

    public int tryEscapeDisplacement(Vec3 spot) {
        if(pearlFlying())return 0;
        if (isStaying()) stayReturn.escaping();
        Vec3 flat = new Vec3(spot.x - getX(), 0.0D, spot.z - getZ());
        double travel = flat.length();
        if (travel > 0.5D && PlayerMobWandSpellGoal.tryHazardBurst(this,flat.normalize(),Math.min(travel,24.0D))) {
            hazardEscapeCooldown = HAZARD_ESCAPE_COOLDOWN_TICKS;
            return 1;
        }
        return travel>0 && enderPearl.findEnderPearlStack()!=null ? throwEnderPearlToSpot(spot, true) : 0;
    }

    @Nullable
    private Vec3 findHazardEscapeSpot() {
        for (double radius = HAZARD_ESCAPE_MIN_RADIUS;
                radius <= HAZARD_ESCAPE_MAX_RADIUS; radius += 2.0D) {
            for (int i = 0; i < 16; i++) {
                double angle = (Math.PI * 2.0D * i) / 16.0D
                        + getRandom().nextDouble() * 0.25D;
                double x = getX() + Math.cos(angle) * radius;
                double z = getZ() + Math.sin(angle) * radius;
                Vec3 spot = this.enderPearl.findStandableSpot(x, z, getY());
                if (spot != null && !isHazardAt(spot)) {
                    return spot;
                }
            }
        }
        return null;
    }

    private boolean isHazardAt(Vec3 spot) {
        BlockPos base = BlockPos.containing(spot.x, spot.y, spot.z);
        return isHazardBlock(level().getBlockState(base))
                || isHazardBlock(level().getBlockState(base.above()));
    }

    int throwEnderPearlToSpot(Vec3 landing) {
        return throwEnderPearlToSpot(landing, false);
    }

    private int throwEnderPearlToSpot(Vec3 landing, boolean rescue) {
        if (!rescue && isStaying()) return 0;
        if(enderPearlCooldown>0 || pearlFlying() || !enderPearl.canSurviveLanding())return 0;
        cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                "[pearl] 投掷 目标落点=(" + playerMobFmt(landing.x) + ","
                        + playerMobFmt(landing.y) + "," + playerMobFmt(landing.z) + ")");
        ItemStack source = this.enderPearl.findEnderPearlStack();
        if (source == null) {
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log("[pearl] 中止 没有末影珍珠");
            hazardEscapeCooldown = ENDER_PEARL_RETRY_TICKS;
            return 0;
        }
        Vec3 from = new Vec3(getX(), getEyeY() - 0.1D, getZ());
        BallisticAim.Solution aim = BallisticAim.solveFast(from, landing,
                ENDER_PEARL_GRAVITY, ENDER_PEARL_DRAG,
                ENDER_PEARL_MIN_SPEED, ENDER_PEARL_MAX_SPEED);
        Vec3 shot = aim.velocity();
        if (shot.lengthSqr() < 1.0E-6D) {
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                    "[pearl] 中止 弹道无解（落点不可达）");
            hazardEscapeCooldown = ENDER_PEARL_RETRY_TICKS;
            return 0;
        }
        if(!enderPearl.clearArc(from,aim,landing))return 0;
        stopShieldGuard();
        ServantThrownEnderpearl pearl = new ServantThrownEnderpearl(level(), this);
        pearl.rescue = rescue;
        pearl.setPearlLanding(landing);
        pearl.setPos(from.x, from.y, from.z);
        pearl.shoot(shot.x, shot.y, shot.z, (float) shot.length(), 0.0F);
        if(!enderPearl.launch(pearl))return 0;
        playSound(SoundEvents.ENDER_PEARL_THROW, 0.5F,
                0.4F / (getRandom().nextFloat() * 0.4F + 0.8F));
        source.shrink(1);
        swing(InteractionHand.MAIN_HAND);
        servantFood.addExhaustion(0.1F);
        setCombatChaseSprint(true);
        hazardEscapeCooldown = HAZARD_ESCAPE_COOLDOWN_TICKS;
        enderPearlCooldown = Math.max(enderPearlCooldown,
                PlayerMobServantConfig.ENDER_PEARL_THROW_INTERVAL.get());
        cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                "[pearl] 已投掷 飞行刻数=" + aim.ticks() + " 初速=" + playerMobFmt(shot.length()));
        return Mth.clamp(aim.ticks() + 4, 6, 40);
    }

    private static String playerMobFmt(double value) {
        return String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    public void arriveByEnderPearl(Vec3 landing) {
        if (level().isClientSide) {
            return;
        }
        cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                "[pearl] 落地传送 落点=(" + playerMobFmt(landing.x) + ","
                        + playerMobFmt(landing.y) + "," + playerMobFmt(landing.z) + ")");
        if (isPassenger()) {
            stopRiding();
        }
        stopShieldGuard();
        getNavigation().stop();
        setCombatChaseSprint(false);
        Vec3 spot = this.enderPearl.findStandableSpot(landing.x, landing.z, landing.y);
        if (spot == null) {
            if (ServantTeleportHelper.isDangerousLanding(level(), this, landing.x, landing.y, landing.z)) return;
            if (!randomTeleport(landing.x, landing.y, landing.z, true)) {
                return;
            }
        } else {
            teleportTo(spot.x, spot.y, spot.z);
            level().broadcastEntityEvent(this, (byte) 46);
        }
        resetFallDistance();
        hurt(damageSources().fall(),
                (float) PlayerMobServantConfig.ENDER_PEARL_DAMAGE.get().doubleValue());
    }

    @Override
    public boolean isHostile() {
        return this.threat().isHostile();
    }

    public void setHostile(boolean hostile) {
        this.threat().setHostile(hostile);
    }

    public void checkHostility() {
        this.threat().checkHostility();
    }

    public boolean isValidCombatTargetForGoal(Entity entity) {
        return this.threat().isValidCombatTargetForGoal(entity);
    }

    public boolean isHostileTowardServant(LivingEntity entity) {
        return this.threat().isHostileTowardServant(entity);
    }

    public List<LivingEntity> nearbyAttackers(double radius) {
        return this.threat().nearbyAttackers(radius);
    }

    public LivingEntity nearestThreat(@Nullable LivingEntity target, double radius) {
        return this.threat().nearestThreat(target, radius);
    }

    public boolean isUnderFocusFire() {
        return this.threat().isUnderFocusFire();
    }

    /**
     * 最近 {@code windowTicks} 刻内的受伤次数。
     *
     * <p>给挨打闪避的「每秒判定」用：菈喵的口径是「最近 20 刻内受伤 ≥ 2 次」才续下一组瞬移。
     * 帧伤（腐化光束每 tick 10 点）要按真实命中次数计数——吃满就该跑，不能去重。</p>
     *
     * <p>窗口用严格 {@code <}：只覆盖「刚过去的这一秒」，刚好 20 刻前的那一次不算，
     * 避免上一秒的记录延续进下一秒的判定。</p>
     */
    public int recentHurtCount(int windowTicks) {
        int count = 0;
        for (int tick : recentHurtTicks) {
            if (tickCount - tick < windowTicks) {
                count++;
            }
        }
        return count;
    }

    public boolean isUnderPanicEscape() {
        return this.threat().isUnderPanicEscape();
    }

    public boolean isFocusFireEscapeReady() {
        return this.threat().isFocusFireEscapeReady();
    }

    public void markFocusFireEscaped() {
        this.threat().markFocusFireEscaped();
    }

    public boolean isPartingShotReady() {
        return this.threat().isPartingShotReady();
    }

    public void markPartingShotUsed() {
        this.threat().markPartingShotUsed();
    }

    private void recordHurt(float damage) {
        this.threat().recordHurt(damage);
    }

    public SimpleContainer getServantStorage() {
        return this.storage.getServantStorage();
    }

    public boolean hasArcaneScroll() {
        return this.entityData.get(ARCANE_SCROLL);
    }

    public void setArcaneScroll(boolean granted) {
        this.entityData.set(ARCANE_SCROLL, granted);
        if (granted) {
            this.storage.lockArcaneEquipmentDrops();
        }
    }

    public void lockArcaneEquipmentDrops() {
        this.storage.lockArcaneEquipmentDrops();
    }

    public int getActiveStorageSize() {
        return this.storage.getActiveStorageSize();
    }

    private void tickArcaneScroll() {
        this.storage.tickArcaneScroll();
    }
    public void tryKill(Player player) {
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.dismiss(this))return;
        if (this.hasArcaneScroll() && this.getKillChance() <= 0) {
            this.warnKill(player);
            return;
        }
        super.tryKill(player);
    }

    public void markEquipDropOnDeath(EquipmentSlot slot) {
        if(cn.blockforge.generated.goetysupreme.util.FocusIssued.locked(getItemBySlot(slot))){setDropChance(slot,0);return;}
        if(!hasArcaneScroll())setGuaranteedDrop(slot);
        else setDropChance(slot,0.0F);
        markExternalEquipment(slot);
    }

    public int getGuiFoodLevel() {
        return entityData.get(FOOD_LEVEL);
    }

    public float getGuiSaturation() {
        return entityData.get(FOOD_SATURATION);
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory playerInventory, Player player) {
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(this))return null;
        return new PlayerMobServantInventoryMenu(windowId, playerInventory, this);
    }
    private void initServantSurvival() {
        this.food.initServantSurvival();
    }

    private void tickServantSurvival() {
        this.food.tickServantSurvival();
    }

    private boolean servantIsHurt() {
        return this.food.servantIsHurt();
    }

    void syncServantFoodData() {
        int food = servantFood.getFoodLevel();
        float saturation = servantFood.getSaturationLevel();
        Integer syncedFood = entityData.get(FOOD_LEVEL);
        Float syncedSaturation = entityData.get(FOOD_SATURATION);
        if (syncedFood == null || syncedFood != food) {
            entityData.set(FOOD_LEVEL, food);
        }
        if (syncedSaturation == null || Float.compare(syncedSaturation, saturation) != 0) {
            entityData.set(FOOD_SATURATION, saturation);
        }
    }

    public double eatRangeSqr() {
        return this.food.eatRangeSqr();
    }

    public boolean isUsingFood() {
        return this.food.isUsingFood();
    }
    public void walkWhileRecovering(LivingEntity target){food.walkWhileRecovering(target);}

    private void keepEyesOnTargetWhileEating() {
        this.food.keepEyesOnTargetWhileEating();
    }

    public boolean canStartEatBite() {
        return this.food.canStartEatBite();
    }

    public int findBestFoodSlot() {
        return this.food.findBestFoodSlot();
    }

    public boolean hasFleeEatFood() {
        return this.food.hasFleeEatFood();
    }

    public void startEatBite() {
        this.food.startEatBite();
    }

    public void startEatBite(PlayerMobEatMode mode) {
        this.food.startEatBite(mode);
    }

    public void tickEatWalk(@Nullable LivingEntity threat) {
        this.food.tickEatWalk(threat);
    }

    public void resumeEatBite() {
        this.food.resumeEatBite();
    }

    public void finishOrResumeEatBite() {
        this.food.finishOrResumeEatBite();
    }

    public void cancelEatBite() {
        this.food.cancelEatBite();
    }

    void restoreEatWeapon() {
        this.food.restoreEatWeapon();
    }

    public boolean addStackToStorage(ItemStack stack) {
        return this.storage.addStackToStorage(stack);
    }

    public boolean hasStorageRoom() {
        return this.storage.hasStorageRoom();
    }

    public int storageRoomFor(ItemStack stack) {
        return this.storage.storageRoomFor(stack);
    }

    /** 只限制主动卸下已穿戴的护甲，不能拦截耐久破损、存档加载和死亡处理。 */
    public boolean boundArmor(EquipmentSlot slot){
        return slot.getType()==EquipmentSlot.Type.ARMOR && EnchantmentHelper.hasBindingCurse(getItemBySlot(slot));
    }

    public void tryUpgradeGearFromStorage() {
        this.storage.tryUpgradeGearFromStorage();
    }
    public boolean isMeleeWandMode() {
        return this.wandMode.isMeleeWandMode();
    }

    public boolean isWeakeningInterlude() {
        return this.wandMode.isWeakeningInterlude();
    }

    public boolean isHealInterlude() {
        return this.wandMode.isHealInterlude();
    }

    public void finishHealInterlude() {
        this.wandMode.finishHealInterlude();
    }

    public boolean hasCastableHeal() {
        return this.wandMode.hasCastableHeal();
    }

    public void finishWeakeningInterlude() {
        this.wandMode.finishWeakeningInterlude();
    }

    public ItemStack meleeWandStack() {
        return this.wandMode.meleeWandStack();
    }

    boolean supportCanRepel(LivingEntity target) { return wandMode.canRepel(target); }

    private void enterMeleeWandMode() {
        this.wandMode.enterMeleeWandMode();
    }

    private void tickMeleeWandMode() {
        this.wandMode.tickMeleeWandMode();
    }

    private void tickHealInterlude() {
        this.wandMode.tickHealInterlude();
    }

    private void tickWeakeningInterlude() {
        this.wandMode.tickWeakeningInterlude();
    }

    private boolean isSupportOnlyWandSetup() {
        return this.wandMode.isSupportOnlyWandSetup();
    }

    private static boolean isNoDrop(ItemStack stack) {
        return cn.blockforge.generated.goetysupreme.util.FocusIssued.locked(stack) || stack.hasTag() && stack.getTag().getBoolean(NO_DROP_TAG);
    }

    // 进食期间主手是食物。只认换手前记录的来源，不能把未标记的初始武器当作玩家装备。
    boolean canReturnEatWeapon() {
        return eatWeaponExternal && !eatWeaponStash.isEmpty() && !isNoDrop(eatWeaponStash)
                && !RingServantGear.isRingGear(eatWeaponStash);
    }

    @Override
    public void die(DamageSource source) {
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(this)){super.die(source);return;}
        ItemStack sealedScroll = this.sealIntoArcaneScroll();
        super.die(source);
        if (level().isClientSide || storageDropped || !dead || isRemoved()) {
            return;
        }
        storageDropped = true;
        if (this.hasArcaneScroll()) {
            ItemStack scroll = sealedScroll != null ? sealedScroll
                    : new ItemStack(GeneratedMod.ARCANE_SCROLL.get());
            boolean sealed=scroll.hasTag() && scroll.getTag().contains("entity",10);
            if(sealed && scroll.getTag().getCompound("entity").getInt("SupremeExperience")==experience.balance())experience.sealed();
            else experience.release();
            OwnerBoundLoot.deliverNoCooldown(this, scroll);
            if(!sealed)returnCommandBanner();
            else commandBanner.clearContent();
            servantStorage.clearContent();
            eatWeaponStash = ItemStack.EMPTY;
            return;
        }
        experience.release();
        returnCommandBanner();
        for (int i = 0; i < servantStorage.getContainerSize(); i++) {
            ItemStack stack = servantStorage.getItem(i);
            if (stack.isEmpty() || isNoDrop(stack)) {
                continue;
            }
            spawnAtLocation(stack.copy(), 0.0F);
        }
        servantStorage.clearContent();
        if (!eatWeaponStash.isEmpty()) {
            if (canReturnEatWeapon()) {
                spawnAtLocation(eatWeaponStash.copy(), 0.0F);
            }
            eatWeaponStash = ItemStack.EMPTY;
            eatWeaponExternal = false;
        }
    }

    @Nullable
    private ItemStack sealIntoArcaneScroll() {
        if (this.level().isClientSide || this.storageDropped || !this.hasArcaneScroll()) {
            return null;
        }
        ItemStack scroll = new ItemStack(GeneratedMod.ARCANE_SCROLL.get());
        try {
            ReviveServantItem.setOwnerName(getTrueOwner(), scroll);
            ReviveServantItem.setSummon(this, scroll);
        } catch (RuntimeException | LinkageError ignored) {
            return new ItemStack(GeneratedMod.ARCANE_SCROLL.get());
        }
        return scroll;
    }

    @Override
    public void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        if (this.hasArcaneScroll() || cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(this)) {
            return;
        }
        super.dropCustomDeathLoot(source, looting, recentlyHit);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt(PLAYER_EXTERNAL_EQUIPMENT_MASK_TAG, playerExternalEquipmentMask & EXTERNAL_SLOTS);
        experience.save(tag);
        weaponSwitch.save(tag);
        wandMode.save(tag);
        tag.putBoolean("RecoveringHealth",recoveringHealth);
        tag.putBoolean("PlayerMobHandSources",true);
        if(borrowedSlot>=0 && getMainHandItem()==borrowedWand && servantStorage.getItem(borrowedSlot)==parkedHand){
            tag.putInt("BorrowedWandSlot",borrowedSlot);
            tag.putBoolean("ParkedHandExternal",parkedExternal);
            tag.putFloat("ParkedHandChance",parkedChance);
        }
        tag.putBoolean("PlayerMobSurvivalInit", survivalInitialized);
        tag.putBoolean("PlayerMobStarterFoodGiven", starterFoodGiven);
        tag.putInt("PlayerMobEatCooldown", eatRestartCooldown);
        tag.putInt("SummonPotency", summonPotency);
        tag.putBoolean("PlayerMobArcaneScroll", this.hasArcaneScroll());
        if(!commandBanner.isEmpty())tag.put("SupremeCommandBanner",commandBanner.getItem(0).save(new CompoundTag()));
        ListTag items = new ListTag();
        for (int i = 0; i < servantStorage.getContainerSize(); i++) {
            ItemStack stack = servantStorage.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            CompoundTag itemTag = new CompoundTag();
            itemTag.putByte("Slot", (byte) i);
            stack.save(itemTag);
            items.add(itemTag);
        }
        tag.put("PlayerMobItems", items);
        CompoundTag foodTag = new CompoundTag();
        servantFood.addAdditionalSaveData(foodTag);
        tag.put("PlayerMobFood", foodTag);
        if (!eatWeaponStash.isEmpty()) {
            CompoundTag stashTag = new CompoundTag();
            eatWeaponStash.save(stashTag);
            tag.put("PlayerMobEatStash", stashTag);
            tag.putBoolean("PlayerMobEatExternal",eatWeaponExternal);
            if (eatReturnPending) tag.putBoolean("PlayerMobEatReturnPending", true);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        experience.load(tag);
        playerExternalEquipmentMask = tag.getInt(PLAYER_EXTERNAL_EQUIPMENT_MASK_TAG) & EXTERNAL_SLOTS;
        survivalInitialized = tag.getBoolean("PlayerMobSurvivalInit");
        starterFoodGiven = tag.getBoolean("PlayerMobStarterFoodGiven");
        eatRestartCooldown = Math.max(0, tag.getInt("PlayerMobEatCooldown"));
        summonPotency = tag.contains("SummonPotency") ? Math.max(0, tag.getInt("SummonPotency")) : 0;
        this.setArcaneScroll(tag.getBoolean("PlayerMobArcaneScroll"));
        ItemStack flag=ItemStack.of(tag.getCompound("SupremeCommandBanner"));
        commandBanner.setItem(0,flag.getItem() instanceof net.minecraft.world.item.BannerItem?flag.copyWithCount(1):ItemStack.EMPTY);
        servantStorage.clearContent();
        if (tag.contains("PlayerMobItems", Tag.TAG_LIST)) {
            ListTag items = tag.getList("PlayerMobItems", Tag.TAG_COMPOUND);
            for (int i = 0; i < items.size(); i++) {
                CompoundTag itemTag = items.getCompound(i);
                int slot = itemTag.getByte("Slot") & 0xFF;
                ItemStack stack = ItemStack.of(itemTag);
                if (!stack.isEmpty() && slot < servantStorage.getContainerSize()) {
                    servantStorage.setItem(slot, stack);
                }
            }
        }
        weaponSwitch.load(tag);
        wandMode.load(tag);
        recoveringHealth=tag.getBoolean("RecoveringHealth");
        borrowedSlot=-1;
        if(tag.contains("BorrowedWandSlot") && GoetyStaffGuard.isGoetyStaff(getMainHandItem())) {
            int slot=tag.getInt("BorrowedWandSlot");
            if(slot>=0 && slot<getActiveStorageSize()) {
                borrowedSlot=slot;
                borrowedWand=getMainHandItem(); parkedHand=servantStorage.getItem(slot);
                parkedExternal=tag.getBoolean("ParkedHandExternal"); parkedChance=tag.getFloat("ParkedHandChance");
                returnBorrowedWand();
            }
        }
        if (tag.contains("PlayerMobFood", Tag.TAG_COMPOUND)) {
            servantFood.readAdditionalSaveData(tag.getCompound("PlayerMobFood"));
        }
        if (tag.contains("PlayerMobEatStash", Tag.TAG_COMPOUND)) {
            eatWeaponStash = ItemStack.of(tag.getCompound("PlayerMobEatStash"));
            eatWeaponExternal=tag.getBoolean("PlayerMobEatExternal") || (!tag.getBoolean("PlayerMobHandSources") && GoetyStaffGuard.isGoetyStaff(eatWeaponStash));
            eatReturnPending = !eatWeaponStash.isEmpty() && tag.getBoolean("PlayerMobEatReturnPending");
            eatingBite = !eatWeaponStash.isEmpty() && !eatReturnPending;
        } else {
            eatWeaponStash = ItemStack.EMPTY;
            eatReturnPending = false;
            eatWeaponExternal = false;
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack equipped = getItemBySlot(slot);
            if (equipped.isEmpty() || RingServantGear.isRingGear(equipped) || isNoDrop(equipped)) {
                continue;
            }
            boolean legacyGuaranteedHand = slot.getType() == EquipmentSlot.Type.HAND
                    && getEquipmentDropChance(slot) > 1.0F;
            boolean external = wasExternalEquipment(slot) || legacyGuaranteedHand;
            boolean legacyExternalWand = slot.getType() == EquipmentSlot.Type.HAND
                    && !tag.getBoolean("PlayerMobHandSources") && GoetyStaffGuard.isGoetyStaff(equipped);
            if (external || legacyExternalWand) {
                markExternalEquipment(slot);
                if (!hasArcaneScroll()) {
                    setGuaranteedDrop(slot);
                }
            }
        }
        if (hasArcaneScroll()) {
            lockArcaneEquipmentDrops();
        }
        lastExhaustX = getX();
        lastExhaustZ = getZ();
    }


    /**
     * 仪式与聚晶共享同一个上限：返回与聚晶召唤同一个 config 值，
     * 这样祭坛仪式和聚晶不会再各走各的（仪式默认是硬编码 64）。
     */
    @Override
    public int getSummonLimit(net.minecraft.world.entity.LivingEntity owner) {
        return PlayerMobFocusConfig.SUMMON_LIMIT.get();
    }
}
