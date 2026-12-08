package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.common.magic.SpellStat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class WandUtil {
    private WandUtil() {
    }

    public static ItemStack findWand(LivingEntity entity) {
        return ItemStack.EMPTY;
    }

    public static ItemStack findFocus(LivingEntity entity) {
        return ItemStack.EMPTY;
    }

    public static int getLevels(Enchantment enchantment, LivingEntity entity) {
        return 0;
    }

    public static SpellStat getStats(LivingEntity entity, com.Polarice3.Goety.api.magic.ISpell spell) {
        return spell == null ? new SpellStat(0, 0, 16, 0.0D, 0, 0.0F) : spell.defaultStats();
    }

    public static float damageMultiply() {
        return 1.0F;
    }

    public static boolean enchantedFocus(LivingEntity entity) {
        return false;
    }

    public static int getPotencyLevel(LivingEntity entity) {
        return 0;
    }

    public static void chainLightning(LivingEntity target, @Nullable LivingEntity attacker,
            double range, float damage, boolean small) {
    }

    public static void summonTridentStorm(LivingEntity caster, Vec3 targetPos, double xshift,
            double zshift, int warmUp, int potency) {
    }
}
