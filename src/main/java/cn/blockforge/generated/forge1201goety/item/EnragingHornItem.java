package cn.blockforge.generated.goetysupreme.item;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ally.TwilightGoat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.InstrumentTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class EnragingHornItem extends Item {
    private static final String KEY = "goety_supreme:enraging_horn";
    private static final int RANGE = 16, DURATION = 60 * 20, COOLDOWN = 20 * 20;
    private static final float RAM_DAMAGE = 5.0F;

    public EnragingHornItem() {
        super(new Properties().stacksTo(1));
    }

    @Override public int getUseDuration(ItemStack stack) { return 25; } // 同收割号角
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.TOOT_HORN; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, net.minecraft.world.entity.LivingEntity user) {
        if (!(level instanceof ServerLevel server) || !(user instanceof Player player) || !player.isAlive()
                || player.isSpectator() || player.getCooldowns().isOnCooldown(this)) return stack;
        player.getCooldowns().addCooldown(this, COOLDOWN);
        server.playSound(null, player.blockPosition(), SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(6).value(),
                SoundSource.NEUTRAL, 16.0F, 1.0F);
        for (Mob goat : server.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(RANGE),
                m -> (m instanceof Goat || m instanceof TwilightGoat) && m.isAlive() && m.distanceToSqr(player) <= RANGE * RANGE)) {
            goat.addEffect(new MobEffectInstance(GoetyEffects.WILD_RAGE.get(), DURATION), player);
            CompoundTag state = new CompoundTag();
            state.putUUID("Caller", player.getUUID());
            state.putLong("Until", server.getGameTime() + DURATION);
            goat.getPersistentData().put(KEY, state);
            goat.getNavigation().stop();
            goat.setTarget(null);
            windup(goat, state);
        }
        return stack;
    }

    // 蓄力、低头事件、冲锋速度及下一轮间隔来自 TwilightGoat.GoatChargeGoal。
    private static void windup(Mob goat, CompoundTag state) {
        state.putInt("Windup", 20 + goat.getRandom().nextInt(20));
        goat.level().broadcastEntityEvent(goat, (byte)58);
        if (goat instanceof TwilightGoat twilight) twilight.setCharging(true);
    }

    private static void stop(Mob goat) {
        goat.level().broadcastEntityEvent(goat, (byte)59);
        goat.getNavigation().stop();
        goat.setSpeed(0);
        goat.setZza(0);
        goat.setXxa(0);
        if (goat instanceof TwilightGoat twilight) twilight.setCharging(false);
    }

    public static boolean tickCharge(Mob goat) {
        CompoundTag data = goat.getPersistentData();
        if (!data.contains(KEY, 10)) return false;
        CompoundTag state = data.getCompound(KEY);
        Player player = state.hasUUID("Caller") ? goat.level().getPlayerByUUID(state.getUUID("Caller")) : null;
        long now = goat.level().getGameTime();
        if (player == null || !player.isAlive() || player.isSpectator() || now >= state.getLong("Until")
                || !goat.hasEffect(GoetyEffects.WILD_RAGE.get())) {
            stop(goat);
            data.remove(KEY);
            return false;
        }
        if (now < state.getLong("Retry")) {
            goat.getLookControl().setLookAt(player, 10.0F, goat.getMaxHeadXRot());
            goat.getLookControl().tick();
            return true;
        }
        if (!state.contains("Windup")) {
            goat.getNavigation().stop();
            windup(goat, state);
        }
        goat.getLookControl().setLookAt(player, 10.0F, goat.getMaxHeadXRot());
        goat.getLookControl().tick();
        int left = state.getInt("Windup") - 1;
        state.putInt("Windup", left);
        if (left > 0) {
            goat.setZza(0);
            goat.setXxa(0);
            return true;
        }
        if (goat.getBoundingBox().intersects(player.getBoundingBox()) && goat.hasLineOfSight(player)) {
            // 先结算本轮状态，防止同一次接触在下一刻再扣血或掉角。
            state.remove("Windup");
            state.putLong("Retry", now + 100 + goat.getRandom().nextInt(201));
            impact(goat, player);
            stop(goat);
            return true;
        }
        if (left == 0 || goat.getNavigation().isDone()) {
            if (!goat.getNavigation().moveTo(player, 3.0D)) {
                stop(goat);
                state.remove("Windup");
            }
        }
        goat.getNavigation().tick();
        goat.getMoveControl().tick();
        goat.getJumpControl().tick();
        return true;
    }

    private static void impact(Mob goat, Player player) {
        boolean screaming, dropped;
        if (goat instanceof Goat vanilla) {
            screaming = vanilla.isScreamingGoat();
            dropped = vanilla.dropHorn(); // 原版已自行生成带音色的角
        } else {
            TwilightGoat twilight = (TwilightGoat)goat;
            screaming = twilight.isScreamingGoat();
            dropped = !twilight.hasLifespan() && twilight.getLifespan() <= 0 && twilight.dropHorn();
            if (dropped) {
                ItemStack horn = new ItemStack(Items.GOAT_HORN);
                InstrumentItem.setRandom(horn, screaming ? InstrumentTags.SCREAMING_GOAT_HORNS : InstrumentTags.REGULAR_GOAT_HORNS, goat.getRandom());
                goat.spawnAtLocation(horn);
            }
        }
        goat.playSound(screaming ? SoundEvents.GOAT_SCREAMING_RAM_IMPACT : SoundEvents.GOAT_RAM_IMPACT, 1, 1);
        if (dropped) goat.playSound(screaming ? SoundEvents.GOAT_SCREAMING_HORN_BREAK : SoundEvents.GOAT_HORN_BREAK, 1, 1);
        Vec3 dir = player.position().subtract(goat.position()).multiply(1, 0, 1).normalize();
        if (dir.lengthSqr() == 0) dir = Vec3.directionFromRotation(0, goat.getYRot());
        // 暮光山羊成年冲撞的水平系数、黑大帅斩击末段的击飞量。
        // 主人主动吹号引发的撞击按碰撞位置结算，避免 Goety 将其误作仆从主动攻击主人。
        var source = goat.damageSources().mobAttack(goat);
        if (goat instanceof TwilightGoat twilight && twilight.getTrueOwner() == player) {
            source = new net.minecraft.world.damagesource.DamageSource(source.typeHolder(), goat.position());
        }
        player.hurt(source, RAM_DAMAGE);
        player.push(dir.x * 2.5D, 0.7D, dir.z * 2.5D);
        player.hurtMarked = true;
    }
}
