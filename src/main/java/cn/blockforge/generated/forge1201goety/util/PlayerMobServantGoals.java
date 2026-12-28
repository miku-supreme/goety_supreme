package cn.blockforge.generated.goetysupreme.util;

import cn.blockforge.generated.goetysupreme.entity.BattleTrace;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.api.items.IPersist;
import com.Polarice3.Goety.api.items.ISoulRepair;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.ai.SummonTargetGoal;
import com.Polarice3.Goety.common.entities.projectiles.ScytheSlash;
import com.Polarice3.Goety.common.entities.projectiles.VoidSlash;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.neutral.Wartling;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.ModTiers;
import com.Polarice3.Goety.common.items.equipment.BladeOfEnderItem;
import com.Polarice3.Goety.common.items.equipment.DarkScytheItem;
import com.Polarice3.Goety.common.items.equipment.DeathScytheItem;
import com.Polarice3.Goety.common.items.revive.ReviveServantItem;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.ItemHelper;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.SEHelper;
import com.mojang.datafixers.util.Pair;
import java.util.function.Supplier;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.common.extensions.IForgeItemStack;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.ToolActions;

import cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobMeleeAttackGoal;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobWandSpellGoal;
import cn.blockforge.generated.goetysupreme.compat.BetterMobCombatCompat;
import cn.blockforge.generated.goetysupreme.compat.JerotesItems;
import cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.entity.PickupPolicy;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobEatMode;
import cn.blockforge.generated.goetysupreme.util.PlayerMobServantGoals;
import cn.blockforge.generated.goetysupreme.util.RingServantGear;
import cn.blockforge.generated.goetysupreme.compat.SakuraGearCompat;
import cn.blockforge.generated.goetysupreme.util.ServantMineAvoidance;

public final class PlayerMobServantGoals {
    public PlayerMobServantGoals() {}
    public static final class AdaptiveWeaponGoal extends PlayerMobMeleeAttackGoal {
        final PlayerMobServant servant;

        boolean jumpCritPending;
        private LivingEntity groundStrikeDue;
        int jumpCritHoldTicks;

        private long betterCombatAttackToken;
        private boolean betterCombatAttackQueued;
        private boolean betterCombatUpswingStarted;
        private LivingEntity betterCombatAttackTarget;
        private ItemStack betterCombatAttackWeapon = ItemStack.EMPTY;

        public static final int JUMP_CRIT_HOLD_LIMIT_TICKS = 30;


        public AdaptiveWeaponGoal(PlayerMobServant servant, double speed) {
            super(servant, speed, true);
            this.servant = servant;
        }

        @Override
        public boolean canUse() {
            return isAdaptiveMeleeState()
                    && servant.getTarget() != null
                    && servant.isValidCombatTargetForGoal(servant.getTarget())
                    && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = servant.getTarget();
            return isAdaptiveMeleeState()
                    && target != null
                    && target.isAlive()
                    && servant.isValidCombatTargetForGoal(target)
                    && super.canContinueToUse();
        }

        private boolean isAdaptiveMeleeState() {
            return !servant.isPureWandCasterSetup()
                    && !(servant.getMainHandItem().getItem() instanceof BowItem)
                    && !(servant.getMainHandItem().getItem() instanceof CrossbowItem)
                    && !servant.isTridentRangedEngagement()
                    && !servant.isThrowEngagement()
                    && !servant.isEnderPearlEngagement()
                    && !holdsJerotesSpearLike(servant);
        }

        public static boolean holdsJerotesSpearLike(PlayerMobServant servant) {
            ItemStack main = servant.getMainHandItem();
            return (JerotesItems.isSpear(main) || JerotesItems.isPike(main))
                    && JerotesVillageCompat.isJerotesSpearGoalLoadable();
        }

        private boolean isBetterCombatAttackValid(long token, LivingEntity target, ItemStack weapon) {
            return token == betterCombatAttackToken
                    && servant.isAlive()
                    && !servant.isRemoved()
                    && target != null
                    && target == servant.getTarget()
                    && target.isAlive()
                    && servant.isValidCombatTargetForGoal(target)
                    && isAdaptiveMeleeState()
                    // 同一 ItemStack 实例代表仍持有同一把武器；耐久和自定义 NBT 可在群体命中时变化。
                    && weapon == servant.getMainHandItem();
        }

        private void cancelBetterCombatAttack() {
            betterCombatAttackToken++;
            if (betterCombatUpswingStarted) {
                BetterMobCombatCompat.cancelUpswing(this.mob);
            }
            betterCombatAttackQueued = false;
            betterCombatUpswingStarted = false;
            betterCombatAttackTarget = null;
            betterCombatAttackWeapon = ItemStack.EMPTY;
        }

