package cn.blockforge.generated.goetysupreme.ai;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.IBreathingSpell;
import com.Polarice3.Goety.api.magic.IChargingSpell;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.api.magic.ITouchSpell;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.projectiles.AbstractCyclone;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.SummonSpell;
import com.Polarice3.Goety.utils.SEHelper;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting.FocusEntry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import cn.blockforge.generated.goetysupreme.spell.EndermanHandFocusSpell;
import cn.blockforge.generated.goetysupreme.util.GoetyStaffGuard;
import cn.blockforge.generated.goetysupreme.renderer.GoetySummonFx;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobStrafeMoveControl;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting;
import cn.blockforge.generated.goetysupreme.util.ServantMineAvoidance;
import cn.blockforge.generated.goetysupreme.util.ServantOwnerGear;
import cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper;
import cn.blockforge.generated.goetysupreme.spell.SupremeSummonSpell;
import cn.blockforge.generated.goetysupreme.util.TargetImmunity;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobFocusFireEscapeGoal;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobWandSpellGoal.Layout;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobWandSpellGoal.Maneuver;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobWandSpellGoal.State;

final class PlayerMobWandCastFinish {
    static void completeCast(PlayerMobWandSpellGoal goal) {
        goal.completeCast(true);
    }

    static void completeCast(PlayerMobWandSpellGoal goal, boolean fireResult) {
        try (cn.blockforge.generated.goetysupreme.util.PlayerMobWandFocusContext.Scope ignored =
                cn.blockforge.generated.goetysupreme.util.PlayerMobWandFocusContext.use(
                        goal.mob, goal.castingWand, goal.castingFocus)) {
            completeCastWithFocus(goal, fireResult);
        }
    }

