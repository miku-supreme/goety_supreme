package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.common.entities.ai.SummonTargetGoal;
import com.Polarice3.Goety.common.entities.neutral.SummonedFlying;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;

public abstract class SoarWingBase extends com.Polarice3.Goety.common.entities.neutral.SummonedFlying {
    public static final float FLAP_DEGREES_PER_TICK = 7.448451F;
    public static final int TICKS_PER_FLAP = Mth.ceil(24.166098F);
    private static final EntityDataAccessor<Integer> ID_SIZE = SynchedEntityData.defineId(SoarWingBase.class, EntityDataSerializers.INT);
    protected Vec3 moveTargetPoint = Vec3.ZERO;

    public void setMoveTarget(Vec3 point) {
        this.moveTargetPoint = point;
    }

    public Vec3 getMoveTarget() {
        return this.moveTargetPoint;
    }

    BlockPos anchorPoint = BlockPos.ZERO;
    AttackPhase attackPhase = AttackPhase.CIRCLE;

    /** 子类读它决定播盘旋还是俯冲动画。 */
    public boolean isSwooping() {
        return this.attackPhase == AttackPhase.SWOOP;
    }

    public void setSwooping(boolean swooping) {
        this.attackPhase = swooping ? AttackPhase.SWOOP : AttackPhase.CIRCLE;
    }


    public SoarWingBase(EntityType<? extends com.Polarice3.Goety.common.entities.neutral.SummonedFlying> type, Level worldIn) {
        super(type, worldIn);
        this.moveControl = new SoarWingMoveControl(this);
        this.lookControl = new SoarWingLookControl(this);
        // 凌翅模型（展开的翅膀）远大于碰撞箱 1.6×1.5。EntityRenderer.shouldRender 的
        // 视锥剔除默认拿 getBoundingBox() 判定，翅膀边缘一出画整个实体就被剔除，
        // 表现就是「必须开 F3+B 看到碰撞箱才知道它在哪」。noCulling = true 直接跳过那道判定。
        this.noCulling = true;
    }

    public boolean isFlapping() {
        return (this.getUniqueFlapTickOffset() + this.tickCount) % TICKS_PER_FLAP == 0;
    }

    protected BodyRotationControl createBodyControl() {
        return new SoarWingBodyRotationControl(this);
    }

    protected void registerGoals() {
        super.registerGoals();
        // AnchorStrategy 负责把 anchorPoint 重设到 10~30 格高（盘旋高度靠它），
        // CircleAroundAnchor 负责绕锚点飞。
        //
        // SweepAttack 不再注册（原来在 priority 2）。原因：
        //   它的 canUse() 只在 attackPhase == SWOOP 时成立，而 AnchorStrategy 每
        //   adjustedTickDelay((8+random(4))*20) = 80~110 刻（4~5.5 秒）会把 attackPhase
        //   设成 SWOOP，于是它当场被 start；下一 tick SoarWingServant.tickPhase() 第一行
        //   把 attackPhase 压回 CIRCLE，它的 canContinueToUse() 立刻 false → stop()，
        //   而它 stop() 的第一行是 SoarWingBase.this.setTarget(null)。
        //   → 目标每 4~5.5 秒被清空一次，GaleGoal / WailGoal / SummonFlightGoal 的
        //     canUse() 里 target != null 全部失败（表现为「只有召唤、风刃和哀嚎都不出」）。
        //   当初注册它是为了「把 attackPhase 从 SWOOP 复位回 CIRCLE」，现在这一步由
        //   tickPhase() 每 tick 无条件强制 CIRCLE 完成，不再需要它。
        this.goalSelector.addGoal(1, new PhantomAttackStrategyGoal());
        this.goalSelector.addGoal(3, new PhantomCircleAroundAnchorGoal());
    }

    /**
     * 是否临时让基类的 PhantomMoveControl 停手。
     * 俯冲/准备俯冲/收尾由自建阶段机接管速度，若 MoveControl 仍每 tick 混 20% 向冻结的
     * moveTargetPoint，实际速度会变成「0.8×自建速度 + 0.2×悬停点方向」，俯冲变浅变偏。
     */
    protected boolean suppressMoveControl() {
        return false;
    }