        private boolean tryBetterCombatAttack(LivingEntity target) {
            if (!BetterMobCombatCompat.isLoaded()) {
                return false;
            }
            if (betterCombatAttackQueued) {
                return true;
            }

            long oldToken = betterCombatAttackToken;
            boolean oldQueued = betterCombatAttackQueued;
            boolean oldStarted = betterCombatUpswingStarted;
            LivingEntity oldTarget = betterCombatAttackTarget;
            ItemStack oldWeapon = betterCombatAttackWeapon;

            long token = oldToken + 1L;
            ItemStack weapon = servant.getMainHandItem();
            betterCombatAttackToken = token;
            betterCombatAttackQueued = true;
            betterCombatUpswingStarted = false;
            betterCombatAttackTarget = target;
            betterCombatAttackWeapon = weapon;

            BetterMobCombatCompat.AttackResult result = BetterMobCombatCompat.tryStartAttack(
                    this.mob, target,
                    () -> {
                        boolean valid = isBetterCombatAttackValid(token, target, weapon);
                        if (!valid && token == betterCombatAttackToken) {
                            betterCombatAttackQueued = false;
                        }
                        return valid;
                    },
                    ()->{if(!servant.isUsingShield() || JerotesItems.isTwoHanded(servant.getMainHandItem()))servant.stopShieldGuard();},
                    () -> {
                        if (isBetterCombatAttackValid(token, target, weapon)) {
                            betterCombatAttackQueued = false;
                            betterCombatUpswingStarted = true;
                        }
                    },
                    () -> {
                        if (token == betterCombatAttackToken) {
                            betterCombatAttackQueued = false;
                            betterCombatUpswingStarted = false;
                            betterCombatAttackTarget = null;
                            betterCombatAttackWeapon = ItemStack.EMPTY;
                        }
                    },
                    (attacker, hit) -> {
                        if (betterCombatUpswingStarted
                                && isBetterCombatAttackValid(token, target, weapon)) {
                            attacker.doHurtTarget(hit);
                        }
                    });

            if (result == BetterMobCombatCompat.AttackResult.QUEUED_BY_BETTER_COMBAT) {
                accepted();
                return true;
            }

            betterCombatAttackToken = oldToken;
            betterCombatAttackQueued = oldQueued;
            betterCombatUpswingStarted = oldStarted;
            betterCombatAttackTarget = oldTarget;
            betterCombatAttackWeapon = oldWeapon;
            if(result==BetterMobCombatCompat.AttackResult.OUT_OF_REACH){
        if(BattleTrace.enabled(servant))BattleTrace.note(servant,"BMC拒绝","原生武器范围不足");
                if(PlayerMobMeleeAttackGoal.gapDistanceSqr(servant,target)<=getAttackReachSqr(target))reposition();
                return true;
            }
            return result == BetterMobCombatCompat.AttackResult.HANDLED_BY_BETTER_COMBAT;
        }

        @Override
        public void start() {
            cancelBetterCombatAttack();
            super.start();
            jumpCritPending = false;
            jumpCritHoldTicks = 0;
        }

        @Override
        public void stop() {
            cancelBetterCombatAttack();
            super.stop();
            jumpCritPending = false;
            jumpCritHoldTicks = 0;
            if(!servant.isUsingShield() || !servant.closePursuit(servant.getTarget()) || !servant.recoveryActive() && !servant.isUnderFocusFire())servant.stopShieldGuard();
            servant.setCombatChaseSprint(false);
        }