    private static void completeCastWithFocus(PlayerMobWandSpellGoal goal, boolean fireResult) {
        if (!(goal.mob.level() instanceof ServerLevel level)) {
            goal.resetCast();
            return;
        }
        ISpell spell = goal.castingSpell;
        if (fireResult && (spell instanceof com.Polarice3.Goety.common.magic.spells.BulwarkSpell
                || spell instanceof com.Polarice3.Goety.common.magic.spells.IronHideSpell)
                && !spell.conditionsMet(level, goal.mob)) {
            goal.interruptCast();
            goal.state = State.IDLE;
            return;
        }
        var entry=new cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting.FocusEntry(goal.castingFocus,spell,null,true,-1,goal.castingWand);
        if(fireResult && cn.blockforge.generated.goetysupreme.util.SpellArc.supports(spell)) {
            var target=goal.castingAimEntity instanceof LivingEntity aim?aim:goal.mob.getTarget();
            var arc=cn.blockforge.generated.goetysupreme.util.SpellArc.find(goal.mob,target,entry,goal.castingStats);
            if(arc==null) {
                goal.rotation.failed(goal.castingFocusId, goal.mob.tickCount + PlayerMobWandSpellGoal.MIN_GAP_TICKS);
                goal.interruptCast();goal.state=State.IDLE;
                if(target!=null && target.isAlive()){
                    if(PlayerMobMeleeAttackGoal.gapDistanceSqr(goal.mob,target)>goal.RETREAT_TRIGGER_DISTANCE*goal.RETREAT_TRIGGER_DISTANCE)
                        goal.mob.getNavigation().moveTo(target,1.2D);
                    else goal.mob.getNavigation().stop();
                }
                return;
            }
            cn.blockforge.generated.goetysupreme.util.SpellArc.face(goal.mob,arc);
        }
        if(fireResult && (!cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.ready(goal.mob,entry) || !cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.path(goal.mob,entry,goal.castingStats))){
            goal.interruptCast();goal.state=State.IDLE;return;
        }
        if(fireResult && (!PlayerMobWandCastBegin.validImpact(goal,entry) || entry.isWeakening() && (!goal.inFocusRadius(entry,goal.mob.getTarget())
                || !cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting.debuffNeeded(goal.mob,entry,goal.mob.getTarget())))){
            goal.interruptCast();goal.state=State.IDLE;return;
        }
        if (fireResult && cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.WRAITH.equals(entry.itemId())) {
            // 前摇期间可能已有同主寂闪入场。扣灵魂、取材料前重新按原法术上限检查。
            goal.ownedCache = null;
            if (!goal.summonBelowLimit(entry)) {
                goal.interruptCast();
                goal.state = State.IDLE;
                return;
            }
        }
        boolean ladderHeal=entry.isItem("goety_ladder","soulhealpro_spell_focus");
        if(fireResult && ladderHeal){
            if(!goal.healCondition(entry)){goal.interruptCast();goal.state=State.IDLE;return;}
            goal.castingSneakBranch=!cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting.selfHealNeeded(goal.mob);
        }
        boolean healInterludeCast = goal.mob.isHealInterlude() && entry.isHeal();
        boolean weakeningInterludeCast = goal.mob.isWeakeningInterlude() && entry.isWeakening();
        boolean learn=fireResult && entry.isSelfBuff();
        Set<String> before = learn?goal.beneficialEffectIds():Set.of();
        LivingEntity master = goal.master();
        LivingEntity context = master != null ? master : goal.mob;
        boolean paid = true;
        if (!fireResult) {
            spell.stopSpell(level, goal.mob, goal.castingWand, goal.castingFocus, goal.castTicks, goal.castingStats);
        } else {
            if(entry.profile().mode()==cn.blockforge.generated.goetysupreme.focus.FocusProfile.Mode.TOGGLE){
                paid=goal.mob.ladderPassives.wanted(goal.mob,spell)
                        && cn.blockforge.generated.goetysupreme.util.PlayerMobSoulAccount.pay(goal.mob,spell.defaultSoulCost());
            }else if(ladderHeal)paid=cn.blockforge.generated.goetysupreme.util.PlayerMobSoulAccount.pay(goal.mob,spell.soulCost(context,goal.castingWand));
            else if(cn.blockforge.generated.goetysupreme.compat.LadderCannon.ID.equals(entry.itemId()))
                paid=cn.blockforge.generated.goetysupreme.compat.LadderCannon.pay(goal.mob,spell,goal.castingWand);
            else if (master instanceof Player player && !player.isCreative()) {
                int cost = Math.max(0, spell.soulCost(context, goal.castingWand));
                paid = SEHelper.getSoulsAmount(player, cost);
                if (paid) SEHelper.decreaseSouls(player, cost);
            }
            if (paid) {
                boolean barricade = "BarricadeSpell".equals(spell.getClass().getSimpleName());
                boolean nuke=entry.itemId().equals(cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.NUKE);
                boolean sneakBranch = !barricade && !nuke && goal.castingSneakBranch;
                boolean prevShift = (ladderHeal || barricade || sneakBranch) && goal.mob.isShiftKeyDown();
                if(ladderHeal){goal.mob.setShiftKeyDown(sneakBranch);}
                else if (barricade) {
                    goal.mob.setShiftKeyDown(goal.mob.getRandom().nextBoolean());
                } else if (sneakBranch) {
                    goal.mob.setShiftKeyDown(true);
                }
                try {
                    if(cn.blockforge.generated.goetysupreme.compat.LadderAnnihilation.SLAM.equals(entry.itemId())){
                        cn.blockforge.generated.goetysupreme.compat.LadderAnnihilation.slam(level,goal.mob,goal.castingStats);
                    }else if(cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.directed(entry.itemId())){
                        cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.dash(level,goal.mob,entry,goal.castingStats);
                    }else if(entry.itemId().equals(cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.WRAITH)){
                        if(!cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.summon(level,goal.mob,entry,goal.castingStats)){
                            if(master instanceof Player owner && !owner.isCreative())SEHelper.increaseSouls(owner,Math.max(0,spell.soulCost(context,goal.castingWand)));
                            goal.interruptCast();goal.state=State.IDLE;return;
                        }
                    }else if (spell instanceof ITouchSpell touchSpell && goal.castingTouchTarget != null
                            && goal.castingTouchTarget.isAlive()) {
                        touchSpell.touchResult(level, goal.mob, goal.castingTouchTarget, goal.castingWand, goal.castingStats);
                    } else if (cn.blockforge.generated.goetysupreme.spell.PlayerMobHaloSpells.isGuarded(spell)) {
                        // 启示录 Mixin 在这些法术里会 (Player) caster，仆从会崩：走仆从版。
                        // Zombie/Barricade 的强转只在光环分支内，非光环时 cast 返回 false，回落原版安全。
                        boolean handled = cn.blockforge.generated.goetysupreme.spell.PlayerMobHaloSpells.cast(
                                level, goal.mob, goal.castingWand, spell, goal.castingStats);
                        if (!handled && cn.blockforge.generated.goetysupreme.spell.PlayerMobHaloSpells
                                .safeToFallback(spell)) {
                            spell.SpellResult(level, goal.mob, goal.castingWand, goal.castingStats);
                        }
                    } else {
                        spell.SpellResult(level, goal.mob, goal.castingWand, goal.castingStats);
                    }
                } finally {
                    if (ladderHeal || barricade || sneakBranch) {
                        goal.mob.setShiftKeyDown(prevShift);
                    }
                }
                if (goal.castingInvasionCleanup && goal.surrenderedCleanupWanted()) {
                    goal.executeOwnInvasionServants();
                }
                // 瞬发也必须通过有效性和付费判定，中断时不能挥手。
                if(goal.castTotal<=0)goal.mob.swing(goal.castingHand);
            } else {
                level.playSound(null, goal.mob.getX(), goal.mob.getY(0.5D), goal.mob.getZ(),
                        SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.7F, 0.6F);
            }
        }
        if (paid && (fireResult || goal.channelShots>0)) {
            if(entry.isSelfBuff())goal.buffUsed=true;
            else if(entry.isDamage() || entry.isSummon())goal.buffUsed=false;
            int cooldown = Math.max(0, spell.spellCooldown(context));
            cooldown=goal.mob.ladderPassives.cooldown(goal.mob,cooldown);
            // 晋升之环：冷却归零或减半（照启示录 defaultSpellCooldown 的 Mixin）
            if (cn.blockforge.generated.goetysupreme.spell.PlayerMobHaloSpells.ownerHasHalo(goal.mob)) {
                cooldown = cn.blockforge.generated.goetysupreme.spell.PlayerMobHaloSpells
                        .scaleCooldown(spell, cooldown);
            }
            if (cooldown > 0 && !goal.castingFocusId.isEmpty()) {
                goal.mob.addWandFocusCooldown(goal.castingFocusId, cooldown);
            }
            if (spell instanceof SummonSpell summon) {
                int summonDown = Math.max(20, summon.SummonDownDuration());
                goal.mob.setWandSummonCooldown(summonDown);
                if (!(spell instanceof SupremeSummonSpell)) {
                    GoetySummonFx.playAt(level, goal.mob.getX(), goal.mob.getY(), goal.mob.getZ());
                }
            }
            if (learn && !goal.castingFocusId.isEmpty()) {
                Set<String> gained = new HashSet<>(goal.beneficialEffectIds());
                gained.removeAll(before);
                if(!gained.isEmpty())goal.mob.rememberWandBuffEffects(goal.castingFocusId,gained);
            }
        }
        if (!paid || fireResult && spell instanceof com.Polarice3.Goety.common.magic.spells.BulwarkSpell bulwark
                && bulwark.conditionsMet(level, goal.mob)) {
            goal.rotation.failed(goal.castingFocusId, goal.mob.tickCount + PlayerMobWandSpellGoal.MAX_GAP_TICKS);
        }
        boolean wasDisplacement = goal.castingDisplacement;
        boolean wasReposition = goal.castingReposition;
        boolean partingEscape = goal.castingPartingShot && goal.partingShotThenEscape;
        if (wasDisplacement) {
            if (wasReposition) {
                goal.castsSinceReposition = 0;
                goal.nextRepositionCasts = goal.REPOSITION_MIN_CASTS + goal.mob.getRandom()
                        .nextInt(goal.REPOSITION_MAX_CASTS - goal.REPOSITION_MIN_CASTS + 1);
            }
        } else if (paid) {
            goal.castsSinceReposition++;
        }
        if (!wasDisplacement && paid && goal.castingRangedDamage) {
            goal.rangedDamageCasts++;
            if (goal.rangedDamageCasts >= goal.nextCloseRangeCasts) {
                goal.rangedDamageCasts = 0;
                goal.nextCloseRangeCasts = goal.CLOSE_RANGE_MIN_CASTS + goal.mob.getRandom()
                        .nextInt(goal.CLOSE_RANGE_MAX_CASTS - goal.CLOSE_RANGE_MIN_CASTS + 1);
                if (goal.mob.getRandom().nextFloat() < goal.CLOSE_RANGE_ASSAULT_CHANCE) {
                    goal.closeRangeAssault = true;
                    goal.closeRangeAssaultTicks = 0;
                }
            }
        }
        boolean wasCloseRangeAssault = goal.castingCloseRangeAssault;
        goal.resetCast();
        if (wasCloseRangeAssault) {
            goal.clearCloseRangeAssault();
        }
        if (healInterludeCast) {
            goal.mob.finishHealInterlude();
        }
        if (weakeningInterludeCast) {
            goal.mob.finishWeakeningInterlude();
        }
        if (goal.maneuverSettleOnComplete > 0) {
            goal.maneuverSettleTicks = goal.maneuverSettleOnComplete;
            goal.maneuverSettleOnComplete = 0;
        }
        goal.gapTicks = goal.MIN_GAP_TICKS + goal.mob.getRandom().nextInt(goal.MAX_GAP_TICKS - goal.MIN_GAP_TICKS + 1);
        goal.nextStoredCastTick=goal.mob.tickCount+goal.gapTicks;
        goal.state = State.GAP;
        if (partingEscape) {
            goal.burstAwayFrom(goal.mob.nearestThreat(goal.mob.getTarget(), goal.THREAT_SCAN_RADIUS));
        }
    }

