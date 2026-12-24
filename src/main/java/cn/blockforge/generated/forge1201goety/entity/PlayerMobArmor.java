package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.api.items.IPersist;
import com.Polarice3.Goety.api.items.ISoulRepair;
import com.Polarice3.Goety.common.items.armor.ModArmorMaterials;
import java.util.ArrayList;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/** 只计算换装后的防护，不实际穿脱装备或发出伤害事件。 */
public final class PlayerMobArmor {
    private PlayerMobArmor() {}

    static boolean better(PlayerMobServant mob, EquipmentSlot slot, ItemStack next, ItemStack current) {
        if (!(next.getItem() instanceof ArmorItem) || broken(next)) return false;
        if (current.isEmpty() || broken(current)) return true;
        // 按原版 Inventory.hurtArmor 的损耗估算能否承受一次基准打击。
        int wear = Math.max(1, (int)(mob.getMaxHealth() / 4F));
        boolean nextLast = durability(next) <= wear;
        boolean currentLast = durability(current) <= wear;
        if (nextLast != currentLast) return !nextLast;
        var sources = mob.damageSources();
        DamageSource[] tests = {sources.mobAttack(mob), sources.mobProjectile(mob, mob), sources.inFire(),
                sources.explosion(null, null), sources.magic(), sources.fall()};
        var a = evaluate(mob, slot, next, tests);
        var b = evaluate(mob, slot, current, tests);
        int result = Double.compare(a.loss, b.loss);
        if (result != 0) return result < 0;
        result = Double.compare(a.knockback, b.knockback);
        if (result != 0) return result > 0;
        if (repairable(next) != repairable(current)) return repairable(next);
        return durability(next) > durability(current);
    }

    private static boolean broken(ItemStack stack) {
        return stack.getItem() instanceof IPersist persist && persist.isBroken(stack)
                || stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage();
    }

    private static boolean repairable(ItemStack stack) {
        return stack.getEnchantmentLevel(Enchantments.MENDING) > 0 || stack.getItem() instanceof ISoulRepair;
    }

    private static double durability(ItemStack stack) {
        if (!stack.isDamageableItem()) return Double.POSITIVE_INFINITY;
        // 原版盔甲耐久附魔：60% 的损耗不受耐久附魔保护。
        return (stack.getMaxDamage() - stack.getDamageValue()) / (0.6 + 0.4 / (1 + stack.getEnchantmentLevel(Enchantments.UNBREAKING)));
    }

    private record Defense(double loss, double knockback) {}

    public static double estimate(PlayerMobServant mob, DamageSource source, float raw) {
        int dark = 0;
        for (ItemStack stack : mob.getArmorSlots()) {
            if (!broken(stack) && stack.getItem() instanceof ArmorItem item
                    && (item.getMaterial() == ModArmorMaterials.BLACK_IRON || item.getMaterial() == ModArmorMaterials.DARK))
                dark += item.getDefense();
        }
        return remaining(raw, source, mob.getArmorSlots(), mob.getArmorValue(), mob.getAttributeValue(Attributes.ARMOR_TOUGHNESS), dark);
    }

    private static double remaining(float damage, DamageSource source, Iterable<ItemStack> gear, double armor, double tough, int dark) {
        if (!source.is(DamageTypeTags.BYPASSES_ARMOR))
            damage = CombatRules.getDamageAfterAbsorb(damage, (float)armor, (float)tough);
        if (!source.is(DamageTypeTags.BYPASSES_ENCHANTMENTS))
            damage = CombatRules.getDamageAfterMagicAbsorb(damage, EnchantmentHelper.getDamageProtection(gear, source));
        float resist = source.is(DamageTypeTags.WITCH_RESISTANT_TO) ? dark / 25F
                : source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION) ? dark / 10F : 0;
        return damage * Math.max(0, 1 - resist);
    }

    private static Defense evaluate(PlayerMobServant mob, EquipmentSlot changed, ItemStack candidate, DamageSource[] tests) {
        var gear = new ArrayList<ItemStack>();
        double armor = mob.getAttributeBaseValue(Attributes.ARMOR);
        double tough = mob.getAttributeBaseValue(Attributes.ARMOR_TOUGHNESS);
        double knockback = mob.getAttributeBaseValue(Attributes.KNOCKBACK_RESISTANCE);
        int dark = 0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.ARMOR) continue;
            ItemStack stack = slot == changed ? candidate : mob.getItemBySlot(slot);
            if (stack.isEmpty() || broken(stack)) continue;
            gear.add(stack);
            var mods = stack.getAttributeModifiers(slot);
            for (var entry : mods.entries()) {
                if (entry.getValue().getOperation() != AttributeModifier.Operation.ADDITION) continue;
                double value = entry.getValue().getAmount();
                if (entry.getKey() == Attributes.ARMOR) armor += value;
                if (entry.getKey() == Attributes.ARMOR_TOUGHNESS) tough += value;
                if (entry.getKey() == Attributes.KNOCKBACK_RESISTANCE) knockback += value;
            }
            if (stack.getItem() instanceof ArmorItem item && (item.getMaterial() == ModArmorMaterials.BLACK_IRON
                    || item.getMaterial() == ModArmorMaterials.DARK)) dark += item.getDefense();
        }
        // 用仆从自身最大生命作同一基准，比较六类伤害的实际剩余量，避免重复计算已封顶的抗性。
        double loss = 0;
        for (DamageSource source : tests) {
            loss += remaining(mob.getMaxHealth(), source, gear, armor, tough, dark);
        }
        return new Defense(loss, knockback);
    }
}