        @Override
        public void tick() {
            if (BetterMobCombatCompat.isLoaded()
                    && (betterCombatAttackQueued || betterCombatUpswingStarted)
                    && !isBetterCombatAttackValid(betterCombatAttackToken,
                            betterCombatAttackTarget, betterCombatAttackWeapon)) {
                cancelBetterCombatAttack();
            }
            super.tick();
            LivingEntity target = servant.getTarget();
            boolean mobile = target != null && !servant.tactics.profile().caster()
                    && (servant.tactics.locked(target) || servant.getNavigation() instanceof cn.blockforge.generated.goetysupreme.ai.PlayerMobHazards nav && nav.preferRange(target));
            if ((servant.isUsingShield() || !betterCombatAttackQueued && !(betterCombatUpswingStarted && BetterMobCombatCompat.windingUp(servant))) && servant.guardApproach(target)) {
                servant.startShieldGuard(target);
            } else {
                servant.stopShieldGuard();
            }
            servant.updateCombatCrouch(target);
            boolean approachSlow = servant.isCrouchGuarding()
                    || (servant.isDaggerSneaking() && target != null
                            && PlayerMobMeleeAttackGoal.gapDistanceSqr(servant, target)
                                    > servant.meleeAttackReachSqr());
            if (approachSlow) {
                servant.getNavigation().setSpeedModifier(
                        Math.max(0.05D, PlayerMobServantConfig.SHIELD_APPROACH_SPEED.get()));
            } else {
                servant.getNavigation().setSpeedModifier(1.0D);
            }
            boolean outOfMelee = target != null && target.isAlive() && !jumpCritPending
                    && PlayerMobMeleeAttackGoal.gapDistanceSqr(servant, target)
                    > servant.meleeAttackReachSqr();
            if(!(servant.getNavigation() instanceof cn.blockforge.generated.goetysupreme.ai.PlayerMobHazards nav && nav.stanceControlsMovement()))
                servant.setCombatChaseSprint(outOfMelee || mobile && servant.tactics.locked(target));
        }

        @Override
        public void checkAndPerformAttack(LivingEntity target, double distanceSqr) {
            if(groundStrikeDue!=target || distanceSqr>getAttackReachSqr(target))groundStrikeDue=null;
        if(BattleTrace.enabled(servant))BattleTrace.note(servant,"出刀检查",distanceSqr,getAttackReachSqr(target),getTicksUntilNextAttack(),jumpCritPending,betterCombatAttackQueued,betterCombatUpswingStarted);
            if(servant.skills.active())return;
            // 切目标导致目标任务重启时，仍按实体保存的起跳状态等待下落。
            if(timing().waiting() && !servant.onGround())jumpCritPending=true;
            if (!jumpCritPending && BetterMobCombatCompat.isLoaded() && !servant.getMainHandItem().isEmpty()) {
                if (!isAdaptiveMeleeState()) {
                    cancelBetterCombatAttack();
                    return;
                }
                if (tryBetterCombatAttack(target)) {
                    jumpCritPending = false;
                    return;
                }
                // 仅当外部武器接口没有接管时回到同一套攻击时序。
            }

            boolean inMelee = distanceSqr <= getAttackReachSqr(target);
            if(!jumpCritPending && inMelee && servant.airborneStrike(target) && !servant.jumpUnsafe(target)){
                if(servant.fallDistance>0 && isTimeToAttack()){
                    if(BattleTrace.enabled(servant))BattleTrace.event(servant,"下落接刀",target.getId(),servant.isSprinting());
                    performJumpHit(target);return;
                }
                if(servant.fallDistance<=0 && fallingInReach(target)){
                    if(BattleTrace.enabled(servant))BattleTrace.note(servant,"跳劈窗口","普通跑跳等待下落");
                    return;
                }
            }
            if (jumpCritPending) {
                boolean falling = !servant.onGround() && servant.fallDistance > 0.0F;
                if (falling && inMelee && isTimeToAttack() && !servant.jumpUnsafe(target) && servant.airborneStrike(target)) {
                    jumpCritPending = false;
                    performJumpHit(target);
                    return;
                }
                if (servant.onGround() || ++jumpCritHoldTicks > JUMP_CRIT_HOLD_LIMIT_TICKS) {
                    jumpCritPending = false;
                    if(inMelee && !isTimeToAttack())groundStrikeDue=target;
                    if (servant.onGround() && inMelee && isTimeToAttack())performAttack(target);
                    else servant.restoreJumpShield(target);
                }
                return;
            }
            if(groundStrikeDue==target && servant.onGround()){
                if(BattleTrace.enabled(servant))BattleTrace.note(servant,"跳劈窗口","上次下落错过保护窗口，等首个合法平砍",getTicksUntilNextAttack());
                if(isTimeToAttack())performAttack(target);
                return;
            }
            boolean safe=inMelee && !servant.jumpUnsafe(target);
            boolean eligible=safe && !servant.isStaying() && !servant.isNoGravity() && servant.shouldAttemptJumpAttack(target);
            int lead=cn.blockforge.generated.goetysupreme.ai.MeleeTiming.fallingAfter(servant.getAttributeValue(ForgeMod.ENTITY_GRAVITY.get()),JUMP_CRIT_HOLD_LIMIT_TICKS);
            boolean launch=eligible && timing().launch(getTicksUntilNextAttack(),lead) && clearJump(lead);
            if(BattleTrace.enabled(servant))BattleTrace.note(servant,"跳劈窗口",!inMelee?"距离":!safe?"即时威胁或恢复":!eligible?"姿态武器或横扫":launch?"主动起跳":"冷却或碰撞",lead,getTicksUntilNextAttack());
            if(launch){
                jumpCritPending = true;
                jumpCritHoldTicks = 0;
                servant.jumpForCrit();
                return;
            }
            if (!inMelee || !isTimeToAttack()) {
                return;
            }
            performAttack(target);
        }