    static void interruptCast(PlayerMobWandSpellGoal goal) {
        try (cn.blockforge.generated.goetysupreme.util.PlayerMobWandFocusContext.Scope ignored =
                cn.blockforge.generated.goetysupreme.util.PlayerMobWandFocusContext.use(
                        goal.mob, goal.castingWand, goal.castingFocus)) {
            interruptCastWithFocus(goal);
        }
    }

    private static void interruptCastWithFocus(PlayerMobWandSpellGoal goal) {
        if (goal.state == State.WINDUP && goal.castingSpell != null && goal.castStarted
                && goal.mob.level() instanceof ServerLevel level) {
            goal.castingSpell.stopSpell(level, goal.mob, goal.castingWand, goal.castingFocus, goal.castTicks, goal.castingStats);
        }
        if (goal.castingCloseRangeAssault) {
            goal.clearCloseRangeAssault();
        }
        goal.maneuverSettleOnComplete = 0;
        goal.resetCast();
    }

    static void resetCast(PlayerMobWandSpellGoal goal) {
        goal.mob.setHealingCast(false);
        goal.castingVirtual=false;
        goal.castingSpell = null;
        goal.castingStats = null;
        goal.castingFocus = ItemStack.EMPTY;
        goal.castingWand = ItemStack.EMPTY;
        goal.castingFocusId = "";
        goal.castingTouchTarget = null;
        goal.castingAimEntity = null;
        goal.secondary=null;
        goal.castingAimYawOffset = 0.0D;
        goal.castingDisplacement = false;
        goal.castingReposition = false;
        goal.castingPartingShot = false;
        goal.castingRangedDamage = false;
        goal.castingCloseRangeAssault = false;
        goal.castingNearFocus=false;
        goal.castingSneakBranch = false;
        goal.castingInvasionCleanup = false;
        goal.castingLoopSound = null;
        goal.castingLoopSoundTicks = 0;
        goal.partingShotThenEscape = false;
        goal.chargeDistanceCast = false;
        goal.longWindupCast = false;
        goal.castingCharging = null;
        goal.castingCastUp = 0;
        goal.channelTicks = 0;
        goal.channelShots = 0;
        goal.channelShotTimer = 0;
        goal.channelSoulCounter = 0;
        goal.mob.setWandLongWindup(false);
        goal.mob.setWandPartingShot(false);
        goal.mob.setWandSneakCast(false);
        goal.castTicks = 0;
        goal.castTotal = 0;
        goal.castStarted = false;
        goal.mob.setCastingHand(-1);
    }

}
