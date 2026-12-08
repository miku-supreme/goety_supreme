package cn.blockforge.generated.goetysupreme.spell;

import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;
import cn.blockforge.generated.goetysupreme.config.DroughtMissileFocusConfig;
import cn.blockforge.generated.goetysupreme.entity.DroughtFireballServantEntity;
import cn.blockforge.generated.goetysupreme.spell.DroughtMissileFocusSpell;
import cn.blockforge.generated.goetysupreme.compat.JerotesFocusBurst;

public final class DroughtMissileFocusSpell extends Spell {

    @Override
    public int defaultSoulCost() {
        return DroughtMissileFocusConfig.SOUL_COST.get();
    }

    @Override
    public int defaultCastDuration() {
        return DroughtMissileFocusConfig.CAST_DURATION.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return DroughtMissileFocusConfig.COOLDOWN.get();
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.NETHER;
    }

    @Override
    public List<Enchantment> acceptedEnchantments() {
        List<Enchantment> enchantments = new ArrayList<>();
        enchantments.add(ModEnchantments.POTENCY.get());
        enchantments.add(ModEnchantments.BURNING.get());
        enchantments.add(ModEnchantments.VELOCITY.get());
        return enchantments;
    }

    @Override
    public void SpellResult(ServerLevel level, LivingEntity caster, ItemStack wandStack, SpellStat stats) {
        boolean staffBoost = staffBoost(wandStack);
        int potency = potency(wandStack, stats);
        int spellLevel = Math.max(1, 1 + potency + (staffBoost ? 1 : 0));
        JerotesFocusBurst.showCastDisplay(level, caster, "drought_fireball_display", ParticleTypes.FLAME,
                spellLevel);
        int burnSeconds = burnSeconds(wandStack, stats);
        int velocity = focusEnchantmentLevel(wandStack, ModEnchantments.VELOCITY.get());
        fire(level, caster, burnSeconds, staffBoost, velocity, potency);
        int shots = Math.max(1, spellLevel * 3 - 1);
        if (shots > 1) {
            int interval = Math.max(1, DroughtMissileFocusConfig.BURST_INTERVAL_TICKS.get());
            JerotesFocusBurst.scheduleExtraShots(shots, interval, caster,
                    () -> fire(level, caster, burnSeconds, staffBoost, velocity, potency));
        }
    }

    /**
     * 强效（POTENCY）等级 = 附魔统计 + 聚晶自身附魔。
     *
     * <p>照 J 村聚晶的口径，强效加的是<b>法术等级</b>；而法术等级落到伤害上是「每级多掷一个 d4」
     * （{@code GemstoneMalignasaurBombEntity#rollDice} 就是这么写的），不是固定 +1。
     * 焦燃飞弹的弹体原本只有 {@code 2 + d8}，这个骰子由 {@code DroughtFireballServantEntity#setPotencyDice} 接。
     */
    private int potency(ItemStack wandStack, SpellStat stats) {
        int potency = stats == null ? 0 : Math.max(0, stats.getPotency());
        potency += focusEnchantmentLevel(wandStack, ModEnchantments.POTENCY.get());
        return Math.max(0, potency);
    }

    private boolean staffBoost(ItemStack wandStack) {
        return wandStack != null && !wandStack.isEmpty() && rightStaff(wandStack);
    }

    private int burnSeconds(ItemStack wandStack, SpellStat stats) {
        int base = Math.max(0, DroughtMissileFocusConfig.BURN_SECONDS.get());
        int burning = stats == null ? 0 : Math.max(0, stats.getBurning());
        burning += focusEnchantmentLevel(wandStack, ModEnchantments.BURNING.get());
        return base + burning * 3;
    }

    private void fire(ServerLevel level, LivingEntity caster, int burnSeconds, boolean staffBoost, int velocity,
            int potency) {
        JerotesFocusBurst.castSound(caster, "magic_drought_fireball", SoundEvents.BLAZE_SHOOT);
        Vec3 look = caster.getLookAngle();
        double spread = DroughtMissileFocusConfig.INACCURACY.get() * 0.01D;
        Vec3 jitter = new Vec3(
                (caster.getRandom().nextDouble() - 0.5D) * spread,
                (caster.getRandom().nextDouble() - 0.5D) * spread,
                (caster.getRandom().nextDouble() - 0.5D) * spread);
        double speed = DroughtMissileFocusConfig.PROJECTILE_SPEED.get();
        // 高速附魔按百分比加成：每级 +10%（乘算），不是固定值
        speed *= 1.0D + Math.max(0, velocity) * DroughtMissileFocusConfig.VELOCITY_BONUS_PER_LEVEL.get();
        if (staffBoost) {
            speed *= DroughtMissileFocusConfig.STAFF_SPEED_MULTIPLIER.get();
        }
        DroughtFireballServantEntity fireball = new DroughtFireballServantEntity(
                level, caster, look.add(jitter).normalize().scale(speed), burnSeconds);
        // 强效 → 多掷 d4（法术等级落到伤害上的写法）；法杖 → 配置的固定加成 + 1 级
        fireball.setPotencyDice(Math.max(0, potency));
        fireball.setDamageBonus((staffBoost ? DroughtMissileFocusConfig.STAFF_DAMAGE_BONUS.get() : 0)
                + (staffBoost ? 1 : 0));
        level.addFreshEntity(fireball);
    }

    private int focusEnchantmentLevel(ItemStack wandStack, Enchantment enchantment) {
        ItemStack focus = com.Polarice3.Goety.api.items.magic.IWand.getFocus(wandStack);
        if (focus == null || focus.isEmpty() || enchantment == null) {
            return 0;
        }
        return focus.getEnchantmentLevel(enchantment);
    }
}