        private boolean clearJump(int lead){
            double dy=cn.blockforge.generated.goetysupreme.ai.MeleeTiming.JUMP,h=0,g=servant.getAttributeValue(ForgeMod.ENTITY_GRAVITY.get());
            Vec3 prior=Vec3.ZERO,drift=servant.getDeltaMovement().multiply(1,0,1);
            for(int i=0;i<lead;i++){
                h+=dy;dy=(dy-g)*.98F;
                Vec3 step=prior.add(drift.x,h-prior.y,drift.z);
                if(servant.getMoveControl() instanceof cn.blockforge.generated.goetysupreme.ai.PlayerMobStrafeMoveControl control && control.jumpIntersects(i+1,prior,step))return false;
                if(!servant.level().noCollision(servant,servant.getBoundingBox().move(step)))return false;
                prior=step;drift=drift.scale(.91F);
            }
            return servant.level().noCollision(servant,servant.getBoundingBox().expandTowards(0,h,0));
        }
        private boolean fallingInReach(LivingEntity target){
            var v=servant.getDeltaMovement();double dy=v.y,g=servant.getAttributeValue(ForgeMod.ENTITY_GRAVITY.get());
            var box=servant.getBoundingBox();var foe=PlayerMobMeleeAttackGoal.nearestBox(servant,target);
            if(g<=0)return false;
            for(int t=1;t<=JUMP_CRIT_HOLD_LIMIT_TICKS;t++){
                box=box.move(v.x,dy,v.z);foe=foe.move(target.getDeltaMovement());
                if(!servant.level().noCollision(servant,box))return false;
                if(dy<0)return getTicksUntilNextAttack()<=t && PlayerMobMeleeAttackGoal.gapDistanceSqr(box,foe)<=getAttackReachSqr(target);
                dy=(dy-g)*.98F;v=v.scale(.91F);
            }
            return false;
        }
        public void performJumpHit(LivingEntity target) {
            boolean sprint=servant.isSprinting();
            if(sprint)servant.setCombatChaseSprint(false);
            timing().swing(mob.level().getGameTime(),true);
            servant.stopShieldGuard();
            try{
                this.mob.swing(InteractionHand.MAIN_HAND);
                finishStrike(target);
            }finally{servant.restoreJumpShield(target);if(sprint)servant.setCombatChaseSprint(true);}
        }

        private void finishStrike(LivingEntity target){
            groundStrikeDue=null;
            if(servant.strikeReachablePart(target))accepted();
            else if(target.isAlive() && cn.blockforge.generated.goetysupreme.entity.PlayerMobAttackValue.protection(target)==0)reposition();
        }

        public void performAttack(LivingEntity target) {
            resetAttackCooldown();
            this.mob.swing(InteractionHand.MAIN_HAND);
            finishStrike(target);
        }
    }
    public static final class PlayerCommandPositionGoal extends Goal {
        final PlayerMobServant servant;
        final double speed;
        int pathDelay;

        public PlayerCommandPositionGoal(PlayerMobServant servant, double speed) {
            this.servant = servant;
            this.speed = speed;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return servant.getTarget() == null && servant.isCommanded() && !servant.isStaying()
                    && (servant.commandPos != null || servant.commandPosEntity != null);
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            pathDelay = 0;
        }

        @Override
        public void stop() {
            servant.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (--pathDelay > 0) {
                return;
            }
            if (servant.commandPosEntity != null && servant.commandPosEntity.isAlive()) {
                servant.getNavigation().moveTo(servant.commandPosEntity, speed);
            } else if (servant.commandPos != null) {
                servant.getNavigation().moveTo(servant.commandPos.getX() + 0.5D, servant.commandPos.getY(),
                        servant.commandPos.getZ() + 0.5D, speed);
            } else {
                servant.getNavigation().stop();
                return;
            }
            pathDelay = 10;
        }
    }
    public static final class PlayerMobTridentAttackGoal extends Goal {
        public static final double MAX_THROW_RANGE_SQR = 16.0D * 16.0D;

