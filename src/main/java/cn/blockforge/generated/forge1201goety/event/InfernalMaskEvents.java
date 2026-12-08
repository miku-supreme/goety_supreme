package cn.blockforge.generated.goetysupreme.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.tags.DamageTypeTags;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.IfritClone;
import cn.blockforge.generated.goetysupreme.event.InfernalMaskEvents;
import cn.blockforge.generated.goetysupreme.util.MinionGroundPlacement;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.item.InfernalMaskItem;

@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class InfernalMaskEvents {

    private static final String CLONE_CD = "InfernalMaskCloneCd";
    private static final String DODGE_CD = "InfernalMaskDodgeCd";
    private static final String DODGE_LAST = "InfernalMaskDodgeLast";
    /** 连续闪避的递增档位（0 = 未递增）。 */
    private static final String DODGE_STEP = "InfernalMaskDodgeStep";
    private static final int CLONE_COOLDOWN = 3600;
    /** 短闪避冷却：5 秒。 */
    private static final int DODGE_SHORT = 100;
    /** 连续闪避递增到 10 秒后的下一次冷却：20 秒。 */
    private static final int DODGE_PENALTY = 400;
    /** 两段闪避间隔 ≤ 200 刻（10 秒）算「连续」。 */
    private static final long DODGE_CHAIN_WINDOW = 200L;

    private InfernalMaskEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        var data = player.getPersistentData();
        int cloneCd = data.getInt(CLONE_CD);
        if (cloneCd > 0) {
            data.putInt(CLONE_CD, cloneCd - 1);
        }
        int dodgeCd = data.getInt(DODGE_CD);
        if (dodgeCd > 0) {
            data.putInt(DODGE_CD, dodgeCd - 1);
        }
        if (player.tickCount % 20 == 0 && !InfernalMaskItem.isWorn(player)) {
            IfritClone.discardFor(player);
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            IfritClone.discardFor(player);
            return;
        }
        // 用户口径（2026-12-08）：分身死亡，剩余冷却减半。
        if (event.getEntity() instanceof IfritClone clone) {
            LivingEntity owner = clone.getMaskOwner();
            if (owner instanceof ServerPlayer player) {
                var data = player.getPersistentData();
                int cd = data.getInt(CLONE_CD);
                if (cd > 0) {
                    data.putInt(CLONE_CD, Math.max(0, (int) (cd * 0.5F)));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() == net.minecraft.world.entity.EquipmentSlot.HEAD
                && event.getEntity() instanceof ServerPlayer player
                && !InfernalMaskItem.isWorn(player)) {
            IfritClone.discardFor(player);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (InfernalMaskItem.isWorn(player) && event.getSource().is(DamageTypeTags.IS_FIRE)) {
            com.mojang.logging.LogUtils.getLogger().info(
                    "[infernal_mask] fire damage canceled: {}", event.getSource().getMsgId());
            event.setCanceled(true);
            return;
        }
        // 弹射物：25% 概率完全免疫，其余 25% 免伤（用户 2026-12-08）。
        if (InfernalMaskItem.isWorn(player)
                && event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)) {
            if (player.getRandom().nextFloat() < 0.25F) {
                event.setCanceled(true);
                return;
            }
            event.setAmount(event.getAmount() * 0.75F);
        }
        // 用户口径（2026-12-08）：戴在 Curios 头饰槽时不再掉耐久。
    }

    public static void onAction(ServerPlayer player, int action, int direction) {
        com.mojang.logging.LogUtils.getLogger().info(
                "[infernal_mask] packet player={} action={} dir={} worn={} head={}",
                player.getGameProfile().getName(), action, direction,
                InfernalMaskItem.isWorn(player),
                player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD));
        if (action == 0) {
            // 再按一次 G：已有分身就收回，没有才召唤
            if (!dismissClone(player)) {
                summon(player);
            }
        } else if (action == 1) {
            dodge(player, direction);
        }
    }

    /**
     * 收回分身。已有分身则全部移除并返回 true；没有分身返回 false（调用方继续走召唤）。
     */
    private static boolean dismissClone(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        List<IfritClone> existing = level.getEntitiesOfClass(IfritClone.class,
                player.getBoundingBox().inflate(128.0D),
                clone -> player.getUUID().equals(clone.getMaskOwner() == null
                        ? null : clone.getMaskOwner().getUUID()));
        if (existing.isEmpty()) {
            return false;
        }
        for (IfritClone clone : existing) {
            // 消失前瞬移到「背离玩家 2 格」的偏移点，残影落在外侧 ——
            // 和出现时（从外侧朝玩家滑进来）对称，本体看起来是朝那个方向闪走的。
            double pdx = clone.getX() - player.getX();
            double pdz = clone.getZ() - player.getZ();
            double plen = Math.sqrt(pdx * pdx + pdz * pdz);
            if (plen < 1.0E-4D) {
                pdx = 0.0D;
                pdz = 1.0D;
                plen = 1.0D;
            }
            clone.moveTo(clone.getX() + (pdx / plen) * 2.0D, clone.getY(),
                    clone.getZ() + (pdz / plen) * 2.0D, clone.getYRot(), 0.0F);
            // 只多活 1 刻：够客户端在偏移点采到一帧残影，之后立刻移除
            clone.beginDismiss(1);
            // 收回音效：重生锚充能
            level.playSound(null, clone.getX(), clone.getY(), clone.getZ(),
                    net.minecraft.sounds.SoundEvents.RESPAWN_ANCHOR_CHARGE,
                    net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL,
                    clone.getX(), clone.getY() + 1.0D, clone.getZ(), 24, 0.5D, 0.8D, 0.5D, 0.02D);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,
                    clone.getX(), clone.getY() + 0.8D, clone.getZ(), 16, 0.4D, 0.6D, 0.4D, 0.01D);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,
                    clone.getX(), clone.getY() + 1.0D, clone.getZ(), 30, 0.45D, 0.9D, 0.45D, 0.03D);
        }
        com.mojang.logging.LogUtils.getLogger().info(
                "[infernal_mask] clone dismissed ({})", existing.size());
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                "message.goety_supreme.infernal_mask.dismissed"), true);
        // 用户口径（2026-12-08）：主动收回只保留 25% 剩余冷却（减少 75%）。
        int remaining = player.getPersistentData().getInt(CLONE_CD);
        player.getPersistentData().putInt(CLONE_CD, Math.max(0, (int) (remaining * 0.25F)));
        return true;
    }

    private static void summon(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (!InfernalMaskItem.isWorn(player)) {
            com.mojang.logging.LogUtils.getLogger().info("[infernal_mask] summon rejected: not worn");
            return;
        }
        var data = player.getPersistentData();
        if (data.getInt(CLONE_CD) > 0) {
            com.mojang.logging.LogUtils.getLogger().info(
                    "[infernal_mask] summon rejected: cooldown={}", data.getInt(CLONE_CD));
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "message.goety_supreme.infernal_mask.cooldown"), true);
            return;
        }
        List<IfritClone> existing = level.getEntitiesOfClass(IfritClone.class,
                player.getBoundingBox().inflate(128.0D),
                clone -> player.getUUID().equals(clone.getMaskOwner() == null ? null : clone.getMaskOwner().getUUID()));
        if (!existing.isEmpty()) {
            com.mojang.logging.LogUtils.getLogger().info(
                    "[infernal_mask] summon rejected: clone already exists ({})", existing.size());
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "message.goety_supreme.infernal_mask.exists"), true);
            return;
        }
        IfritClone clone = new IfritClone(ModEntityTypes.IFRIT_CLONE.get(), level);
        clone.setMaskOwner(player);
        double sx = player.getX() + player.getLookAngle().z * 1.5D;
        double sz = player.getZ() - player.getLookAngle().x * 1.5D;
        double sy = MinionGroundPlacement.groundFeetY(level, sx, sz, player.getY(),
                MinionGroundPlacement.SKELETON_CLEARANCE);
        // 入场：出生点沿着「最终位置 → 背离召唤者」的方向偏移 2 格。
        // 这样残影留在远离玩家的一侧，分身看起来是朝着玩家（亲王）方向滑进来的。
        // 和储君舞会六个分身一样：所有分身的残影都朝向外侧，本体朝亲王聚拢。
        double dirX = sx - player.getX();
        double dirZ = sz - player.getZ();
        double dirLen = Math.sqrt(dirX * dirX + dirZ * dirZ);
        if (dirLen < 1.0E-4D) {
            dirX = 0.0D;
            dirZ = 1.0D;
            dirLen = 1.0D;
        }
        double ox = sx + (dirX / dirLen) * 2.0D;
        double oz = sz + (dirZ / dirLen) * 2.0D;
        double oy = MinionGroundPlacement.groundFeetY(level, ox, oz, player.getY(),
                MinionGroundPlacement.SKELETON_CLEARANCE);
        clone.moveTo(ox, oy, oz, player.getYRot(), 0.0F);
        clone.setSpawnTarget(net.minecraft.core.BlockPos.containing(sx, sy, sz));
        boolean added = level.addFreshEntity(clone);
        com.mojang.logging.LogUtils.getLogger().info(
                "[infernal_mask] addFreshEntity={} pos={},{},{} alive={} removed={}",
                added, sx, sy, sz, clone.isAlive(), clone.isRemoved());
        if (added) {
            // 召唤音效：末影人传送
            level.playSound(null, sx, sy, sz,
                    net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT,
                    net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
            com.Polarice3.Goety.utils.ServerParticleUtil.sendGodRay(level, sx, sy, sz,
                    new com.Polarice3.Goety.utils.ColorUtil(0x8FE6DF));
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL,
                    sx, sy + 1.0D, sz, 24, 0.5D, 0.8D, 0.5D, 0.02D);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,
                    sx, sy + 0.8D, sz, 16, 0.4D, 0.6D, 0.4D, 0.01D);
            // 出现时的火焰（和消失对称）
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,
                    sx, sy + 1.0D, sz, 30, 0.45D, 0.9D, 0.45D, 0.03D);
            data.putInt(CLONE_CD, CLONE_COOLDOWN);
        }
    }

    private static void dodge(ServerPlayer player, int direction) {
        if (!InfernalMaskItem.isWorn(player)) {
            com.mojang.logging.LogUtils.getLogger().info("[infernal_mask] dodge rejected: not worn");
            return;
        }
        var data = player.getPersistentData();
        if (data.getInt(DODGE_CD) > 0) {
            com.mojang.logging.LogUtils.getLogger().info(
                    "[infernal_mask] dodge rejected: cooldown={}", data.getInt(DODGE_CD));
            return;
        }
        com.mojang.logging.LogUtils.getLogger().info(
                "[infernal_mask] dodge accepted dir={}", direction);
        long now = player.level().getGameTime();
        long last = data.getLong(DODGE_LAST);
        boolean chained = last > 0 && now - last <= DODGE_CHAIN_WINDOW;
        int step = data.getInt(DODGE_STEP);
        int cooldown;
        if (!chained) {
            // 超过 10 秒没闪：档位清零，回到 5 秒。
            step = 0;
            cooldown = DODGE_SHORT;
        } else {
            step++;
            if (step >= 6) {
                // 已经递增到 10 秒档（step 5），下一次必定 20 秒，之后重置递增。
                cooldown = DODGE_PENALTY;
                step = 0;
            } else {
                // step 1..5 → 6 / 7 / 8 / 9 / 10 秒
                cooldown = DODGE_SHORT + step * 20;
            }
        }
        data.putInt(DODGE_STEP, step);
        data.putLong(DODGE_LAST, now);
        data.putInt(DODGE_CD, cooldown);

        double yaw = Math.toRadians(player.getYRot());
        double sign = direction == 0 ? -1.0D : 1.0D;
        double sideX = -Math.cos(yaw) * sign;
        double sideZ = -Math.sin(yaw) * sign;
        double fromX = player.getX();
        double fromZ = player.getZ();
        player.push(sideX * 1.4D, 0.0D, sideZ * 1.4D);
        player.setDeltaMovement(sideX * 1.4D, 0.0D, sideZ * 1.4D);
        player.invulnerableTime = 20;
        player.hasImpulse = true;
        player.hurtMarked = true;
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_CRIT,
                net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
        com.mojang.logging.LogUtils.getLogger().info(
                "[infernal_mask] dodge moved from={},{} to={},{} vel={},{}",
                fromX, fromZ, player.getX(), player.getZ(),
                player.getDeltaMovement().x, player.getDeltaMovement().z);
        if (player.level() instanceof ServerLevel server) {
            for (int i = 1; i <= 8; i++) {
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,
                        player.getX() - sideX * i * 0.35D, player.getY() + 0.9D,
                        player.getZ() - sideZ * i * 0.35D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }
}
