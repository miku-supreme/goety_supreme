package cn.blockforge.generated.goetysupreme.entity;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.GameRules;
import com.Polarice3.Goety.utils.ModLootTables;
import cn.blockforge.generated.goetysupreme.renderer.GreenSmithFx;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import cn.blockforge.generated.goetysupreme.entity.AbstractGreenSmith;
import cn.blockforge.generated.goetysupreme.entity.AbstractWitherWarlord;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.GreenSmith;
import cn.blockforge.generated.goetysupreme.renderer.GreenSmithBossBarOverlay;
import cn.blockforge.generated.goetysupreme.entity.ReaperNecromancer;
import net.minecraft.server.level.ServerBossEvent;

public class GreenSmith extends AbstractGreenSmith implements Enemy {

    private static final EntityDataAccessor<java.util.Optional<java.util.UUID>> DATA_BOSS_BAR_ID =
            SynchedEntityData.defineId(GreenSmith.class, EntityDataSerializers.OPTIONAL_UUID);

    private final ServerBossEvent bossBar =
            new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.PROGRESS);

    private static final Component NAME_PHASE1 =
            Component.translatable("boss.goety_supreme.green_smith.phase1");
    private static final Component NAME_PHASE2 =
            Component.translatable("boss.goety_supreme.green_smith.phase2");

    /** 敌对绿豆的固定显示名 —— 生成时就定死，不再随阶段改名（用户口径 2026-11-14）。 */
    private static final Component NAME_FIXED = Component.literal("green smith");

    private boolean lastSecondPhase;

    public GreenSmith(EntityType<? extends GreenSmith> entityType, Level level) {
        super(entityType, level);
        this.bossBar.setVisible(true);
        this.entityData.set(DATA_BOSS_BAR_ID, java.util.Optional.of(this.bossBar.getId()));
    }

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_BOSS_BAR_ID, java.util.Optional.empty());
    }

    public java.util.Optional<java.util.UUID> getBossBarId() {
        return this.entityData.get(DATA_BOSS_BAR_ID);
    }

    @Override
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FleeWarlordGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /**
     * 战利品不再散落 —— 全部装进死亡时生成的青苹果宝箱。
     *
     * <p>照 {@code WitherWarlord} 的做法：{@code dropAllDeathLoot} 整个关掉，
     * 只留 {@link #handleBossDeath} 里 {@code ModLootTables.createLootChest} 那一条路径，避免双份掉落。
     * 只作用于 boss 绿豆，仆从版 {@code GreenSmithServant} 不受影响。
     */
    @Override
    protected void dropAllDeathLoot(DamageSource source) {
    }

    /**
     * 死亡收口只跑一次（粒子 + 青苹果宝箱）。
     *
     * <p>【关键】这几个 boss 的 {@code actuallyHurt} 都走 {@code SupremeBossHurt.hurt}，
     * 那里只做 {@code setHealth(...)}，**不会调用 {@code die()}** ——
     * {@code die} 是 {@code LivingEntity} 默认 {@code actuallyHurt} 里才调的，
     * 我们覆写了就没这一环。真正被调用的是 {@code tickDeath()}（{@code GreenSmithDefense.tickDeath}
     * 逐刻递增 deathTime、到 {@code DEATH_ANIMATION_TICKS} 后 remove）。
     * 所以死亡表现必须挂在 {@link #tickDeath()} 上，{@link #die} 只作兜底。
     */
    private boolean deathHandled;

    @Override
    public void tickDeath() {
        if (!this.level().isClientSide() && !this.deathHandled) {
            DamageSource last = this.getLastDamageSource();
            this.handleBossDeath(last != null ? last : this.damageSources().generic());
        }
        super.tickDeath();
    }

    @Override
    public void die(DamageSource cause) {
        if (!this.level().isClientSide()) {
            this.handleBossDeath(cause);
        }
        super.die(cause);
    }

    private void handleBossDeath(DamageSource cause) {
        if (this.deathHandled) {
            return;
        }
        this.deathHandled = true;
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        // 死亡烟尘：64 圈向外扩散，圈数/半径/角度/位置偏移全部照 WitherWarlord.die 1:1，
        // 只把 LARGE_SMOKE → 绿豆的绿火（Goety necro_fire）、FLAME → 绿色灵魂（Goety necro_effect）。
        // 【速度唯一不同】黑大帅的粒子速度就是 (dx, dy, dz)（水平最大 4 格/刻），
        // LARGE_SMOKE 体积大、寿命长，飞出去也看得见；绿火/绿魂是小粒子，
        // 4 格/刻会在一刻内飞出视野（这也是之前「好像没生效」的原因）。
        // 这里水平速度乘 0.1，和上面位置偏移的 0.1 系数一致，让绿火能在原地散开；垂直速度保留原值。
        for (int k = 0; k < 64; ++k) {
            float radius = this.random.nextFloat() * 4.0F;
            float angle = this.random.nextFloat() * ((float) Math.PI * 2F);
            double dx = Mth.cos(angle) * radius;
            double dy = 0.01D + this.random.nextDouble() * 0.5D;
            double dz = Mth.sin(angle) * radius;
            serverLevel.sendParticles(GreenSmithFx.necroFire(),
                    this.getX() + dx * 0.1D, this.getY() + 0.3D, this.getZ() + dz * 0.1D,
                    0, dx * 0.1D, dy, dz * 0.1D, 0.5F);
            serverLevel.sendParticles(GreenSmithFx.necroEffect(),
                    this.getX() + dx * 0.1D, this.getY() + 0.3D, this.getZ() + dz * 0.1D,
                    0, dx * 0.1D, dy, dz * 0.1D, 0.5F);
        }
        if (serverLevel.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            ModLootTables.createLootChest(this,
                    GeneratedMod.GREEN_SMITH_CHEST_BLOCK.get().defaultBlockState(),
                    this.blockPosition(),
                    cause);
        }
    }

    private static final class FleeWarlordGoal extends AvoidEntityGoal<AbstractWitherWarlord> {

        private final GreenSmith smith;

        FleeWarlordGoal(GreenSmith smith) {
            super(smith, AbstractWitherWarlord.class, 24.0F, 1.15D, 1.4D,
                    entity -> !smith.isWarlordHateReached());
            this.smith = smith;
        }

        @Override
        public boolean canUse() {
            return !this.smith.isClone() && !this.smith.isWarlordHateReached() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !this.smith.isWarlordHateReached() && super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            this.smith.setFleeingWarlord(true);
        }

        @Override
        public void stop() {
            super.stop();
            this.smith.setFleeingWarlord(false);
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData, @Nullable CompoundTag tag) {
        this.setPersistenceRequired();
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData, tag);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossBar.setName(this.getDisplayName());
    }

    @Override
    public Component getDisplayName() {
        if (this.hasCustomName()) {
            return super.getDisplayName();
        }
        // 敌对绿豆的名字固定为 "green smith"，不再按阶段切换（用户口径 2026-11-14）
        return NAME_FIXED;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            return;
        }
        if (this.tickCount % 5 == 0) {
            this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        }
        boolean secondPhase = this.isSecondPhase();
        if (secondPhase != this.lastSecondPhase) {
            this.lastSecondPhase = secondPhase;
            this.bossBar.setName(this.getDisplayName());
        }
    }
}