        public static final int AIM_WINDUP_TICKS = 10;
        final PlayerMobServant servant;
        int throwCooldown;
        int seeTime;
        int strafingTime = -1;
        boolean strafingClockwise;
        boolean strafingBackwards;

        public PlayerMobTridentAttackGoal(PlayerMobServant servant) {
            this.servant = servant;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean canUse() {
            return servant.isTridentRangedEngagement() && !servant.isThrowEngagement();
        }

        @Override
        public boolean canContinueToUse() {
            return servant.isTridentRangedEngagement() && !servant.isThrowEngagement();
        }

        @Override
        public void start() {
            throwCooldown = AIM_WINDUP_TICKS;
            servant.setTridentRaised(true);
            seeTime = 0;
            strafingTime = -1;
            strafingClockwise = servant.getRandom().nextBoolean();
            strafingBackwards = false;
            servant.stopShieldGuard();
            servant.startUsingItem(InteractionHand.MAIN_HAND);
        }

        @Override
        public void stop() {
            servant.setTridentRaised(false);
            if (servant.isUsingTridentAim()) {
                servant.stopUsingItem();
            }
            servant.stopShieldGuard();
            servant.getNavigation().stop();
            servant.setCombatChaseSprint(false);
            seeTime = 0;
            strafingTime = -1;
            strafingBackwards = false;
        }

        @Override
        public void tick() {
            LivingEntity target = servant.getTarget();
            if (target == null || !target.isAlive()) {
                return;
            }
            if (!servant.isTridentRangedEngagement()) {servant.setTridentRaised(false);return;}
            servant.setTridentRaised(true);
            double distanceSqr = servant.distanceToSqr(target);
            boolean canSee = servant.hasLineOfSight(target);
            boolean sawTarget = seeTime > 0;
            if (canSee != sawTarget) {
                seeTime = 0;
            }
            seeTime += canSee ? 1 : -1;
            boolean withinThrow = distanceSqr <= MAX_THROW_RANGE_SQR && seeTime > 0;
            if (!withinThrow) {
                strafingTime = -1;
                servant.setCombatChaseSprint(true);
                servant.getNavigation().moveTo(target, 1.0D);
                servant.getLookControl().setLookAt(target, 10.0F, servant.getMaxHeadXRot());
                return;
            }
            servant.setCombatChaseSprint(false);
            servant.getNavigation().stop();
            if (strafingTime == -1) {
                if (seeTime >= 20) {
                    strafingTime = 0;
                }
            } else {
                strafingTime++;
                if (strafingTime >= 20) {
                    if (servant.getRandom().nextFloat() < 0.3F) {
                        strafingClockwise = !strafingClockwise;
                    }
                    if (servant.getRandom().nextFloat() < 0.3F) {
                        strafingBackwards = !strafingBackwards;
                    }
                    strafingTime = 0;
                }
            }
            if (servant.getNavigation() instanceof cn.blockforge.generated.goetysupreme.ai.PlayerMobHazards hazards
                    && hazards.holdRanged(target)) strafingTime = -1;
            if (strafingTime >= 0) {
                double meleeSqr = servant.tridentMeleeRangeSqr();
                if (distanceSqr < meleeSqr * 1.44D) {
                    strafingBackwards = true;
                } else if (distanceSqr > MAX_THROW_RANGE_SQR * 0.75D) {
                    strafingBackwards = false;
                }
                servant.getMoveControl().strafe(strafingBackwards ? -0.5F : 0.5F,
                        strafingClockwise ? 0.5F : -0.5F);
            }
            boolean facing = cn.blockforge.generated.goetysupreme.ai.PlayerMobRangedAim.track(servant,target);
            if (!servant.isUsingTridentAim()) {
                servant.stopShieldGuard();
                servant.startUsingItem(InteractionHand.MAIN_HAND);
            }
            if (throwCooldown > 0) {
                throwCooldown--;
            } else if (!facing || cn.blockforge.generated.goetysupreme.entity.PlayerMobAttackValue.delayShot(servant,target)) {
                return;
            } else if (SakuraGearCompat.isCrystalTrident(servant.getMainHandItem())) {
                if (servant.getTicksUsingItem() >= SakuraGearCompat.TRIDENT_CHARGE_TICKS) {
                    servant.releaseUsingItem();
                    servant.setTridentRaised(false);
                    servant.startUsingItem(InteractionHand.MAIN_HAND);
                    throwCooldown = Math.max(AIM_WINDUP_TICKS,
                            PlayerMobServantConfig.TRIDENT_THROW_INTERVAL.get());
                }
            } else {
                servant.throwTridentCopy(target);
                servant.setTridentRaised(false);
                servant.swing(InteractionHand.MAIN_HAND);
                throwCooldown = Math.max(AIM_WINDUP_TICKS,
                        PlayerMobServantConfig.TRIDENT_THROW_INTERVAL.get());
            }
        }
    }
    public static final class PlayerMobFleeEatGoal extends Goal {

