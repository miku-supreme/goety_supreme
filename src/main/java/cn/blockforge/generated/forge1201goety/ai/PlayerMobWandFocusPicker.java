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
import cn.blockforge.generated.goetysupreme.spell.PlayerMobHaloSpells;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandArsenal;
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

final class PlayerMobWandFocusPicker {
    static FocusEntry pickFocus(PlayerMobWandSpellGoal goal, LivingEntity target, Layout layout) {
        List<FocusEntry> usable = goal.usableFocuses(layout, target);
        if (usable.isEmpty()) {
            probePick("usableFocuses 为空", null);
            return null;
        }
        if (goal.mob.isHealInterlude()) {
            return probePick("治疗间奏", goal.pickRandomMatching(usable, FocusEntry::isHeal));
        }
        if (goal.mob.isWeakeningInterlude()) {
            return probePick("削弱间奏", goal.pickRandomMatching(usable, FocusEntry::isWeakening));
        }
        FocusEntry selfHeal = goal.pickRandomMatching(usable,
                entry -> entry.isHeal() && PlayerMobWandCasting.selfHealNeeded(goal.mob));
        if (selfHeal != null) {
            return probePick("自身治疗", selfHeal);
        }
        FocusEntry allyHeal = goal.pickRandomMatching(usable,
                entry -> entry.isHeal() && PlayerMobWandCasting.allyHealNeeded(goal.mob, entry));
        if (allyHeal != null) {
            return probePick("盟友治疗", allyHeal);
        }
        if(goal.mob.activeCannon!=null){
            for(var entry:usable)if(entry.spell()==goal.mob.activeCannon
                    && cn.blockforge.generated.goetysupreme.compat.LadderCannon.ID.equals(entry.itemId()))
                return probePick("灵魂加农炮续射",entry);
        }
        FocusEntry convertUndead = goal.pickRandomMatching(usable,
                entry -> entry.isNecroShield() && goal.necroShieldWantsConvert());
        if (convertUndead != null) {
            return probePick("亡灵转化", convertUndead);
        }
        FocusEntry surrenderedCleanup = goal.pickRandomMatching(usable,
                entry -> goal.isInvasionSummonFocus(entry) && goal.surrenderedCleanupWanted());
        if (surrenderedCleanup != null) {
            return probePick("投降清理", surrenderedCleanup);
        }
        // 起手只准备一项增益，正常输出一次后再穿插。加农炮续射与急救已优先处理。
        if(goal.buffEncounter!=target){goal.buffEncounter=target;goal.buffUsed=false;}
        if(goal.mob.isUnderFocusFire() || goal.mob.tactics.guardingShot()){
            for(var e:usable)if(e.itemId().equals(cn.blockforge.generated.goetysupreme.compat.LadderPassives.BARRIER))return probePick("紧急屏障",e);
        }
        var buffs=usable.stream().filter(FocusEntry::isSelfBuff).toList();
        if(!buffs.isEmpty() && !goal.buffUsed && goal.mob.activeCannon==null){
            return probePick("独立增益",goal.pickFrom(goal.rotation.next(buffs,FocusEntry::itemId)));
        }
        if(!buffs.isEmpty() && (goal.buffUsed || usable.stream().anyMatch(e->e.isDamage() || e.isSummon() || e.isControl() || e.isWeakening())))
            usable=usable.stream().filter(e->!e.isSelfBuff()).toList();
        if(goal.mob.activeCannon!=null)usable=usable.stream().filter(e->!e.isSelfBuff()).toList();
        if(usable.isEmpty())return null;
        usable = goal.rotation.next(usable, FocusEntry::itemId);
        FocusEntry control = goal.pickRandomMatching(usable, FocusEntry::isControl);
        if (control != null) return probePick("近身控制", control);
        FocusEntry summon = goal.pickRandomMatching(usable, FocusEntry::isSummon);
        if (summon != null) {
            return probePick("召唤", summon);
        }
        FocusEntry weaken = goal.pickRandomMatching(usable, FocusEntry::isWeakening);
        if (weaken != null) {
            return probePick("削弱", weaken);
        }
        FocusEntry buff = goal.pickRandomMatching(usable,
                entry -> !entry.isChill() && goal.isBuffFocus(entry));
        if (buff != null) {
            return probePick("增益", buff);
        }
        FocusEntry necroShield = goal.pickRandomMatching(usable, FocusEntry::isNecroShield);
        if (necroShield != null) {
            return probePick("亡灵护盾", necroShield);
        }
        FocusEntry chill = goal.pickRandomMatching(usable, FocusEntry::isChill);
        if (chill != null) {
            return probePick("寒冰", chill);
        }
        if (goal.closeRangeAssault) {
            FocusEntry sally = goal.pickRandomMatching(usable, goal::isCloseRangeDamageFocus);
            if (sally != null) {
                return probePick("近战突击", sally);
            }
        }
        int enemies = goal.countEnemies(target);
        boolean wantAoe = enemies >= 3;
        FocusEntry damage = goal.pickDamageFocus(usable, wantAoe);
        return probePick("伤害(敌人=" + enemies + " aoe=" + wantAoe + ")", damage);
    }

