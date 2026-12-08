package com.Polarice3.Goety.common.magic;

import com.Polarice3.Goety.api.magic.ISpell;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public abstract class SummonSpell implements ISpell {
    public abstract int SummonDownDuration();

    @Override
    public SpellStat defaultStats() {
        return new SpellStat(0, 1, 16, 0.0D, 0, 0.0F);
    }

    public Predicate<LivingEntity> summonPredicate() {
        return entity -> entity instanceof com.Polarice3.Goety.api.entities.IOwned;
    }

    public int summonLimit() { return 64; }

    @Override
    public boolean conditionsMet(ServerLevel level, LivingEntity caster) { return true; }

    public void commonResult(ServerLevel level, LivingEntity caster) { }
    public void commonResultHit(ServerLevel level, LivingEntity caster) { }

    public void summonAdvancement(LivingEntity caster, LivingEntity summoned) {
        if (caster instanceof net.minecraft.server.level.ServerPlayer player) {
            net.minecraft.advancements.CriteriaTriggers.SUMMONED_ENTITY.trigger(player, summoned);
        }
    }
    public void buffSummon(LivingEntity caster, LivingEntity summoned, int level) { }
    public void SummonDown(LivingEntity caster) { }
    public void teleportServants(LivingEntity caster, Entity entity) { }
    public void SummonSap(LivingEntity caster, LivingEntity summoned) { }
    public void setTarget(LivingEntity caster, net.minecraft.world.entity.Mob summoned) { }
    public void uponSummon(ServerLevel level, LivingEntity caster, ItemStack staff, LivingEntity summoned) { }
    public void playSound(ServerLevel level, Entity entity, net.minecraft.sounds.SoundEvent sound) { }
    public void playSound(ServerLevel level, Entity entity, net.minecraft.sounds.SoundEvent sound,
            float volume, float pitch) { }
    public void playSound(ServerLevel level, LivingEntity caster, float volume, float pitch) { }
}
