package com.Polarice3.Goety.api.magic;

import com.Polarice3.Goety.common.magic.SpellStat;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public interface ISpell {
    int defaultSoulCost();
    int defaultCastDuration();
    int defaultSpellCooldown();
    SpellType getSpellType();
    List<Enchantment> acceptedEnchantments();

    default SpellStat defaultStats() {
        return new SpellStat(0, 0, 16, 0.0D, 0, 0.0F);
    }

    default int soulCost(LivingEntity caster, ItemStack wandStack) { return defaultSoulCost(); }
    default int castDuration(LivingEntity caster, ItemStack wandStack) { return defaultCastDuration(); }
    default int spellCooldown() { return defaultSpellCooldown(); }
    default int spellCooldown(LivingEntity caster) { return defaultSpellCooldown(); }
    default boolean hasCustomCooldown(LivingEntity caster, ItemStack wandStack, ItemStack focusStack, int cooldown) { return false; }
    default boolean conditionsMet(ServerLevel level, LivingEntity caster) { return true; }
    default boolean conditionsMet(ServerLevel level, LivingEntity caster, SpellStat stats) { return true; }
    default boolean isShifting(LivingEntity caster) { return caster.isShiftKeyDown(); }
    default void SpellResult(ServerLevel level, LivingEntity caster, ItemStack wandStack, SpellStat stats) { }
    default SoundEvent CastingSound() { return null; }
    default SoundEvent CastingSound(LivingEntity caster) { return CastingSound(); }
    default float castingVolume() { return 0.5F; }
    default float castingPitch() { return 1.0F; }

    default SoundEvent loopSound(LivingEntity caster) { return null; }
    default void startSpell(ServerLevel level, LivingEntity caster, ItemStack wandStack, SpellStat stats) { }
    default void useSpell(ServerLevel level, LivingEntity caster, ItemStack wandStack, int castTime, SpellStat stats) { }
    default void stopSpell(ServerLevel level, LivingEntity caster, ItemStack wandStack, ItemStack focusStack, int castTime, SpellStat stats) { }
    default void useParticle(net.minecraft.world.level.Level level, LivingEntity caster, ItemStack wandStack) { }
    default boolean rightStaff(ItemStack stack) { return false; }
    default boolean typeStaff(ItemStack stack, SpellType type) { return false; }
}