    /** 选法术探针：把「命中哪一级优先级、选到哪个聚晶」原样记下来。 */
    private static FocusEntry probePick(String stage, FocusEntry entry) {
        cn.blockforge.generated.goetysupreme.debug.WandCastProbe.pick(stage,
                entry == null ? "null" : entry.itemId());
        return entry;
    }

    static FocusEntry pickRandomMatching(PlayerMobWandSpellGoal goal, List<FocusEntry> usable, java.util.function.Predicate<FocusEntry> predicate) {
        List<FocusEntry> candidates = new ArrayList<>();
        for (FocusEntry entry : usable) {
            if (predicate.test(entry)) {
                candidates.add(entry);
            }
        }
        return goal.pickFrom(candidates);
    }

    static FocusEntry pickDamageFocus(PlayerMobWandSpellGoal goal, List<FocusEntry> usable, boolean wantAoe) {
        List<FocusEntry> candidates = new ArrayList<>();
        for (FocusEntry entry : usable) {
            if (goal.isDamageFocus(entry)) {
                candidates.add(entry);
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        candidates.sort(Comparator.comparingInt(goal::damageUseOrder));
        int breadth = Math.min(goal.DAMAGE_ROTATION_BREADTH, candidates.size());
        int cutoff = goal.damageUseOrder(candidates.get(breadth - 1));
        List<FocusEntry> tier = new ArrayList<>();
        for (FocusEntry entry : candidates) {
            if (goal.damageUseOrder(entry) <= cutoff) {
                tier.add(entry);
            }
        }
        List<FocusEntry> matched = new ArrayList<>();
        for (FocusEntry entry : tier) {
            if (entry.isAoe() == wantAoe) {
                matched.add(entry);
            }
        }
        return goal.pickFrom(matched.isEmpty() ? tier : matched);
    }

    static int damageUseOrder(PlayerMobWandSpellGoal goal, FocusEntry entry) {
        return goal.damageFocusUseOrder.getOrDefault(entry.itemId(), 0);
    }

    static FocusEntry pickFrom(PlayerMobWandSpellGoal goal, List<FocusEntry> candidates) {
        if (candidates.isEmpty()) {
            return null;
        }
        if (candidates.size() == 1) {
            return candidates.get(0);
        }
        List<FocusEntry> withoutLast = new ArrayList<>(candidates.size());
        for (FocusEntry entry : candidates) {
            if (!entry.itemId().equals(goal.lastFocusId)) {
                withoutLast.add(entry);
            }
        }
        List<FocusEntry> pool = withoutLast.isEmpty() ? candidates : withoutLast;
        return pool.get(goal.mob.getRandom().nextInt(pool.size()));
    }

    static FocusEntry pickSupportFocus(PlayerMobWandSpellGoal goal, Layout layout) {
        List<FocusEntry> usable = goal.usableFocuses(layout, null);
        FocusEntry heal = goal.pickRandomMatching(usable,
                entry -> entry.isHeal() && PlayerMobWandCasting.healNeeded(goal.mob, entry));
        if (heal != null) {
            return heal;
        }
        FocusEntry charge = goal.pickRandomMatching(usable,
                entry -> entry.isCharge() && goal.chargeTarget(entry) != null);
        if (charge != null) {
            return charge;
        }
        return goal.pickRandomMatching(usable, FocusEntry::isChill);
    }

    static List<FocusEntry> usableFocuses(PlayerMobWandSpellGoal goal, Layout layout, LivingEntity target) {
        // 澶氶瓟鏉栵細鍊欓€夋潵鑷韩涓婃墍鏈夐瓟鏉栵紝鍏堟寜銆屽骞呬紭鍏堛€嶈繃婊わ紝鍐嶅湪鑱氭櫠灞傞潰鍘婚噸
        List<FocusEntry> usable = new ArrayList<>();
        for (PlayerMobWandArsenal.Candidate candidate : PlayerMobWandArsenal.candidates(goal.mob,
                entry -> goal.isUsable(entry, target))) {
            FocusEntry entry = candidate.entry();
            boolean seen = false;
            for (FocusEntry existing : usable) {
                if (existing.itemId().equals(entry.itemId())) {
                    seen = true;
                    break;
                }
            }
            if (!seen) {
                usable.add(entry);
            }
        }
        return usable;
    }

    static boolean isUsable(PlayerMobWandSpellGoal goal, FocusEntry entry, LivingEntity target) {
        boolean result=checkCandidate(goal,entry,target);
        if(cn.blockforge.generated.goetysupreme.entity.BattleTrace.enabled(goal.mob))
            cn.blockforge.generated.goetysupreme.entity.BattleTrace.note(goal.mob,"候选:"+entry.itemId(),result,entry.profile().roles().toString(),entry.profile().shape().name(),goal.mob.isWandFocusOnCooldown(entry.itemId()),target==null?-1:goal.mob.distanceTo(target));
        return result;
    }

    private static boolean checkCandidate(PlayerMobWandSpellGoal goal, FocusEntry entry, LivingEntity target) {
        if (!entry.enabled() || !goal.rotation.ready(entry.itemId(), goal.mob.tickCount)) return false;
        if(!cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.ready(goal.mob,entry))return false;
        if(PlayerMobWandCastBegin.blocked(goal,entry,target))return false;
        if (entry.isDisplacement() || entry.isUtility() || goal.mob.isWandFocusOnCooldown(entry.itemId())) {
            return false;
        }
        if (entry.isNecroShield()) {
            return goal.necroShieldUsable(target);
        }
        if (entry.isControl() && (target == null || goal.mob.distanceToSqr(target)>36)) return false;
        if(cn.blockforge.generated.goetysupreme.util.SpellArc.supports(entry.spell())) {
            return target!=null && cn.blockforge.generated.goetysupreme.util.SpellArc.find(goal.mob,target,entry.spell(),
                    PlayerMobWandCasting.buildStats(entry.spell(),goal.master()))!=null;
        }
        if (target != null && entry.isSelfCenteredAoe() && !goal.inFocusRadius(entry, target)) {
            return false;
        }
        boolean sneakRingClose = target != null && entry.isSneakSelfCentered()
                && goal.sneakRange(entry) > 0.0D && goal.mob.distanceTo(target) <= goal.sneakRange(entry);
        if (target != null && entry.isConeSpell() && !sneakRingClose && !goal.inConeRange(entry, target)) {
            return false;
        }
        if (target != null && entry.isRangedSpell() && !goal.inFocusRange(entry, target)) {
            return false;
        }
        if (entry.isSummon()) {
            if (goal.isInvasionSummonFocus(entry) && goal.surrenderedCleanupWanted()) {
                return true;
            }
            if (goal.mob.getWandSummonCooldown() > 0) {
                return false;
            }
            return goal.summonBelowLimit(entry);
        }
        if (entry.isHeal()) {
            return goal.healCondition(entry);
        }
        if (entry.isChill()) {
            return goal.chillCondition(entry, goal.wandOf(goal.resolveLayout()));
        }
        if (entry.isCharge()) {
            return target == null && goal.chargeTarget(entry) != null;
        }
        if (goal.isBuffFocus(entry)) {
            return goal.buffNeeded(entry);
        }
        if (entry.isWeakening()) {
            return goal.inFocusRadius(entry,target) && PlayerMobWandCasting.debuffNeeded(goal.mob,entry,target);
        }
        return true;
    }

    static boolean necroShieldUsable(PlayerMobWandSpellGoal goal, LivingEntity target) {
        ItemStack wand = goal.findCastingWand(goal.mob);
        if (PlayerMobWandCasting.isGoetyItem(wand, "nameless_staff")
                && goal.wildUndeadNearby(goal.NECRO_SHIELD_UNDEAD_RADIUS)) {
            return true;
        }
        return target != null && target.isAlive() && goal.mob.isValidCombatTargetForGoal(target);
    }

    static boolean necroShieldWantsConvert(PlayerMobWandSpellGoal goal) {
        ItemStack wand = goal.findCastingWand(goal.mob);
        return PlayerMobWandCasting.isGoetyItem(wand, "nameless_staff")
                && goal.wildUndeadNearby(goal.NECRO_SHIELD_UNDEAD_RADIUS);
    }

    static boolean wildUndeadNearby(PlayerMobWandSpellGoal goal, double radius) {
        for (LivingEntity entity : goal.mob.level().getEntitiesOfClass(LivingEntity.class,
                goal.mob.getBoundingBox().inflate(radius))) {
            if (entity == goal.mob || !entity.isAlive() || entity.getMobType() != MobType.UNDEAD) {
                continue;
            }
            if (goal.mob.isAlliedTo(entity) || entity.isAlliedTo(goal.mob)) {
                continue;
            }
            if (goal.mob.distanceTo(entity) <= radius) {
                return true;
            }
        }
        return false;
    }

    static double sneakRange(FocusEntry entry) {
        String name = entry.spell().getClass().getSimpleName();
        return switch (name) {
            case "VoidRuneSpell" -> PlayerMobWandSpellGoal.VOID_RUNE_SNEAK_RANGE;
            case "TeethSpell" -> PlayerMobWandSpellGoal.TEETH_SNEAK_RANGE;
            case "BattlefieldSpell" -> PlayerMobWandSpellGoal.BATTLEFIELD_SNEAK_RANGE;
            default -> 0.0D;
        };
    }

    static boolean shouldSneakCast(PlayerMobWandSpellGoal goal, FocusEntry entry,
            ItemStack focus, ItemStack wand, ISpell spell) {
        if (focus == null || focus.isEmpty() || spell == null) {
            return false;
        }
        if (PlayerMobWandCasting.isItem(focus, PlayerMobWandCasting.INVASION_NS,
                PlayerMobWandCasting.INVOKER_FANGS_FOCUS)) {
            return goal.invokerFangsSneakWorthwhile()
                    && goal.mob.getRandom().nextFloat() < goal.INVOKER_FANGS_SNEAK_CHANCE;
        }
        if (goal.isInvasionCleanupCast(focus, spell)) {
            return true;
        }
        String name = spell.getClass().getSimpleName();
        if(entry.isItem("goety_ladder","soulhealpro_spell_focus"))
            return !PlayerMobWandCasting.selfHealNeeded(goal.mob) && PlayerMobWandCasting.allyHealNeeded(goal.mob,entry);
        if ("ZombieSpell".equals(name)) {
            // 晋升之环 + 下界之杖：概率潜行施法，召唤下界合金套猪灵蛮兵
            // 概率照 Barricade 现有的 getRandom().nextBoolean()（50%）
            return PlayerMobHaloSpells.haloNetherStaff(goal.mob, wand)
                    && goal.mob.getRandom().nextBoolean();
        }
        if ("QuakingSpell".equals(name)) {
            // 地震聚晶潜行分支（四周地震波）只在生效半径内有当前目标时使用，
            // 和霜冻新星等近距离聚晶同一套判定：复用 closeRangeForSneak + focusRadius。
            return goal.closeRangeForSneak(PlayerMobWandCasting.focusRadius(goal.mob, entry));
        }
        if ("VoidRuneSpell".equals(name)) {
            return goal.closeRangeForSneak(goal.VOID_RUNE_SNEAK_RANGE);
        }
        if ("TeethSpell".equals(name)) {
            return spell instanceof Spell goetySpell && goetySpell.rightStaff(wand)
                    && goal.closeRangeForSneak(goal.TEETH_SNEAK_RANGE);
        }
        if ("OvergrowthSpell".equals(name)) {
            return goal.mob.getRandom().nextFloat() < goal.OVERGROWTH_SNEAK_CHANCE;
        }
        if ("BattlefieldSpell".equals(name)) {
            return goal.closeRangeForSneak(goal.BATTLEFIELD_SNEAK_RANGE);
        }
        return false;
    }

    static boolean invokerFangsSneakWorthwhile(PlayerMobWandSpellGoal goal) {
        int count = 0;
        for (LivingEntity entity : goal.mob.level().getEntitiesOfClass(LivingEntity.class,
                goal.mob.getBoundingBox().inflate(16.0D))) {
            if (entity == goal.mob || !entity.isAlive() || !goal.mob.isValidCombatTargetForGoal(entity)) {
                continue;
            }
            if (goal.mob.distanceTo(entity) <= 16.0D && ++count >= 2) {
                return true;
            }
        }
        return false;
    }

    static boolean closeRangeForSneak(PlayerMobWandSpellGoal goal, double range) {
        LivingEntity target = goal.castingAimEntity instanceof LivingEntity living ? living : goal.mob.getTarget();
        return target != null && target.isAlive() && target != goal.mob && goal.mob.distanceTo(target) <= range;
    }

}