        public static final double ESCAPE_DISTANCE_SQR = 8.0D * 8.0D;

        public static final int MAX_FLEE_TICKS = 200;

        public static final int COOLDOWN_TICKS = 300;
        public static final int FLEE_REPATH_TICKS = 20;

        final PlayerMobServant servant;
        boolean eating;
        boolean done;
        int fleeTicks;
        int fleeRepath;

        int displacementSettle;

        int displacementDelay;
        @Nullable
        Vec3 fleePos;

        public PlayerMobFleeEatGoal(PlayerMobServant servant) {
            this.servant = servant;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean canUse() {
            return !servant.level().isClientSide && servant.isEffectiveAi() && servant.readiness.needsEscape() && !servant.healingCast() && !servant.isUnderPanicEscape()
                    && !servant.hasCastableHeal() && !servant.canRescueSelf()
                    && (servant.hasFleeEatFood() || servant.canRegenerate());
        }

        @Override
        public boolean canContinueToUse() {
            if (done) {
                return false;
            }
            return !servant.isUnderPanicEscape() && (servant.eatingBite || canUse());
        }

        @Override
        public void start() {
            eating = false;
            done = false;
            fleeTicks = 0;
            fleeRepath = 0;
            fleePos = null;
            displacementSettle = 0;
            displacementDelay = 0;
            servant.fleeEatActive = true;
            if(!servant.closePursuit(servant.getTarget()))servant.stopShieldGuard();
            servant.setCombatChaseSprint(true);
        }

        @Override
        public void stop() {
            servant.fleeEatActive = false;
            if(!(servant.getNavigation() instanceof cn.blockforge.generated.goetysupreme.ai.PlayerMobHazards nav && nav.retainEscape())){
                servant.setCombatChaseSprint(false);
                servant.getNavigation().stop();
            }
            if (servant.eatingBite) {
                servant.cancelEatBite();
            }
            if(!servant.recoveryActive())servant.fleeEatCooldown = COOLDOWN_TICKS;
            fleePos = null;
            eating = false;
            done = false;
            displacementSettle = 0;
            displacementDelay = 0;
        }

        @Override
        public void tick() {
            LivingEntity target = servant.nearestThreat(servant.tactics.formerHunter()!=null?null:servant.getTarget(),PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS);
            if (!eating && !servant.eatingBite && !done) {
                tickFlee(target);
                return;
            }
            tickEat();
        }

        public void tickFlee(LivingEntity target) {
            LivingEntity pursuer=servant.tactics.pursuingBoss();
            if(pursuer!=null && (target==null || servant.distanceToSqr(pursuer)<servant.distanceToSqr(target)))target=pursuer;
            boolean incoming=pursuer!=null && pursuer.hasLineOfSight(servant) && (servant.dangerLevel()>0 || servant.recoveryActive());
            servant.retreatGuard(target);
            LivingEntity shooter=pursuer!=null?pursuer:target;
            if(pursuer==null && shooter!=null && fleeTicks<MAX_FLEE_TICKS && servant.getNavigation() instanceof cn.blockforge.generated.goetysupreme.ai.PlayerMobHazards nav
                    && nav.seekCover(shooter,servant.position().subtract(shooter.position()),1.2D,true) && !nav.isDone()){
                fleeTicks++;servant.setCombatChaseSprint(true);return;
            }
            if (target==null || !servant.closePursuit(target) && PlayerMobMeleeAttackGoal.gapDistanceSqr(servant,target) >= ESCAPE_DISTANCE_SQR && (!incoming || fleeTicks>=FLEE_REPATH_TICKS && servant.projectileDangerUntil<servant.tickCount)
                    || fleeTicks >= MAX_FLEE_TICKS) {
                if(servant.hasFleeEatFood() && !servant.pearlFlying() && !servant.readiness.interruptSnack())servant.startEatBite(PlayerMobEatMode.FLEE);
                eating=servant.eatingBite;
                if(eating || target!=null || servant.tactics.formerHunter()!=null)servant.walkWhileRecovering(target);
                else servant.setCombatChaseSprint(false);
                return;
            }
            if (displacementSettle > 0) {
                displacementSettle--;
                servant.setCombatChaseSprint(true);
                return;
            }
            fleeTicks++;
            servant.setCombatChaseSprint(true);
            if (--displacementDelay <= 0 && servant.dangerLevel()>=2) {
                Vec3 away = servant.position().subtract(target.position());
                away = new Vec3(away.x, 0.0D, away.z);
                if (away.lengthSqr() < 1.0E-4D) {
                    away = new Vec3(1.0D, 0.0D, 0.0D);
                }
                away = away.normalize();
                double distance = servant.distanceTo(target);
                double travel = Mth.clamp(14.0D - distance, 4.0D, 24.0D);
                if (servant.tryRetreat(away,travel,target,"残血撤离进食")) fleePos=null;
                displacementDelay = 10;
            }
            if(servant.pearlFlying())return;
            if(pursuer!=null && servant.getNavigation() instanceof cn.blockforge.generated.goetysupreme.ai.PlayerMobHazards nav && nav.escapePursuit(pursuer,1.2D))return;
            if (fleePos == null || --fleeRepath <= 0) {
                fleePos = LandRandomPos.getPosAway(servant, 16, 7, target.position());
                fleeRepath = FLEE_REPATH_TICKS;
            }
            Vec3 dest = ServantMineAvoidance.safeDestination(servant, fleePos, 8.0D);
            if (dest != null) {
                servant.getNavigation().moveTo(dest.x, dest.y, dest.z, 1.2D);
                return;
            }
            Vec3 away = servant.position().subtract(target.position());
            if (away.lengthSqr() < 1.0E-4D) {
                away = new Vec3(1.0D, 0.0D, 0.0D);
            }
            Vec3 dir = away.normalize().scale(8.0D);
            Vec3 fallback = ServantMineAvoidance.safeDestination(servant,
                    new Vec3(servant.getX() + dir.x, servant.getY(), servant.getZ() + dir.z), 8.0D);
            if(fallback!=null)servant.getNavigation().moveTo(fallback.x, fallback.y, fallback.z, 1.2D);
        }

        public void tickEat() {
            if (servant.eatingBite) {
                servant.tickEatWalk(servant.getTarget());
                if (servant.isUsingItem()) {
                    if (!servant.isUsingFood()) {
                        servant.resumeEatBite();
                    }
                    return;
                }
                servant.finishOrResumeEatBite();
                return;
            }
            if (eating) { eating=false; fleeTicks=0; fleePos=null; }
        }
    }
    public static final class PlayerMobEatGoal extends Goal {
        final PlayerMobServant servant;

