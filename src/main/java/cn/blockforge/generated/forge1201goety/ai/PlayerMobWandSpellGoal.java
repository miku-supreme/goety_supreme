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
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandArsenal;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting;
import cn.blockforge.generated.goetysupreme.util.ServantMineAvoidance;
import cn.blockforge.generated.goetysupreme.util.ServantOwnerGear;
import cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper;
import cn.blockforge.generated.goetysupreme.spell.SupremeSummonSpell;
import cn.blockforge.generated.goetysupreme.util.TargetImmunity;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobFocusFireEscapeGoal;

public final class PlayerMobWandSpellGoal extends Goal {

    private static final double MELEE_REACH = 4.0D;
    private static final double GUARD_RANGE = 6.0D;
    private static final double FLEE_TRIGGER_RANGE = 10.0D;
    static final int MIN_GAP_TICKS = 10;
    static final int MAX_GAP_TICKS = 20;

    private static final double OWNER_APPROACH_DISTANCE = 16.0D;

    static final double RETREAT_TRIGGER_DISTANCE = 6.0D;
    boolean castingNearFocus;
    LivingEntity spacingThreat;

    static final double WINDUP_BREAK_DISTANCE = 6.0D;

    static final int LONG_WINDUP_TICKS = 100;

    static final int LOOP_SOUND_REPEAT_TICKS = 130;

    static final Set<String> CHARGE_DISTANCE_SPELLS = Set.of("QuakingSpell");

    static final int MAX_CHANNEL_TICKS = 200;

    private static final double PARTING_SHOT_MAX_RANGE = 10.0D;

    private static final double APPROACH_MIN_REACH = PARTING_SHOT_MAX_RANGE;

    static final int CLOSE_RANGE_MIN_CASTS = 4;
    static final int CLOSE_RANGE_MAX_CASTS = 5;

    static final float CLOSE_RANGE_ASSAULT_CHANCE = 0.5F;

    private static final int CLOSE_RANGE_ASSAULT_TIMEOUT = 120;

    static final int DAMAGE_ROTATION_BREADTH = 3;

    static final double RETREAT_TARGET_DISTANCE = 14.0D;

    public static final double THREAT_SCAN_RADIUS = 12.0D;

    static final double ENGAGE_MAX_DISTANCE = 28.0D;

    private static final double ENGAGE_TARGET_DISTANCE = 20.0D;

    private static final double GEO_ENGAGE_TARGET_DISTANCE = 15.0D;

    static final float INVOKER_FANGS_SNEAK_CHANCE = 0.45F;

    static final double VOID_RUNE_SNEAK_RANGE = 6.0D;
    static final double TEETH_SNEAK_RANGE = 4.0D;

    static final double BATTLEFIELD_SNEAK_RANGE = 6.0D;

    static final float OVERGROWTH_SNEAK_CHANCE = 0.5F;

    static final double NECRO_SHIELD_UNDEAD_RADIUS = 10.0D;

    private static final double ENGAGE_RANGE_MARGIN = 4.0D;

    static final int REPOSITION_MIN_CASTS = 3;
    static final int REPOSITION_MAX_CASTS = 4;

    private static final double REPOSITION_MIN_TRAVEL = 8.0D;
    private static final double REPOSITION_MAX_TRAVEL = 14.0D;

    static final double MANEUVER_MAX_TRAVEL = 24.0D;

    private static final double CROWD_SCAN_RADIUS = 12.0D;
    private static final double CROWD_CLUSTER_RADIUS = 3.0D;
    private static final int CROWD_MIN_ENEMIES = 2;
    private static final double CROWD_MIN_TRAVEL = 2.0D;

    private static final double ALLY_SCAN_RADIUS = 12.0D;
    static final int FLEE_TICKS = 40;

    static final int STRAFE_FLIP_INTERVAL = 20;
    static final float STRAFE_FLIP_CHANCE = 0.3F;

    static final float STRAFE_SPEED = 0.5F;

    static final float WINDUP_STRAFE_SPEED = STRAFE_SPEED * 0.5F;

    final PlayerMobServant mob;

    State state = State.IDLE;
    int gapTicks;
    int fleeTicks;

    int maneuverSettleTicks;

    int maneuverSettleOnComplete;

    int castsSinceReposition;

    int nextRepositionCasts = REPOSITION_MIN_CASTS;

    boolean castingReposition;

    int rangedDamageCasts;

    int nextCloseRangeCasts = CLOSE_RANGE_MIN_CASTS;

    boolean closeRangeAssault;

    int closeRangeAssaultTicks;

    boolean castingCloseRangeAssault;

    boolean castingRangedDamage;

    final Map<String, Integer> damageFocusUseOrder = new HashMap<>();
    int damageFocusUseCounter;
    List<LivingEntity> ownedCache;
    int ownedCacheTick = -1000;

    String lastFocusId = "";
    final PlayerMobFocusRotation rotation = new PlayerMobFocusRotation();
    boolean buffUsed;
    boolean castingVirtual;
    LivingEntity buffEncounter;

    boolean strafeClockwise;
    int strafeTime = -1;

    int castTicks;
    int castTotal;
    boolean castStarted;
    ISpell castingSpell;
    SpellStat castingStats;
    ItemStack castingFocus = ItemStack.EMPTY;
    ItemStack castingWand = ItemStack.EMPTY;

    boolean castingDisplacement;

    boolean castingSneakBranch;

    boolean castingInvasionCleanup;

    SoundEvent castingLoopSound;
    int castingLoopSoundTicks;

    boolean longWindupCast;

    boolean castingPartingShot;

    boolean partingShotThenEscape;

    boolean chargeDistanceCast;

    IChargingSpell castingCharging;

    int castingCastUp;

    int channelTicks;

    int channelShots;

    int channelShotTimer;

    int channelSoulCounter;

    LivingEntity castingTouchTarget;

    Entity castingAimEntity;

    double castingAimYawOffset;
    String castingFocusId = "";    InteractionHand castingHand = InteractionHand.MAIN_HAND;

    enum State {
        IDLE,
        WINDUP,
        GAP,
        FLEE
    }

    enum Layout {
        NONE,
        WAND_ONLY,
        MELEE_MAIN_WAND_OFF,
        RANGED_MAIN_WAND_OFF,
        SHIELD_MAIN_WAND_OFF,
        WAND_MAIN_SHIELD_OFF
    }

    enum Maneuver {
        NONE,
        APPROACH_OWNER,
        APPROACH_TARGET,
        APPROACH_RANGE,
        DASH_CROWD,
        RETREAT,
        REPOSITION
    }

    private final PlayerMobWandSupport supportActions;

    public static boolean canPeel(PlayerMobServant mob, ItemStack wand, LivingEntity target) {
        for(var e:PlayerMobWandCasting.catalog(mob,wand)) {
            if(e.isControl() && !mob.isWandFocusOnCooldown(e.itemId()) && PlayerMobWandSupport.protect(mob,e,wand,target)!=null)return true;
        }
        return false;
    }

    public PlayerMobWandSpellGoal(PlayerMobServant mob) {
        this.mob = mob;
        supportActions = new PlayerMobWandSupport(this);
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if(mob.skills.active())return false;
        if (mob.level().isClientSide) {
            return probeCanUse("客户端", false);
        }
        if (!mob.hasArcaneScroll()) {
            return probeCanUse("没有奥术卷轴", false);
        }
        Layout layout = resolveLayout();
        if(mob.recoveryActive() && !mob.hasCastableHeal() && (mob.canRescueSelf() || mob.hasFleeEatFood() || mob.canRegenerate()))return false;
        if (layout == Layout.NONE) {
            return probeCanUse("背包魔杖只在可施放时暂借",storedCast()!=null);
        }
        if (mob.escapePartingShotTarget() != null) {
            return probeCanUse("脱战回马枪目标存在", true);
        }
        if(mob.tactics.kiting() || mob.pearlFlying())return false;
        LivingEntity foe = mob.getTarget();
        if (foe!=null && foe.isAlive() && mob.tactics.profile().support()) {
            if(mob.tickCount<nextStoredCastTick)return false;
            if(mob.isUsingItem() && !mob.isUsingShieldAnyHand() && !mob.isUnderPanicEscape())return false;
            return supportActions.choose(foe)!=null || resolveManeuver(layout,foe)!=Maneuver.NONE;
        }
        if (foe!=null && foe.isAlive() && mob.tactics.profile().caster()){
            cn.blockforge.generated.goetysupreme.entity.BattleTrace.note(mob,"法杖接管","主战",layout.name(),foe.getId());
            return true;
        }
        if (resolveManeuver(layout, mob.getTarget()) != Maneuver.NONE) {
            return probeCanUse("机动=" + resolveManeuver(layout, mob.getTarget()), true);
        }
        if (hasDispellableTornado(layout)) {
            return probeCanUse("可驱散的龙卷", true);
        }
        if (isWandCaster(layout)) {
            LivingEntity target = mob.getTarget();
            boolean engaged = target != null && target.isAlive();
            boolean support = hasSupportFocus(wandOf(layout));
            boolean cleanup = hasSurrenderedCleanupFocus(wandOf(layout));
            if (engaged || support || cleanup) {
                return probeCanUse("施法型 layout=" + layout + " 交战=" + engaged
                        + " 支援聚晶=" + support + " 投降清理=" + cleanup, true);
            }
            return probeCanUse("施法型 layout=" + layout + " 但无目标也无支援/清理聚晶", false);
        }
        LivingEntity target = mob.getTarget();
        boolean engaged = target != null && target.isAlive();
        if (!engaged) {
            boolean support = hasSupportFocus(wandOf(layout));
            boolean cleanup = hasSurrenderedCleanupFocus(wandOf(layout));
            return probeCanUse("无交战目标 支援聚晶=" + support + " 投降清理=" + cleanup,
                    support || cleanup);
        }
        if (layout == Layout.MELEE_MAIN_WAND_OFF) {
            if (mob.isHealInterlude()) {
                return probeCanUse("近战主手 治疗间奏", true);
            }
            if (mob.isWeakeningInterlude()) {
                return probeCanUse("近战主手 削弱间奏", true);
            }
            if (mob.isMeleeWandMode()) {
                return probeCanUse("近战主手 纯近战模式", false);
            }
            if (PlayerMobWandCasting.isSupportOnlyCatalog(mob, wandOf(layout))) {
                boolean usable = PlayerMobWandCasting.hasUsableSupportFocus(mob, wandOf(layout));
                return probeCanUse("近战主手 辅助类聚晶目录 可用=" + usable, usable);
            }
            double distance = mob.distanceTo(target);
            boolean hasAny = hasAnyFocus(wandOf(layout));
            return probeCanUse("近战主手 距离=" + String.format(java.util.Locale.ROOT, "%.1f", distance)
                    + " 近战够不到=" + (distance > MELEE_REACH) + " 有聚晶=" + hasAny,
                    distance > MELEE_REACH && hasAny);
        }
        boolean usable = hasAnyUsableFocus(wandOf(layout));
        return probeCanUse("默认分支 layout=" + layout + " 有可用聚晶=" + usable, usable);
    }

