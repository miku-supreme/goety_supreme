package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.common.entities.neutral.SummonedFlying;
import com.Polarice3.Goety.common.network.ModServerBossInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

/**
 * 凌翅（敌对小 boss 版）。本体逻辑全在 {@link SoarWingServant}，
 * 这里只把「庇护对象」收窄成幻翼（boss 不庇护亡灵仆从），并标记成敌对。
 */
public class SoarWing extends SoarWingServant implements Enemy {

    private final ModServerBossInfo bossInfo =
            new ModServerBossInfo(this, BossEvent.BossBarColor.RED, false, false);

    public SoarWing(EntityType<? extends SummonedFlying> type, Level level) {
        super(type, level);
    }

    @Override
    protected boolean isShadedUndeadAlly(LivingEntity living) {
        return false;
    }

    @Override
    protected boolean isBannerAlly(LivingEntity living) {
        return false;
    }

    @Override
    public boolean supportsBannerMode() {
        return false;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossInfo.addPlayer(player);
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

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && this.tickCount % 5 == 0) {
            this.bossInfo.update();
        }
    }

    /** 掉落物（用户 2026-11-27 口径）：幻翼膜 10~15、灵质 2~6、骨头 4~8、宝藏袋 1、凌翅尖牙 2。 */
    @Override
    protected void dropCustomDeathLoot(net.minecraft.world.damagesource.DamageSource source,
            int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (this.level().isClientSide) {
            return;
        }
        this.dropStack(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.PHANTOM_MEMBRANE,
                10 + this.random.nextInt(6)));
        this.dropStack(new net.minecraft.world.item.ItemStack(com.Polarice3.Goety.common.items.ModItems.ECTOPLASM.get(),
                2 + this.random.nextInt(5)));
        this.dropStack(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BONE,
                4 + this.random.nextInt(5)));
        this.dropStack(new net.minecraft.world.item.ItemStack(com.Polarice3.Goety.common.items.ModItems.TREASURE_POUCH.get(),
                1));
        this.dropStack(new net.minecraft.world.item.ItemStack(
                cn.blockforge.generated.goetysupreme.GeneratedMod.SOAR_WING_FANG.get(), 2));
        if (recentlyHit && this.random.nextFloat() < 0.25F) {
            this.dropStack(new net.minecraft.world.item.ItemStack(
                    cn.blockforge.generated.goetysupreme.GeneratedMod.MUSIC_DISC_SOAR_WING_THEME.get()));
        }
    }

    private void dropStack(net.minecraft.world.item.ItemStack stack) {
        if (!stack.isEmpty()) {
            this.spawnAtLocation(stack);
        }
    }
}