        public PlayerMobEatGoal(PlayerMobServant servant) {
            this.servant = servant;
            // 缓步寻路由进食目标自己控制，防止其他目标覆盖路线。
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean canUse() {
            if(servant.recoveryActive() || servant.isUnderPanicEscape() || servant.readiness.interruptSnack())return false;
            if (servant.isCastingWand() && !servant.eatingBite) {
                return false;
            }
            return servant.eatingBite || servant.canStartEatBite();
        }

        @Override
        public boolean canContinueToUse() {
            if(servant.isUnderPanicEscape() || servant.readiness.interruptSnack())return false;
            if (servant.eatingBite) return true;
            return !servant.recoveryActive() && servant.canStartEatBite();
        }

        @Override
        public void start() {
            servant.startEatBite();
        }

        @Override
        public void tick() {
            if (!servant.eatingBite) {
                servant.startEatBite();
                return;
            }
            servant.tickEatWalk(servant.getTarget());
            if (servant.isUsingItem()) {
                if (!servant.isUsingFood()) {
                    servant.resumeEatBite();
                }
                return;
            }
            servant.finishOrResumeEatBite();
        }

        @Override
        public void stop() {
            servant.cancelEatBite();
        }
    }
    public static final class PlayerMobPickupGoal extends Goal {
        public static final double SEARCH_RANGE = 14.0D;
        public static final double SEARCH_RANGE_SQR = SEARCH_RANGE * SEARCH_RANGE;
        public static final int GOAL_TIMEOUT_TICKS = 200;
        final PlayerMobServant servant;
        ItemEntity wanted;
        int searchDelay;
        int repathDelay;
        int timeout;

