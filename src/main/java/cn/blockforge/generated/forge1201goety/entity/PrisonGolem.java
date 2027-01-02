package cn.blockforge.generated.goetysupreme.entity;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.client.particles.SmashParticleOption;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import cn.blockforge.generated.goetysupreme.config.GolemServantConfig;
import cn.blockforge.generated.goetysupreme.entity.AbstractGolemServant;
import cn.blockforge.generated.goetysupreme.util.AstralSetDropin;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.renderer.GolemClips;
import cn.blockforge.generated.goetysupreme.event.GolemConstructionEvents;
import cn.blockforge.generated.goetysupreme.util.GolemMolds;
import cn.blockforge.generated.goetysupreme.entity.IronGolemServant;
import cn.blockforge.generated.goetysupreme.event.MobilePrisonBindingEvents;
import cn.blockforge.generated.goetysupreme.entity.MobilePrisonBlockEntity;
import cn.blockforge.generated.goetysupreme.entity.PrisonGolem;
import cn.blockforge.generated.goetysupreme.renderer.PrisonGolemRenderer;

public class PrisonGolem extends AbstractGolemServant {

    public static final int VARIANT_RED = 0;
    public static final int VARIANT_PINK = 1;

    public static final float SCALE = 1.25F;

    public static final int ATTACK_VARIANT_SWEEP = 0;

    public static final int ATTACK_VARIANT_SMASH = 1;

    /**
     * 翻新后的「横扫攻击」动画 1.25 秒 = 25 tick，arm0 在第 10 tick（0.5 秒）挥出。
     *
     * <p>动作时长原来取 25（1:1 播放，1.25 秒），用户 2026-11-29 要求适当加速：
     * 旧版横扫是 27 tick 的 clip 用 17 tick 播完（约 1.59 倍速），这里取 20 tick，
     * 即 25/20 = 1.25 倍速——比旧版缓和，但明显快于原来的 1:1。</p>
     */
    public static final int PRISON_SWEEP_LENGTH = 20;

    /**
     * 翻新后的「下砸攻击」动画 1.8333 秒 ≈ 36.67 tick，取整 37。
     * 取动画长度本身而不是再加余量：动作时长比动画长的话，
     * elapsed 最多只到 attackTicks-1，末尾会永远差一截播不完（用户 2026-11-24）。
     */
    public static final int PRISON_SMASH_LENGTH = 37;

    /**
     * 砸地帧：动画第 1.0833 秒 = 21.666 tick。
     *
     * <p>判定走 {@code attackReached(int tick)}，条件是
     * {@code attackAnimationTicks - attackAnimationTick >= tick}，即「已经过了 tick 帧」；
     * 而 setupAnim 里 {@code tick = elapsed * clip.lengthTicks / attackTicks}，
     * 这里两者都是 37，比例 1:1，所以判定值就是动画自身的 tick 数。
     * 21.666 取 22：第一次成立时已经落到 22 帧，砸地帧确实过去了。</p>
     */
    public static final int PRISON_SMASH_IMPACT = 22;

    /**
     * 横扫命中帧：动画第 0.5 秒 = 10 tick，占 25 tick clip 的 40%。
     * 动作时长缩到 20 tick 后按同一比例取 8 刻，命中时刻仍是挥臂最低点。
     */
    public static final int PRISON_SWEEP_IMPACT = 8;

    public static final double SMASH_CHANCE_PERCENT = 30.0D;

    public static final int SWEEP_STREAK_BEFORE_SMASH = 3;

    public static final double SWEEP_FORWARD_OFFSET = 1.0D;

    public static final double SWEEP_RADIUS = 2.0D;

    public static final double SWEEP_REACH = SWEEP_FORWARD_OFFSET + SWEEP_RADIUS;

    public static final double SWEEP_VERTICAL_RADIUS = 3.0D;

    public static final double SMASH_RADIUS = 3.0D;

    public static final double SMASH_FORWARD_OFFSET = AbstractGolemServant.GRAVE_SLAM_FORWARD_OFFSET;

    public static final double SWEEP_KNOCKBACK = 0.4D;

    public static final double SMASH_KNOCKBACK = 1.3D;

    public static final double SMASH_LAUNCH = AbstractGolemServant.SLAM_LAUNCH;

    public static final double SMASH_MAX_HEALTH_DAMAGE_PERCENT = 6.0D;

    public static final float SMASH_BONUS_DAMAGE = 5.0F;

    public static final float FLOOR_BONUS = 2.0F;

    private static final double SHOCKWAVE_RADIUS = 4.0D;

    private static final int SHOCKWAVE_COLOR = 0xE8452A;

    private int attackVariant = ATTACK_VARIANT_SWEEP;

    private int sweepStreak;

    private boolean attackImpactDone;

    private Entity pendingCaptureTarget;

    // 仅监狱傀儡接受显式敌对状态；普通玩家召唤仍默认友好。
    private boolean prisonHostile;

