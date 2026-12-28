package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.entity.BattleTrace;
import java.util.Objects;
import cn.blockforge.generated.goetysupreme.util.PlayerMobServantGoals;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.monster.Enemy;

/** 只管理远近武器的实物交换；寻路、蓄力、攻击仍由各自的常规目标负责。 */
final class PlayerMobWeaponSwitch {
    private static final double ENGAGE_RANGE = 6.0D;
    private static final double LEASH_RANGE = 8.0D;

    private final PlayerMobServant mob;
    private ItemStack stowed = ItemStack.EMPTY;
    private ItemStack borrowed = ItemStack.EMPTY;
    private boolean wasExternal;
    private int stowedSlot = -1;
    private int review;
    private int nextMeleeReview;
    private LivingEntity reviewedBoss;
    private boolean bossLoan;
    private boolean waveLoan;
    private long waveReview;

    PlayerMobWeaponSwitch(PlayerMobServant mob) {
        this.mob = mob;
    }

    void prepareSupport(LivingEntity target){
        if(mob.potions.busy() || mob.isUsingItem() || mob.eatingBite || mob.getTarget()!=target || mob.tickCount<review)return;
        review=mob.tickCount+20;
        double distance=mob.distanceToSqr(target);
        if(stowedSlot>=0){if(distance<=PlayerMobCombatReadiness.range(stowed))restore();return;}
        var bag=mob.getServantStorage();var evaluator=new PlayerMobRangedWeaponEvaluator(mob,target);
        int slot=-1;PlayerMobRangedWeaponEvaluator.Score best=null;
        for(int i=0;i<mob.getActiveStorageSize();i++){
            var stack=bag.getItem(i);
            if(!ranged(stack) || distance>PlayerMobCombatReadiness.range(stack) || stack.isDamageableItem() && stack.getDamageValue()>=stack.getMaxDamage())continue;
            var score=evaluator.score(stack);
            if(best==null || score.compareTo(best)>0){slot=i;best=score;}
        }
        if(slot>=0)borrow(bag,slot,mob.getMainHandItem());
    }
    void defend(LivingEntity threat){
        if(mob.eatingBite || mob.potions.busy() || mob.isCastingWand() || mob.isWandInMainHand() || mob.isUsingItem() && !mob.isUsingShield())return;
        ItemStack held=mob.getMainHandItem();
        if(!(held.getItem() instanceof BowItem || held.getItem() instanceof CrossbowItem))return;
        if(stowedSlot>=0){restore();held=mob.getMainHandItem();}
        if(!(held.getItem() instanceof BowItem || held.getItem() instanceof CrossbowItem))return;
        int sword=bestSword();
        if(sword>=0 && surrounded(threat))borrow(mob.getServantStorage(),sword,held);
        else selectBossWeapon(threat,held);
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"自卫换装",threat.getId(),mob.getMainHandItem().toString());
    }

    void tick() {
        if (mob.eatingBite || mob.potions.busy() || mob.isCastingWand() || mob.isWandInMainHand()) return;
        LivingEntity target = mob.getTarget();
        boolean valid = target != null && target.isAlive() && mob.isValidCombatTargetForGoal(target);
        if (valid && mob.tactics.profile().caster()) return;
        ItemStack held = mob.getMainHandItem();
        boolean kite = valid && mob.tactics.kiting();
        double gap=valid?cn.blockforge.generated.goetysupreme.ai.PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,target):Double.POSITIVE_INFINITY;
        if (kite && mob.isUsingItem() && ranged(mob.getUseItem())) {
            mob.stopUsingItem();
            mob.setChargingCrossbow(false);
        }
        if (!kite && valid && mob.tactics.profile().support() && !mob.tactics.front() && ranged(held)
                && gap<=ENGAGE_RANGE*ENGAGE_RANGE && mob.supportCanRepel(target))return;
        boolean cover = valid && mob.getNavigation() instanceof cn.blockforge.generated.goetysupreme.ai.PlayerMobHazards hazards
                && hazards.preferRange(target);
        boolean striker=valid && mob.tactics.striker() && mob.tactics.fighting(target);
        boolean immune=valid && (PlayerMobAttackValue.projectileArmor(target) || CombatObservations.avoidArrows(target)
                && mob.tactics.profile().melee() && !PlayerMobBattlefield.airborne(mob,target) && !cover);
        if(waveLoan){
            if(!valid || immune || held!=borrowed || held.isEmpty() || striker || !kite && Math.sqrt(gap)>mob.skills.range(held))restore();
            return;
        }
        if(valid && !immune && !striker && stowedSlot<0 && !mob.isUsingItem() && !mob.swinging && !mob.meleeTiming.waiting()
                && (ranged(held) || PlayerMobServant.isMeleeWeapon(held)) && mob.level().getGameTime()>=waveReview){
            waveReview=mob.level().getGameTime()+20;
            double best=mob.skills.range(held);int slot=-1;
            for(int i=0;i<mob.getActiveStorageSize();i++){
                ItemStack s=mob.getServantStorage().getItem(i);
                if(!PlayerMobServant.isMeleeWeapon(s))continue;
                double range=mob.skills.range(s);
                if(range>best && range>=Math.sqrt(gap)){best=range;slot=i;}
            }
            if(slot>=0 && (kite || surrounded(target))){borrow(mob.getServantStorage(),slot,held);waveLoan=true;return;}
        }
        if(immune)cover=false;
        else if(valid && PlayerMobBattlefield.airborne(mob,target))cover=true;
        boolean pressure=striker && !immune && gap>(ranged(held)?ENGAGE_RANGE*ENGAGE_RANGE:LEASH_RANGE*LEASH_RANGE) && mob.getSensing().hasLineOfSight(target);
        if(striker && !cover && !pressure && (PlayerMobServant.isMeleeWeapon(held) || ranged(held))){
            if(mob.meleeTiming.waiting() || !mob.onGround() || mob.swinging || mob.isUsingItem() && !mob.isUsingShield() && !ranged(held))return;
            if(reviewedBoss!=target || mob.tickCount>=nextMeleeReview){
                reviewedBoss=target;nextMeleeReview=mob.tickCount+20;
                selectBossWeapon(target,held);
            }
            return;
        }
        reviewedBoss=null;
        if(bossLoan){restore();return;}
        if(kite && mob.skills.range(held)>0)return;
        if(valid && !kite && !immune && mob.skills.range(held)>0 && Math.sqrt(gap)<=mob.skills.range(held)
                && mob.getSensing().hasLineOfSight(target) && stowedSlot<0)return;
        boolean front = kite || immune || valid && !cover && !pressure && mob.tactics.front();
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"换装",Double.isFinite(gap)?gap:-1,kite,immune,cover,pressure,striker,front,stowedSlot,waveLoan,bossLoan);
        boolean close = front || valid && !cover && gap <= ENGAGE_RANGE * ENGAGE_RANGE
                && mob.getSensing().hasLineOfSight(target);
        boolean crowd = !striker && close && !held.is(ItemTags.SWORDS) && (held.is(ItemTags.AXES) || ranged(held))
                && bestSword() >= 0 && surrounded(target);
        if (stowedSlot >= 0) {
            if(ranged(stowed) && ranged(borrowed)){
                if(!valid || close || held!=borrowed || held.isEmpty())restore();
                else if(!mob.isUsingItem() && mob.tickCount>=review)reevaluate(held,target);
                return;
            }
            boolean crowdSword = borrowed.is(ItemTags.SWORDS) && (stowed.is(ItemTags.AXES) || PlayerMobServant.isTridentLike(stowed));
            boolean change = !valid || (crowdSword ? !close || !surrounded(target)
                    : PlayerMobServant.isMeleeWeapon(stowed) ? close : !kite && (cover || !front && gap > LEASH_RANGE * LEASH_RANGE));
            if (!mob.isAlive() || mob.isNoAi() || change || held != borrowed || held.isEmpty()) {
                restore();
            } else if (crowd && held.is(ItemTags.AXES)) {
                restore();
            } else if(ranged(held) && !close && !mob.isUsingItem() && mob.tickCount>=review){
                reevaluate(held,target);
            }
            return;
        }
        if (!mob.isAlive() || mob.isNoAi() || !valid
                || (mob.isUsingItem() && !mob.isUsingShield() && !ranged(held))
                || mob.isPureWandCasterSetup()) {
            return;
        }
        SimpleContainer storage = mob.getServantStorage();
        int size = Math.min(mob.getActiveStorageSize(), storage.getContainerSize());

        if(!close && ranged(held) && (!mob.isUsingItem() || mob.isUsingTridentAim()) && mob.tickCount>=review){
            reevaluate(held,target);
            return;
        }

        if (crowd) {
            int sword = bestSword();
            if (sword >= 0) {
                borrow(storage, sword, held);
                return;
            }
        }

        // 不依赖仅在脱战时运行的装备升级扫描。
        if (!front && PlayerMobServant.isMeleeWeapon(held)
                && (cover || gap > LEASH_RANGE * LEASH_RANGE)
                && mob.getSensing().hasLineOfSight(target)) {
            int slot = findBestRangedSlot(storage, size,new PlayerMobRangedWeaponEvaluator(mob,target),null);
            if (slot >= 0) borrow(storage, slot, held);
            return;
        }

        if (!(held.getItem() instanceof BowItem || held.getItem() instanceof CrossbowItem) || !close) {
            return;
        }
        for (int i = 0; i < size; i++) {
            ItemStack melee = storage.getItem(i);
            if (!PlayerMobServant.isMeleeWeapon(melee)) {
                continue;
            }
            borrow(storage, i, held);
            return;
        }
    }

    private void selectBossWeapon(LivingEntity target,ItemStack held){
        SimpleContainer storage=mob.getServantStorage();
        if(stowedSlot>=0 && (borrowed!=held || storage.getItem(stowedSlot)!=stowed)){restore();return;}
        var evaluator=new PlayerMobStrikerWeapons(mob,target);
        var best=PlayerMobServant.isMeleeWeapon(held)||PlayerMobServant.isTridentLike(held)?evaluator.evaluate(held):null;
        int slot=-1;
        for(int i=0;i<mob.getActiveStorageSize();i++){
            ItemStack item=storage.getItem(i);
            if(!PlayerMobServant.isMeleeWeapon(item) && !PlayerMobServant.isTridentLike(item))continue;
            if(item.isDamageableItem() && item.getDamageValue()>=item.getMaxDamage())continue;
            var score=evaluator.evaluate(item);
            if(score.perTick()>0 && (best==null || score.compareTo(best)>0)){best=score;slot=i;}
        }
        if(slot<0){bossLoan=stowedSlot>=0;return;}
        if(mob.isUsingItem() && ranged(held)){mob.stopUsingItem();mob.setChargingCrossbow(false);}
        if(slot==stowedSlot){restore();return;}
        if(stowedSlot<0)borrow(storage,slot,held);
        else {
            borrowed=storage.getItem(slot);storage.setItem(slot,held);
            mob.setItemSlot(EquipmentSlot.MAINHAND,borrowed);mob.markEquipDropOnDeath(EquipmentSlot.MAINHAND);
        }
        bossLoan=true;
    }

    private boolean surrounded(LivingEntity target) {
        // 当前目标算一个，其余必须是附近有效敌人，不能把旁边的动物算进去。
        int count = 1;
        for (LivingEntity other : mob.level().getEntitiesOfClass(LivingEntity.class,
                target.getBoundingBox().inflate(3, 2, 3), mob::isValidCombatTargetForGoal)) {
            if (other != target && !other.isSpectator() && other.distanceToSqr(target) < 36
                    && (other instanceof Enemy || mob.isHostileTowardServant(other)
                    || other instanceof net.minecraft.world.entity.Mob attacker && attacker.getTarget() != null
                    && mob.isAlliedTo(attacker.getTarget())) && ++count >= 3) return true;
        }
        return false;
    }

    private int bestSword() {
        int best = -1;
        double score = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < mob.getActiveStorageSize(); i++) {
            ItemStack sword = mob.getServantStorage().getItem(i);
            if (!sword.is(ItemTags.SWORDS)) continue;
            double value = PlayerMobServantGoals.PlayerMobPickupGoal.weaponScore(sword);
            if (value > score) { best = i; score = value; }
        }
        return best;
    }

    private void borrow(SimpleContainer storage, int slot, ItemStack held) {
        if (mob.isUsingItem()) mob.stopUsingItem();
        stowed = held;
        borrowed = storage.getItem(slot);
        wasExternal = mob.wasExternalEquipment(EquipmentSlot.MAINHAND);
        stowedSlot = slot;
        storage.setItem(slot, held);
        mob.setItemSlot(EquipmentSlot.MAINHAND, borrowed);
        mob.markEquipDropOnDeath(EquipmentSlot.MAINHAND);
    }

    private static boolean ranged(ItemStack stack) {
        return stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem
                || PlayerMobServant.isTridentLike(stack);
    }

    private void reevaluate(ItemStack held,LivingEntity target){
        review=mob.tickCount+20;
        SimpleContainer storage=mob.getServantStorage();
        var evaluator=new PlayerMobRangedWeaponEvaluator(mob,target);
        int slot=findBestRangedSlot(storage,mob.getActiveStorageSize(),evaluator,evaluator.score(held));
        if(slot<0)return;
        if(stowedSlot<0)borrow(storage,slot,held);
        else if(slot==stowedSlot)restore();
        else if(held==borrowed && storage.getItem(stowedSlot)==stowed){
            borrowed=storage.getItem(slot);
            storage.setItem(slot,held);
            mob.setItemSlot(EquipmentSlot.MAINHAND,borrowed);
            mob.markEquipDropOnDeath(EquipmentSlot.MAINHAND);
        }
    }

    private int findBestRangedSlot(SimpleContainer storage, int size,PlayerMobRangedWeaponEvaluator evaluator,PlayerMobRangedWeaponEvaluator.Score bestScore) {
        int best = -1;
        for (int i = 0; i < size; i++) {
            ItemStack candidate = storage.getItem(i);
            int weaponClass = PlayerMobServantGoals.PlayerMobPickupGoal.weaponClassOf(candidate);
            if (weaponClass != 1 && weaponClass != 2 && weaponClass != 3) {
                continue;
            }
            var score = evaluator.score(candidate);
            if (bestScore==null || score.compareTo(bestScore)>0) {
                bestScore = score;
                best = i;
            }
        }
        return best;
    }

    private void restore() {
        waveLoan=false;bossLoan=false;reviewedBoss=null;
        SimpleContainer storage = mob.getServantStorage();
        ItemStack held = mob.getMainHandItem();
        // 主人取走或换掉了任一武器时，不用旧引用覆盖现有装备，也不凭空还原。
        int size = Math.min(mob.getActiveStorageSize(), storage.getContainerSize());
        boolean borrowedStillHeld = held == borrowed || (held.isEmpty() && borrowed.isEmpty());
        int slot = stowedSlot;
        if (slot < 0 || slot >= size || !sameStack(storage.getItem(slot), stowed)) {
            slot = -1;
            for (int i = 0; i < size; i++) {
                if (sameStack(storage.getItem(i), stowed)) {
                    slot = i;
                    break;
                }
            }
        }
        if (borrowedStillHeld && slot >= 0 && !stowed.isEmpty()) {
            if (mob.isUsingItem() && mob.getUseItem() == held) mob.stopUsingItem();
            ItemStack original = storage.getItem(slot);
            storage.setItem(slot, held);
            mob.setItemSlot(EquipmentSlot.MAINHAND, original);
            if (wasExternal) mob.markEquipDropOnDeath(EquipmentSlot.MAINHAND);
            else mob.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        }
        stowed = borrowed = ItemStack.EMPTY;
        stowedSlot = -1;
    }

    void save(CompoundTag tag) {
        SimpleContainer storage = mob.getServantStorage();
        if (stowedSlot >= 0 && stowedSlot < storage.getContainerSize()
                && mob.getMainHandItem() == borrowed
                && storage.getItem(stowedSlot) == stowed) {
            tag.putInt("PlayerMobWeaponSwitchSlot", stowedSlot);
            tag.putBoolean("PlayerMobWeaponSwitchExternal", wasExternal);
            tag.putBoolean("PlayerMobBossLoan",bossLoan);
            tag.putBoolean("PlayerMobWaveLoan",waveLoan);
        }
    }

    void load(CompoundTag tag) {
        waveLoan=false;bossLoan=false;reviewedBoss=null;
        stowedSlot = -1;
        stowed = borrowed = ItemStack.EMPTY;
        int slot = tag.getInt("PlayerMobWeaponSwitchSlot");
        SimpleContainer storage = mob.getServantStorage();
        if (!tag.contains("PlayerMobWeaponSwitchSlot") || slot < 0
                || slot >= Math.min(mob.getActiveStorageSize(), storage.getContainerSize())
                || !((tag.getBoolean("PlayerMobBossLoan") || tag.getBoolean("PlayerMobWaveLoan")) && (PlayerMobServant.isMeleeWeapon(mob.getMainHandItem()) || PlayerMobServant.isTridentLike(mob.getMainHandItem()))
                    && (PlayerMobServant.isMeleeWeapon(storage.getItem(slot)) || ranged(storage.getItem(slot)))
                    || mob.getMainHandItem().is(ItemTags.SWORDS) && storage.getItem(slot).is(ItemTags.AXES)
                    || PlayerMobServant.isMeleeWeapon(mob.getMainHandItem()) && ranged(storage.getItem(slot))
                    || ranged(mob.getMainHandItem()) && (ranged(storage.getItem(slot)) || PlayerMobServant.isMeleeWeapon(storage.getItem(slot))))) {
            return;
        }
        stowedSlot = slot;
        stowed = storage.getItem(slot);
        bossLoan=tag.getBoolean("PlayerMobBossLoan");
        waveLoan=tag.getBoolean("PlayerMobWaveLoan");
        borrowed = mob.getMainHandItem();
        wasExternal = tag.getBoolean("PlayerMobWeaponSwitchExternal");
    }

    private static boolean sameStack(ItemStack current, ItemStack expected) {
        return !current.isEmpty() && !expected.isEmpty()
                && current.getItem() == expected.getItem()
                && current.getCount() == expected.getCount()
                && Objects.equals(current.getTag(), expected.getTag());
    }
}