    /** canUse 的分支探针：记录「走到哪个闸门、结论是什么」。 */
    private boolean probeCanUse(String reason, boolean result) {
        cn.blockforge.generated.goetysupreme.debug.WandCastProbe.canUse(mob.getUUID(), reason, result);
        return result;
    }

    @Override
    public boolean canContinueToUse() {
        if(state==State.WINDUP && mob.recoveryActive() && !mob.healingCast() && !castingDisplacement
                && (mob.hasCastableHeal() || mob.canRescueSelf() || mob.hasFleeEatFood() || mob.canRegenerate()))return false;
        if (state == State.WINDUP || state == State.FLEE) {
            return true;
        }
        return canUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        mob.setAggressive(true);
    }

    @Override
    public void stop() {
        spacingThreat=null;
        interruptCast();
        mob.returnBorrowedWand();
        mob.stopWandShield();
        mob.setCastingHand(-1);
        mob.getNavigation().stop();
        mob.getMoveControl().strafe(0.0F, 0.0F);
        state = State.IDLE;
        gapTicks = 0;
        fleeTicks = 0;
    }

    private boolean fixedCast(){
        return state==State.WINDUP && (castingDisplacement || castingCloseRangeAssault || castingNearFocus || chargeDistanceCast || castingTouchTarget!=null);
    }
    @Override
    public void tick() {
        if (mob.isStaying() && castingDisplacement && state == State.WINDUP) {
            interruptCast();
            state = State.IDLE;
            return;
        }
        boolean movingSpell=fixedCast();
        if(cn.blockforge.generated.goetysupreme.entity.BattleTrace.enabled(mob))
            cn.blockforge.generated.goetysupreme.entity.BattleTrace.note(mob,"法杖入口",state.name(),resolveLayout().name(),gapTicks,maneuverSettleTicks,closeRangeAssault,movingSpell,mob.isMeleeWandMode(),mob.isHealInterlude(),mob.isWeakeningInterlude());
        tickAction();
        if(cn.blockforge.generated.goetysupreme.entity.BattleTrace.enabled(mob))cn.blockforge.generated.goetysupreme.entity.BattleTrace.note(mob,"法师",state.name(),castingFocusId,castTicks,castTotal,castingDisplacement,closeRangeAssault,fixedCast(),gapTicks);
        // 读条和施法不因普通后撤而中断；位移、触摸、近战突击及地雷避险拥有优先权。
        if(!movingSpell && state!=State.FLEE && maneuverSettleTicks<=0 && !closeRangeAssault && !fixedCast())
            PlayerMobWandLocomotion.space(this,resolveLayout(),mob.getTarget());
        else spacingThreat=null;
    }

    private void tickAction(){
        if (mob.tickCount % 20 == 0) {
            LivingEntity probeT = mob.getTarget();
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.state(
                    "id=" + cn.blockforge.generated.goetysupreme.debug.WandCastProbe.shortId(mob.getUUID())
                            + " state=" + state + " layout=" + resolveLayout()
                            + " target=" + probeTarget(probeT)
                            + " dist=" + (probeT == null ? "-"
                                    : String.format(java.util.Locale.ROOT, "%.1f", mob.distanceTo(probeT)))
                            + " gap=" + gapTicks + " flee=" + fleeTicks);
        }
        if (maneuverSettleTicks > 0) {
            maneuverSettleTicks--;
        }
        if(state==State.IDLE && resolveLayout()==Layout.NONE) {
            var choice=storedCast();
            if(choice==null || !mob.borrowWand(choice.wand()))return;
            boolean started=false;
            try { started=beginCast(choice.entry(),resolveLayout()); }
            finally {if(!started)mob.returnBorrowedWand();}
            return;
        }
        if(state==State.IDLE && mob.recoveryActive() && mob.hasCastableHeal()) {
            FocusEntry heal=pickReadyHealFocus(mob,findCastingWand(mob));
            if(heal!=null && beginCast(heal,resolveLayout()))return;
        }
        if (state == State.IDLE && mob.escapePartingShotTarget() != null) {
            handleEscapePartingShot();
            return;
        }
        if (state == State.WINDUP) {
            tickWindup();
            return;
        }
        if (state == State.FLEE) {
            tickFlee();
            return;
        }
        if (state == State.GAP) {
            supportActions.fillGap(mob.getTarget());
            if (--gapTicks <= 0) {
                state = State.IDLE;
            } else if (wandDrivesMovement(resolveLayout()) && maneuverSettleTicks <= 0) {
                LivingEntity gapTarget = mob.getTarget();
                if (gapTarget != null && gapTarget.isAlive()
                        && !mob.isStaying() && !mob.isCommanded() && mob.hasLineOfSight(gapTarget)
                        && mob.distanceTo(gapTarget) > engageMaxDistance(resolveLayout()) && !reachableShot(gapTarget)) {
                    mob.setCombatChaseSprint(true);
                    mob.getNavigation().moveTo(gapTarget, 1.2D);
                    cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                            "[move] GAP追目标 dist=" + String.format(java.util.Locale.ROOT, "%.1f",
                                    mob.distanceTo(gapTarget))
                                    + " engageMax=" + String.format(java.util.Locale.ROOT, "%.1f",
                                            engageMaxDistance(resolveLayout()))
                                    + " target=" + probeTarget(gapTarget));
                } else if (!approachToCastRange(resolveLayout(), gapTarget)) {
                    tickStrafe(gapTarget);
                }
            } else if (maneuverSettleTicks > 0) {
                mob.getNavigation().stop();
                mob.getMoveControl().strafe(0.0F, 0.0F);
            }
            return;
        }