    @Override
    public void setHostile(boolean hostile) {
        prisonHostile = hostile;
    }

    @Override
    public boolean isHostile() {
        return prisonHostile;
    }

    @Override
    public void checkHostility() {
        if (level().isClientSide) return;
        var owner = getTrueOwner();
        if (owner instanceof net.minecraft.world.entity.monster.Enemy
                || (owner instanceof com.Polarice3.Goety.api.entities.IOwned owned && owned.isHostile())) {
            setHostile(true);
        } else if (owner instanceof net.minecraft.world.entity.player.Player) {
            setHostile(false);
        }
    }

    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(PrisonGolem.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SUMMON_TICK =
            SynchedEntityData.defineId(PrisonGolem.class, EntityDataSerializers.INT);

    public static final int SUMMON_TICKS = 60;
    public static final int WAKE_TICKS = 65, DEPLOY_TICKS = 52;
    private static final EntityDataAccessor<Integer> DATA_ACTION =
            SynchedEntityData.defineId(PrisonGolem.class, EntityDataSerializers.INT);
    private final java.util.Set<java.util.UUID> detectors = new java.util.HashSet<>();
    private int deployCooldown, deployLeft, deployed;
    // 沿用 Goety AbstractNecromancer.SummonZombieSpell 的范围和归属判定。
    // UUID 仅维护宿主销毁联动；旧档、已卸载探测器不占本次召唤额度。
    private int activeDetectors() {
        return level().getEntitiesOfClass(PrisonDetector.class, getBoundingBox().inflate(64.0D, 16.0D, 64.0D),
                detector -> detector.isAlive() && detector.getTrueOwner() == this).size();
    }

    private boolean deploymentReady(){
        var target=getTarget();
        return prisonAction()==0 && !isSummoning() && !isAttackAnimating() && deployCooldown<=0
                && target!=null && target.isAlive() && canAttack(target) && activeDetectors()<6;
    }
    private boolean legacyDeployment;
    private static final EntityDataAccessor<CompoundTag> CIRCLES =
            SynchedEntityData.defineId(PrisonGolem.class,EntityDataSerializers.COMPOUND_TAG);
    public static final int WINDUP=cn.blockforge.generated.goetysupreme.util.ExtraSummonWindup.TICKS;
    public Vec3 circleAt(int due){
        var data=entityData.get(CIRCLES);
        String key=Integer.toString(due);
        if(!data.contains(key))return null;
        var p=data.getCompound(key);
        return new Vec3(p.getDouble("x"),p.getDouble("y"),p.getDouble("z"));
    }
    boolean overlapsCircle(Vec3 position,float width){
        for(int due=28;due<=DEPLOY_TICKS;due+=4){
            Vec3 other=circleAt(due);
            if(other!=null && position.distanceToSqr(other)<width*width)return true;
        }
        return false;
    }
    private void updateCircles(ServerLevel server,int elapsed){
        if(elapsed%4!=0)return;
        var data=entityData.get(CIRCLES);
        Vec3 point=circleAt(elapsed);
        if(elapsed>=28 && deployLeft>0 && activeDetectors()<6){
            // 兼容旧存档在前摇结束前保存的召唤；新阵位不可用时不在别处瞬移出生。
            if(legacyDeployment && point==null && data.isEmpty())point=PrisonDetector.prepare(server,this);
            var detector=point==null?null:PrisonDetector.spawn(server,this,point);
            if(detector!=null){detectors.add(detector.getUUID());--deployLeft;++deployed;}
        }
        int due=elapsed+WINDUP;
        if(data.contains(Integer.toString(elapsed))){
            data=data.copy();data.remove(Integer.toString(elapsed));entityData.set(CIRCLES,data);
        }
        if(due<28 || due>DEPLOY_TICKS || data.size()>=deployLeft)return;
        Vec3 next=PrisonDetector.prepare(server,this);
        if(next==null)return;
        var pos=new CompoundTag();pos.putDouble("x",next.x);pos.putDouble("y",next.y);pos.putDouble("z",next.z);
        data=data.copy();data.put(Integer.toString(due),pos);entityData.set(CIRCLES,data);
    }
    private void handRay(ServerLevel server,double x,double z){
        // 原始召唤动画第12刻的双手末端，模型像素转为世界坐标。
        var offset=new Vec3(x,0,-z).scale(SCALE/16D).yRot(-yBodyRot*Mth.DEG_TO_RAD);
        ServerParticleUtil.sendGodRay(server,getX()+offset.x,com.Polarice3.Goety.utils.BlockFinder.moveDownToGround(this),
                getZ()+offset.z,new ColorUtil(deploymentColor()));
    }

    public int prisonAction() { return entityData.get(DATA_ACTION); }

    public void awakenBuilt() {
        entityData.set(DATA_SUMMON_TICK, 0);
        entityData.set(DATA_ACTION, -WAKE_TICKS);
    }

    boolean hasDetector(java.util.UUID id) { return detectors.contains(id); }
    void forgetDetector(java.util.UUID id) { detectors.remove(id); }

    @Override public void onAddedToWorld() {
        super.onAddedToWorld();
        if (level() instanceof net.minecraft.server.level.ServerLevel server && !detectors.isEmpty())
            detectors.removeAll(DetectorLinks.get(server).take(getUUID()));
    }

    @Override public void remove(Entity.RemovalReason reason) {
        if (reason.shouldDestroy() && level() instanceof net.minecraft.server.level.ServerLevel server) {
            for (var id:java.util.Set.copyOf(detectors)) {
                if (server.getEntity(id) instanceof PrisonDetector drone) drone.retire();
                else DetectorLinks.get(server).notify(id,getUUID());
            }
            detectors.clear();
        }
        super.remove(reason);
    }

    private void tickDeployment(net.minecraft.server.level.ServerLevel server) {
        if (deployCooldown > 0) --deployCooldown;
        int action = prisonAction();
        if (action < 0) {
            entityData.set(DATA_ACTION, action + 1);
        } else if (action > 0) {
            int elapsed = DEPLOY_TICKS - action + 1;
            if(elapsed==12){handRay(server,-11.42728096,-8.32878761);handRay(server,11.52446407,-8.4089895);}
            if (elapsed == 27) {
                ServerParticleUtil.windShockwaveParticle(server, new ColorUtil(deploymentColor()),
                        (float)SHOCKWAVE_RADIUS, 0.0F, 12, position().add(0,0.15D,0));
                com.Polarice3.Goety.common.entities.util.CameraShake.cameraShake(level(),position(),25.0F,0.3F,0,20);
            }
            updateCircles(server,elapsed);
            entityData.set(DATA_ACTION, action - 1);
            if (action == 1) {
                playSound(ModSounds.GRAVE_MONSTROSITY_SUMMON_END.get());
                // 整批无有效落点时仅等待原有法阵前摇，防止空耗完整召唤冷却。
                deployCooldown = deployed>0?15*20:WINDUP;
                if(deployed==0)com.mojang.logging.LogUtils.getLogger().debug("监狱傀儡 {} 部署失败：无可用阵位或加入世界被拒绝，计划={}，名册={}",getUUID(),deployLeft,detectors.size());
                deployLeft = 0;
            }
        } else {
            // isCharging 仅表示追击移速，不是技能锁；近战结束后优先部署。
            if(!deploymentReady())return;
            deployed=0;
            deployLeft = Math.min(6 - activeDetectors(), 2 + random.nextInt(2));
            legacyDeployment=false;
            entityData.set(CIRCLES,new CompoundTag());
            entityData.set(DATA_ACTION, DEPLOY_TICKS);
            playSound(ModSounds.GRAVE_MONSTROSITY_SUMMON_START.get());
        }
        getNavigation().stop();
        setDeltaMovement(0, getDeltaMovement().y, 0);
    }

    public int deploymentColor(){return isPink()?0xFF0DF6:0xFF0006;}

    // 只由客户端推进表现时钟；首次跟踪按同步余量定位，后续不让重复包把局部时间拉回去。
    private int visualMode, visualStart;
    public float actionAge(float age) { return Math.max(0, age-visualStart); }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key==DATA_ACTION && level().isClientSide) {
            int remaining=prisonAction(), mode=Integer.signum(remaining);
            if(mode!=visualMode){
                visualMode=mode;
                visualStart=tickCount-(mode<0?WAKE_TICKS+remaining:DEPLOY_TICKS-remaining);
            }
        }
    }

    private final List<PrisonBind> prisonBinds = new ArrayList<>();

    private boolean legacyBindChecked;

    private static final double PRISON_CENSUS_RADIUS = 24.0D;

    private record PrisonBind(BlockPos anchor, String dim) {
    }

    private static final TagKey<EntityType<?>> GOETY_BOSSES =
            TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("goety", "bosses"));
    private static final TagKey<EntityType<?>> GOETY_MINI_BOSSES =
            TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("goety", "mini_bosses"));
    private static final TagKey<EntityType<?>> FORGE_BOSSES =
            TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("forge", "bosses"));

    public PrisonGolem(EntityType<? extends PrisonGolem> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            this.entityData.set(DATA_VARIANT, level.random.nextInt(2));
        }
    }

    public static AttributeSupplier.Builder registerAttributes() {
        return baseAttributes(GolemServantConfig.PRISON);
    }

    @Override
    public GolemServantConfig.Section configSection() {
        return GolemServantConfig.PRISON;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(AstralSetDropin.PRISON_STEEL_BLOCK_ITEM.get())) {
            double amount = GolemServantConfig.PRISON.FEED_HEAL_AMOUNT.get();
            if (amount > 0.0D) {
                LivingEntity owner = getTrueOwner();
                if (owner == null || owner == player) {
                    if (getHealth() < getMaxHealth()) {
                        heal((float) amount);
                        if (!level().isClientSide()) {
                            playSound(SoundEvents.ANVIL_PLACE, 1.0F,
                                    (random.nextFloat() - random.nextFloat()) * 0.2F + 0.9F);
                            if (!player.getAbilities().instabuild) {
                                held.shrink(1);
                            }
                        }
                        return InteractionResult.sidedSuccess(level().isClientSide());
                    }
                    return InteractionResult.PASS;
                }
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public int meleeAnticipationTicks() {
        return (AbstractGolemServant.SWEEP_IMPACT_TICK + AbstractGolemServant.SMASH_IMPACT_TICK) / 2;
    }

    @Override
    public double meleeAnticipationMax() {
        return 2.5D;
    }

    @Override
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(goal -> goal instanceof net.minecraft.world.entity.ai.goal.MeleeAttackGoal);
        this.goalSelector.addGoal(1, new PrisonMeleeGoal(this, 1.0D, true));
    }

    private static final class PrisonMeleeGoal extends net.minecraft.world.entity.ai.goal.MeleeAttackGoal {
        private final PrisonGolem golem;

        PrisonMeleeGoal(PrisonGolem golem, double speed, boolean followTarget) {
            super(golem, speed, followTarget);
            this.golem = golem;
        }

        @Override
        public boolean canUse() {
            return golem.prisonAction()==0 && !golem.isSummoning() && !golem.isAttackAnimating()
                    && (golem.isStaying() ? inReach() : super.canUse());
        }

        @Override
        public boolean canContinueToUse() {
            return golem.prisonAction()==0 && !golem.isSummoning()
                    && (golem.isAttackAnimating() || (golem.isStaying() ? inReach() : super.canContinueToUse()));
        }

        private boolean inReach() {
            var enemy = golem.getTarget();
            return enemy != null && enemy.isAlive() && golem.canAttack(enemy)
                    && meleeGapDistanceSqr(golem, enemy) <= golem.meleeAnticipatedReachSqr(enemy);
        }

        @Override public void start() { if (!golem.isStaying()) super.start(); }

        @Override public void tick() {
            if(golem.deploymentReady()){golem.getNavigation().stop();return;}
            if (!golem.isStaying()) { super.tick(); return; }
            var enemy = golem.getTarget();
            if (enemy != null && inReach() && !golem.isAttackAnimating()) {
                golem.getLookControl().setLookAt(enemy);
                golem.doHurtTarget(enemy);
            }
        }

        @Override
        public void checkAndPerformAttack(net.minecraft.world.entity.LivingEntity target, double distanceSqr) {
            if (golem.isAttackAnimating()) {
                return;
            }
            if (meleeGapDistanceSqr(golem, target) <= golem.meleeAnticipatedReachSqr(target)
                    && this.isTimeToAttack()) {
                golem.doHurtTarget(target);
                this.resetAttackCooldown();
            }
        }
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!isAlive()) {
            return;
        }
        tickPrisonAttack();
        cn.blockforge.generated.goetysupreme.util.ServantTargetSpeed.tick(this);
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDeadOrDying();
    }

    @Override
    public boolean isPushable() {
        return !this.isDeadOrDying();
    }

    @Override
    public boolean canBeAffected(MobEffectInstance instance) {
        MobEffect effect = instance.getEffect();
        if (effect == MobEffects.MOVEMENT_SLOWDOWN) {
            return false;
        }
        return super.canBeAffected(instance);
    }

    @Override
    public float rollAttackDamage(float damage) {
        return damage * (0.75F + this.random.nextFloat() * 0.5F) + FLOOR_BONUS;
    }

    @Override
    public void onAttackHit(Entity target) {
        if (level().isClientSide || !(target instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 150, 1), this);
    }

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_VARIANT, VARIANT_RED);
        this.entityData.define(DATA_SUMMON_TICK, 0);
        this.entityData.define(DATA_ACTION, 0);
        this.entityData.define(CIRCLES,new CompoundTag());
    }

    public boolean isPink() {
        return this.entityData.get(DATA_VARIANT) == VARIANT_PINK;
    }

    @Override
    public void setBoundPos(BlockPos pos) {
        if (pos != null && !level().isClientSide) {
            if(pos.equals(assignedPlinth())) {
                super.setBoundPos(pos);
                legacyBindChecked=true;
                return;
            }
            BlockPos anchor = MobilePrisonBlockEntity.findAnchor(level(), pos);
            if (anchor != null) {
                addPrisonBind(anchor);
                this.legacyBindChecked = true;
                super.setBoundPos(assignedPlinth());
                return;
            }
        }
        super.setBoundPos(pos);
    }

    public void bindMobilePrison(BlockPos anchor) {
        addPrisonBind(anchor);
        legacyBindChecked=true;
        if(!getPersistentData().contains("Plinth")) super.setBoundPos(null);
    }

    private BlockPos assignedPlinth() {
        var data=getPersistentData().getCompound("Plinth");
        if(!data.contains("PlinthPos") || !level().dimension().location().toString().equals(data.getString("PlinthDim")))return null;
        return BlockPos.of(data.getLong("PlinthPos"));
    }

    private void addPrisonBind(BlockPos anchor) {
        String dim = level().dimension().location().toString();
        for (PrisonBind bind : prisonBinds) {
            if (bind.anchor().equals(anchor) && bind.dim().equals(dim)) {
                return;
            }
        }
        this.prisonBinds.add(new PrisonBind(anchor.immutable(), dim));
    }

    private void migrateLegacyPrisonBind() {
        if (legacyBindChecked) {
            return;
        }
        legacyBindChecked = true;
        BlockPos bound = getBoundPos();
        BlockPos plinth=assignedPlinth();
        if(plinth!=null && (bound==null || plinth.equals(bound))) {
            if(!isStaying() && !isWandering() && !isCommanded())super.setBoundPos(plinth);
            return;
        }
        if (bound == null || !prisonBinds.isEmpty()) {
            return;
        }
        BlockPos anchor = MobilePrisonBlockEntity.findAnchor(level(), bound);
        if (anchor == null) {
            return;
        }
        addPrisonBind(anchor);
        super.setBoundPos(plinth);
    }

    public boolean isSummoning() {
        return this.entityData.get(DATA_SUMMON_TICK) > 0;
    }

    public float summonProgress(float partialTick) {
        int remaining = this.entityData.get(DATA_SUMMON_TICK);
        if (remaining <= 0) {
            return 1.0F;
        }
        return Mth.clamp((SUMMON_TICKS - remaining + partialTick) / (float) SUMMON_TICKS, 0.0F, 1.0F);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        if (reason == MobSpawnType.MOB_SUMMONED) {
            this.entityData.set(DATA_SUMMON_TICK, SUMMON_TICKS);
        }
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    @Override
    protected boolean isImmobile() {
        return prisonAction() > 0 || super.isImmobile();
    }

    @Override
    public void travel(Vec3 input) {
        if (prisonAction() <= 0) {
            super.travel(input);
            return;
        }
        setDeltaMovement(0, getDeltaMovement().y, 0);
        super.travel(Vec3.ZERO);
        setDeltaMovement(0, getDeltaMovement().y, 0);
    }

    @Override
    public void tick() {
        // 开始时在父类更新后进入部署，结束时仍要锁住最后一个动作刻。
        boolean deploying = prisonAction() > 0;
        float yaw = getYRot(), pitch = getXRot(), body = yBodyRot, head = yHeadRot;
        super.tick();
        if (deploying) {
            setYRot(yaw);
            setXRot(pitch);
            yBodyRot = body;
            yHeadRot = head;
        }
        if (!this.level().isClientSide) {
            migrateLegacyPrisonBind();
            if (isAlive() && level() instanceof net.minecraft.server.level.ServerLevel server) tickDeployment(server);
            int remaining = this.entityData.get(DATA_SUMMON_TICK);
            if (remaining > 0) {
                this.entityData.set(DATA_SUMMON_TICK, remaining - 1);
                this.getNavigation().stop();
                this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("isHostile", isHostile());
        tag.putInt("Variant", this.entityData.get(DATA_VARIANT));
        tag.putInt("SweepStreak", this.sweepStreak);
        tag.putInt("DeployCooldown", deployCooldown);
        tag.putInt("PrisonAction", prisonAction());
        tag.putInt("DeployLeft", deployLeft);
        tag.putInt("DeployedCount",deployed);
        if(prisonAction()>0){
            tag.put("DetectorCircles",entityData.get(CIRCLES).copy());
            if(legacyDeployment)tag.putBoolean("LegacyDeployment",true);
        }
        ListTag linked = new ListTag();
        for (var id:detectors) linked.add(NbtUtils.createUUID(id));
        tag.put("PrisonDetectors",linked);
        if (!prisonBinds.isEmpty()) {
            ListTag list = new ListTag();
            for (PrisonBind bind : prisonBinds) {
                CompoundTag entry = new CompoundTag();
                entry.put("Pos", NbtUtils.writeBlockPos(bind.anchor()));
                entry.putString("Dim", bind.dim());
                list.add(entry);
            }
            tag.put("PrisonAnchors", list);
            PrisonBind first = prisonBinds.get(0);
            tag.put("PrisonAnchor", NbtUtils.writeBlockPos(first.anchor()));
            tag.putString("PrisonDim", first.dim());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("isHostile")) setHostile(tag.getBoolean("isHostile"));
        checkHostility();
        this.entityData.set(DATA_VARIANT, tag.getInt("Variant"));
        this.sweepStreak = tag.getInt("SweepStreak");
        deployCooldown = tag.getInt("DeployCooldown");
        entityData.set(DATA_ACTION, Mth.clamp(tag.getInt("PrisonAction"),-WAKE_TICKS,DEPLOY_TICKS));
        deployLeft = Mth.clamp(tag.getInt("DeployLeft"),0,3);
        legacyDeployment=prisonAction()>0 && (!tag.contains("DetectorCircles") || tag.getBoolean("LegacyDeployment"));
        deployed=tag.getInt("DeployedCount");
        entityData.set(CIRCLES,tag.getCompound("DetectorCircles").copy());
        detectors.clear();
        for (var id:tag.getList("PrisonDetectors",11)) detectors.add(NbtUtils.loadUUID(id));
        this.prisonBinds.clear();
        ListTag list = tag.getList("PrisonAnchors", 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (entry.contains("Pos", 10)) {
                this.prisonBinds.add(new PrisonBind(
                        NbtUtils.readBlockPos(entry.getCompound("Pos")).immutable(),
                        entry.getString("Dim")));
            }
        }
        if (this.prisonBinds.isEmpty() && tag.contains("PrisonAnchor", 10)) {
            this.prisonBinds.add(new PrisonBind(
                    NbtUtils.readBlockPos(tag.getCompound("PrisonAnchor")).immutable(),
                    tag.getString("PrisonDim")));
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (prisonAction()!=0 || isSummoning() || isAttackAnimating()) return false;
        boolean smash = this.sweepStreak >= SWEEP_STREAK_BEFORE_SMASH
                || this.random.nextDouble() * 100.0D < SMASH_CHANCE_PERCENT;
        this.sweepStreak = smash ? 0 : this.sweepStreak + 1;
        this.attackVariant = smash ? ATTACK_VARIANT_SMASH : ATTACK_VARIANT_SWEEP;
        this.attackImpactDone = false;
        this.pendingCaptureTarget = target;
        // 长度按翻新后的动画来（横扫 25 tick / 下砸 37 tick），
        // 不再用共用表里的 32 tick，否则砸地动画会被截断（用户 2026-11-24）。
        startAttack(smash ? AbstractGolemServant.ATTACK_SMASH : AbstractGolemServant.ATTACK_SWEEP,
                smash ? PRISON_SMASH_LENGTH : PRISON_SWEEP_LENGTH);
        return true;
    }

    public int getMeleeVariant() {
        return this.attackVariant;
    }

    /**
     * 翻新动画的命中比例和动画长度本来就一致（横扫 10/25、下砸 29/37），
     * 不需要再把前段压缩，所以这里返回 null（用户 2026-11-24）。
     */
    /**
     * 客户端收到动画事件时，父类会拿共用表的时长覆盖 startAttack 传进来的值，
     * 导致动画加速比例用的是旧帧表（32 tick）而不是翻新后的 37/25。
     * 这里对横扫 / 下砸换成监狱傀儡自己的时长，其余仍走父类（用户 2026-11-24）。
     */
    @Override
    public void handleEntityEvent(byte id) {
        if (id >= ANIMATION_EVENT && id < ANIMATION_EVENT + ATTACK_LENGTHS.length) {
            int animation = id - ANIMATION_EVENT;
            if (animation == ATTACK_SMASH) {
                applyAttackAnimationLocally(ATTACK_SMASH, PRISON_SMASH_LENGTH);
                return;
            }
            if (animation == ATTACK_SWEEP) {
                applyAttackAnimationLocally(ATTACK_SWEEP, PRISON_SWEEP_LENGTH);
                return;
            }
        }
        super.handleEntityEvent(id);
    }

    @Override
    public float[] recoveryImpactTicks() {
        return null;
    }

    public void tickPrisonAttack() {
        if (this.level().isClientSide || this.attackImpactDone || !isAttackAnimating()) {
            return;
        }
        boolean smash = this.attackVariant == ATTACK_VARIANT_SMASH;
        int impact = smash ? PRISON_SMASH_IMPACT : PRISON_SWEEP_IMPACT;
        if (!attackReached(impact)) {
            return;
        }
        this.attackImpactDone = true;
        double radius = smash ? SMASH_RADIUS : SWEEP_RADIUS;
        float bonus = smash ? SMASH_BONUS_DAMAGE : 0.0F;
        float baseDamage = rollAttackDamage((float) getAttributeValue(Attributes.ATTACK_DAMAGE)) + bonus;
        boolean captured = false;
        Entity captureTarget = this.pendingCaptureTarget;
        this.pendingCaptureTarget = null;
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class,
                smash ? slamAttackBox(radius)
                        : attackBox(SWEEP_FORWARD_OFFSET, SWEEP_RADIUS, SWEEP_VERTICAL_RADIUS),
                this::canAttack)) {
            if (victim == this || isAlliedTo(victim)) {
                continue;
            }
            float damage = baseDamage + (smash ? maxHealthPercentDamage(victim) : 0.0F);
            // 仅在实际命中列表内判断原主目标，捕获与普通伤害共用本次掷值。
            if (victim == captureTarget && tryCapture(victim, damage, false)) {
                captured = true;
                continue;
            }
            if (victim.hurt(this.damageSources().mobAttack(this), damage)) {
                if (smash) {
                    applySlamKnockback(victim, SMASH_KNOCKBACK, SMASH_LAUNCH);
                } else {
                    applyMeleeKnockback(victim, SWEEP_KNOCKBACK);
                }
                onAttackHit(victim);
            }
        }
        if (smash) {
            spawnShockwave();
        }
        if (!captured) {
            this.playSound(net.minecraft.sounds.SoundEvents.IRON_GOLEM_ATTACK, 1.2F, smash ? 0.7F : 1.1F);
        }
    }

    @Override
    public double meleeStartReach(net.minecraft.world.entity.LivingEntity target) {
        return Math.min(super.meleeStartReach(target), SWEEP_REACH);
    }

    private void spawnShockwave() {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        float yawRad = slamFacingYaw() * Mth.DEG_TO_RAD;
        double lookX = -Mth.sin(yawRad);
        double lookZ = Mth.cos(yawRad);
        double x = getX() + lookX * SMASH_FORWARD_OFFSET;
        double y = getY() + 0.15D;
        double z = getZ() + lookZ * SMASH_FORWARD_OFFSET;
        BlockState ground = groundStateBelow(server, x, getY(), z);
        BlockParticleOption blockParticles = new BlockParticleOption(ParticleTypes.BLOCK, ground);
        ColorUtil color = new ColorUtil(SHOCKWAVE_COLOR);
        double particleY = y + 0.05D;
        server.sendParticles(new SmashParticleOption(color, 2.5F, 8),
                x, particleY, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        server.sendParticles(new SmashParticleOption(color, 4.0F, 10),
                x, particleY, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        server.sendParticles(new SmashParticleOption(color, 5.5F, 12),
                x, particleY, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        ServerParticleUtil.windShockwaveParticle(server, color, (float) SHOCKWAVE_RADIUS, 0.0F, 12,
                new Vec3(x, y, z));
        for (int i = 0; i < 8; i++) {
            ServerParticleUtil.circularParticles(server, blockParticles, x, y, z,
                    (float) SHOCKWAVE_RADIUS);
        }
        this.playSound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 1.2F, 0.6F);
    }

    private static BlockState groundStateBelow(ServerLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(
                Mth.floor(x), Mth.floor(y + 0.1D), Mth.floor(z));
        for (int i = 0; i < 4; i++) {
            BlockState state = level.getBlockState(cursor);
            if (!state.isAir()) {
                return state;
            }
            cursor.move(0, -1, 0);
        }
        return level.getBlockState(BlockPos.containing(x, y - 0.1D, z));
    }

    boolean tryCapture(LivingEntity living,float damage,boolean confirmedKill){
        if ((!confirmedKill && !living.isAlive()) || living instanceof Player || isAlliedTo(living)) return false;
        if (getTrueOwner() == null) return false;
        BlockPos prison = pickPrisonForCapture(living);
        if (prison == null && GolemServantConfig.PRISON.CONVERT_REQUIRES_PRISON.get()) return false;
        if (living.getMaxHealth() > GolemServantConfig.PRISON.CONVERT_MAX_HEALTH.get()) return false;
        if (isBossLike(living)) return false;
        if (!confirmedKill && !wouldDefeat(living, damage)) return false;
        if (random.nextFloat() * 100.0F >= GolemServantConfig.PRISON.CONVERT_CHANCE_PERCENT.get()) return false;
        return capture(living, prison);
    }

    private List<BlockPos> livePrisonAnchors() {
        List<BlockPos> anchors = new ArrayList<>();
        if (level().isClientSide) {
            return anchors;
        }
        String dim = level().dimension().location().toString();
        Iterator<PrisonBind> it = prisonBinds.iterator();
        while (it.hasNext()) {
            PrisonBind bind = it.next();
            if (!bind.dim().isEmpty() && !bind.dim().equals(dim)) {
                continue;
            }
            BlockPos anchor = MobilePrisonBlockEntity.findAnchor(level(), bind.anchor());
            if (anchor == null) {
                it.remove();
                continue;
            }
            anchors.add(anchor);
        }
        return anchors;
    }

    private BlockPos pickPrisonForCapture(Entity victim) {
        BlockPos best = null;
        int bestCount = Integer.MAX_VALUE;
        double bestDistSqr = Double.MAX_VALUE;
        for (BlockPos anchor : livePrisonAnchors()) {
            int count = imprisonedServantCount(anchor);
            double distSqr = victim.distanceToSqr(Vec3.atCenterOf(anchor));
            if (count < bestCount || (count == bestCount && distSqr < bestDistSqr)) {
                best = anchor;
                bestCount = count;
                bestDistSqr = distSqr;
            }
        }
        return best;
    }

    private int imprisonedServantCount(BlockPos anchor) {
        AABB box = new AABB(MobilePrisonBlockEntity.interiorOf(anchor))
                .inflate(PRISON_CENSUS_RADIUS);
        int count = 0;
        for (LivingEntity other : level().getEntitiesOfClass(LivingEntity.class, box)) {
            if (other instanceof IServant servant && anchor.equals(servant.getBoundPos())) {
                count++;
            }
        }
        return count;
    }

    private static boolean isBossLike(LivingEntity living) {
        EntityType<?> type = living.getType();
        return type.is(GOETY_BOSSES) || type.is(GOETY_MINI_BOSSES) || type.is(FORGE_BOSSES);
    }

    private static float maxHealthPercentDamage(LivingEntity target) {
        return (float) (target.getMaxHealth() * SMASH_MAX_HEALTH_DAMAGE_PERCENT / 100.0D);
    }

    private boolean wouldDefeat(LivingEntity target, float rolled) {
        float afterArmor = CombatRules.getDamageAfterAbsorb(rolled,
                (float) target.getArmorValue(),
                (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
        return afterArmor >= target.getHealth() + target.getAbsorptionAmount();
    }

    private boolean capture(LivingEntity victim, BlockPos prison) {
        if (!(level() instanceof ServerLevel server)) return false;
        double victimX = victim.getX();
        double victimY = victim.getY();
        double victimZ = victim.getZ();
        boolean toPrison = prison != null && GolemServantConfig.PRISON.TELEPORT_TO_PRISON.get();
        Mob servant = PrisonCapture.convert(server, victim, getTrueOwner(),
                GolemServantConfig.PRISON.CONVERT_HEALTH_PERCENT.get().floatValue(), 1.0F,
                mob -> { if (toPrison) imprison(mob, prison); });
        if (servant == null) return false;
        this.playSound(net.minecraft.sounds.SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 1.0F);
        server.sendParticles(ParticleTypes.PORTAL,
                victim.getX(), victim.getY(0.8D), victim.getZ(), 32, 0.4D, 0.6D, 0.4D, 0.3D);
        if (toPrison) {
            server.sendParticles(ParticleTypes.PORTAL,
                    servant.getX(), servant.getY(0.8D), servant.getZ(), 32, 0.4D, 0.6D, 0.4D, 0.3D);
            playTeleportSound(victimX, victimY, victimZ);
            playTeleportSound(servant.getX(), servant.getY(), servant.getZ());
        }
        return true;
    }

    private void playTeleportSound(double x, double y, double z) {
        level().playSound(null, x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 1.0F);
    }

    @Override
    public void tryKill(Player player) {
        if (level().isClientSide()) {
            return;
        }
        if (getKillChance() <= 0) {
            warnKill(player);
            return;
        }
        hurt(ModDamageSource.getDamageSource(level(), ModDamageSource.DISMISSED), Float.MAX_VALUE);
    }

    private void imprison(LivingEntity servant, BlockPos anchor) {
        BlockPos cell = MobilePrisonBlockEntity.interiorOf(anchor);
        servant.moveTo(cell.getX() + 0.5D, cell.getY(), cell.getZ() + 0.5D,
                random.nextFloat() * 360.0F, 0.0F);
        servant.teleportTo(servant.getX(), servant.getY(), servant.getZ());
        servant.resetFallDistance();
        if (servant instanceof IServant bound) {
            bound.setBoundPos(anchor);
            bound.setWandering(true);
            bound.setStaying(false);
        }
    }

    @Override
    public void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        spawnAtLocation(new ItemStack(Blocks.REDSTONE_BLOCK, 3 + random.nextInt(2)), 0.3F);
        spawnAtLocation(new ItemStack(AstralSetDropin.PRISON_STEEL_BLOCK_ITEM.get(), 2 + random.nextInt(3)), 0.3F);
    }

    public static final int AMBIENT_SOUND_INTERVAL = 120;

    @Override
    public SoundEvent getAmbientSound() {
        return GeneratedMod.PRISON_GOLEM_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return AMBIENT_SOUND_INTERVAL;
    }

    @Override
    public SoundEvent getHurtSound(DamageSource source) {
        return GeneratedMod.PRISON_GOLEM_HURT.get();
    }

    @Override
    public SoundEvent getDeathSound() {
        return GeneratedMod.PRISON_GOLEM_DEATH.get();
    }

    @Override
    public boolean usesAnimationDrivenFootsteps() {
        return true;
    }

    @Override
    public void playFootstepSound() {
        playSound(GeneratedMod.PRISON_GOLEM_STEP.get(), 1.0F, 1.0F);
    }
}
