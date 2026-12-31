package cn.blockforge.generated.goetysupreme.spell;

import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.init.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import cn.blockforge.generated.goetysupreme.config.WhirlpoolFocusConfig;
import cn.blockforge.generated.goetysupreme.compat.JerotesFocusBurst;
import cn.blockforge.generated.goetysupreme.util.MalignasaurFocusAim;
import cn.blockforge.generated.goetysupreme.util.MalignasaurSpells;
import cn.blockforge.generated.goetysupreme.spell.WhirlpoolFocusSpell;

public final class WhirlpoolFocusSpell extends Spell {

    @Override
    public int defaultSoulCost() {
        return WhirlpoolFocusConfig.SOUL_COST.get();
    }

    @Override
    public int defaultCastDuration() {
        return WhirlpoolFocusConfig.CAST_DURATION.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return WhirlpoolFocusConfig.COOLDOWN.get();
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.ABYSS;
    }

    @Override
    public SoundEvent CastingSound() {
        return ModSounds.ABYSS_PREPARE_SPELL.get();
    }

    @Override
    public List<Enchantment> acceptedEnchantments() {
        List<Enchantment> enchantments = new ArrayList<>();
        enchantments.add(ModEnchantments.POTENCY.get());
        enchantments.add(ModEnchantments.RADIUS.get());
        enchantments.add(ModEnchantments.RANGE.get());
        return enchantments;
    }

    @Override
    public void SpellResult(ServerLevel level, LivingEntity caster, ItemStack wandStack, SpellStat stats) {
        boolean key = RelicStaff.key(wandStack);
        int spellLevel = MalignasaurFocusAim.spellLevel(this, stats, wandStack,
                WhirlpoolFocusConfig.BASE_LEVEL.get(), WhirlpoolFocusConfig.STAFF_LEVEL_BONUS.get()) + (key ? 1 : 0);
        // 范围每级 +1 格距离，半径每级 +0.5 格（用户口径 2026-11-14）
        int rangeLevel = stats == null ? 0 : Math.max(0, stats.getRange());
        rangeLevel += MalignasaurFocusAim.enchantmentLevel(wandStack, ModEnchantments.RANGE.get());
        int radiusLevel = stats == null ? 0 : Math.max(0, (int) stats.getRadius());
        radiusLevel += MalignasaurFocusAim.enchantmentLevel(wandStack, ModEnchantments.RADIUS.get());
        JerotesFocusBurst.showCastDisplay(level, caster, "whirlpool_display",
                ParticleTypes.BUBBLE, spellLevel);
        LivingEntity target = caster;
        MalignasaurSpells.whirlpool(level, caster, target, spellLevel,
                Math.max(0, rangeLevel), 0.5F * Math.max(0, radiusLevel), key);
    }
}