        LivingEntity target = mob.getTarget();
        Layout layout = resolveLayout();
        if (layout == Layout.NONE) {
            clearCloseRangeAssault();
            return;
        }
        if (target == null || !target.isAlive()) {
            clearCloseRangeAssault();
            if (tryManeuver(layout, null)) {
                return;
            }
            if (tryDispelTornado(layout)) {
                return;
            }
            trySupportCast(layout);
            return;
        }
        mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double distance = mob.distanceTo(target);
        if (mob.tactics.profile().support()) {
            var action = supportActions.choose(target);
            if(action!=null && supportActions.cast(action))return;
            tryManeuver(layout,target);
            return;
        }
        if(!mob.isMeleeWandMode() && !mob.isCommanded() && !mob.isHealInterlude() && !mob.isWeakeningInterlude()
                && !mob.recoveryActive() && tryAlternate(target))return;
        tickCloseRangeAssault(layout, target);
        if (tryManeuver(layout, target)) {
            return;
        }
        if (distance > engageMaxDistance(layout) && !reachableShot(target)) {
            if(!mob.hasLineOfSight(target)){if(!seekFiringPosition(target))tickStrafe(target);return;}
            if(mob.isStaying() || mob.isCommanded())return;
            mob.setCombatChaseSprint(true);
            mob.getNavigation().moveTo(target, 1.2D);
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                    "[move] 追目标 dist=" + String.format(java.util.Locale.ROOT, "%.1f", distance)
                            + " engageMax=" + String.format(java.util.Locale.ROOT, "%.1f",
                                    engageMaxDistance(layout))
                            + " target=" + probeTarget(target));
            return;
        }
        if (layout == Layout.SHIELD_MAIN_WAND_OFF) {
            if (mob.getShieldDisableTicks() > 0 && distance <= FLEE_TRIGGER_RANGE) {
                beginFlee();
                return;
            }
            if (!castOne(target, layout)) {
                if(distance<=GUARD_RANGE){holdShield(layout);return;}
                clearShield();
                if (!approachToCastRange(layout, target)) {
                    tickStrafe(target);
                }
            }
            return;
        }
        if (layout == Layout.WAND_MAIN_SHIELD_OFF) {
            if (mob.getShieldDisableTicks() > 0 && distance <= FLEE_TRIGGER_RANGE) {
                beginFlee();
                return;
            }
            if (castOne(target, layout)) {
                return;
            }
            if (distance <= GUARD_RANGE || mob.tactics.locked(target)) {
                holdShield(layout);
            } else {
                clearShield();
                if (!approachToCastRange(layout, target)) {
                    tickStrafe(target);
                }
            }
            return;
        }
        if (!castOne(target, layout) && wandDrivesMovement(layout)) {
            supportActions.fillGap(target);
            if (!approachToCastRange(layout, target)) {
                tickStrafe(target);
            }
        }
    }

    private PlayerMobWandArsenal.Candidate storedCast() {
        if(mob.tickCount<nextStoredCastTick)return null;
        if(mob.isUsingItem() || mob.isMeleeWandMode() || mob.isCastingWand() || !mob.hasArcaneScroll()
                || mob.isWandCasterSetup() || mob.getTrueOwner()==null)return null;
        LivingEntity target=mob.getTarget();
        boolean fighting=target!=null && target.isAlive() && mob.isValidCombatTargetForGoal(target);
        LivingEntity owner=master();
        PlayerMobWandArsenal.Candidate fallback=null;
        for(var candidate:PlayerMobWandArsenal.candidates(mob,entry->
                (entry.isHeal() || fighting && !entry.isDisplacement() && !entry.isUtility())
                && isUsable(entry,fighting?target:null))) {
            FocusEntry entry=candidate.entry();
            if(!entry.isHeal() && (!mob.getSensing().hasLineOfSight(target) || mob.distanceTo(target)<=MELEE_REACH))continue;
            if(owner instanceof Player player && !player.isCreative()) {
                try(var context=cn.blockforge.generated.goetysupreme.util.PlayerMobWandFocusContext.use(candidate.wand(),entry.stack())) {
                    if(!SEHelper.getSoulsAmount(player,Math.max(0,entry.spell().soulCost(owner,candidate.wand()))))continue;
                }
            }
            if(entry.isHeal())return candidate;
            if(fallback==null || rotation.order(entry.itemId()) < rotation.order(fallback.entry().itemId())) fallback=candidate;
        }
        return fallback;
    }

    private boolean reachableShot(LivingEntity enemy){
        return !PlayerMobWandArsenal.candidates(mob,e->e.isDamage() && !e.isDisplacement() && isUsable(e,enemy)).isEmpty();
    }
    private boolean tryAlternate(LivingEntity main){
        if(!(mob.level() instanceof ServerLevel server) || reachableShot(main))return false;
        var enemies=new java.util.ArrayList<>(mob.nearbyAttackers(THREAT_SCAN_RADIUS));
        for(var other:cn.blockforge.generated.goetysupreme.entity.PlayerMobBattlefield.around(server,mob,THREAT_SCAN_RADIUS)){
            if(other!=main && other!=mob && !enemies.contains(other) && mob.isValidCombatTargetForGoal(other)
                    && com.Polarice3.Goety.utils.MobUtil.isOwnedTargetable(mob,other))enemies.add(other);
        }
        enemies.sort(java.util.Comparator.comparingDouble(mob::distanceTo));
        for(var enemy:enemies){
            if(enemy==main || enemy.isSpectator() || !mob.canAttack(enemy) || !mob.isValidCombatTargetForGoal(enemy))continue;
            var choices=PlayerMobWandArsenal.candidates(mob,e->e.isDamage() && !e.isDisplacement() && !e.isHeal() && !e.isWeakening()
                    && (e.isRangedSpell() || e.isConeSpell() || e.isSelfCenteredAoe()) && isUsable(e,enemy));
            if(choices.isEmpty())continue;
            var selected=choices.stream().filter(c->mob.activeCannon!=null && c.entry().spell()==mob.activeCannon).findFirst()
                    .orElseGet(()->rotation.next(choices,c->c.entry().itemId()).get(0));
            if(!PlayerMobWandArsenal.equipWand(mob,selected.wand()))return false;
            castingAimEntity=enemy;secondary=enemy;
            boolean started=false;
            try{
                started=beginCast(selected.entry(),resolveLayout());
                if(started)cn.blockforge.generated.goetysupreme.entity.BattleTrace.event(mob,"备用施法目标",main.getId(),enemy.getId(),selected.entry().itemId());
                return started;
            }finally{if(!started){castingAimEntity=null;secondary=null;}}
        }
        return false;
    }
    LivingEntity secondary;
    private Vec3 firingPoint;
    private LivingEntity firingTarget;
    private int searchAfter;
    private boolean seekFiringPosition(LivingEntity target){
        if(mob.isStaying() || mob.isCommanded() || mob.isPassenger() || mob.tactics.retreating() || !(mob.getNavigation() instanceof PlayerMobHazards nav))return false;
        if(firingTarget==target && firingPoint!=null && !nav.isDone() && net.minecraft.core.BlockPos.containing(firingPoint).equals(nav.getTargetPos()) && firingPoint.distanceTo(target.position())>=RETREAT_TRIGGER_DISTANCE
                && nav.safeStep(firingPoint.subtract(mob.position())))return true;
        if(mob.tickCount<searchAfter)return false;
        firingPoint=null;firingTarget=target;searchAfter=mob.tickCount+MIN_GAP_TICKS;
        double furthest=0;
        var arcs=new java.util.ArrayList<FocusEntry>();
        for(var candidate:PlayerMobWandArsenal.candidates(mob,e->e.isDamage() && !e.isDisplacement() && !mob.isWandFocusOnCooldown(e.itemId()) && (e.isRangedSpell() || e.isConeSpell()))){
            var entry=candidate.entry();
            if(cn.blockforge.generated.goetysupreme.util.SpellArc.direct(entry)){furthest=Double.POSITIVE_INFINITY;break;}
            if(cn.blockforge.generated.goetysupreme.util.SpellArc.supports(entry.spell()))arcs.add(entry);
            else furthest=Math.max(furthest,PlayerMobWandCasting.focusRange(mob,entry));
        }
        if(furthest<=0 && arcs.isEmpty())return false;
        Vec3 forward=target.position().subtract(mob.position()).multiply(1,0,1).normalize();
        Vec3 side=new Vec3(-forward.z,0,forward.x).scale(strafeClockwise?1:-1);
        var attackers=mob.nearbyAttackers(THREAT_SCAN_RADIUS);
        var directions=new Vec3[]{side,side.reverse(),side.add(forward).normalize(),forward.subtract(side).normalize(),forward,side.subtract(forward).normalize(),side.add(forward).normalize().reverse()};
        int arcBudget=directions.length;
        for(double length=mob.getBbWidth();length<=THREAT_SCAN_RADIUS;length+=mob.getBbWidth()){
            for(Vec3 dir:directions){
                Vec3 delta=dir.scale(length),point=mob.position().add(delta);
                double dist=point.distanceTo(target.position());
                if(dist<RETREAT_TRIGGER_DISTANCE || !mob.isWithinRestriction(net.minecraft.core.BlockPos.containing(point)))continue;
                var ray=new net.minecraft.world.level.ClipContext(mob.getEyePosition().add(delta),target.getBoundingBox().getCenter(),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,mob);
                if(mob.level().clip(ray).getType()!=net.minecraft.world.phys.HitResult.Type.MISS)continue;
                if(dist>furthest && (arcs.isEmpty() || arcBudget<=0))continue;
                if(!nav.safeStep(delta))continue;
                if(attackers.stream().anyMatch(e->PlayerMobMeleeAttackGoal.gapDistanceSqr(mob.getBoundingBox().move(delta),e.getBoundingBox())<=mob.meleeAttackReachSqr()))continue;
                if(dist>furthest){
                    boolean possible=false;
                    for(var arc:arcs){
                        if(arcBudget--<=0)break;
                        if(cn.blockforge.generated.goetysupreme.util.SpellArc.fromOffset(mob,target,arc,PlayerMobWandCasting.buildStats(arc.spell(),master()),delta)!=null){possible=true;break;}
                    }
                    if(!possible)continue;
                }
                if(nav.moveTo(point.x,point.y,point.z,1.2D)){firingPoint=point;return true;}
            }
        }
        return false;
    }
    private boolean castOne(LivingEntity target, Layout layout) {
        if (tryDispelTornado(layout)) {
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.cast(
                    "驱散龙卷 成功 layout=" + layout + " target=" + probeTarget(target));
            return true;
        }
        FocusEntry entry = pickFocus(target, layout);
        cn.blockforge.generated.goetysupreme.entity.BattleTrace.note(mob,"聚晶选择",entry==null?"无可用聚晶":entry.itemId(),layout.name());
        if (entry == null) {
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.cast(
                    "pickFocus=null（无可用聚晶）layout=" + layout + " target=" + probeTarget(target));
            return false;
        }
        // 换魔杖：把选中聚晶对应的那把换到手上（已在手上就不动），换完后重新解析手位
        PlayerMobWandArsenal.equipWand(mob, PlayerMobWandArsenal.wandFor(mob, entry));
        boolean begun = beginCast(entry, resolveLayout());
        cn.blockforge.generated.goetysupreme.debug.WandCastProbe.cast(
                "focus=" + entry.itemId() + " beginCast=" + begun
                        + " layout=" + layout + " target=" + probeTarget(target));
        return begun;
    }

    /** 日志用的目标描述。 */
    static String probeTarget(@Nullable LivingEntity target) {
        if (target == null) {
            return "null";
        }
        return target.getType().toShortString()
                + " hp=" + String.format(java.util.Locale.ROOT, "%.1f", target.getHealth());
    }

    private boolean approachToCastRange(Layout layout, @Nullable LivingEntity target) {
        if (target == null || !target.isAlive() || target == mob || mob.isMeleeWandMode()) {
            return false;
        }
        ItemStack wand = wandOf(layout);
        if (wand.isEmpty()) {
            return false;
        }
        double distance = mob.distanceTo(target);
        if(mob.isStaying() || mob.isCommanded())return false;
        if(!mob.hasLineOfSight(target)){
            for(FocusEntry entry:PlayerMobWandCasting.catalog(mob,wand)){
                if(!entry.isDamage() || mob.isWandFocusOnCooldown(entry.itemId())
                        || !(entry.isRangedSpell() || entry.isConeSpell()))continue;
                if(cn.blockforge.generated.goetysupreme.util.SpellArc.supports(entry.spell()) && isUsable(entry,target))return false;
                return seekFiringPosition(target);
            }
        }
        if (closeRangeAssault) {
            double reach = closeRangeAssaultReach(wand);
            if (reach <= 0.0D) {
                clearCloseRangeAssault();
                return false;
            }
            if (distance <= reach) {
                return false;
            }
            mob.setCombatChaseSprint(true);
            mob.getNavigation().moveTo(target, 1.2D);
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                    "[move] 近战突击 dist=" + String.format(java.util.Locale.ROOT, "%.1f", distance)
                            + " target=" + probeTarget(target));
            return true;
        }
        if (distance <= RETREAT_TRIGGER_DISTANCE) {
            return false;
        }
        double needed = 0.0D;
        for (FocusEntry entry : PlayerMobWandCasting.catalog(mob, wand)) {
            if (entry.isDisplacement() || entry.isUtility() || mob.isWandFocusOnCooldown(entry.itemId())
                    || !isDamageFocus(entry)) {
                continue;
            }
            double reach;
            if(cn.blockforge.generated.goetysupreme.util.SpellArc.direct(entry) && mob.hasLineOfSight(target))return false;
            if(cn.blockforge.generated.goetysupreme.util.SpellArc.supports(entry.spell())){
                if(isUsable(entry,target))return false;
                // 没有弹道解时逐步逼近并重算，绝不将聚晶的默认距离当成极限距离。
                needed=Math.max(needed,RETREAT_TRIGGER_DISTANCE);
                continue;
            }
            if (entry.isSelfCenteredAoe()) {
                reach = PlayerMobWandCasting.focusRadius(mob, entry);
            } else if (entry.isRangedSpell() || entry.isConeSpell()) {
                reach = PlayerMobWandCasting.focusRange(mob, entry);
            } else {
                continue;
            }
            if (reach <= APPROACH_MIN_REACH) {
                continue;
            }
            if(distance<=reach && mob.hasLineOfSight(target))return false;
            if(distance<=reach)continue;
            needed = Math.max(needed, reach);
        }
        if (needed <= 0.0D || distance <= needed) {
            return false;
        }
        mob.setCombatChaseSprint(true);
        mob.getNavigation().moveTo(target, 1.2D);
        cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                "[move] 靠近施法距离 dist=" + String.format(java.util.Locale.ROOT, "%.1f", distance)
                        + " needed=" + String.format(java.util.Locale.ROOT, "%.1f", needed)
                        + " target=" + probeTarget(target));
        return true;
    }

    private boolean tryDispelTornado(Layout layout) {
        if (mob.level().isClientSide) {
            return false;
        }
        FocusEntry wind = null;
        for (FocusEntry entry : PlayerMobWandCasting.catalog(mob, wandOf(layout))) {
            if (entry.isWindBlast() && !mob.isWandFocusOnCooldown(entry.itemId())) {
                wind = entry;
                break;
            }
        }
        if (wind == null) {
            return false;
        }
        Entity tornado = nearestHostileTornado(wind);
        if (tornado == null) {
            return false;
        }
        this.castingAimEntity = tornado;
        if (beginCast(wind, layout)) {
            return true;
        }
        this.castingAimEntity = null;
        return false;
    }

    private boolean hasDispellableTornado(Layout layout) {
        for (FocusEntry entry : PlayerMobWandCasting.catalog(mob, wandOf(layout))) {
            if (entry.isWindBlast() && !mob.isWandFocusOnCooldown(entry.itemId())
                    && nearestHostileTornado(entry) != null) {
                return true;
            }
        }
        return false;
    }

    private Entity nearestHostileTornado(FocusEntry wind) {
        double range = PlayerMobWandCasting.focusRange(mob, wind);
        if (range <= 0.0D) {
            range = 16.0D;
        }
        Entity best = null;
        double bestDist = Double.MAX_VALUE;
        for (AbstractCyclone cyclone : mob.level().getEntitiesOfClass(AbstractCyclone.class,
                mob.getBoundingBox().inflate(range))) {
            if (!cyclone.isAlive()) {
                continue;
            }
            LivingEntity trueOwner = cyclone.getTrueOwner();
            if (trueOwner != null && isAlly(trueOwner)) {
                continue;
            }
            double dist = mob.distanceTo(cyclone);
            if (dist <= range && dist < bestDist) {
                bestDist = dist;
                best = cyclone;
            }
        }
        return best;
    }

    private void trySupportCast(Layout layout) {
        FocusEntry entry = pickSupportFocus(layout);
        if (entry == null || !beginCast(entry, layout)) {
            clearShield();
        }
    }

    private Maneuver resolveManeuver(Layout layout, LivingEntity target) {
        if (mob.isStaying() || mob.isWeakeningInterlude() || mob.isHealInterlude()) {
            return Maneuver.NONE;
        }
        ItemStack wand = wandOf(layout);
        if (wand.isEmpty() || !hasDisplacementFocus(wand)) {
            cn.blockforge.generated.goetysupreme.entity.BattleTrace.note(mob,"位移","无可用位移聚晶");
            return Maneuver.NONE;
        }
        if (target == null || !target.isAlive() || !mob.isValidCombatTargetForGoal(target)) {
            if (!mob.isFollowing() || mob.isCommanded()) {
                return Maneuver.NONE;
            }
            if (ServantTeleportHelper.teleportTargetOwner(mob) != null) {
                cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                        "[move] 传送回主人（ServantTeleportHelper）");
                return Maneuver.NONE;
            }
            LivingEntity owner = master();
            if (owner != null && owner != mob && owner.isAlive()
                    && mob.distanceTo(owner) > OWNER_APPROACH_DISTANCE) {
                return Maneuver.APPROACH_OWNER;
            }
            return Maneuver.NONE;
        }
        if (mob.tactics.profile().support()) {
            if (mob.tactics.recovering() && mob.distanceTo(target)<=RETREAT_TRIGGER_DISTANCE) return Maneuver.RETREAT;
            if (layout == Layout.RANGED_MAIN_WAND_OFF && !mob.tactics.front()) {
                return mob.distanceTo(target)<=RETREAT_TRIGGER_DISTANCE ? Maneuver.RETREAT : Maneuver.NONE;
            }
            if (mob.getNavigation() instanceof PlayerMobHazards nav && nav.preferRange(target))return Maneuver.NONE;
            return mob.distanceTo(target)>MELEE_REACH ? Maneuver.APPROACH_TARGET : Maneuver.NONE;
        }
        if (mob.isMeleeWandMode()) {
            if (hasDashFocus(wand) && crowdedPoint() != null) {
                return Maneuver.DASH_CROWD;
            }
            return mob.distanceTo(target) > MELEE_REACH ? Maneuver.APPROACH_TARGET : Maneuver.NONE;
        }
        if (closeRangeAssault && closeRangeAssaultReach(wand) >= mob.distanceTo(target)) {
            return Maneuver.NONE;
        }
        LivingEntity threat = mob.nearestThreat(target, THREAT_SCAN_RADIUS);
        if (threat != null && mob.distanceTo(threat) <= RETREAT_TRIGGER_DISTANCE) {
            return Maneuver.RETREAT;
        }
        if (mob.distanceTo(target) > engageMaxDistance(layout) && !reachableShot(target)) {
            return Maneuver.APPROACH_RANGE;
        }
        if (castsSinceReposition >= nextRepositionCasts) {
            return Maneuver.REPOSITION;
        }
        return Maneuver.NONE;
    }

    private boolean hasDisplacementFocus(ItemStack wand) {
        // 只做「有没有」判断，不走 pickDisplacementFocus（那边带日志，每刻调用会刷屏）
        return !displacementCandidates(mob, wand, null).isEmpty();
    }

    private double engageMaxDistance(Layout layout) {
        double longest = PlayerMobWandCasting.longestCastReach(mob, wandOf(layout));
        return Math.max(ENGAGE_MAX_DISTANCE, longest + ENGAGE_RANGE_MARGIN);
    }

    private double engageTargetDistance(Layout layout) {
        return PlayerMobWandCasting.isGoetyItem(wandOf(layout), "geo_staff")
                ? GEO_ENGAGE_TARGET_DISTANCE
                : ENGAGE_TARGET_DISTANCE;
    }

    private boolean hasDashFocus(ItemStack wand) {
        // 同上：纯判断，不落日志
        return !displacementCandidates(mob, wand, Maneuver.DASH_CROWD).isEmpty();
    }

    private FocusEntry pickDisplacementFocus(ItemStack wand, Maneuver mode) {
        List<FocusEntry> candidates = displacementCandidates(mob, wand, mode);
        if (candidates.isEmpty()) {
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.pick(
                    "位移候选(mode=" + mode + ")", null);
            return null;
        }
        FocusEntry picked = pickRandomMatching(candidates, entry -> true);
        StringBuilder names = new StringBuilder();
        for (FocusEntry c : candidates) {
            if (names.length() > 0) {
                names.append(',');
            }
            names.append(c.itemId());
        }
        cn.blockforge.generated.goetysupreme.debug.WandCastProbe.pick(
                "位移(mode=" + mode + " 候选=" + names + ")",
                picked == null ? "null" : picked.itemId());
        return picked;
    }

    public static List<FocusEntry> displacementCandidates(PlayerMobServant mob, ItemStack wand, Maneuver mode) {
        List<FocusEntry> candidates = new ArrayList<>();
        for (FocusEntry entry : PlayerMobWandCasting.catalog(mob, wand)) {
            if (!entry.isDisplacement()
                    || !cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.ready(mob,entry)
                    || (mode == Maneuver.DASH_CROWD && !entry.isDashCharge())
                    || mob.isWandFocusOnCooldown(entry.itemId())) {
                continue;
            }
            if (entry.spell() instanceof EndermanHandFocusSpell
                    && !EndermanHandFocusSpell.teleportReadyFor(mob)) {
                continue;
            }
            candidates.add(entry);
        }
        return candidates;
    }

    public static FocusEntry pickAnyDisplacementFocus(PlayerMobServant mob, ItemStack wand) {
        List<FocusEntry> candidates = displacementCandidates(mob, wand, null);
        return candidates.isEmpty() ? null
                : candidates.get(mob.getRandom().nextInt(candidates.size()));
    }

    private Vec3 crowdedPoint() {
        List<LivingEntity> enemies = new ArrayList<>();
        for (LivingEntity entity : nearbyEntities(mob, CROWD_SCAN_RADIUS)) {
            if (entity != mob && entity.isAlive() && mob.isValidCombatTargetForGoal(entity)) {
                enemies.add(entity);
            }
        }
        if (enemies.size() < CROWD_MIN_ENEMIES) {
            return null;
        }
        double clusterSqr = CROWD_CLUSTER_RADIUS * CROWD_CLUSTER_RADIUS;
        Vec3 best = null;
        int bestCount = 0;
        for (LivingEntity candidate : enemies) {
            int count = 0;
            for (LivingEntity other : enemies) {
                if (other.distanceToSqr(candidate) <= clusterSqr) {
                    count++;
                }
            }
            if (count > bestCount) {
                bestCount = count;
                best = candidate.position();
            }
        }
        if (best == null || bestCount < CROWD_MIN_ENEMIES) {
            return null;
        }
        double dx = best.x - mob.getX();
        double dz = best.z - mob.getZ();
        return Math.sqrt(dx * dx + dz * dz) < CROWD_MIN_TRAVEL ? null : best;
    }

    private boolean tryManeuver(Layout layout, LivingEntity target) {
        if (mob.isWeakeningInterlude() || mob.isHealInterlude()) {
            return false;
        }
        Maneuver mode = resolveManeuver(layout, target);
        if (mode == Maneuver.NONE) {
            return false;
        }
        cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                "[maneuver] mode=" + mode + " layout=" + layout
                        + " target=" + probeTarget(target)
                        + " dist=" + (target == null ? "-"
                                : String.format(java.util.Locale.ROOT, "%.1f", mob.distanceTo(target))));
        if (mode == Maneuver.RETREAT
                && tryPartingShotCast(layout, mob.nearestThreat(target, THREAT_SCAN_RADIUS),
                        false, false)) {
            return true;
        }
        FocusEntry entry = pickDisplacementFocus(wandOf(layout), mode);
        if (entry == null) {
            return false;
        }
        aimManeuver(layout, mode, target, entry);
        // 瞬移类（闪现 / 末影之手）本身没有冲量，锁 6 刻只会让人定在原地，直接给 0；
        // 冲量类（发射 / 冲刺）必须留一段锁来保 setDeltaMovement 的冲量，20 刻太长，减到 10。
        // 位移聚晶一律不锁后摇：瞬移和冲量都直接接动作。
        maneuverSettleOnComplete = 0;
        castingReposition = mode == Maneuver.REPOSITION;
        boolean started = beginCast(entry, layout);
        if (!started) {
            maneuverSettleOnComplete = 0;
            castingReposition = false;
        }
        cn.blockforge.generated.goetysupreme.debug.WandCastProbe.cast(
                "maneuver 结果 mode=" + mode + " focus=" + entry.itemId() + " started=" + started);
        return started;
    }

    private static final double RETREAT_SIDE_MIN_DEGREES = 35.0D;
    private static final double RETREAT_SIDE_MAX_DEGREES = 60.0D;

    public static Vec3 sideBackAway(PlayerMobServant mob, @Nullable LivingEntity threat) {
        Vec3 away;
        if (threat != null) {
            Vec3 raw = new Vec3(mob.getX() - threat.getX(), 0.0D, mob.getZ() - threat.getZ());
            away = raw.lengthSqr() < 1.0E-4D ? randomHorizontal(mob) : raw.normalize();
        } else {
            away = randomHorizontal(mob);
        }
        double angle = Math.toRadians(RETREAT_SIDE_MIN_DEGREES
                + mob.getRandom().nextDouble() * (RETREAT_SIDE_MAX_DEGREES - RETREAT_SIDE_MIN_DEGREES));
        double side = mob.getRandom().nextBoolean() ? 1.0D : -1.0D;
        Vec3 dir = rotateHorizontal(away, side * angle);
        Vec3 mine = ServantMineAvoidance.nearestThreatMine(mob, ServantMineAvoidance.SCAN_RADIUS);
        if (mine != null && dir.dot(horizontalAwayFrom(mob, mine)) < 0.0D) {
            dir = rotateHorizontal(away, -side * angle);
        }
        return dir;
    }

    /**
     * 纯侧面（背向威胁的 ±90°，左右随机），地雷避让逻辑照 {@link #sideBackAway}。
     *
     * <p>给「已经在施法距离外」的挨打闪避用：远了不需要往后退，横向挪开就够。
     * 菈喵的口径（2026-11-29）：施法距离内用侧后、距离外直接侧面跑。</p>
     */
    public static Vec3 sideStepAway(PlayerMobServant mob, @Nullable LivingEntity threat) {
        Vec3 away;
        if (threat != null) {
            Vec3 raw = new Vec3(mob.getX() - threat.getX(), 0.0D, mob.getZ() - threat.getZ());
            away = raw.lengthSqr() < 1.0E-4D ? randomHorizontal(mob) : raw.normalize();
        } else {
            away = randomHorizontal(mob);
        }
        double side = mob.getRandom().nextBoolean() ? 1.0D : -1.0D;
        Vec3 dir = rotateHorizontal(away, side * Math.PI * 0.5D);
        Vec3 mine = ServantMineAvoidance.nearestThreatMine(mob, ServantMineAvoidance.SCAN_RADIUS);
        if (mine != null && dir.dot(horizontalAwayFrom(mob, mine)) < 0.0D) {
            dir = rotateHorizontal(away, -side * Math.PI * 0.5D);
        }
        return dir;
    }

    private static Vec3 randomHorizontal(PlayerMobServant mob) {
        double angle = mob.getRandom().nextDouble() * Math.PI * 2.0D;
        return new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
    }

    private static Vec3 rotateHorizontal(Vec3 dir, double angle) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return new Vec3(dir.x * cos - dir.z * sin, 0.0D, dir.x * sin + dir.z * cos);
    }

    private static Vec3 horizontalAwayFrom(PlayerMobServant mob, Vec3 from) {
        Vec3 away = new Vec3(mob.getX() - from.x, 0.0D, mob.getZ() - from.z);
        return away.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
    }

    private void aimManeuver(Layout layout, Maneuver mode, LivingEntity target, FocusEntry entry) {
        Vec3 here = mob.position();
        Vec3 dir;
        double travel;
        if (mode == Maneuver.RETREAT) {
            LivingEntity threat = mob.nearestThreat(target, THREAT_SCAN_RADIUS);
            dir = sideBackAway(mob, threat);
            if (threat == null) {
                travel = RETREAT_TARGET_DISTANCE;
            } else {
                double distance = mob.distanceTo(threat);
                travel = Mth.clamp(RETREAT_TARGET_DISTANCE - distance, 4.0D, MANEUVER_MAX_TRAVEL);
            }
        } else if (mode == Maneuver.REPOSITION) {
            dir = repositionDirection(target);
            travel = REPOSITION_MIN_TRAVEL
                    + mob.getRandom().nextDouble() * (REPOSITION_MAX_TRAVEL - REPOSITION_MIN_TRAVEL);
        } else {
            Vec3 dest;
            if (mode == Maneuver.APPROACH_OWNER) {
                dest = master() != null ? master().position() : here;
            } else if (mode == Maneuver.DASH_CROWD) {
                Vec3 crowd = crowdedPoint();
                dest = crowd != null ? crowd : (target != null ? target.position() : here);
            } else {
                dest = target != null ? target.position() : here;
            }
            Vec3 to = new Vec3(dest.x - here.x, 0.0D, dest.z - here.z);
            double horizontal = to.length();
            dir = horizontal < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : to.scale(1.0D / horizontal);
            double stop = mode == Maneuver.APPROACH_TARGET ? 2.0D
                    : mode == Maneuver.DASH_CROWD ? 0.5D
                    : mode == Maneuver.APPROACH_RANGE ? engageTargetDistance(layout) : 1.0D;
            travel = Mth.clamp(horizontal - stop, 1.5D, MANEUVER_MAX_TRAVEL);
        }
        applyAim(mob, dir, travel, entry.isTeleportDisplacement());
    }

    private Vec3 repositionDirection(LivingEntity target) {
        Vec3 dir;
        if (target != null) {
            Vec3 toTarget = new Vec3(target.getX() - mob.getX(), 0.0D, target.getZ() - mob.getZ());
            Vec3 base = toTarget.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D)
                    : toTarget.normalize();
            double angle = (mob.getRandom().nextBoolean() ? 1.0D : -1.0D)
                    * Math.toRadians(60.0D + mob.getRandom().nextDouble() * 60.0D);
            dir = new Vec3(base.x * Math.cos(angle) - base.z * Math.sin(angle), 0.0D,
                    base.x * Math.sin(angle) + base.z * Math.cos(angle));
        } else {
            double angle = mob.getRandom().nextDouble() * Math.PI * 2.0D;
            dir = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
        }
        Vec3 mine = ServantMineAvoidance.nearestThreatMine(mob, ServantMineAvoidance.SCAN_RADIUS);
        if (mine != null && dir.dot(horizontalAway(mine)) < 0.0D) {
            dir = dir.scale(-1.0D);
        }
        return dir;
    }

    public static void applyAim(PlayerMobServant mob, Vec3 dir, double travel, boolean teleport) {
        Vec3 here = mob.position();
        Vec3 look;
        if (teleport) {
            Vec3 ground = new Vec3(here.x + dir.x * travel, here.y + 0.1D, here.z + dir.z * travel);
            look = ground.subtract(mob.getEyePosition());
        } else {
            look = new Vec3(dir.x, 0.0D, dir.z);
        }
        if (look.lengthSqr() < 1.0E-6D) {
            return;
        }
        look = look.normalize();
        float yaw = (float) (Mth.atan2(look.z, look.x) * (180.0D / Math.PI)) - 90.0F;
        float pitch = (float) (-(Mth.atan2(look.y,
                Math.sqrt(look.x * look.x + look.z * look.z)) * (180.0D / Math.PI)));
        mob.setYRot(yaw);
        mob.setXRot(pitch);
        mob.setYHeadRot(yaw);
        mob.yBodyRot = yaw;
        Vec3 aimPoint = mob.getEyePosition().add(look.scale(10.0D));
        mob.getLookControl().setLookAt(aimPoint.x, aimPoint.y, aimPoint.z, 360.0F, 360.0F);
    }

    public static ItemStack findCastingWand(PlayerMobServant mob) {
        if (GoetyStaffGuard.isGoetyStaff(mob.getMainHandItem())) {
            return mob.getMainHandItem();
        }
        if (GoetyStaffGuard.isGoetyStaff(mob.getOffhandItem())) {
            return mob.getOffhandItem();
        }
        return mob.meleeWandStack();
    }

    public static boolean canBurstDisplacement(PlayerMobServant mob) {
        if (mob.isStaying()) return false;
        if (!mob.hasArcaneScroll()) {
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                    "[burstCheck] FALSE 没有奥术卷轴");
            return false;
        }
        ItemStack wand = findCastingWand(mob);
        if (wand.isEmpty()) {
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                    "[burstCheck] FALSE 没有魔杖");
            return false;
        }
        FocusEntry entry = pickAnyDisplacementFocus(mob, wand);
        if (entry == null) {
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                    "[burstCheck] FALSE 无位移聚晶候选");
            return false;
        }
        LivingEntity master = masterOf(mob);
        if (master instanceof Player player && !player.isCreative()) {
            int cost = Math.max(0, entry.spell().soulCost(master, wand));
            boolean enough = SEHelper.getSoulsAmount(player, cost);
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                    "[burstCheck] " + (enough ? "TRUE" : "FALSE") + " focus=" + entry.itemId()
                            + " 灵魂 cost=" + cost);
            return enough;
        }
        cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                "[burstCheck] TRUE focus=" + entry.itemId() + "（创造/无主，不扣灵魂）");
        return true;
    }

    public static int burstDisplacement(PlayerMobServant mob, Vec3 dir, double travel) {
        return burstDisplacement(mob, dir, travel, "unknown");
    }

    /**
     * 位移聚晶的**唯一**施放入口。
     *
     * <p>{@code source} 是调用来源标签——位移有 5 条路径（撤退、着火闪避、自身闪避、
     * goal、施法中途），全部经由这里，日志才能对上是哪条在触发。</p>
     */
    public static int burstDisplacement(PlayerMobServant mob, Vec3 dir, double travel, String source) {
        tryBurst(mob,dir,travel,source);
        return 0; // 兼容旧调用方：位移后摇为零，与施法结果无关。
    }

    public static boolean tryBurst(PlayerMobServant mob, Vec3 dir, double travel, String source) {
        return !mob.isStaying() && castBurst(mob, dir, travel, source);
    }

    public static boolean tryHazardBurst(PlayerMobServant mob, Vec3 dir, double travel) {
        return castBurst(mob, dir, travel, "HazardEscape(危险区闪避)");
    }

    private static boolean castBurst(PlayerMobServant mob, Vec3 dir, double travel, String source) {
        if (mob.pearlFlying()) return false;
        cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                "[burst] 入口 source=" + source
                        + " dir=(" + fmt2(dir.x) + "," + fmt2(dir.z) + ")"
                        + " travel=" + fmt2(travel)
                        + " pos=(" + fmt2(mob.getX()) + "," + fmt2(mob.getY()) + "," + fmt2(mob.getZ()) + ")");
        if (!mob.hasArcaneScroll() || !(mob.level() instanceof ServerLevel level)) {
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                    "[burst] 中止 没有奥术卷轴或非服务端 source=" + source);
            return false;
        }
        ItemStack wand = findCastingWand(mob);
        if (wand.isEmpty()) {
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                    "[burst] 中止 没有魔杖 source=" + source);
            return false;
        }
        var candidates=displacementCandidates(mob,wand,null);
        LivingEntity master=masterOf(mob);
        if(master instanceof Player player && !player.isCreative()) {
            candidates.removeIf(e->{
                try(var scope=cn.blockforge.generated.goetysupreme.util.PlayerMobWandFocusContext.use(mob,wand,e.stack())) {
                    return !SEHelper.getSoulsAmount(player,Math.max(0,e.spell().soulCost(player,wand)));
                }
            });
        }
        FocusEntry entry=candidates.stream().filter(e->e.spell() instanceof com.Polarice3.Goety.common.magic.spells.void_spells.BlinkSpell)
                .findFirst().orElseGet(()->candidates.isEmpty()?null:candidates.get(mob.getRandom().nextInt(candidates.size())));
        if (entry == null) {
            cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                    "[burst] 中止 无位移聚晶候选 source=" + source);
            return false;
        }
        Vec3 before=mob.position();
        applyAim(mob, dir, travel, entry.isTeleportDisplacement());
        boolean ok = castNow(level, mob, wand, entry) && (!entry.isTeleportDisplacement() || !before.equals(mob.position()));
        cn.blockforge.generated.goetysupreme.debug.WandCastProbe.log(
                "[burst] 施放 source=" + source
                        + " focus=" + entry.itemId()
                        + " 瞬移=" + entry.isTeleportDisplacement()
                        + " 成功=" + ok);
        return ok;
    }

    private static String fmt2(double value) {
        return String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    public static boolean canCastHealNow(PlayerMobServant mob) {
        if (!mob.hasArcaneScroll()) {
            return false;
        }
        ItemStack wand = findCastingWand(mob);
        if (wand.isEmpty()) {
            return false;
        }
        FocusEntry entry = pickReadyHealFocus(mob, wand);
        if (entry == null) {
            return false;
        }
        LivingEntity master = masterOf(mob);
        if (master instanceof Player player && !player.isCreative()) {
            int cost = Math.max(0, entry.spell().soulCost(master, wand));
            return SEHelper.getSoulsAmount(player, cost);
        }
        return true;
    }

    private static FocusEntry pickReadyHealFocus(PlayerMobServant mob, ItemStack wand) {
        for (FocusEntry entry : PlayerMobWandCasting.catalog(mob, wand)) {
            if (entry.isHeal() && !mob.isWandFocusOnCooldown(entry.itemId())
                    && PlayerMobWandCasting.healNeeded(mob, entry)) {
                return entry;
            }
        }
        return null;
    }

    private static boolean castNow(ServerLevel level, PlayerMobServant mob, ItemStack wand,
            FocusEntry entry) {
        try (cn.blockforge.generated.goetysupreme.util.PlayerMobWandFocusContext.Scope ignored =
                cn.blockforge.generated.goetysupreme.util.PlayerMobWandFocusContext.use(mob, wand, entry.stack())) {
            return castNowWithFocus(level, mob, wand, entry);
        }
    }

    private static boolean castNowWithFocus(ServerLevel level, PlayerMobServant mob, ItemStack wand,
            FocusEntry entry) {
        ISpell spell = entry.spell();
        LivingEntity master = masterOf(mob);
        SpellStat stats = PlayerMobWandCasting.buildStats(spell, master);
        if(!cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.path(mob,entry,stats))return false;
        LivingEntity context = master != null ? master : mob;
        int cost = Math.max(0, spell.soulCost(context, wand));
        if (master instanceof Player player && !player.isCreative()) {
            if (!SEHelper.getSoulsAmount(player, cost)) {
                level.playSound(null, mob.getX(), mob.getY(0.5D), mob.getZ(),
                        SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.7F, 0.6F);
                return false;
            }
            SEHelper.decreaseSouls(player, cost);
        }
        InteractionHand hand = GoetyStaffGuard.isGoetyStaff(mob.getMainHandItem())
                ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        SoundEvent sound = spell.CastingSound(mob);
        if (sound != null) {
            level.playSound(null, mob.getX(), mob.getY(0.5D), mob.getZ(), sound,
                    SoundSource.PLAYERS, spell.castingVolume(), spell.castingPitch());
        }
        if(cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.directed(entry.itemId()))cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.dash(level,mob,entry,stats);
        else spell.SpellResult(level, mob, wand, stats);
        int cooldown = Math.max(0, spell.spellCooldown(context));
        if (cooldown > 0) {
            mob.addWandFocusCooldown(entry.itemId(), cooldown);
        }
        mob.swing(hand);
        return true;
    }

    private static LivingEntity masterOf(PlayerMobServant mob) {
        LivingEntity owner = mob.getMasterOwner();
        return owner != null ? owner : mob.getTrueOwner();
    }

    private boolean tryPartingShotCast(Layout layout, @Nullable LivingEntity target, boolean thenEscape,
            boolean instantOnly) {
        if (!mob.isPartingShotReady() || target == null || !target.isAlive() || target == mob) {
            return false;
        }
        FocusEntry entry = pickPartingShotFocus(mob, target, instantOnly);
        if (entry == null) {
            return false;
        }
        this.castingAimEntity = target;
        this.partingShotThenEscape = thenEscape;
        this.castingPartingShot = true;
        this.maneuverSettleOnComplete = 0;
        mob.setWandPartingShot(true);
        if (!beginCast(entry, layout)) {
            this.castingPartingShot = false;
            this.partingShotThenEscape = false;
            this.castingAimEntity = null;
            mob.setWandPartingShot(false);
            return false;
        }
        mob.markPartingShotUsed();
        return true;
    }

    private void handleEscapePartingShot() {
        LivingEntity threat = mob.escapePartingShotTarget();
        boolean instantOnly = mob.escapePartingShotInstant();
        mob.clearForcedPartingShot();
        if (threat == null || !threat.isAlive()) {
            return;
        }
        Layout layout = resolveLayout();
        if (layout != Layout.NONE && tryPartingShotCast(layout, threat, true, instantOnly)) {
            return;
        }
        burstAwayFrom(threat);
    }

    void burstAwayFrom(LivingEntity threat) {
        Vec3 here = mob.position();
        Vec3 away = threat == null ? new Vec3(mob.getRandom().nextDouble() - 0.5D, 0.0D,
                mob.getRandom().nextDouble() - 0.5D)
                : new Vec3(here.x - threat.getX(), 0.0D, here.z - threat.getZ());
        Vec3 dir = away.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
        mob.tryRetreat(dir,RETREAT_TARGET_DISTANCE,threat,"burstAwayFrom(撤退)");
    }

    public static boolean hasPartingShotTarget(PlayerMobServant mob, @Nullable LivingEntity target,
            boolean instantOnly) {
        return mob.isPartingShotReady() && pickPartingShotFocus(mob, target, instantOnly) != null;
    }

    @Nullable
    private static FocusEntry pickPartingShotFocus(PlayerMobServant mob, @Nullable LivingEntity target,
            boolean instantOnly) {
        if (target == null || !target.isAlive() || target == mob) {
            return null;
        }
        ItemStack wand = findCastingWand(mob);
        if (wand.isEmpty()) {
            return null;
        }
        LivingEntity master = masterOf(mob);
        boolean freeCasting = !(master instanceof Player player) || player.isCreative();
        List<FocusEntry> candidates = new ArrayList<>();
        for (FocusEntry entry : PlayerMobWandCasting.catalog(mob, wand)) {
            if (!isPartingShotCandidate(mob, entry, target)) {
                continue;
            }
            if (instantOnly && entry.spell().defaultCastDuration() > 0) {
                continue;
            }
            if (!freeCasting) {
                int cost = Math.max(0, entry.spell().soulCost(master, wand));
                if (!SEHelper.getSoulsAmount((Player) master, cost)) {
                    continue;
                }
            }
            candidates.add(entry);
        }
        return candidates.isEmpty() ? null
                : candidates.get(mob.getRandom().nextInt(candidates.size()));
    }

    private static boolean isPartingShotCandidate(PlayerMobServant mob, FocusEntry entry,
            LivingEntity target) {
        if (entry.isDisplacement() || entry.isUtility() || mob.isWandFocusOnCooldown(entry.itemId())) {
            return false;
        }
        if (entry.spell() instanceof IChargingSpell) {
            return false;
        }
        if (entry.spell().defaultCastDuration() > LONG_WINDUP_TICKS) {
            return false;
        }
        if (entry.isSummon() || entry.isHeal() || entry.isCharge() || entry.isChill()
                || entry.isWeakening() || PlayerMobWandCasting.isBuffFocus(mob, entry)) {
            return false;
        }
        double distance = mob.distanceTo(target);
        if (entry.isCloseRangeSelfCentered() || entry.isSneakSelfCentered()
                || entry.isCloseRangeWindup()) {
            return distance <= PARTING_SHOT_MAX_RANGE;
        }
        double reach = entry.isSelfCenteredAoe()
                ? PlayerMobWandCasting.focusRadius(mob, entry)
                : PlayerMobWandCasting.focusRange(mob, entry);
        if (reach <= 0.0D) {
            return distance <= PARTING_SHOT_MAX_RANGE;
        }
        return reach <= PARTING_SHOT_MAX_RANGE && distance <= reach;
    }

    private double closeRangeDamageReach(FocusEntry entry) {
        if (entry.isDisplacement() || entry.isUtility() || mob.isWandFocusOnCooldown(entry.itemId())) {
            return -1.0D;
        }
        if (entry.spell() instanceof IChargingSpell) {
            return -1.0D;
        }
        if (entry.spell().defaultCastDuration() > LONG_WINDUP_TICKS) {
            return -1.0D;
        }
        if (entry.isSummon() || entry.isHeal() || entry.isCharge() || entry.isChill()
                || entry.isWeakening() || isBuffFocus(entry) || !isDamageFocus(entry)) {
            return -1.0D;
        }
        if (entry.spell().defaultCastDuration() <= 0 && !entry.isSneakSelfCentered()) {
            return -1.0D;
        }
        if (entry.isCloseRangeSelfCentered() || entry.isSneakSelfCentered()
                || entry.isCloseRangeWindup()) {
            return PARTING_SHOT_MAX_RANGE;
        }
        double reach = entry.isSelfCenteredAoe()
                ? PlayerMobWandCasting.focusRadius(mob, entry)
                : PlayerMobWandCasting.focusRange(mob, entry);
        if (reach <= 0.0D) {
            return PARTING_SHOT_MAX_RANGE;
        }
        return reach <= PARTING_SHOT_MAX_RANGE ? reach : -1.0D;
    }

    boolean isCloseRangeDamageFocus(FocusEntry entry) {
        return closeRangeDamageReach(entry) > 0.0D;
    }

    private double closeRangeAssaultReach(ItemStack wand) {
        double best = -1.0D;
        if (wand == null || wand.isEmpty()) {
            return best;
        }
        for (FocusEntry entry : PlayerMobWandCasting.catalog(mob, wand)) {
            double reach = closeRangeDamageReach(entry);
            if (reach > best) {
                best = reach;
            }
        }
        return best;
    }

    void clearCloseRangeAssault() {
        closeRangeAssault = false;
        closeRangeAssaultTicks = 0;
        castingCloseRangeAssault = false;
    }

    private void tickCloseRangeAssault(Layout layout, LivingEntity target) {
        if (!closeRangeAssault) {
            return;
        }
        if (target == null || !target.isAlive()) {
            clearCloseRangeAssault();
            return;
        }
        if (++closeRangeAssaultTicks > CLOSE_RANGE_ASSAULT_TIMEOUT
                || closeRangeAssaultReach(wandOf(layout)) <= 0.0D) {
            clearCloseRangeAssault();
        }
    }

    boolean isRangedDamageFocus(FocusEntry entry) {
        if (!isDamageFocus(entry) || entry.isDisplacement() || entry.isUtility()) {
            return false;
        }
        if (entry.isCloseRangeSelfCentered() || entry.isSneakSelfCentered()
                || entry.isCloseRangeWindup()) {
            return false;
        }
        if (entry.isSelfCenteredAoe()) {
            return PlayerMobWandCasting.focusRadius(mob, entry) > APPROACH_MIN_REACH;
        }
        if (entry.isRangedSpell() || entry.isConeSpell()) {
            double reach = PlayerMobWandCasting.focusRange(mob, entry);
            return reach > APPROACH_MIN_REACH;
        }
        return true;
    }

    FocusEntry pickFocus(LivingEntity target, Layout layout) { return PlayerMobWandFocusPicker.pickFocus(this, target, layout); }

    FocusEntry pickRandomMatching(List<FocusEntry> usable, java.util.function.Predicate<FocusEntry> predicate) { return PlayerMobWandFocusPicker.pickRandomMatching(this, usable, predicate); }

    FocusEntry pickDamageFocus(List<FocusEntry> usable, boolean wantAoe) { return PlayerMobWandFocusPicker.pickDamageFocus(this, usable, wantAoe); }

    int damageUseOrder(FocusEntry entry) { return PlayerMobWandFocusPicker.damageUseOrder(this, entry); }

    FocusEntry pickFrom(List<FocusEntry> candidates) { return PlayerMobWandFocusPicker.pickFrom(this, candidates); }

    FocusEntry pickSupportFocus(Layout layout) { return PlayerMobWandFocusPicker.pickSupportFocus(this, layout); }

    List<FocusEntry> usableFocuses(Layout layout, LivingEntity target) { return PlayerMobWandFocusPicker.usableFocuses(this, layout, target); }

    boolean isUsable(FocusEntry entry, LivingEntity target) { return PlayerMobWandFocusPicker.isUsable(this, entry, target); }

    boolean necroShieldUsable(LivingEntity target) { return PlayerMobWandFocusPicker.necroShieldUsable(this, target); }

    boolean necroShieldWantsConvert() { return PlayerMobWandFocusPicker.necroShieldWantsConvert(this); }

    boolean wildUndeadNearby(double radius) { return PlayerMobWandFocusPicker.wildUndeadNearby(this, radius); }

    static double sneakRange(FocusEntry entry) { return PlayerMobWandFocusPicker.sneakRange(entry); }

    boolean shouldSneakCast(FocusEntry entry, ItemStack focus, ItemStack wand, ISpell spell) {
        return PlayerMobWandFocusPicker.shouldSneakCast(this, entry, focus, wand, spell);
    }

    boolean invokerFangsSneakWorthwhile() { return PlayerMobWandFocusPicker.invokerFangsSneakWorthwhile(this); }

    boolean closeRangeForSneak(double range) { return PlayerMobWandFocusPicker.closeRangeForSneak(this, range); }

    boolean isDamageFocus(FocusEntry entry) {
        return entry.isDamage();
    }

    boolean isBuffFocus(FocusEntry entry) {
        return PlayerMobWandCasting.isBuffFocus(mob, entry);
    }

    boolean healCondition(FocusEntry entry) {
        return PlayerMobWandCasting.healNeeded(mob, entry);
    }

    boolean chillCondition(FocusEntry entry, ItemStack wand) {
        if (buffNeeded(entry)) {
            return true;
        }
        if (wand != null && entry.spell().typeStaff(wand, SpellType.FROST)) {
            return countAlliesMissingChill() >= 2;
        }
        return false;
    }

    boolean weakenNeeded(LivingEntity target) {
        return PlayerMobWandCasting.weakenNeeded(target);
    }

    boolean inFocusRadius(FocusEntry entry, LivingEntity target) {
        if (target == null) {
            return false;
        }
        return mob.distanceTo(target) <= focusRadius(entry);
    }

    private double focusRadius(FocusEntry entry) {
        return PlayerMobWandCasting.focusRadius(mob, entry);
    }

    boolean inConeRange(FocusEntry entry, LivingEntity target) {
        if (target == null) {
            return false;
        }
        double range = PlayerMobWandCasting.focusRange(mob, entry);
        if (range <= 0.0D || mob.distanceTo(target) > range) {
            return false;
        }
        Vec3 look = mob.getViewVector(1.0F);
        Vec3 to = target.position().subtract(mob.position());
        return to.lengthSqr() < 1.0E-4D || look.dot(to.normalize()) > 0.0D;
    }

    boolean inFocusRange(FocusEntry entry, LivingEntity target) {
        if (target == null) {
            return false;
        }
        if(cn.blockforge.generated.goetysupreme.util.SpellArc.direct(entry))return true;
        double range = PlayerMobWandCasting.focusRange(mob, entry);
        return range > 0.0D && mob.distanceTo(target) <= range;
    }

    boolean buffNeeded(FocusEntry entry) {
        return PlayerMobWandCasting.buffNeeded(mob, entry);
    }

    boolean summonBelowLimit(FocusEntry entry) {
        return !(entry.spell() instanceof SummonSpell spell) || summonBelowLimit(spell);
    }

    boolean summonBelowLimit(SummonSpell spell) {
        LivingEntity master = master();
        int count = 0;
        for (LivingEntity entity : ownedNearby()) {
            if (!(entity instanceof IOwned owned) || !spell.summonPredicate().test(entity)
                    || !entity.isAlive()) {
                continue;
            }
            LivingEntity trueOwner = owned.getTrueOwner();
            if (trueOwner == mob || (master != null && trueOwner == master)) {
                count++;
            }
        }
        return count < spell.summonLimit();
    }

    boolean isInvasionSummonFocus(FocusEntry entry) {
        if (entry == null || !PlayerMobWandCasting.isNamespace(entry.stack(),
                PlayerMobWandCasting.INVASION_NS)) {
            return false;
        }
        if (entry.isSummon()) {
            return true;
        }
        String id = entry.itemId();
        String name = entry.spell() == null ? "" : entry.spell().getClass().getSimpleName();
        return id.contains("surrender") || id.contains("bone") || name.contains("Surrender")
                || name.contains("Bone");
    }

    private int ownInvasionServants() {
        int count = 0;
        for (LivingEntity entity : ownedNearby()) {
            if (entity != mob && ownsInvasionServant(entity)) {
                count++;
            }
        }
        return count;
    }

    private boolean ownsInvasionServant(LivingEntity entity) {
        if (entity == mob || !entity.isAlive() || !(entity instanceof IOwned owned)
                || owned.getTrueOwner() != mob) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return id != null && PlayerMobWandCasting.INVASION_NS.equals(id.getNamespace());
    }

    boolean isInvasionCleanupCast(ItemStack focus, ISpell spell) {
        return spell instanceof SummonSpell && PlayerMobWandCasting.isNamespace(focus,
                PlayerMobWandCasting.INVASION_NS) && surrenderedCleanupWanted();
    }

    boolean surrenderedCleanupWanted() {
        if (ownInvasionServants() <= 0) {
            return false;
        }
        LivingEntity target = mob.getTarget();
        return target == null || !target.isAlive();
    }

    private boolean hasSurrenderedCleanupFocus(ItemStack wand) {
        if (wand == null || wand.isEmpty()) {
            return false;
        }
        for (FocusEntry entry : PlayerMobWandCasting.catalog(mob, wand)) {
            if (isInvasionSummonFocus(entry) && !mob.isWandFocusOnCooldown(entry.itemId())
                    && surrenderedCleanupWanted()) {
                return true;
            }
        }
        return false;
    }

    void executeOwnInvasionServants() {
        for (LivingEntity entity : new ArrayList<>(nearbyEntities(mob, 64.0D))) {
            if (ownsInvasionServant(entity)) {
                entity.kill();
            }
        }
    }

    int countEnemies(LivingEntity target) {
        if (target == null) {
            return 0;
        }
        int count = 0;
        for (LivingEntity entity : nearbyEntities(target, 8.0D)) {
            if (entity != mob && entity.isAlive() && mob.isValidCombatTargetForGoal(entity)) {
                count++;
            }
        }
        return count;
    }

    private int countAlliesMissingChill() {
        int count = 0;
        for (LivingEntity entity : nearbyEntities(mob, ALLY_SCAN_RADIUS)) {
            if (isAlly(entity) && !entity.hasEffect(GoetyEffects.CHILL_HIDE.get())) {
                count++;
            }
        }
        return count;
    }

    boolean isAlly(LivingEntity entity) {
        return entity != null && (entity == mob || mob.isAlliedTo(entity) || entity.isAlliedTo(mob));
    }

    static List<LivingEntity> nearbyEntities(LivingEntity center, double radius) {
        AABB box = center.getBoundingBox().inflate(radius);
        return center.level().getEntitiesOfClass(LivingEntity.class, box);
    }

    boolean beginCast(FocusEntry entry, Layout layout) { return PlayerMobWandCastBegin.beginCast(this, entry, layout); }

    LivingEntity resolveTouchTarget(FocusEntry entry) { return PlayerMobWandCastBegin.resolveTouchTarget(this, entry); }

    LivingEntity chargeTarget(FocusEntry entry) { return PlayerMobWandCastBegin.chargeTarget(this, entry); }

    boolean isChargeCandidate(LivingEntity entity) { return PlayerMobWandCastBegin.isChargeCandidate(this, entity); }

    double touchReach() { return PlayerMobWandCastBegin.touchReach(this); }

    boolean breakWindupForRetreat() { return PlayerMobWandCastBegin.breakWindupForRetreat(this); }

    void tickWindup() { PlayerMobWandCastBegin.tickWindup(this); }

    void playCastingLoopSound(ServerLevel level) { PlayerMobWandCastBegin.playCastingLoopSound(this, level); }

    boolean tickChargingChannel(ServerLevel level) { return PlayerMobWandCastBegin.tickChargingChannel(this, level); }

    boolean fireChargingShot(ServerLevel level) { return PlayerMobWandCastBegin.fireChargingShot(this, level); }

    void tickWindupStrafe() { PlayerMobWandCastBegin.tickWindupStrafe(this); }

    void completeCast() { PlayerMobWandCastFinish.completeCast(this); }

    void completeCast(boolean fireResult) { PlayerMobWandCastFinish.completeCast(this, fireResult); }

    void interruptCast() { PlayerMobWandCastFinish.interruptCast(this); }

    int nextStoredCastTick;
    void resetCast() {
        PlayerMobWandCastFinish.resetCast(this);
        mob.returnBorrowedWand();
    }

    Set<String> beneficialEffectIds() { return PlayerMobWandLocomotion.beneficialEffectIds(this); }

    void holdShield(Layout layout) { PlayerMobWandLocomotion.holdShield(this, layout); }

    void clearShield() { PlayerMobWandLocomotion.clearShield(this); }

    void beginFlee() { PlayerMobWandLocomotion.beginFlee(this); }

    void tickFlee() { PlayerMobWandLocomotion.tickFlee(this); }

    boolean isWandCaster(Layout layout) { return PlayerMobWandLocomotion.isWandCaster(this, layout); }

    boolean wandDrivesMovement(Layout layout) { return PlayerMobWandLocomotion.wandDrivesMovement(this, layout); }

    void tickStrafe(LivingEntity target) { PlayerMobWandLocomotion.tickStrafe(this, target); }

    Vec3 horizontalAway(Vec3 from) { return PlayerMobWandLocomotion.horizontalAway(this, from); }

    void faceDirection(Vec3 dir) { PlayerMobWandLocomotion.faceDirection(this, dir); }

    void snapLookAt(Entity target) { PlayerMobWandLocomotion.snapLookAt(this, target); }

    public static void snapLookAt(PlayerMobServant mob, Entity target) { PlayerMobWandLocomotion.snapLookAt(mob, target); }

    public static void snapLookAt(PlayerMobServant mob, Entity target, double yawOffsetDeg) { PlayerMobWandLocomotion.snapLookAt(mob, target, yawOffsetDeg); }

    void windupLookAt(Entity target) { PlayerMobWandLocomotion.windupLookAt(this, target); }

    double parallelStaffAimYawOffset(FocusEntry entry, ItemStack wand, Entity target) { return PlayerMobWandLocomotion.parallelStaffAimYawOffset(this, entry, wand, target); }

    LivingEntity castGearContext(LivingEntity master) { return PlayerMobWandLocomotion.castGearContext(this, master); }

    public static LivingEntity castGearContext(PlayerMobServant mob, LivingEntity master) { return PlayerMobWandLocomotion.castGearContext(mob, master); }

    static final Set<String> SELF_FOCUS_CAST_DURATION_SPELLS = Set.of(
            "QuakingSpell", "ThunderstormSpell", "VoidShockSpell");

    LivingEntity castDurationContext(ISpell spell, LivingEntity gearContext) { return PlayerMobWandLocomotion.castDurationContext(this, spell, gearContext); }

    ItemStack wandOf(Layout layout) { return PlayerMobWandLocomotion.wandOf(this, layout); }

    ItemStack otherHand(Layout layout) { return PlayerMobWandLocomotion.otherHand(this, layout); }

    InteractionHand wandHand(Layout layout) { return PlayerMobWandLocomotion.wandHand(this, layout); }

    Layout resolveLayout() { return PlayerMobWandLocomotion.resolveLayout(this); }

    boolean hasAnyUsableFocus(ItemStack wand) { return PlayerMobWandLocomotion.hasAnyUsableFocus(this, wand); }

    boolean hasAnyFocus(ItemStack wand) { return PlayerMobWandLocomotion.hasAnyFocus(this, wand); }

    List<LivingEntity> ownedNearby() { return PlayerMobWandLocomotion.ownedNearby(this); }

    boolean hasSupportFocus(ItemStack wand) { return PlayerMobWandLocomotion.hasSupportFocus(this, wand); }

    static boolean isRangedWeapon(ItemStack stack) { return PlayerMobWandLocomotion.isRangedWeapon(stack); }

    static boolean isMeleeWeapon(ItemStack stack) { return PlayerMobWandLocomotion.isMeleeWeapon(stack); }

    LivingEntity master() { return PlayerMobWandLocomotion.master(this); }
}
