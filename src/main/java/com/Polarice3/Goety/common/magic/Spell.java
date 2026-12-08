package com.Polarice3.Goety.common.magic;

import com.Polarice3.Goety.api.magic.ISpell;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public abstract class Spell implements ISpell {
    public void mobSpellResult(LivingEntity caster, ItemStack wandStack) {
    }

    public void mobSpellResult(LivingEntity caster, ItemStack wandStack, SpellStat stats) {
    }

    public void serverCheckSpellResult(Level level, LivingEntity caster, ItemStack wandStack, SpellStat stats) {
    }

    public boolean GeoPower(LivingEntity caster) {
        return false;
    }

    public boolean isShifting(LivingEntity caster) {
        return caster.isShiftKeyDown();
    }

    public boolean rightStaff(ItemStack stack) {
        return false;
    }

    public boolean conditionsMet(Level level, LivingEntity caster) {
        return true;
    }

    public LivingEntity getTarget(LivingEntity caster) {
        return null;
    }

    public LivingEntity getTarget(LivingEntity caster, int range) {
        return null;
    }

    public net.minecraft.sounds.SoundSource getSoundSource() {
        return net.minecraft.sounds.SoundSource.HOSTILE;
    }

    public float projPitch(net.minecraft.util.RandomSource random) {
        return 1.0F;
    }

    public void playSound(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity entity,
            net.minecraft.sounds.SoundEvent sound) {
    }

    public void playSound(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity entity,
            net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
    }

    public void playSound(net.minecraft.server.level.ServerLevel level, LivingEntity entity,
            float volume, float pitch) {
    }
}
