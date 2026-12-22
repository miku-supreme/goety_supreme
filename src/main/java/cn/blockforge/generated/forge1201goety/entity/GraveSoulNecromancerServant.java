package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.compat.SummonCapUtil;
import cn.blockforge.generated.goetysupreme.data.GraveSoulHauntLedger;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.state.BlockState;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.neutral.AbstractCairnNecromancer;
import com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer;
import com.Polarice3.Goety.common.items.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import com.Polarice3.Goety.common.entities.ai.AvoidTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.item.GraveSoulNecromancerSoulJarItem;
import cn.blockforge.generated.goetysupreme.util.ServantFeedHeal;
import net.minecraft.world.item.Items;

/** 墓灵死灵法师仆从。模型和动画对应 Downloads 中提供的孩子王资源。 */
public class GraveSoulNecromancerServant extends AbstractCairnNecromancer {
    /** 灵魂罐可升级到的最高等级，改由 GraveSoulNecromancerServantConfig 提供（用户 2026-12-08）。 */
    public static int maxGraveLevel() {
        return cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.MAX_GRAVE_LEVEL.get();
    }

    /** 同时存在的墓灵上限，改由 GraveSoulNecromancerServantConfig 提供（用户 2026-12-08）。 */
    public static int maxHaunts() {
        return cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.MAX_HAUNTS.get();
    }
    public static final float BASE_MODEL_SCALE = 1.25F;
    public static final float MODEL_SCALE_PER_LEVEL = 0.15F;
    // 静止姿态八个方块的完整顶点外框；尾尖旋转0.1745弧度后的最大Y为13.891435。
    // 原始导出坐标含根Y=24，皇冠最高点Y=-3，双臂/持球的横向跨度为13.6。
    public static final float MODEL_BOTTOM_PX = 13.891435F;
    public static final float MODEL_WIDTH = 13.6F / 16.0F;
    public static final float MODEL_HEIGHT = (MODEL_BOTTOM_PX + 3.0F) / 16.0F;
    private static final EntityDataAccessor<Integer> GRAVE_LEVEL =
            SynchedEntityData.defineId(GraveSoulNecromancerServant.class, EntityDataSerializers.INT);
    /** 原地不动时「警觉」动画的剩余刻数（>0 时客户端播 ALERT）。 */
    private static final EntityDataAccessor<Integer> DATA_ALERT_TICKS =
            SynchedEntityData.defineId(GraveSoulNecromancerServant.class, EntityDataSerializers.INT);
    /** ALERT 动画总长 3.5s = 70 刻（GraveSoulNecromancerAnimation.ALERT）。 */
    public static final int ALERT_ANIMATION_TICKS = 70;
    public final net.minecraft.world.entity.AnimationState alertAnimationState =
            new net.minecraft.world.entity.AnimationState();
    private int alertCooldown = 100;
    // 菈提供的扔球动画1.0秒、召唤孩子动画1.7917秒，转换为完整服务端tick。
    private static final int ATTACK_ANIMATION_TICKS = 20;
    private static final int ATTACK_RELEASE_TICK = 10;
    private static final int SUMMON_ANIMATION_TICKS = 36;
    // 召唤孩子在0.75秒的抬手落点生成，原动画关键帧不缩短。
    private static final int SUMMON_RELEASE_TICK = 15;