        public PlayerMobPickupGoal(PlayerMobServant servant) {
            this.servant = servant;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        // 走路与拾取分开：目标只负责找短缺物资，实际入库仅在服务端碰触时进行。
        @Override public boolean canUse(){
            if(servant.level().isClientSide || !servant.isEffectiveAi() || !PlayerMobServantConfig.AUTO_PICKUP_ENABLED.get()
                    || !servant.canSeekSupplies() || !servant.getNavigation().isDone())return false;
            if(searchDelay>0){searchDelay--;return false;}
            if(!(servant.getTrueOwner() instanceof net.minecraft.world.entity.player.Player owner))return false;
            var policy=PickupPolicy.effective(servant,owner,false);
            if(!PickupPolicy.bit(policy,PickupPolicy.ENABLE) || !PickupPolicy.bit(policy,PickupPolicy.SEEK))return false;
            double best=SEARCH_RANGE_SQR;wanted=null;
            for(var item:servant.level().getEntitiesOfClass(ItemEntity.class,
                    servant.getBoundingBox().inflate(SEARCH_RANGE,SEARCH_RANGE*0.6D,SEARCH_RANGE))){
                double d=servant.distanceToSqr(item);
                if(d<=best && PickupPolicy.allows(servant,item,true)){best=d;wanted=item;}
            }
            if(wanted==null)searchDelay=20;
            return wanted!=null;
        }
        @Override public boolean canContinueToUse(){
            return timeout>0 && wanted!=null && servant.distanceToSqr(wanted)<=SEARCH_RANGE_SQR
                    && PickupPolicy.allows(servant,wanted,true);
        }
        @Override public void start(){timeout=GOAL_TIMEOUT_TICKS;repathDelay=0;}
        @Override public void stop(){
            if(!servant.isCommanded() && servant.getTarget()==null)servant.getNavigation().stop();
            wanted=null;searchDelay=30;
        }
        @Override public void tick(){
            timeout--;
            if(wanted!=null && (repathDelay--<=0 || servant.getNavigation().isDone())){
                servant.getNavigation().moveTo(wanted,1.0D);repathDelay=10;
            }
        }
        public static void passive(PlayerMobServant servant){
            if(!servant.isAlive() || !servant.isEffectiveAi() || !PlayerMobServantConfig.AUTO_PICKUP_ENABLED.get()
                    || !(servant.getTrueOwner() instanceof net.minecraft.world.entity.player.Player))return;
            var box=servant.getBoundingBox();var ride=servant.getVehicle();
            box=ride!=null && !ride.isRemoved()?box.minmax(ride.getBoundingBox()).inflate(1,0,1):box.inflate(1,0.5,1);
            for(ItemEntity item:servant.level().getEntitiesOfClass(ItemEntity.class,box)){
                if(!PickupPolicy.allows(servant,item,false))continue;
                ItemStack old=item.getItem(),left=old.copy();
                servant.addStackToStorage(left);
                int taken=old.getCount()-left.getCount();if(taken<=0)continue;
                servant.onItemPickup(item);servant.take(item,taken);
                if(left.isEmpty())item.discard();else item.setItem(left);
                servant.playSound(SoundEvents.ITEM_PICKUP,0.3F,
                        (servant.getRandom().nextFloat()-servant.getRandom().nextFloat())*0.7F+1.0F);
            }
        }

        public static EquipmentSlot armorSlotFor(ItemStack stack) {
            Equipable equipable = Equipable.get(stack);
            if (equipable != null && equipable.getEquipmentSlot().getType() == EquipmentSlot.Type.ARMOR) {
                return equipable.getEquipmentSlot();
            }
            return null;
        }

        public static int weaponClassOf(ItemStack stack) {
            if (stack.isEmpty()) {
                return -1;
            }
            Item item = stack.getItem();
            if (item instanceof BowItem) {
                return 1;
            }
            if (item instanceof CrossbowItem) {
                return 2;
            }
            if (PlayerMobServant.isTridentLike(stack)) {
                return 3;
            }
            if (stack.is(net.minecraft.tags.ItemTags.SWORDS)) return 4;
            if (stack.is(net.minecraft.tags.ItemTags.AXES)) return 5;
            return PlayerMobServant.isMeleeWeapon(stack) ? 0 : -1;
        }

        public static double weaponScore(ItemStack stack) {
            double damage = 0.0D;
            for (AttributeModifier modifier
                    : stack.getAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_DAMAGE)) {
                if (modifier.getOperation() == AttributeModifier.Operation.ADDITION) {
                    damage += modifier.getAmount();
                }
            }
            return damage + enchantTotal(stack);
        }

        public static double enchantTotal(ItemStack stack) {
            double total = 0.0D;
            for (Integer level : stack.getAllEnchantments().values()) {
                total += level == null ? 0.0D : level;
            }
            return total;
        }
    }
}
