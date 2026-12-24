package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig;

import cn.blockforge.generated.goetysupreme.ai.PlayerMobMeleeAttackGoal;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobThrowAttackGoal;
import cn.blockforge.generated.goetysupreme.util.BallisticAim;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting;
import cn.blockforge.generated.goetysupreme.util.RingServantGear;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** 药水使用原版实体结算；战术换手期间装备仍保存在真实背包槽。 */
final class PlayerMobPotions {
    static final int MAIN = -2, OFF = -1, NONE = -3;
    private static final float SPEED = 0.5F;
    private static final double SPLASH = 4, CLOUD = 3;
    private final PlayerMobServant mob;
    private int reserved = NONE;
    private ItemStack saved = ItemStack.EMPTY;
    private ItemStack equipped = ItemStack.EMPTY;
    private static final String TIME = "goety_supreme:potion_";
    private boolean ready(boolean rescue, boolean cloud) {
        long now=mob.level().getGameTime();
        var data=mob.getPersistentData();
        return now>=data.getLong(TIME+"shared") && now>=data.getLong(TIME+(rescue?"heal":cloud?"cloud":"attack"));
    }
    private void used(boolean rescue, boolean cloud) {
        long now=mob.level().getGameTime();
        var data=mob.getPersistentData();
        data.putLong(TIME+"shared",now+PlayerMobServantConfig.SHARED_POTION_CD.get());
        data.putLong(TIME+(rescue?"heal":cloud?"cloud":"attack"),now+(rescue?PlayerMobServantConfig.HEALING_POTION_CD:
                cloud?PlayerMobServantConfig.LINGERING_POTION_CD:PlayerMobServantConfig.ATTACK_POTION_CD).get());
        checked=-1;
    }
    private int checked = -1, attack = NONE;
    private LivingEntity checkedTarget;
    private boolean needsApproach;
    private int lastBlock = -1;

    void blocked() { lastBlock = mob.tickCount; }