    public GraveSoulNecromancerServant(EntityType<? extends GraveSoulNecromancerServant> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH,
                        cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.MAX_HEALTH.get())
                .add(Attributes.ATTACK_DAMAGE,
                        cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.ATTACK_DAMAGE.get())
                .add(Attributes.ARMOR,
                        cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.ARMOR.get())
                .add(Attributes.ARMOR_TOUGHNESS,
                        cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.ARMOR_TOUGHNESS.get())
                .add(Attributes.MOVEMENT_SPEED,
                        cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.MOVEMENT_SPEED.get())
                .add(Attributes.FLYING_SPEED,
                        cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.FLYING_SPEED.get())
                .add(Attributes.FOLLOW_RANGE,
                        cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.FOLLOW_RANGE.get())
                .add(Attributes.KNOCKBACK_RESISTANCE,
                        cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.KNOCKBACK_RESISTANCE.get());
    }

    /** 完整沿用Goety普通墓灵的摔落免疫、亡灵类别与无重力方法。 */
    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    /**
     * 悬浮生物不该有落地音效与摔落粒子（Goety Haunt 因为悬停位移不累积 fallDistance 自然不触发；
     * 我们的 travel 有垂直分量会触发，所以直接关掉，效果与 Haunt 一致）。
     */
    @Override
    protected void playBlockFallSound() {
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround,
            net.minecraft.world.level.block.state.BlockState state, BlockPos pos) {
    }

    @Override
    public net.minecraft.world.entity.MobType getMobType() {
        return net.minecraft.world.entity.MobType.UNDEAD;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public void setCommandPosEntity(LivingEntity target) {
        super.setCommandPosEntity(target);
        // 魔杖内命令聚晶实际走此入口；接近巨像边缘时即可绑定。
        cn.blockforge.generated.goetysupreme.event.GraveSoulBindingEvents.tryBindCommand(this);
    }

    @Override
    public void commandMode() {
        // 必须先于父类的到点/卡路清目标流程；不能要求走进巨像中心。
        if (!cn.blockforge.generated.goetysupreme.event.GraveSoulBindingEvents.tryBindCommand(this)) {
            super.commandMode();
        }
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        // 与 Goety Haunt 的 createNavigation 对齐：飞行导航必须覆写 isStableDestination，
        // 否则寻路算不出「稳定落点」，闲逛/跟随/接近全都会原地不动。
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level) {
            @Override
            public boolean isStableDestination(BlockPos blockPos) {
                return !this.level.getBlockState(blockPos.below()).isAir();
            }
        };
        navigation.setCanOpenDoors(true);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(GRAVE_LEVEL, 0);
        this.entityData.define(DATA_ALERT_TICKS, 0);
    }

    /** 与Goety普通墓灵使用同一完整飞行移动，避免无重力实体仍套地面阻尼。 */
    @Override
    public void travel(Vec3 travelVector) {
        if (this.isEffectiveAi() || this.isControlledByLocalInstance()) {
            if (this.isInWater()) {
                this.moveRelative(0.02F, travelVector);
                this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(0.8F));
            } else if (this.isInLava()) {
                this.moveRelative(0.02F, travelVector);
                this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(0.5D));
            } else {
                this.moveRelative(this.getSpeed(), travelVector);
                this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale((double) 0.9F));
            }
        }
        this.calculateEntityAnimation(false);
    }

    @Override
    public void followGoal() {
        // 与 Goety Haunt 完全一致：跟随放 8 号（和 WanderGoal 同优先级）、20 格才跟。
        // 原来放 5 号 + 10 格，主人站在 10 格外就永远跟随，闲逛 goal 根本轮不到。
        this.goalSelector.addGoal(8, new Summoned.FollowOwnerGoal<>(this, this.getFollowSpeed(), 20.0F, 2.0F) {
            @Override
            public boolean m_8036_() {
                return !GraveSoulNecromancerServant.this.isStaying() && super.m_8036_();
            }

            @Override
            public boolean m_8045_() {
                return !GraveSoulNecromancerServant.this.isStaying() && super.m_8045_();
            }
        });
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (this.isStaying()) {
                this.getNavigation().stop();
                this.setDeltaMovement(Vec3.ZERO);
            }
            this.tickAlert();
        }
    }

    /**
     * 「原地不动时偶尔警觉」：只有彻底静止（无目标、不在施法/扔球、导航结束、水平速度为 0）
     * 才累计冷却；冷却到了播一次 {@link #ALERT_ANIMATION_TICKS} 刻的 ALERT，其余时间走 IDLE。
     * 与 Goety 死灵法师的 idle/alert 区分一致。
     */
    private void tickAlert() {
        int alert = this.entityData.get(DATA_ALERT_TICKS);
        if (alert > 0) {
            this.entityData.set(DATA_ALERT_TICKS, alert - 1);
            return;
        }
        boolean settled = !this.isStaying() && this.getTarget() == null
                && !this.isSpellCasting() && !this.isShooting()
                && this.getNavigation().isDone()
                && this.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4D;
        if (!settled) {
            this.alertCooldown = 100;
            return;
        }
        if (--this.alertCooldown <= 0) {
            this.entityData.set(DATA_ALERT_TICKS, ALERT_ANIMATION_TICKS);
            this.alertCooldown = 200 + this.getRandom().nextInt(200);
        }
    }

    /** 客户端渲染用：当前是否在播 ALERT。 */
    public boolean isAlerting() {
        return this.entityData.get(DATA_ALERT_TICKS) > 0;
    }

    @Override
    public void registerGoals() {
        this.goalSelector.addGoal(1, new GraveSoulSummonGoal());
        // 参数原样来自AbstractNecromancer.avoidGoal；施法或扔球期间不允许避敌抢移动。
        this.goalSelector.addGoal(2, new AvoidTargetGoal.AvoidRadiusGoal<LivingEntity>(
                this, LivingEntity.class, 2, 4, 4, 1.0D, 1.2D) {
            @Override
            public boolean canUse() {
                return !GraveSoulNecromancerServant.this.isStaying()
                        && !GraveSoulNecromancerServant.this.isSpellCasting()
                        && !GraveSoulNecromancerServant.this.isShooting() && super.m_8036_();
            }

            @Override
            public boolean canContinueToUse() {
                return !GraveSoulNecromancerServant.this.isStaying()
                        && !GraveSoulNecromancerServant.this.isSpellCasting()
                        && !GraveSoulNecromancerServant.this.isShooting() && super.m_8045_();
            }
        });
        this.goalSelector.addGoal(3, new GraveSoulRangedGoal(this));
        this.goalSelector.addGoal(8, new Summoned.WanderGoal<>(this, 1.0D, 10) {
            @Override
            public boolean m_8036_() {
                return !GraveSoulNecromancerServant.this.isStaying() && super.m_8036_();
            }

            @Override
            public boolean canContinueToUse() {
                return !GraveSoulNecromancerServant.this.isStaying() && super.canContinueToUse();
            }
        });
        // 闲逛本身走 8 号 WanderGoal（与 Haunt 同款写法）；见 followGoal()：跟随也放 8，
        // 否则优先级 5 的 FollowOwnerGoal 会一直抢到 MOVE，导致永远不闲逛。
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.followGoal();
        this.ownerHurtGoals();
        this.targetRetaliateGoal();
        this.targetSelectGoal();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.HAUNT_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.HAUNT_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.HAUNT_HURT.get();
    }

    @Override
    protected SoundEvent getStepSound() {
        return ModSounds.HAUNT_FLY.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
    }

    @Override
    protected float nextStep() {
        return this.moveDist + 2.0F;
    }

    @Override
    public SoundEvent getLaughSound() {
        // 墓灵没有死灵法师的笑声音效；施法成功声由召唤Goal播放。
        return null;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GraveSoulLevel", this.getNecroLevel());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        boolean hasHealth = tag.contains("Health", CompoundTag.TAG_ANY_NUMERIC);
        float savedHealth = hasHealth ? tag.getFloat("Health") : this.getHealth();
        super.readAdditionalSaveData(tag);
        this.setNecroLevel(tag.getInt("GraveSoulLevel"));
        if (hasHealth) {
            this.setHealth(Math.max(0.0F, Math.min(savedHealth, this.getMaxHealth())));
        }
    }

    @Override
    public void setConfigurableAttributes() {
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH),
                cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.MAX_HEALTH.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR),
                cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.ARMOR.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE),
                cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.ATTACK_DAMAGE.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MOVEMENT_SPEED),
                cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.MOVEMENT_SPEED.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.FLYING_SPEED),
                cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.FLYING_SPEED.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.FOLLOW_RANGE),
                cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.FOLLOW_RANGE.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.KNOCKBACK_RESISTANCE),
                cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig.KNOCKBACK_RESISTANCE.get());
    }

    @Override
    public int getNecroLevel() {
        return this.entityData.get(GRAVE_LEVEL);
    }

    public float modelScale() {
        return BASE_MODEL_SCALE + MODEL_SCALE_PER_LEVEL * Math.max(0, this.getNecroLevel());
    }

    @Override
    public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        float scale = this.modelScale();
        return net.minecraft.world.entity.EntityDimensions.scalable(MODEL_WIDTH * scale, MODEL_HEIGHT * scale);
    }

    @Override
    protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose,
            net.minecraft.world.entity.EntityDimensions size) {
        // 身体中心在原始模型Y=5；矩阵对齐后相对底部的眼高使用同一坐标。
        return (MODEL_BOTTOM_PX - 5.0F) / 16.0F * this.modelScale();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (GRAVE_LEVEL.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public void setNecroLevel(int level) {
        int clamped = Math.max(0, Math.min(maxGraveLevel(), level));
        this.entityData.set(GRAVE_LEVEL, clamped);
        this.entityData.set(AbstractNecromancer.LEVEL, clamped);
        if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
            double health = switch (clamped) {
                case 1 -> 45.0D;
                case 2 -> 75.0D;
                default -> 30.0D;
            };
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
            this.setHealth((float) health);
        }
    }

    @Override
    public float getAttackSpeed() {
        return 1.0F;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (cn.blockforge.generated.goetysupreme.item.UniversalSoulJarItem.tryFeed(this, player, stack, hand)
                || GraveSoulNecromancerSoulJarItem.tryFeed(this, player, stack, hand)) {
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        // 与其他死灵法师一致（照 AbstractReaperNecromancer.healFromSoulJar：
        // 灵魂罐喂食 = 消耗 1 个 + 回满血 + 24 颗灵魂粒子）。升级优先，满级后才走这里。
        if (this.getTrueOwner() == player && this.getHealth() < this.getMaxHealth()
                && stack.is(cn.blockforge.generated.goetysupreme.GeneratedMod.MINI_GRAVE_SOUL_JAR.get())) {
            if (!this.level().isClientSide) {
                this.healFromMiniGraveJar(player, stack);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (this.getTrueOwner() == player && stack.is(Items.BONE) && this.getHealth() < this.getMaxHealth()) {
            if (!this.level().isClientSide) {
                ServantFeedHeal.feed(this, player, stack, 2.0F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        // 空手右键：主动让它进入「亡灵待机」并释放召唤（照 AbstractNecromancer:529-538 的同款写法）。
        if (this.getTrueOwner() == player && hand == InteractionHand.MAIN_HAND && stack.isEmpty()) {
            if (!this.level().isClientSide) {
                if (this.idleSpellCool <= 0 && this.getSpellCooldown() <= 0) {
                    this.setUndeadIdle(true);
                } else {
                    this.playLaughSound();
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        // 这里故意不调用 AbstractNecromancer.mobInteract：墓灵死灵法师不接受 Goety 焦点晶体。
        // 注意：不要在这里加「空手右键切换 setStaying」——Goety 的 AbstractNecromancer 空手右键
        // 是 setUndeadIdle（亡灵待机放技能），Summoned 也没有 mobInteract；之前那段待命切换
        // 是自造的，会让仆从莫名其妙原地待命（用户 2026-12-08 指出）。
        return InteractionResult.PASS;
    }

    /** 迷你墓灵魂罐喂食：消耗 1 个、回满血、灵魂粒子 + 墓灵音效（照收割者死灵法师的灵魂罐口径）。 */
    private void healFromMiniGraveJar(Player player, ItemStack stack) {
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        this.setHealth(this.getMaxHealth());
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL,
                    this.getX(), this.getY() + this.getBbHeight() * 0.6D, this.getZ(),
                    24, 0.5D, 0.7D, 0.5D, 0.02D);
        }
        this.playSound(ModSounds.HAUNT_AMBIENT.get(), 1.0F, 0.8F);
    }

    public void performRangedAttack(LivingEntity target, float power) {
        if (this.level().isClientSide || target == null) {
            return;
        }
        Vec3 direction = target.getEyePosition().subtract(this.getEyePosition()).normalize();
        int shots = 1 + this.getNecroLevel();
        for (int i = 0; i < shots; ++i) {
            Vec3 shot = direction;
            if (shots > 1) {
                double spread = (i - (shots - 1) * 0.5D) / 10.0D;
                shot = direction.add(spread, 0.0D, spread).normalize();
            }
            HauntSoulBolt bolt = new HauntSoulBolt(this, shot.x * 1.25D, shot.y * 1.25D, shot.z * 1.25D, this.level());
            bolt.setPos(this.getX() + shot.x * 0.5D, this.getEyeY() - 0.2D, this.getZ() + shot.z * 0.5D);
            bolt.setExtraDamage((float) (cn.blockforge.generated.goetysupreme.config.GraveSoulNecromancerServantConfig
                    .BOLT_EXTRA_DAMAGE_PER_LEVEL.get() * (1 + this.getNecroLevel())));
            bolt.setNecro(true);
            if (this.level().addFreshEntity(bolt)) {
                com.Polarice3.Goety.utils.SoundUtil.playSoulBolt(this);
            }
        }
        this.swing(InteractionHand.MAIN_HAND);
    }

    private int hauntCount(ServerLevel server) {
        int count = GraveSoulHauntLedger.get(server).count(this.getUUID());
        if (count >= maxHaunts()) return count;
        // 旧包未记召唤者，不能擅自删掉或改主人；同主人已加载的旧墓灵仍占补充名额。
        for (ServerLevel dimension : server.getServer().getAllLevels()) {
            for (Entity entity : dimension.getAllEntities()) {
                if (entity.isAlive() && entity.getType() == com.Polarice3.Goety.common.entities.ModEntityType.HAUNT.get()
                        && !entity.getPersistentData().hasUUID(GraveSoulHauntLedger.SUMMONER_TAG)
                        && entity instanceof IOwned owned && owned.getTrueOwner() == this.getTrueOwner()) {
                    ++count;
                    if (count >= maxHaunts()) return count;
                }
            }
        }
        return count;
    }

    private void summonHaunts() {
        if (!(this.level() instanceof ServerLevel server) || this.getTrueOwner() == null) {
            return;
        }
        GraveSoulHauntLedger ledger = GraveSoulHauntLedger.get(server);
        int toSummon = Math.max(0, maxHaunts() - this.hauntCount(server));
        for (int i = 0; i < toSummon; ++i) {
            Summoned summoned = com.Polarice3.Goety.common.entities.ModEntityType.HAUNT.get().create(server);
            if (summoned == null) continue;
            // 用户口径（2026-12-07）：墓灵死法召出来的墓灵，主人是它自己，不是背后的玩家。
            summoned.setTrueOwner(this);
            BlockPos pos = BlockFinder.SummonRadius(this.blockPosition(), summoned, server);
            summoned.moveTo(pos, this.getYRot(), this.getXRot());
            if (!server.noCollision(summoned) || server.containsAnyLiquid(summoned.getBoundingBox())) continue;
            if (MobsConfig.NecromancerSummonsLife.get()) {
                summoned.setLimitedLife(MobUtil.getSummonLifespan(server));
            }
            summoned.setPersistenceRequired();
            summoned.finalizeSpawn(server, server.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null, null);
            SummonCapUtil.markDirectSummon(summoned, this);
            summoned.getPersistentData().putUUID(GraveSoulHauntLedger.SUMMONER_TAG, this.getUUID());
            if (!ledger.register(this.getUUID(), summoned.getUUID())) break;
            if (server.addFreshEntity(summoned)) {
                server.sendParticles(com.Polarice3.Goety.client.particles.ModParticleTypes.MAGIC_RUNES.get(),
                        summoned.getX(), summoned.getY() + 1.0F, summoned.getZ(),
                        0, 0.24F, 0.0F, 1.0F, 1.0);
                ServerParticleUtil.summonUndeadParticles(server, summoned);
            } else {
                ledger.release(this.getUUID(), summoned.getUUID());
            }
        }
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource cause) {
        this.graveSoulJar();
        super.die(cause);
    }

    @Override
    public void soulJar() {
    }

    private void graveSoulJar() {
        if (cn.blockforge.generated.goetysupreme.util.GreenSmithSoulJarGuard.shouldBlockSoulJar(this)
                || !(this.getTrueOwner() instanceof Player player)) {
            return;
        }
        ItemStack emptyJar = ItemStack.EMPTY;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.EMPTY_SOUL_JAR.get())) {
                emptyJar = stack;
                break;
            }
        }
        if (emptyJar.isEmpty()) {
            return;
        }
        if (!player.getAbilities().instabuild) {
            emptyJar.shrink(1);
        }
        ItemStack jar = new ItemStack(GeneratedMod.MINI_GRAVE_SOUL_JAR.get());
        GraveSoulNecromancerSoulJarItem.storeNecromancer(this, jar, player);
        if (!player.getInventory().add(jar)) {
            player.drop(jar, false, true);
        }
    }

    public static boolean isGraveSoulNecromancer(LivingEntity entity) {
        return entity instanceof GraveSoulNecromancerServant;
    }

    private static final class GraveSoulRangedGoal extends Goal {
        private final GraveSoulNecromancerServant mob;
        private int attackTime;
        private int seeTime;

        private GraveSoulRangedGoal(GraveSoulNecromancerServant mob) {
            this.mob = mob;
            this.setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.mob.getTarget() != null && this.mob.getTarget().isAlive()
                    && !this.mob.isSpellCasting();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.attackTime = 0;
            this.seeTime = 0;
        }

        @Override
        public void stop() {
            this.attackTime = 0;
            this.seeTime = 0;
            this.mob.setShooting(false);
            this.mob.setAnimationState(IDLE);
            this.mob.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = this.mob.getTarget();
            if (target == null || !target.isAlive() || this.mob.isSpellCasting()) return;
            double distanceSqr = this.mob.distanceToSqr(target);
            boolean visible = this.mob.getSensing().hasLineOfSight(target);
            this.seeTime = visible ? this.seeTime + 1 : 0;
            this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (this.mob.isStaying()) {
                this.mob.getNavigation().stop();
                this.mob.setDeltaMovement(Vec3.ZERO);
                if (distanceSqr > 256.0D || !visible) {
                    this.attackTime = 0;
                    this.mob.setShooting(false);
                    this.mob.setAnimationState(IDLE);
                    return;
                }
            } else if (distanceSqr <= 256.0D && this.seeTime >= 5) {
                this.mob.getNavigation().stop();
            } else {
                this.mob.getNavigation().moveTo(target, 1.0D);
            }
            if (this.attackTime <= 0) {
                if (!visible || distanceSqr > 256.0D) return;
                this.attackTime = ATTACK_ANIMATION_TICKS;
                this.mob.setShooting(true);
                this.mob.setAnimationState(ATTACK);
            }
            --this.attackTime;
            // 扔球动画在0.5秒出手；召唤生成帧仍单独使用SUMMON_RELEASE_TICK。
            if (this.attackTime == ATTACK_ANIMATION_TICKS - ATTACK_RELEASE_TICK && visible) {
                this.mob.performRangedAttack(target, 1.0F);
            }
            if (this.attackTime <= 0) {
                this.mob.setShooting(false);
                this.mob.setAnimationState(IDLE);
            }
        }
    }

    private final class GraveSoulSummonGoal extends SummoningSpellGoal {
        private GraveSoulSummonGoal() {
            this.setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = GraveSoulNecromancerServant.this.getTarget();
            // 与本工程GoetyNecromancerSummoningSpellMixin一致，不要求先走进12格。
            return target != null && target.isAlive()
                    && GraveSoulNecromancerServant.this.getTrueOwner() != null
                    && !GraveSoulNecromancerServant.this.isShooting()
                    && !GraveSoulNecromancerServant.this.isSpellCasting()
                    && GraveSoulNecromancerServant.this.getSpellCooldown() <= 0
                    && GraveSoulNecromancerServant.this.level() instanceof ServerLevel server
                    && GraveSoulNecromancerServant.this.hauntCount(server) < maxHaunts();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = GraveSoulNecromancerServant.this.getTarget();
            return this.spellTime > 0 && GraveSoulNecromancerServant.this.isAlive()
                    && GraveSoulNecromancerServant.this.getTrueOwner() != null
                    && target != null && target.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            // 本工程直接编译SRG版Goety，显式调用其start，避免命中Goal空实现。
            super.m_8056_();
            GraveSoulNecromancerServant.this.setShooting(false);
            GraveSoulNecromancerServant.this.getNavigation().stop();
            // 与工程现有战斗召唤口径一致：起手进入Goety的SUMMON_TICK冷却，存档由父类保存。
            GraveSoulNecromancerServant.this.setSpellCooldown(this.getCastingInterval());
        }

        @Override
        public void stop() {
            int remaining = GraveSoulNecromancerServant.this.getSpellCooldown();
            super.m_8041_();
            GraveSoulNecromancerServant.this.setSpellCooldown(remaining);
            GraveSoulNecromancerServant.this.setNecromancerSpellType(NecromancerSpellType.NONE);
        }

        @Override
        public void tick() {
            LivingEntity target = GraveSoulNecromancerServant.this.getTarget();
            if (target != null) {
                GraveSoulNecromancerServant.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
            // 沿用SummoningSpellGoal的倒计时与单次落点；不进入公共聚晶额外召唤Mixin。
            --this.spellTime;
            if (this.spellTime == this.timeToCast()) {
                GraveSoulNecromancerServant.this.playSound(this.getCastSound(), 1.0F, 1.0F);
                this.castSpell();
                GraveSoulNecromancerServant.this.setNecromancerSpellType(NecromancerSpellType.NONE);
            }
        }

        @Override
        protected void castSpell() {
            GraveSoulNecromancerServant.this.summonHaunts();
        }

        @Override
        protected int getCastingTime() {
            return SUMMON_ANIMATION_TICKS;
        }

        @Override
        protected int timeToCast() {
            return SUMMON_ANIMATION_TICKS - SUMMON_RELEASE_TICK;
        }

        @Override
        protected SoundEvent getCastSound() {
            return ModSounds.HAUNT_AMBIENT.get();
        }

        @Override
        protected NecromancerSpellType getNecromancerSpellType() {
            return NecromancerSpellType.ZOMBIE;
        }
    }
}