    @Override
    public void followGoal() {
        this.goalSelector.addGoal(1, new PhantomFollowOwnerGoal());
    }





    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ID_SIZE, 0);
    }

    /**
     * 凌翅的基础攻击力（用户口径 12；俯冲撞击时 ×1.5 = 18 在 {@code doHurtTarget} 里加）。
     *
     * <p>放在这里是为了让 {@link #updatePhantomSizeInfo()} 也有据可依：原版
     * {@code PhantomServant.updatePhantomSizeInfo()} 用的基数是
     * {@code AttributesConfig.PhantomServantSizeDamage}（幻翼仆从的默认 6），
     * 凌翅照抄就会在体型同步那一刻把 12 覆盖成 6 + size。</p>
     */
    public static final double BASE_ATTACK_DAMAGE = 12.0D;

    public void setPhantomSize(int p_33109_) {
        this.entityData.set(ID_SIZE, Mth.clamp(p_33109_, 0, 64));
    }

    private void updatePhantomSizeInfo() {
        this.refreshDimensions();
        AttributeInstance instance = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (instance != null){
            // 基数换成凌翅自己的 12，不是幻翼仆从的 PhantomServantSizeDamage（默认 6）。
            // 否则客户端收到 ID_SIZE 同步时会把攻击力显示成 6 + size（size 被
            // finalizeSpawn 设成 0，正好就是 6）。
            instance.setBaseValue(
                    cn.blockforge.generated.goetysupreme.config.SoarWingServantConfig.ATTACK_DAMAGE.get()
                            + this.getPhantomSize());
        }
    }

    public int getPhantomSize() {
        return this.entityData.get(ID_SIZE);
    }

    protected float getStandingEyeHeight(Pose p_33136_, EntityDimensions p_33137_) {
        return p_33137_.height * 0.35F;
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> p_33134_) {
        if (ID_SIZE.equals(p_33134_)) {
            this.updatePhantomSizeInfo();
        }

        super.onSyncedDataUpdated(p_33134_);
    }

    @Override
    public boolean canStay() {
        return false;
    }

    @Override
    public boolean isInvisible() {
        if (this.isUpgraded() && MobsConfig.PhantomServantTranslucent.get()){
            return true;
        }
        return super.isInvisible();
    }

    @Override
    public boolean isInvisibleTo(Player p_20178_) {
        if (this.isUpgraded() && MobsConfig.PhantomServantTranslucent.get()){
            return false;
        }
        return super.isInvisibleTo(p_20178_);
    }

    public int getUniqueFlapTickOffset() {
        return this.getId() * 3;
    }

    /**
     * 是否播放本体那段循环扇翅音（{@link SoundEvents#PHANTOM_FLAP}，约 48 刻一声）。
     * 旗帜模式（待命落地成旗）要覆盖成 false——它和飞行逻辑无关，
     * 只关速度的话实体已经落地了，耳朵里还在「扑、扑」地拍翅膀。
     */
    protected boolean shouldPlayFlapSound() {
        return true;
    }

    public void tick() {
        super.tick();
        if (this.isUpgraded()){
            this.noPhysics = true;
        }
        if (this.level().isClientSide) {
            float f = Mth.cos((float)(this.getUniqueFlapTickOffset() + this.tickCount) * 7.448451F * ((float)Math.PI / 180F) + (float)Math.PI);
            float f1 = Mth.cos((float)(this.getUniqueFlapTickOffset() + this.tickCount + 1) * 7.448451F * ((float)Math.PI / 180F) + (float)Math.PI);
            if (f > 0.0F && f1 <= 0.0F && this.shouldPlayFlapSound()) {
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.PHANTOM_FLAP, this.getSoundSource(), 0.95F + this.random.nextFloat() * 0.05F, 0.95F + this.random.nextFloat() * 0.05F, false);
            }

            int i = this.getPhantomSize();
            float f2 = Mth.cos(this.getYRot() * ((float)Math.PI / 180F)) * (1.3F + 0.21F * (float)i);
            float f3 = Mth.sin(this.getYRot() * ((float)Math.PI / 180F)) * (1.3F + 0.21F * (float)i);
            float f4 = (0.3F + f * 0.45F) * ((float)i * 0.2F + 1.0F);
            this.level().addParticle(ParticleTypes.MYCELIUM, this.getX() + (double)f2, this.getY() + (double)f4, this.getZ() + (double)f3, 0.0D, 0.0D, 0.0D);
            this.level().addParticle(ParticleTypes.MYCELIUM, this.getX() - (double)f2, this.getY() + (double)f4, this.getZ() - (double)f3, 0.0D, 0.0D, 0.0D);
        }

    }

    @Override
    protected boolean isSunSensitive() {
        return true;
    }

    public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_33126_, DifficultyInstance p_33127_, MobSpawnType p_33128_, @Nullable SpawnGroupData p_33129_, @Nullable CompoundTag p_33130_) {
        this.anchorPoint = this.blockPosition().above(5);
        this.setPhantomSize(0);
        return super.finalizeSpawn(p_33126_, p_33127_, p_33128_, p_33129_, p_33130_);
    }

    public void setTarget(@Nullable LivingEntity target) {
        this.overrideSetTarget(target);
    }

    public void readAdditionalSaveData(CompoundTag p_33132_) {
        super.readAdditionalSaveData(p_33132_);
        if (p_33132_.contains("AX")) {
            this.anchorPoint = new BlockPos(p_33132_.getInt("AX"), p_33132_.getInt("AY"), p_33132_.getInt("AZ"));
        }
        this.setPhantomSize(p_33132_.getInt("Size"));
    }

    public void addAdditionalSaveData(CompoundTag p_33141_) {
        super.addAdditionalSaveData(p_33141_);
        p_33141_.putInt("AX", this.anchorPoint.getX());
        p_33141_.putInt("AY", this.anchorPoint.getY());
        p_33141_.putInt("AZ", this.anchorPoint.getZ());
        p_33141_.putInt("Size", this.getPhantomSize());
    }

    public boolean shouldRenderAtSqrDistance(double p_33107_) {
        return true;
    }

    /**
     * 剔除包围盒放大：碰撞箱只有 1.6×1.5，而展开的翅膀和尾巴比这宽得多。
     * {@code EntityRenderer.shouldRender} 做视锥剔除时用的就是它（默认 = 碰撞箱），
     * 翅膀边缘一出画整个实体就会被剔除——表现就是「必须开 F3+B 看到碰撞箱才知道本体在哪」。
     */
    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(3.0D);
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.PHANTOM_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource p_33152_) {
        return SoundEvents.PHANTOM_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }

    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    public boolean canAttackType(EntityType<?> p_33111_) {
        return true;
    }

    public EntityDimensions getDimensions(Pose p_33113_) {
        int i = this.getPhantomSize();
        EntityDimensions entitydimensions = super.getDimensions(p_33113_);
        float f = (entitydimensions.width + 0.2F * (float)i) / entitydimensions.width;
        return entitydimensions.scale(f);
    }

    public double getPassengersRidingOffset() {
        return this.getEyeHeight();
    }

    @Override
    public boolean isInPatrolPoint(BlockPos blockPos) {
        AABB aabb = new AABB(blockPos).expandTowards(0.0D, 10.0D, 0.0D).inflate(3.0D);
        return this.getBoundingBox().inflate(1.0D).intersects(aabb);
    }

    @Override
    public boolean moveToPatrolPoint(BlockPos pos, double speed) {
        this.anchorPoint = pos.above(5);
        this.moveTargetPoint = Vec3.atCenterOf(this.anchorPoint);
        return true;
    }

    enum AttackPhase {
        CIRCLE,
        SWOOP;
    }



    class PhantomAttackStrategyGoal extends Goal {
        private int nextSweepTick;

        public boolean canUse() {
            LivingEntity livingentity = SoarWingBase.this.getTarget();
            return livingentity != null;
        }

        public void start() {
            this.nextSweepTick = this.adjustedTickDelay(10);
            SoarWingBase.this.attackPhase = AttackPhase.CIRCLE;
            this.setAnchorAboveTarget();
        }

        public void stop() {
            if (SoarWingBase.this.isGuardingArea()){
                SoarWingBase.this.anchorPoint = SoarWingBase.this.getBoundPos();
            } else {
                SoarWingBase.this.anchorPoint = SoarWingBase.this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, SoarWingBase.this.anchorPoint).above(10 + SoarWingBase.this.random.nextInt(20));
            }
        }

        public void tick() {
            if (SoarWingBase.this.attackPhase == AttackPhase.CIRCLE) {
                --this.nextSweepTick;
                if (this.nextSweepTick <= 0) {
                    SoarWingBase.this.attackPhase = AttackPhase.SWOOP;
                    this.setAnchorAboveTarget();
                    this.nextSweepTick = this.adjustedTickDelay((8 + SoarWingBase.this.random.nextInt(4)) * 20);
                    SoarWingBase.this.playSound(SoundEvents.PHANTOM_SWOOP, 10.0F, 0.95F + SoarWingBase.this.random.nextFloat() * 0.1F);
                }
            }

        }

        private void setAnchorAboveTarget() {
            if (SoarWingBase.this.getTarget() != null) {
                boolean flag = true;
                if (SoarWingBase.this.isGuardingArea() && SoarWingBase.this.getBoundPos() != null){
                    if (SoarWingBase.this.getTarget().distanceToSqr(SoarWingBase.this.vec3BoundPos()) > Mth.square(GUARDING_RANGE)){
                        SoarWingBase.this.anchorPoint = SoarWingBase.this.getBoundPos();
                        flag = false;
                    }
                }
                if (flag) {
                    SoarWingBase.this.anchorPoint = SoarWingBase.this.getTarget().blockPosition().above(20 + SoarWingBase.this.random.nextInt(20));
                    // 原版幻翼这里是「低于海平面就拉到 seaLevel+1」。超平坦地形地表只有 Y=4，
                    // 目标上方 20~40 格的锚点永远低于海平面 63，于是每只凌翅攻击后都被硬拉到 Y=64，
                    // 表现就是「攻击敌人之后飞到一百多格」。改成只保证不低于地表。
                    if (SoarWingBase.this.anchorPoint.getY() < SoarWingBase.this.level()
                            .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING,
                                    SoarWingBase.this.anchorPoint).getY()) {
                        SoarWingBase.this.anchorPoint = SoarWingBase.this.level().getHeightmapPos(
                                Heightmap.Types.MOTION_BLOCKING, SoarWingBase.this.anchorPoint).above(1);
                    }
                }
            }
        }
    }

    class SoarWingBodyRotationControl extends BodyRotationControl {
        public SoarWingBodyRotationControl(Mob p_33216_) {
            super(p_33216_);
        }

        public void clientTick() {
            SoarWingBase.this.yHeadRot = SoarWingBase.this.yBodyRot;
            SoarWingBase.this.yBodyRot = SoarWingBase.this.getYRot();
        }
    }



    class PhantomFollowOwnerGoal extends Goal {

        public boolean canUse() {
            LivingEntity livingentity = cn.blockforge.generated.goetysupreme.data.Squads.follow(SoarWingBase.this,SoarWingBase.this.getTrueOwner());
            return livingentity != null && SoarWingBase.this.isFollowing()
                    && SoarWingBase.this.getTarget() == null;
        }

        public void start() {
            this.setAnchorAboveOwner();
        }

        public void stop() {
            if (SoarWingBase.this.isGuardingArea()) {
                SoarWingBase.this.anchorPoint = SoarWingBase.this.getBoundPos();
            } else {
                SoarWingBase.this.anchorPoint = SoarWingBase.this.level()
                        .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, SoarWingBase.this.anchorPoint)
                        .above(10 + SoarWingBase.this.random.nextInt(20));
            }
        }

        public void tick() {
            this.setAnchorAboveOwner();
        }

        private void setAnchorAboveOwner() {
            LivingEntity owner = cn.blockforge.generated.goetysupreme.data.Squads.follow(SoarWingBase.this,SoarWingBase.this.getTrueOwner());
            if (owner != null) {
                SoarWingBase.this.anchorPoint = owner.blockPosition().above(10 + SoarWingBase.this.random.nextInt(10));
            }
        }
    }

    class PhantomCircleAroundAnchorGoal extends PhantomMoveTargetGoal {
        private float angle;
        private float distance;
        private float height;
        private float clockwise;

        public boolean canUse() {
            return SoarWingBase.this.getTarget() == null || SoarWingBase.this.attackPhase == AttackPhase.CIRCLE;
        }

        public void start() {
            this.distance = 5.0F + SoarWingBase.this.random.nextFloat() * 10.0F;
            this.height = -4.0F + SoarWingBase.this.random.nextFloat() * 9.0F;
            this.clockwise = SoarWingBase.this.random.nextBoolean() ? 1.0F : -1.0F;
            this.selectNext();
        }

        public void tick() {
            if (SoarWingBase.this.random.nextInt(this.adjustedTickDelay(350)) == 0) {
                this.height = -4.0F + SoarWingBase.this.random.nextFloat() * 9.0F;
            }

            if (SoarWingBase.this.random.nextInt(this.adjustedTickDelay(250)) == 0) {
                ++this.distance;
                if (this.distance > 15.0F) {
                    this.distance = 5.0F;
                    this.clockwise = -this.clockwise;
                }
            }

            if (SoarWingBase.this.random.nextInt(this.adjustedTickDelay(450)) == 0) {
                this.angle = SoarWingBase.this.random.nextFloat() * 2.0F * (float)Math.PI;
                this.selectNext();
            }

            if (this.touchingTarget()) {
                this.selectNext();
            }

            if (SoarWingBase.this.moveTargetPoint.y < SoarWingBase.this.getY() && !SoarWingBase.this.level().isEmptyBlock(SoarWingBase.this.blockPosition().below(1))) {
                this.height = Math.max(1.0F, this.height);
                this.selectNext();
            }

            if (SoarWingBase.this.moveTargetPoint.y > SoarWingBase.this.getY() && !SoarWingBase.this.level().isEmptyBlock(SoarWingBase.this.blockPosition().above(1))) {
                this.height = Math.min(-1.0F, this.height);
                this.selectNext();
            }

            // 每 tick 推进一次目标点，让盘旋连续。
            // 原版（幻翼）只在「到点 / 碰撞 / random」时 selectNext，目标点是一档一档跳的；
            // 幻翼体型小、速度快，看不出来；凌翅 1.6×1.5、速度上限低，
            // 「飞到点 → 停一下 → 跳到下一个点」就非常明显，就是用户说的「飞行一顿一顿」。
            // 配合下面 selectNext 里 15° → 4° 的角度增量，一圈约 4.5 秒。
            this.selectNext();
        }

        private void selectNext() {
            if (SoarWingBase.this.isGuardingArea() && SoarWingBase.this.getBoundPos() != null){
                SoarWingBase.this.anchorPoint = SoarWingBase.this.getBoundPos();
            } else if (BlockPos.ZERO.equals(SoarWingBase.this.anchorPoint)) {
                SoarWingBase.this.anchorPoint = SoarWingBase.this.blockPosition();
            }

            this.angle += this.clockwise * 4.0F * ((float)Math.PI / 180F);
            SoarWingBase.this.moveTargetPoint = Vec3.atLowerCornerOf(SoarWingBase.this.anchorPoint).add((double)(this.distance * Mth.cos(this.angle)), (double)(-4.0F + this.height), (double)(this.distance * Mth.sin(this.angle)));
        }
    }

    static class SoarWingLookControl extends LookControl {
        public SoarWingLookControl(Mob p_33235_) {
            super(p_33235_);
        }

        public void tick() {
        }
    }

    class SoarWingMoveControl extends MoveControl {
        private float speed = 0.1F;

        public SoarWingMoveControl(Mob p_33241_) {
            super(p_33241_);
        }

        public void tick() {
            // 自建阶段机接管速度时（俯冲等），基类不再覆盖 deltaMovement / XRot
            if (SoarWingBase.this.suppressMoveControl()) {
                return;
            }
            if (SoarWingBase.this.horizontalCollision) {
                SoarWingBase.this.setYRot(SoarWingBase.this.getYRot() + 180.0F);
                this.speed = 0.1F;
            }

            double d0 = SoarWingBase.this.moveTargetPoint.x - SoarWingBase.this.getX();
            double d1 = SoarWingBase.this.moveTargetPoint.y - SoarWingBase.this.getY();
            double d2 = SoarWingBase.this.moveTargetPoint.z - SoarWingBase.this.getZ();
            double d3 = Math.sqrt(d0 * d0 + d2 * d2);
            if (Math.abs(d3) > (double)1.0E-5F) {
                double d4 = 1.0D - Math.abs(d1 * (double)0.7F) / d3;
                d0 *= d4;
                d2 *= d4;
                d3 = Math.sqrt(d0 * d0 + d2 * d2);
                double d5 = Math.sqrt(d0 * d0 + d2 * d2 + d1 * d1);
                float f = SoarWingBase.this.getYRot();
                float f1 = (float)Mth.atan2(d2, d0);
                float f2 = Mth.wrapDegrees(SoarWingBase.this.getYRot() + 90.0F);
                float f3 = Mth.wrapDegrees(f1 * (180F / (float)Math.PI));
                // 凌翅体型比幻翼大，同样的每 tick 转角在视觉上转得更快更割裂，降到 2.0°/tick
                SoarWingBase.this.setYRot(Mth.approachDegrees(f2, f3, 2.0F) - 90.0F);
                SoarWingBase.this.yBodyRot = SoarWingBase.this.getYRot();
                // 原版是「对齐 <3° 就冲到 1.8、否则掉到 0.2」的二值切换，转向差在 3° 附近
                // 每 tick 抖动时速度就在 0.2↔1.8 之间来回跳，飞行看起来一顿一顿
                // （凌翅体型比幻翼大，这个抖动更明显）。改成连续目标速度 + 单步插值。
                float turnAbs = Mth.degreesDifferenceAbs(f, SoarWingBase.this.getYRot());
                float targetSpeed = Mth.clamp(1.8F - turnAbs * 0.5F, 0.4F, 1.8F);
                this.speed = Mth.approach(this.speed, targetSpeed, 0.08F);

                float f4 = (float)(-(Mth.atan2(-d1, d3) * (double)(180F / (float)Math.PI)));
                // 原版这里是 setXRot(f4) 每 tick 直接赋值。盘旋时 CircleAroundAnchor 每
                // random(350) 会把 height 重设成 -4~+5（moveTargetPoint 的 Y 一次跳 8 格），
                // 实体又经常飞到目标点附近（d3 趋近 0），两者一叠加 atan2(-d1, d3) 就在
                // ±90° 之间反复跳，一次 180°——表现就是「一秒内上转 180 下转 180，
                // 前前后后一千多度」，和方块碰撞无关。这里按本工程 faceTowardsSmooth()、
                // faceDir() 同样的 3.0°/tick 限速；pitch 只有 ±90°、不存在环绕，用 approach。
                SoarWingBase.this.setXRot(Mth.approach(SoarWingBase.this.getXRot(), f4, 3.0F));
                float f5 = SoarWingBase.this.getYRot() + 90.0F;
                double d6 = (double)(this.speed * Mth.cos(f5 * ((float)Math.PI / 180F))) * Math.abs(d0 / d5);
                double d7 = (double)(this.speed * Mth.sin(f5 * ((float)Math.PI / 180F))) * Math.abs(d2 / d5);
                double d8 = (double)(this.speed * Mth.sin(f4 * ((float)Math.PI / 180F))) * Math.abs(d1 / d5);
                Vec3 vec3 = SoarWingBase.this.getDeltaMovement();
                SoarWingBase.this.setDeltaMovement(vec3.add((new Vec3(d6, d8, d7)).subtract(vec3).scale(0.2D)));
            }

        }
    }

    abstract class PhantomMoveTargetGoal extends Goal {
        public PhantomMoveTargetGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        protected boolean touchingTarget() {
            return SoarWingBase.this.moveTargetPoint.distanceToSqr(SoarWingBase.this.getX(), SoarWingBase.this.getY(), SoarWingBase.this.getZ()) < 4.0D;
        }
    }

    /**
     * 飞行位移：只用 {@code MoveControl} / 阶段机写好的 {@code deltaMovement} 走。
     *
     * <p>父类 {@code SummonedFlying.travel} 是「地面实体」的算法：每 tick 先
     * {@code moveRelative(0.02, 输入)} 再 {@code move} 再 {@code scale(0.91)} 阻尼。
     * 我们的速度是 {@code SoarWingMoveControl} 每 tick 用 0.2 插值写进去的，
     * 再被 {@code moveRelative} 叠一次输入、再乘 0.91 衰减，速度每 tick 都在
     * 「写入 → 叠加 → 衰减 → 下 tick 覆盖」之间抖，就是画面上的「飞行一顿一顿」。
     * 这里直接按写入值走，不再二次加工。</p>
     */
    @Override
    public void travel(Vec3 travelVector) {
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.calculateEntityAnimation(false);
    }

}