    PlayerMobPotions(PlayerMobServant mob) { this.mob = mob; }
    boolean busy() { return reserved >= 0; }
    private ItemStack stack(int i) {
        return i == MAIN ? mob.getMainHandItem() : i == OFF ? mob.getOffhandItem() : mob.servantStorage.getItem(i);
    }
    private boolean available() {
        return !mob.level().isClientSide && !mob.eatingBite && !mob.fleeEatActive && !mob.isCastingWand()
                && !mob.healInterlude && !mob.weakeningInterlude
                && (mob.recoveryActive() || !mob.isWandCasterSetup() && !mob.isTwoHandedBlockConfiguration())
                && (!mob.isUsingItem() || mob.isUsingShield() || mob.recoveryActive() && PlayerMobCombatProfile.ranged(mob.getUseItem()));
    }
    private boolean freeHand() {
        ItemStack off = mob.getOffhandItem();
        return off.isEmpty() || (!RingServantGear.isRingGear(off) && (mob.recoveryActive() || PlayerMobServant.isShieldItem(off) || mob.isThrowableStack(off)));
    }
    InteractionHand equip(int slot) {
        if (slot == NONE || !available() || lastBlock == mob.tickCount) return null;
        if (slot >= 0 && (!freeHand() || busy() || stack(slot).isEmpty())) return null;
        mob.stopShieldGuard();
        if (slot >= 0) {
            mob.storage.swapEquipmentWithStorage(EquipmentSlot.OFFHAND, slot);
            saved = stack(slot);
            equipped = mob.getOffhandItem();
            reserved = slot;
        }
        checked = -1;
        return slot == MAIN ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }
    void restoreShield() {
        if (busy()) {
            ItemStack held = mob.getOffhandItem();
            // 背包在操作中可能被主人编辑，绝不用旧快照覆盖新物品。
            if (stack(reserved) == saved && (held == equipped || held.isEmpty() || held.is(Items.GLASS_BOTTLE))) {
                mob.storage.swapEquipmentWithStorage(EquipmentSlot.OFFHAND, reserved);
            }
            reserved = NONE;
            saved = equipped = ItemStack.EMPTY;
        }
        if (!mob.isUsingItem() && !mob.isWandCasterSetup() && !mob.isTwoHandedBlockConfiguration()
                && (mob.getOffhandItem().isEmpty() || mob.isThrowableStack(mob.getOffhandItem()))) {
            int shield = mob.storage.findStorageIndex(PlayerMobServant::isShieldItem);
            if (shield >= 0) mob.storage.swapEquipmentWithStorage(EquipmentSlot.OFFHAND, shield);
        }
        checked = -1;
    }
    private boolean ally(LivingEntity e) {
        return mob.isAlliedTo(e) || PlayerMobWandCasting.isHealAlly(mob,e);
    }
    private static boolean instantHeal(MobEffect effect, LivingEntity e) {
        return effect == (e.isInvertedHealAndHarm() ? MobEffects.HARM : MobEffects.HEAL);
    }
    private int strength(ItemStack s){
        if(s.isEmpty() || !(s.getItem() instanceof PotionItem))return -1;
        var effects=PotionUtils.getMobEffects(s);
        if(!useful(effects,mob,true))return -1;
        return effects.stream().filter(e->instantHeal(e.getEffect(),mob)).mapToInt(MobEffectInstance::getAmplifier).max().orElse(-1);
    }
    // 只允许花掉储备以外的瓶子；至少留下同等或更高强度的药。
    private boolean expendable(ItemStack candidate,LivingEntity target,boolean rescue){
        if(target==mob)return true;
        int power=strength(candidate);
        if(power<0)return true;
        int count=0;
        for(int i=MAIN;i<mob.getActiveStorageSize();i++){
            ItemStack s=stack(i);
            if(strength(s)>=power)count+=s.getCount();
        }
        return count>(rescue?1:2);
    }
    boolean canRescueSelf(){
        return !busy() && !mob.eatingBite && !mob.healingCast() && ready(true,false)
                && lastBlock!=mob.tickCount && treatment(mob)!=null;
    }
    private static boolean harms(MobEffect effect, LivingEntity e) {
        if (effect == MobEffects.HEAL || effect == MobEffects.HARM) return !instantHeal(effect,e);
        return effect.getCategory() == MobEffectCategory.HARMFUL;
    }
    static boolean useful(List<MobEffectInstance> effects, LivingEntity e, boolean rescue) {
        boolean useful = false;
        for (var inst : effects) {
            var effect = inst.getEffect();
            if (!effect.isInstantenous() && !e.canBeAffected(inst)) continue;
            if (harms(effect,e)) {
                if (rescue) return false;
                if (effect.isInstantenous() || !e.hasEffect(effect)) useful = true;
            } else if (instantHeal(effect,e) || effect.isBeneficial()) {
                if (!rescue) return false;
                if (instantHeal(effect,e) || effect == MobEffects.REGENERATION && !e.hasEffect(effect)) useful = true;
            }
        }
        return useful;
    }
    private boolean safe(Vec3 point, LivingEntity intended, List<MobEffectInstance> effects, boolean cloud, int ticks) {
        double radius = cloud ? CLOUD : SPLASH;
        var area = new AABB(point,point).inflate(radius,2,radius);
        for (LivingEntity e : mob.level().getEntitiesOfClass(LivingEntity.class, area.inflate(BallisticAim.MAX_LEAD_DISTANCE),
                v -> v != intended && v.isAlive() && !v.isSpectator())) {
            Vec3 future = e.position().add(BallisticAim.leadOffset(e,ticks));
            if (cloud) {
                if (e.position().subtract(point).horizontalDistanceSqr() >= radius*radius
                        && future.subtract(point).horizontalDistanceSqr() >= radius*radius) continue;
            } else if (e.distanceToSqr(point) >= radius*radius && future.distanceToSqr(point) >= radius*radius) continue;
            boolean friendly = ally(e);
            for (var inst : effects) {
                MobEffect effect = inst.getEffect();
                if (!effect.isInstantenous() && !e.canBeAffected(inst)) continue;
                if (friendly ? harms(effect,e) : instantHeal(effect,e) || effect.isBeneficial() && effect != MobEffects.HEAL) return false;
            }
        }
        return !cloud || mob.level().getEntitiesOfClass(AreaEffectCloud.class, area,
                c -> c.isAlive() && c.getOwner() == mob).isEmpty();
    }
    // ThrownPotion：初速 0.5、重力 0.05；ThrowableProjectile 空气/水中阻力 0.99/0.8。
    private Vec3 aim(LivingEntity target, boolean cloud) {
        Vec3 start = mob.getEyePosition().add(0,-0.1,0);
        if (target == mob) return new Vec3(0,-SPEED,0);
        Vec3 feet = target.position();
        var first = BallisticAim.solveFast(start,feet,0.05F,0.99F,SPEED,SPEED);
        Vec3 to = feet.add(BallisticAim.leadOffset(target, first.ticks() + (cloud ? 10 : 0)));
        return BallisticAim.solveFast(start,to,0.05F,0.99F,SPEED,SPEED).velocity();
    }
    private boolean reaches(LivingEntity target, ItemStack potion, Vec3 velocity) {
        if (target != mob && (!mob.hasLineOfSight(target) || !target.isAffectedByPotions())) return false;
        boolean cloud = potion.getItem() instanceof LingeringPotionItem;
        Vec3 pos = mob.getEyePosition().add(0,-0.1,0);
        var level = mob.level();
        for (int tick=1; tick<=60; tick++) {
            Vec3 end = pos.add(velocity);
            var block = level.clip(new ClipContext(pos,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mob));
            boolean hit = block.getType() != HitResult.Type.MISS;
            if (hit) end = block.getLocation();
            var entity = ProjectileUtil.getEntityHitResult(level,mob,pos,end,new AABB(pos,end).inflate(1),
                    e -> e != mob && e != target && e.canBeHitByProjectile() && !e.isPassengerOfSameVehicle(mob));
            Vec3 offset = target == mob ? Vec3.ZERO : BallisticAim.leadOffset(target,tick);
            AABB box = target.getBoundingBox().move(offset).inflate(0.3F);
            var direct = box.clip(pos,end);
            if (target != mob && (direct.isPresent() || box.contains(pos))) {
                end = direct.orElse(pos);
                hit = true;
            }
            if (entity != null && pos.distanceToSqr(entity.getLocation()) <= pos.distanceToSqr(end)) return false;
            if (hit) {
                Vec3 future = target.position().add(target == mob ? Vec3.ZERO : BallisticAim.leadOffset(target,tick+(cloud?10:0)));
                if (cloud) {
                    if (end.y > future.y+target.getBbHeight() || end.y+EntityType.AREA_EFFECT_CLOUD.getHeight() < future.y
                            || future.subtract(end).horizontalDistanceSqr() >= CLOUD*CLOUD) return false;
                } else if (future.distanceToSqr(end) >= SPLASH*SPLASH || Math.abs(future.y-end.y)>2) return false;
                return safe(end,target,PotionUtils.getMobEffects(potion),cloud,tick+(cloud?10:0));
            }
            if (velocity.y < 0 && end.y < target.getY()-SPLASH) return false;
            boolean water = level.getFluidState(net.minecraft.core.BlockPos.containing(pos)).is(net.minecraft.tags.FluidTags.WATER);
            pos = end;
            velocity = velocity.scale(water ? 0.8F : 0.99F).add(0,-0.05F,0);
        }
        return false;
    }
    boolean launch(LivingEntity target, InteractionHand hand, boolean rescue) {
        ItemStack stack = mob.getItemInHand(hand);
        boolean cloud=stack.getItem() instanceof LingeringPotionItem;
        if (!ready(rescue,cloud) || mob.recoveryActive() && target!=mob || !expendable(stack,target,rescue) || !(stack.getItem() instanceof ThrowablePotionItem) || !target.isAlive() || rescue != ally(target)
                || !useful(PotionUtils.getMobEffects(stack),target,rescue)) return false;
        var bottle = new ThrownPotion(mob.level(),mob);
        bottle.setItem(stack.copyWithCount(1));
        bottle.setPos(mob.getX(),mob.getEyeY()-0.1D,mob.getZ());
        Vec3 v = aim(target,stack.getItem() instanceof LingeringPotionItem);
        bottle.shoot(v.x,v.y,v.z,SPEED,1.0F);
        if (!reaches(target,stack,bottle.getDeltaMovement()) || !mob.level().addFreshEntity(bottle)) return false;
        stack.shrink(1);
        used(rescue,cloud);
        mob.playSound(SoundEvents.SPLASH_POTION_THROW,0.5F,0.4F/(mob.getRandom().nextFloat()*0.4F+0.8F));
        return true;
    }
    boolean approach(LivingEntity target) { attackSlot(target); return needsApproach; }
    int attackSlot(LivingEntity target) {
        if (checked == mob.tickCount && checkedTarget == target) return attack;
        checked = mob.tickCount; checkedTarget = target; attack = NONE; needsApproach = false;
        if (target == null || !target.isAlive() || !available() || busy() || ally(target) || mob.recoveryActive()) return NONE;
        boolean main = mob.isThrowableStack(mob.getMainHandItem());
        if (!main && !mob.getMainHandItem().isEmpty() && !PlayerMobWeapons.isThrowMeleeWeapon(mob.getMainHandItem())) return NONE;
        boolean swap = freeHand();
        int fallback = NONE;
        ItemStack testedSplash=ItemStack.EMPTY, testedCloud=ItemStack.EMPTY;
        for (int i=MAIN; i<mob.storage.getActiveStorageSize(); i++) {
            if (i>=0 && !swap) break;
            ItemStack s=stack(i);
            if (!mob.isThrowableStack(s)) continue;
            if (!(s.getItem() instanceof ThrowablePotionItem)) {
                if (fallback==NONE) fallback=i;
                continue;
            }
            boolean cloud = s.getItem() instanceof LingeringPotionItem;
            if (!ready(false,cloud) || !expendable(s,target,false) || !useful(PotionUtils.getMobEffects(s),target,false)) continue;
            needsApproach = true;
            if (ItemStack.isSameItemSameTags(s,cloud ? testedCloud : testedSplash)) continue;
            if (cloud) testedCloud=s; else testedSplash=s;
            if (mob.distanceToSqr(target)<=PlayerMobThrowAttackGoal.MAX_THROW_RANGE_SQR
                    && reaches(target,s,aim(target,s.getItem() instanceof LingeringPotionItem))) return attack=i;
        }
        if (fallback!=NONE) needsApproach=false;
        return attack=fallback;
    }
    private record Treatment(int slot, LivingEntity patient, boolean drink) {}
    private Treatment treatment(LivingEntity patient) {
        boolean self = patient == mob;
        Treatment best = null;
        for (int i=MAIN;i<mob.storage.getActiveStorageSize();i++) {
            if (i>=0 && !freeHand()) break;
            ItemStack s=stack(i);
            boolean drink=s.is(Items.POTION);
            if (drink ? !self || s.getCount()!=1 : !(s.getItem() instanceof ThrowablePotionItem)) continue;
            var effects=PotionUtils.getMobEffects(s);
            if (!useful(effects,patient,true) || !expendable(s,patient,true)) continue;
            if (!drink && !reaches(patient,s,aim(patient,s.getItem() instanceof LingeringPotionItem))) continue;
            Treatment found = new Treatment(i,patient,drink);
            if (effects.stream().anyMatch(e->instantHeal(e.getEffect(),patient))) {
                if(!self)return found;
                if(best==null || strength(s)>strength(stack(best.slot)))best=found;
            }
            if (best==null) best=found;
        }
        return best;
    }
    private Treatment choose() {
        if (!available() || busy() || !ready(true,false) || lastBlock==mob.tickCount || mob.isUnderPanicEscape()) return null;
        if(mob.recoveryActive())return mob.hasCastableHeal()?null:treatment(mob);
        if(mob.eatRestartCooldown>0)return null;
        LivingEntity enemy=mob.getTarget();
        if (enemy!=null && enemy.isAlive() && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,enemy)<=mob.meleeAttackReachSqr()) return null;
        boolean any=false;
        for (int i=MAIN;i<mob.storage.getActiveStorageSize();i++) if (stack(i).getItem() instanceof PotionItem){any=true;break;}
        if (!any || mob.hasCastableHeal()) return null;
        if (PlayerMobWandCasting.selfHealNeeded(mob)) {
            Treatment self=treatment(mob);
            if (self!=null) return self;
        }
        if (mob.servantFood.needsFood() && mob.canStartEatBite()) return null;
        boolean throwableHeal=false;
        for (int i=MAIN;i<mob.storage.getActiveStorageSize();i++) {
            ItemStack item=stack(i);
            if (item.getItem() instanceof ThrowablePotionItem && PotionUtils.getMobEffects(item).stream().anyMatch(e ->
                    e.getEffect()==MobEffects.HEAL || e.getEffect()==MobEffects.HARM || e.getEffect()==MobEffects.REGENERATION)) {
                throwableHeal=true;
                break;
            }
        }
        if (!throwableHeal) return null;
        Treatment best=null;
        for (LivingEntity friend:mob.level().getEntitiesOfClass(LivingEntity.class,mob.getBoundingBox().inflate(PlayerMobThrowAttackGoal.THROW_RANGE),
                e -> !e.isSpectator() && PlayerMobWandCasting.lowHealthAlly(mob,e))) {
            if (best!=null && friend.getHealth()/friend.getMaxHealth()>=best.patient.getHealth()/best.patient.getMaxHealth()) continue;
            Treatment candidate=treatment(friend);
            if (candidate!=null) best=candidate;
        }
        return best;
    }
    static final class Rescue extends Goal {
        private final PlayerMobServant mob;
        private Treatment plan;
        private InteractionHand hand;
        private ItemStack drinking;
        Rescue(PlayerMobServant servant) { mob=servant;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK)); }
        @Override public boolean canUse() { plan=mob.potions.choose();return plan!=null; }
        @Override public boolean canContinueToUse() {
            return !mob.isUnderPanicEscape() && drinking!=null && mob.isUsingItem() && mob.getUseItem()==drinking && mob.getItemInHand(hand)==drinking;
        }
        @Override public void start() {
            var p=mob.potions;
            hand=p.equip(plan.slot);
            if (hand==null) return;
            mob.getNavigation().stop();
            if (plan.drink) {
                drinking=mob.getItemInHand(hand);
                if (!drinking.is(Items.POTION)) {drinking=null;return;}
                mob.startUsingItem(hand);
            } else {
                if (p.launch(plan.patient,hand,true)) {
                    mob.swing(hand);
                }
                p.restoreShield();
            }
        }
        @Override public void stop() {
            if (drinking!=null) {
                if (mob.isUsingItem() && mob.getUseItem()==drinking) mob.stopUsingItem();
                if (mob.getItemInHand(hand).is(Items.GLASS_BOTTLE)) {
                    mob.potions.used(true,false);
                    if (!mob.potions.busy()) {
                        var bottle=mob.getItemInHand(hand);
                        if (mob.storage.storageRoomFor(bottle)>0) {
                            mob.setItemInHand(hand,ItemStack.EMPTY);
                            mob.storage.addStackToStorage(bottle);
                        }
                    }
                }
                drinking=null;
            }
            mob.potions.restoreShield();
            plan=null;
        }
    }
}
