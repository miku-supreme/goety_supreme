package cn.blockforge.generated.goetysupreme.entity;

import java.util.Optional;
import java.util.UUID;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.Polarice3.Goety.common.network.ModServerBossInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * 敌对版煤炭傀儡 —— 和「黑大帅 / 仆从黑大帅」（{@code WitherWarlord extends AbstractWitherWarlord
 * implements Enemy} 对 {@code WitherWarlordServant}）完全同一套关系：
 * 独立注册的敌对生物，模型 / 8 段动画 / 召唤雷矿·近战·攻击三套技能与煤炭傀儡一致，但没有任何主人。
 *
 * 写法照 {@code WitherWarlord}：
 * <ul>
 *   <li>{@code extends CoalGolem} 复用本体；</li>
 *   <li>{@code implements Enemy} 让 {@code Summoned.isHostile()} 成立；</li>
 *   <li>{@code super.registerGoals()} 保留本体三套技能，再追加敌对目标；</li>
 *   <li>转换钩子返回 false，防止 {@code CoalGolem} 的敌对转换把它再转一次；</li>
 *   <li>血条用 Goety 通用的小 boss 条 {@link ModServerBossInfo}
 *       （凋灵死法 / 巫婆 / 红石傀儡同款，按视线延迟加玩家 + 每 5 刻 update）。</li>
 * </ul>
 */
public class HostileCoalGolem extends CoalGolem implements Enemy {

    private static final EntityDataAccessor<Optional<UUID>> DATA_BOSS_BAR_ID =
            SynchedEntityData.defineId(HostileCoalGolem.class, EntityDataSerializers.OPTIONAL_UUID);

    private final ModServerBossInfo bossInfo =
            new ModServerBossInfo(this, BossEvent.BossBarColor.RED, false, false);

    public HostileCoalGolem(EntityType<? extends HostileCoalGolem> type, Level level) {
        super(type, level);
        this.xpReward = 99;
        this.entityData.set(DATA_BOSS_BAR_ID, Optional.of(this.bossInfo.getId()));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_BOSS_BAR_ID, Optional.empty());
    }

    public Optional<UUID> getBossBarId() {
        return this.entityData.get(DATA_BOSS_BAR_ID);
    }

    @Override
    protected boolean convertsWhenHostile() {
        return false;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2,
                new NearestAttackableTargetGoal<>(this, Player.class, true).setUnseenMemoryTicks(300));
        this.targetSelector.addGoal(3,
                new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false).setUnseenMemoryTicks(300));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, false));
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (this.isActiveBoss()) {
            this.bossInfo.addPlayer(player);
        }
    }

    /**
     * 是否处于「真正的战斗状态」。
     *
     * 休眠中（结构刚生成、玩家没靠近）和苏醒动画过程中，都不显示 boss 血条、不播 BGM、不索敌。
     * 苏醒完成（{@code activateTick > 20} 且 pose 回到 STANDING）之后才算激活。
     */
    public boolean isActiveBoss() {
        return !this.isDormant() && !this.isActivating();
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossInfo.removePlayer(player);
    }

    @Override
    public void setCustomName(@org.jetbrains.annotations.Nullable Component name) {
        super.setCustomName(name);
        this.bossInfo.setName(this.getDisplayName());
    }

    // 掉落改由 loot table 接管（照敌对红石傀儡的做法）：
    // data/goety_supreme/loot_tables/entities/hostile_coal_golem.json

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && this.tickCount % 5 == 0) {
            boolean active = this.isActiveBoss();
            if (this.bossInfo.isVisible() != active) {
                this.bossInfo.setVisible(active);
            }
            if (active) {
                // startSeenByPlayer 可能早在「休眠/苏醒」阶段就调用过了，那时 isActiveBoss() 还是 false，
                // 玩家没被加进 boss 条。这里在激活后主动补一遍，否则苏醒完也不会出现血条。
                if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                    for (ServerPlayer player : serverLevel.getPlayers(
                            p -> p.isAlive() && p.distanceToSqr(this) < 64.0D * 64.0D)) {
                        this.bossInfo.addPlayer(player);
                    }
                }
                this.bossInfo.update();
            }
        }
    }
}
