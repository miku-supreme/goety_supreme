package cn.blockforge.generated.goetysupreme.entity;

import java.util.EnumSet;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobMeleeAttackGoal;

/**
 * 玩家生物仆从的贴脸反击：不持魔杖、且主手不是近战武器（例如拿弓）时，
 * 敌人靠近到 6 格内就从背包摸出近战武器顶上，拉开到 8 格再换回远程武器。
 */
public final class PlayerMobCloseQuartersGoal extends PlayerMobMeleeAttackGoal {

    private static final double ENGAGE_RANGE = 6.0D;

    private static final double LEASH_RANGE = 8.0D;

    private final PlayerMobServant servant;

    private ItemStack stowedRanged = ItemStack.EMPTY;

    private int stowedSlot = -1;

    private boolean swapped;
    private boolean wasExternal;
    private ItemStack borrowed=ItemStack.EMPTY;

    public PlayerMobCloseQuartersGoal(PlayerMobServant servant, double speed) {
        super(servant, speed, true);
        this.servant = servant;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.needsMeleeFallback()) {
            return false;
        }
        LivingEntity target = this.servant.getTarget();
        if (target == null || !target.isAlive()
                || !this.servant.isValidCombatTargetForGoal(target)) {
            return false;
        }
        if (this.servant.distanceToSqr(target) > ENGAGE_RANGE * ENGAGE_RANGE) {
            return false;
        }
        if (!this.servant.getSensing().hasLineOfSight(target)) {
            return false;
        }
        return this.findMeleeSlot() >= 0 && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.servant.getTarget();
        if (target == null || !target.isAlive()
                || !this.servant.isValidCombatTargetForGoal(target)) {
            return false;
        }
        if (this.servant.distanceToSqr(target) > LEASH_RANGE * LEASH_RANGE) {
            return false;
        }
        return PlayerMobServant.isMeleeWeapon(this.servant.getMainHandItem()) && super.canContinueToUse();
    }

    /**
     * 手持魔杖的施法型仆从保持原样；主手已经是近战武器时交给常规近战 goal。
     */
    private boolean needsMeleeFallback() {
        if (this.servant.isPureWandCasterSetup()) {
            return false;
        }
        return !PlayerMobServant.isMeleeWeapon(this.servant.getMainHandItem());
    }

    @Override
    public void start() {
        this.equipMeleeWeapon();
        super.start();
    }

    @Override
    public void stop() {
        super.stop();
        this.restoreRangedWeapon();
    }

    private int findMeleeSlot() {
        SimpleContainer storage = this.servant.getServantStorage();
        for (int i = 0; i < storage.getContainerSize(); i++) {
            if (PlayerMobServant.isMeleeWeapon(storage.getItem(i))) {
                return i;
            }
        }
        return -1;
    }

    private void equipMeleeWeapon() {
        if (this.swapped) {
            return;
        }
        int slot = this.findMeleeSlot();
        if (slot < 0) {
            return;
        }
        SimpleContainer storage = this.servant.getServantStorage();
        ItemStack melee = storage.getItem(slot);
        if (melee.isEmpty()) {
            return;
        }
        this.stowedRanged = this.servant.getMainHandItem();
        this.borrowed=melee;
        this.wasExternal=servant.wasExternalEquipment(EquipmentSlot.MAINHAND);
        this.stowedSlot = slot;
        // 把原来的远程武器先寄存进那个格子，再把这把近战武器拿到手上。
        storage.setItem(slot, this.stowedRanged);
        this.servant.setItemSlot(EquipmentSlot.MAINHAND, melee);
        servant.markExternalEquipment(EquipmentSlot.MAINHAND);
        this.swapped = true;
    }

    private void restoreRangedWeapon() {
        if (!this.swapped) {
            return;
        }
        this.swapped = false;
        SimpleContainer storage = this.servant.getServantStorage();
        ItemStack held = this.servant.getMainHandItem();
        if(held!=borrowed && !held.isEmpty()) {
            borrowed=stowedRanged=ItemStack.EMPTY;
            stowedSlot=-1;
            return;
        }
        borrowed=ItemStack.EMPTY;
        if (this.stowedRanged.isEmpty()) {
            // 原本空手：把近战武器收进背包，主手恢复空。
            int free = this.firstFreeSlot(storage);
            if (free >= 0 && !held.isEmpty()) {
                storage.setItem(free, held.copy());
                this.servant.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            }
        } else {
            int slot = this.stowedSlot;
            if (slot < 0 || slot >= storage.getContainerSize()
                    || storage.getItem(slot)!=this.stowedRanged) {
                slot = this.findSlotWith(storage, this.stowedRanged);
            }
            if (slot >= 0) {
                storage.setItem(slot,held);
                this.servant.setItemSlot(EquipmentSlot.MAINHAND, this.stowedRanged);
                if(wasExternal)servant.markExternalEquipment(EquipmentSlot.MAINHAND);
            }
        }
        this.stowedRanged = ItemStack.EMPTY;
        this.stowedSlot = -1;
    }

    private int findSlotWith(SimpleContainer storage, ItemStack wanted) {
        for (int i = 0; i < storage.getContainerSize(); i++) {
            if (storage.getItem(i)==wanted && !wanted.isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    private int firstFreeSlot(SimpleContainer storage) {
        for (int i = 0; i < storage.getContainerSize(); i++) {
            if (storage.getItem(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }
}
