package cn.blockforge.generated.goetysupreme.entity;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.GameRules;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.utils.ModLootTables;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import cn.blockforge.generated.goetysupreme.entity.AbstractGreenSmith;
import cn.blockforge.generated.goetysupreme.entity.AbstractWitherWarlord;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.GreenSmith;
import cn.blockforge.generated.goetysupreme.entity.GreenSmithServant;
import cn.blockforge.generated.goetysupreme.entity.ReaperNecromancer;
import net.minecraft.server.level.ServerBossEvent;
import cn.blockforge.generated.goetysupreme.util.SupremeBossMusic;
import cn.blockforge.generated.goetysupreme.util.WarlordNecromancerHate;
import cn.blockforge.generated.goetysupreme.entity.WitherWarlord;
import cn.blockforge.generated.goetysupreme.renderer.WitherWarlordBossBarOverlay;
import cn.blockforge.generated.goetysupreme.entity.WitherWarlordServant;

public class WitherWarlord extends AbstractWitherWarlord implements Enemy {

    private static final EntityDataAccessor<java.util.Optional<java.util.UUID>> DATA_BOSS_BAR_ID =
            SynchedEntityData.defineId(WitherWarlord.class,
                    EntityDataSerializers.OPTIONAL_UUID);

    private final ServerBossEvent bossBar =
            new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    private static final float PLAYER_HATE_DAMAGE_THRESHOLD = 20.0F;

    private static final int GREEN_SMITH_SCAN_INTERVAL = 10;

    private int greenSmithScanCooldown;

    private boolean greenSmithEngaged;

    public WitherWarlord(EntityType<? extends WitherWarlord> entityType, Level level) {
        super(entityType, level);
        this.bossBar.setVisible(true);
        this.entityData.set(DATA_BOSS_BAR_ID, java.util.Optional.of(this.bossBar.getId()));
        // 默认名字去掉「黑大帅」三字（= entity.goety_supreme.wither_warlord「无心督军」），
        // 只有 10% 概率沿用带「黑大帅」的旧名（用户口径 2026-11-14）。
        if (level.getRandom().nextFloat() < 0.1F) {
            this.setCustomName(Component.translatable("entity.goety_supreme.wither_warlord.full"));
        }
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
        this.targetSelector.addGoal(0, new HuntGreenSmithGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractPiglin.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class,
                10, true, false, victim -> victim instanceof com.Polarice3.Goety.common.entities.neutral.AbstractWitherNecromancer
                        || WarlordNecromancerHate.isNecromancerKind(victim)));
    }

    @Override
    public net.minecraft.sounds.SoundSource getSoundSource() {
        return net.minecraft.sounds.SoundSource.HOSTILE;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData,
            @Nullable CompoundTag tag) {
        this.setPersistenceRequired();
        // 被仪式召唤出现时的特效：照 WitherNecromancer.die 的死亡粒子（64 圈浓烟 + 火焰）
        if (!level.isClientSide() && spawnType == MobSpawnType.MOB_SUMMONED
                && level instanceof ServerLevel serverLevel) {
            for (int k = 0; k < 64; ++k) {
                float radius = this.random.nextFloat() * 4.0F;
                float angle = this.random.nextFloat() * ((float) Math.PI * 2F);
                double dx = Mth.cos(angle) * radius;
                double dy = 0.01D + this.random.nextDouble() * 0.5D;
                double dz = Mth.sin(angle) * radius;
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
                        this.getX() + dx * 0.1D, this.getY() + 0.3D, this.getZ() + dz * 0.1D,
                        0, dx, dy, dz, 0.5F);
                serverLevel.sendParticles(ParticleTypes.FLAME,
                        this.getX() + dx * 0.1D, this.getY() + 0.3D, this.getZ() + dz * 0.1D,
                        0, dx, dy, dz, 0.5F);
            }
        }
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

    /**
     * 不散落原版掉落物 —— 战利品全部装进死亡时生成的华丽宝箱。
     *
     * <p>照 Goety 的 {@code WitherNecromancer}：它在 {@code die()} 里调
     * {@code ModLootTables.createLootChest(...)} 用战利品表往箱子里塞东西。
     * 但它是 {@code super.die()} 之后才塞，而 {@code super.die()} 内部已经调过
     * {@code dropAllDeathLoot} 散落过一份 —— 照抄会双份。这里把散落整个关掉，
     * 只留宝箱那一条路径。
     */
    @Override
    protected void dropAllDeathLoot(DamageSource source) {
    }

    @Override
    public void die(DamageSource cause) {
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            // 死亡烟尘：64 圈向外扩散的浓烟与火焰（照 WitherNecromancer.die）
            for (int k = 0; k < 64; ++k) {
                float radius = this.random.nextFloat() * 4.0F;
                float angle = this.random.nextFloat() * ((float) Math.PI * 2F);
                double dx = Mth.cos(angle) * radius;
                double dy = 0.01D + this.random.nextDouble() * 0.5D;
                double dz = Mth.sin(angle) * radius;
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
                        this.getX() + dx * 0.1D, this.getY() + 0.3D, this.getZ() + dz * 0.1D,
                        0, dx, dy, dz, 0.5F);
                serverLevel.sendParticles(ParticleTypes.FLAME,
                        this.getX() + dx * 0.1D, this.getY() + 0.3D, this.getZ() + dz * 0.1D,
                        0, dx, dy, dz, 0.5F);
            }
            if (serverLevel.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                ModLootTables.createLootChest(this,
                        ModBlocks.LOFTY_CHEST.get().defaultBlockState(),
                        this.blockPosition(),
                        cause);
            }
        }
        super.die(cause);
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
        if (--this.greenSmithScanCooldown <= 0) {
            this.greenSmithScanCooldown = GREEN_SMITH_SCAN_INTERVAL;
            boolean nearby = this.hasNearbyGreenSmith();
            if (nearby != this.greenSmithEngaged) {
                this.greenSmithEngaged = nearby;
                this.resetPlayerHateDamage();
            }
        }
    }

    private void beginGreenSmithEncounter() {
        this.greenSmithEngaged = true;
        this.resetPlayerHateDamage();
    }

    private boolean playerHateReached() {
        return this.getPlayerHateDamage() > PLAYER_HATE_DAMAGE_THRESHOLD;
    }

    private boolean hasNearbyGreenSmith() {
        double range = this.getAttributeValue(Attributes.FOLLOW_RANGE);
        AABB box = this.getBoundingBox().inflate(range);
        for (AbstractGreenSmith smith : this.level().getEntitiesOfClass(AbstractGreenSmith.class, box)) {
            if (smith.isAlive() && this.canAttack(smith)) {
                return true;
            }
        }
        return false;
    }

    private static final class HuntGreenSmithGoal extends NearestAttackableTargetGoal<AbstractGreenSmith> {

        private final WitherWarlord warlord;

        HuntGreenSmithGoal(WitherWarlord warlord) {
            super(warlord, AbstractGreenSmith.class, true, false);
            this.warlord = warlord;
        }

        @Override
        public boolean canUse() {
            if (this.warlord.greenSmithEngaged && this.warlord.playerHateReached()) {
                return false;
            }
            if (!super.canUse()) {
                return false;
            }
            if (!this.warlord.greenSmithEngaged) {
                this.warlord.beginGreenSmithEncounter();
            }
            return !this.warlord.playerHateReached();
        }

        @Override
        public boolean canContinueToUse() {
            return !this.warlord.playerHateReached() && super.canContinueToUse();
        }
    }
}
