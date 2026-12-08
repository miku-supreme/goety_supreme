package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.util.ServantLimits;
import com.Polarice3.Goety.common.entities.util.SummonCircleBoss;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 复用真实首领召唤圈，在其原有特效结束后播放军阀火焰爆发，再加入真实仆从。 */
public final class HellshineTokenSummon extends SummonCircleBoss {
    private final WitherWarlordServant warlord;
    private final Player owner;
    private final ItemStack token;
    private boolean tokenHeld;
    private boolean completed;
    private boolean ticking;

    public HellshineTokenSummon(ServerLevel level, BlockPos pos, WitherWarlordServant warlord,
            Player owner, ItemStack token) {
        super(level, pos, warlord);
        this.warlord = warlord;
        this.owner = owner;
        this.token = token.copyWithCount(1);
    }

    public void holdToken() {
        this.tokenHeld = true;
    }

    @Override
    public void tick() {
        // 2.5.60.0 原圈在寿命刻直接 addFreshEntity；暂存真实引用，让原 tick 完整播放
        // 音效、冲击波与结束粒子，但只由下方回调加入同一个真实实体，绝不造占位怪。
        Entity pending = this.entity;
        this.entity = null;
        ticking = true;
        try {
            super.tick();
        } finally {
            ticking = false;
            this.entity = pending;
        }
        if (!(level() instanceof ServerLevel server) || completed || tickCount != getLifeSpan()) {
            return;
        }
        completed = true;
        if (!owner.isAlive() || owner.isRemoved() || owner.level() != server
                || !ServantLimits.hasRoom(server, owner, warlord.getType())
                || server.getEntity(warlord.getUUID()) != null) {
            refundToken();
            return;
        }
        // 与军阀大跳落地使用同一个已有效果方法，保持全部原值。
        warlord.spawnIgnisFlameBurst(server, warlord.position());
        if (!server.addFreshEntity(warlord)) {
            refundToken();
        } else {
            tokenHeld = false;
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!ticking && !completed) {
            refundToken();
        }
        super.remove(reason);
    }

    @Override
    public void onRemovedFromWorld() {
        // 区块卸载可直接走 final setRemoved，不能只覆盖 remove。
        if (!ticking && !completed) {
            refundToken();
        }
        super.onRemovedFromWorld();
    }

    private void refundToken() {
        if (!tokenHeld || !(level() instanceof ServerLevel server)) {
            return;
        }
        tokenHeld = false;
        ItemStack refund = token.copy();
        Player currentOwner = server.getServer().getPlayerList().getPlayer(owner.getUUID());
        if (currentOwner != null && currentOwner.isAlive()) {
            currentOwner.getInventory().add(refund);
        }
        if (!refund.isEmpty()) {
            server.addFreshEntity(new ItemEntity(server, getX(), getY(), getZ(), refund));
        }
    }
}
