package cn.blockforge.generated.goetysupreme.item;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.HeartlessBulwarkGuardServant;
import cn.blockforge.generated.goetysupreme.entity.HellshineTokenSummon;
import cn.blockforge.generated.goetysupreme.entity.WitherWarlordServant;
import cn.blockforge.generated.goetysupreme.util.ReviveCooldown;
import cn.blockforge.generated.goetysupreme.util.RingServantGear;
import cn.blockforge.generated.goetysupreme.util.ServantLimits;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.WitherSkeletonServant;
import com.Polarice3.Goety.common.items.revive.ReviveServantItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public final class HellshineTokenItem extends ReviveServantItem {
    // 用户口径：八格球半径内，同一玩家归属链的四名无心盾卫及四名凋灵骷髅，不献祭。
    private static final double RITUAL_RADIUS = 8.0D;
    private static final int REQUIRED_EACH = 4;

    public HellshineTokenItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.RARE));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return GeneratedMod.GHOST_NECROMANCER_HORN.get().getUseDuration(stack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return GeneratedMod.GHOST_NECROMANCER_HORN.get().getUseAnimation(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remainingUseDuration) {
        // 直接使用现有敌对小首领号角的整段蓄力特效，不另写近似粒子。
        GeneratedMod.GHOST_NECROMANCER_HORN.get().onUseTick(level, living, stack, remainingUseDuration);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (ReviveCooldown.isOnCooldown(player, stack)) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        if (!(level instanceof ServerLevel server) || !(living instanceof Player player)
                || player.isSpectator() || ReviveCooldown.isOnCooldown(player, stack)) {
            return stack;
        }
        if (!hasRitualServants(server, player)) {
            player.displayClientMessage(Component.translatable("item.goety_supreme.hellshine_token.requirements"), true);
            return stack;
        }
        if (stack.getTag() == null || !stack.getTag().contains("entity")) {
            player.displayClientMessage(Component.translatable("item.goety_supreme.hellshine_token.empty"), true);
            return stack;
        }
        Entity stored = ReviveServantItem.getSummon(stack, server);
        if (!(stored instanceof WitherWarlordServant warlord)) {
            if (stored != null) {
                stored.discard();
            }
            return stack;
        }
        if (!player.getUUID().equals(warlord.getOwnerId())) {
            player.displayClientMessage(Component.translatable("item.goety_supreme.hellshine_token.owner"), true);
            return stack;
        }
        if (!ServantLimits.hasRoom(server, player, warlord.getType())
                || server.getEntity(warlord.getUUID()) != null) {
            return stack;
        }
        var pos = player.blockPosition().relative(player.getDirection());
        warlord.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, player.getYRot(), 0.0F);
        warlord.setTrueOwner(player);
        // 仅重置复活健康/死亡计时并恢复主人；其它实体状态以死亡时封存的 NBT 为准。
        warlord.setHealth(warlord.getMaxHealth());
        warlord.deathTime = 0;
        warlord.hurtTime = 0;
        warlord.setPersistenceRequired();
        HellshineTokenSummon circle = new HellshineTokenSummon(server, pos, warlord, player, stack);
        if (server.addFreshEntity(circle)) {
            // 原号角 finishUsingItem:70–73 的完整成功音效与魂火，不附带其环境限制。
            playSummoningCall(server, player, pos);
            server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                    48, 1.1D, 1.2D, 1.1D, 0.03D);
            // 沿已有复活道具：生存模式交出一枚令牌；圈被中断或实体加入失败时返还原 NBT。
            ReviveCooldown.grantAfterRevive(player, stack);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                circle.holdToken();
            }
        }
        // 周围四名盾卫、四名凋灵骷髅只作为条件，永不消耗。
        return stack;
    }

    // 原 GhostNecromancerHornItem:95–100，保留原第六号变体与音量音调。
    private static void playSummoningCall(ServerLevel level, Player player, BlockPos pos) {
        Object variant = SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(6);
        if (variant instanceof Holder.Reference<?> ref && ref.value() instanceof SoundEvent call) {
            level.playSound(null, pos, call, SoundSource.NEUTRAL, 16.0F, 1.0F);
        }
    }

    private static boolean hasRitualServants(ServerLevel server, Player player) {
        int guards = 0;
        int skeletons = 0;
        for (LivingEntity servant : server.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(RITUAL_RADIUS))) {
            if (!servant.isAlive() || player.distanceToSqr(servant) > RITUAL_RADIUS * RITUAL_RADIUS
                    || (!(servant instanceof HeartlessBulwarkGuardServant)
                        && !(servant instanceof WitherSkeletonServant))) {
                continue;
            }
            Player owner = RingServantGear.ownerChainPlayer(servant);
            if (owner == null || !owner.getUUID().equals(player.getUUID())) {
                continue;
            }
            if (servant instanceof HeartlessBulwarkGuardServant) {
                ++guards;
            } else {
                ++skeletons;
            }
            if (guards >= REQUIRED_EACH && skeletons >= REQUIRED_EACH) {
                return true;
            }
        }
        return false;
    }
}
