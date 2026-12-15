package cn.blockforge.generated.goetysupreme.spell;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.CuriosFinder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat;
import cn.blockforge.generated.goetysupreme.config.SerponFocusConfig;
import cn.blockforge.generated.goetysupreme.entity.AbstractJerotesServant;
import cn.blockforge.generated.goetysupreme.renderer.GoetySummonFx;
import cn.blockforge.generated.goetysupreme.spell.SerponMachineSummonSpell;
import cn.blockforge.generated.goetysupreme.spell.SupremeSummonSpell;
import cn.blockforge.generated.goetysupreme.util.SerponMachineSummons;

/**
 * 蛇龙战车 / 蛇龙弩台聚晶对应的召唤法术。
 *
 * <p>与 {@link SerponSummonSpell} 同一套骨架（{@link SupremeSummonSpell} + {@code SpellType.NETHER}
 * + 聚晶附魔 potency / duration），差别只有两点：
 * <ul>
 *   <li>召唤对象是<b>机器</b>，走 {@link SerponMachineSummons}，和原版物品召唤共享同一个名额；</li>
 *   <li>名额上限固定 {@link SerponMachineSummons#SHARED_CAP}（每类 4 台）。</li>
 * </ul>
 *
 * <p>数值口径：用户没有单独给这两个聚晶的魂耗 / 吟唱 / 冷却 / 寿命，按指示沿用
 * {@code SerponFocusConfig.FLAME}（蛇龙烈焰法师聚晶）那一段——它正好也是
 * 4 台上限、一次性召唤型、且同样属于蛇龙（下界）系法术，行为最接近。
 */
public final class SerponMachineSummonSpell extends SupremeSummonSpell {

    private final SerponMachineSummons.Kind kind;

    public SerponMachineSummonSpell(SerponMachineSummons.Kind kind) {
        this.kind = kind;
    }

    public SerponMachineSummons.Kind kind() {
        return this.kind;
    }

    /** 见类注释：沿用蛇龙烈焰法师（FLAME）那一段配置。 */
    private SerponFocusConfig.Section section() {
        return SerponFocusConfig.FLAME;
    }

    @Override
    public int defaultSoulCost() {
        return section().soulCost.get();
    }

    @Override
    public int defaultCastDuration() {
        return section().castDuration.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return section().cooldown.get();
    }

    @Override
    public int SummonDownDuration() {
        return section().summonDownTicks.get();
    }

    @Override
    public SoundEvent CastingSound(LivingEntity caster) {
        // 与 SerponSummonSpell#CastingSound 一致：穿不洁套用使徒版吟唱音。
        if (CuriosFinder.hasUnholySet(caster)) {
            return ModSounds.APOSTLE_PREPARE_SUMMON.get();
        }
        return ModSounds.PREPARE_SUMMON.get();
    }

    @Override
    public SoundEvent loopSound(LivingEntity caster) {
        return null;
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.NETHER;
    }

    @Override
    public List<Enchantment> acceptedEnchantments() {
        List<Enchantment> enchantments = new ArrayList<>();
        enchantments.add(ModEnchantments.POTENCY.get());
        return enchantments;
    }

    /** 只认本种类的机器仆从（战车 / 弩台各自独立计数）。 */
    @Override
    public Predicate<LivingEntity> summonPredicate() {
        return entity -> this.kind.matches(entity.getType());
    }

    @Override
    public int summonLimit() {
        return SerponMachineSummons.SHARED_CAP;
    }

    @Override
    public void summon(ServerLevel level, LivingEntity caster, ItemStack wandStack, SpellStat stats) {
        if (!JerotesVillageCompat.isJerotesVillageLoaded() || this.kind.servantType() == null) {
            return;
        }
        SpellStat effectiveStats = stats == null ? defaultStats() : stats;
        int potencyLevel = Math.max(0, effectiveStats.getPotency())
                + Math.max(0, focusEnchantmentLevel(wandStack, ModEnchantments.POTENCY.get()));

        // 普通魔杖 1 台、下界魔杖 2 台；再用剩余名额夹一次。
        int base = isNetherStaff(wandStack) ? 2 : 1;
        int count = Math.min(base,
                SerponMachineSummons.remainingSlots(level, caster.getUUID(), this.kind));
        if (count <= 0) {
            // 名额已满：给提示，不静默失败（SummonSpell#conditionsMet 在施法前已经拦过一次，
            // 这里覆盖“检查之后名额被别处占掉”的竞态）。
            if (caster instanceof net.minecraft.world.entity.player.Player player) {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component
                                .translatable(SerponMachineSummons.LIMIT_MESSAGE_KEY),
                        true);
            }
            return;
        }

        int spawned = 0;
        for (int i = 0; i < count; i++) {
            BlockPos spawnPos = findSpawnPosition(level, caster, i, count);
            AbstractJerotesServant servant = SerponMachineSummons.prepare(level, this.kind,
                    spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                    caster.getYRot(), caster, ItemStack.EMPTY, true);
            if (servant == null) {
                continue;
            }
            // 聚晶召唤才吸地；原版物品路径保持「点哪放哪」。
            com.Polarice3.Goety.utils.MobUtil.moveDownToGround(servant);
            servant.setYBodyRot(caster.yBodyRot);
            servant.setYHeadRot(caster.getYRot());
            servant.setYRot(caster.getYRot());
            servant.setXRot(0.0F);
            servant.setHasLifespan(false);
            servant.setSummonPotency(potencyLevel);
            buffSummon(caster, servant, potencyLevel);
            SummonSap(caster, servant);
            setInitialTarget(servant, caster);

            if (level.addFreshEntity(servant)) {
                ++spawned;
                summonAdvancement(caster, servant);
                GoetySummonFx.play(level, servant);
                // 粒子 / 音效数值照 SerponSummonSpell#summon（:177-183）。
                level.sendParticles(ParticleTypes.FLAME, servant.getX(), servant.getY(1.1D),
                        servant.getZ(), 16, 0.4D, 0.6D, 0.4D, 0.02D);
                level.sendParticles(ParticleTypes.SOUL, servant.getX(), servant.getY(0.9D),
                        servant.getZ(), 10, 0.45D, 0.7D, 0.45D, 0.02D);
                level.playSound(null, servant.getX(), servant.getY(0.7D), servant.getZ(),
                        SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.6F,
                        0.9F + servant.getRandom().nextFloat() * 0.2F);
            } else {
                servant.discard();
            }
        }
        if (spawned > 0) {
            // 收尾音效照 SerponSummonSpell#summon（:189-192）。
            level.playSound(null, caster.getX(), caster.getY(), caster.getZ(),
                    SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 0.9F,
                    0.85F + caster.getRandom().nextFloat() * 0.2F);
            SummonDown(caster);
        }
    }

    private boolean isNetherStaff(ItemStack stack) {
        if (rightStaff(stack)) {
            return true;
        }
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        var id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id != null && "goety".equals(id.getNamespace()) && "nether_staff".equals(id.getPath());
    }

    private int focusEnchantmentLevel(ItemStack wandStack, Enchantment enchantment) {
        ItemStack focus = focusStack(wandStack);
        return focus.isEmpty() || enchantment == null ? 0 : focus.getEnchantmentLevel(enchantment);
    }

    private ItemStack focusStack(ItemStack wandStack) {
        if (wandStack == null || wandStack.isEmpty() || !(wandStack.getItem() instanceof IWand)) {
            return ItemStack.EMPTY;
        }
        ItemStack focus = IWand.getFocus(wandStack);
        return focus == null ? ItemStack.EMPTY : focus;
    }

    /** 照 SerponSummonSpell#setInitialTarget（:256-261）：主人正在打谁就先盯谁。 */
    private void setInitialTarget(AbstractJerotesServant servant, LivingEntity caster) {
        LivingEntity target = caster instanceof Mob mob ? mob.getTarget() : caster.getLastHurtMob();
        if (target != null && target.isAlive() && !servant.isAlliedTo(target)) {
            servant.setTarget(target);
        }
    }

    /** 照 SerponSummonSpell#findSpawnPosition（:263-268）。 */
    private BlockPos findSpawnPosition(ServerLevel level, LivingEntity caster, int index, int count) {
        BlockPos origin = caster.blockPosition();
        BlockPos candidate = BlockFinder.SummonRadius(origin, caster, level, 3 + index, 8);
        return candidate == null ? origin.offset(index + 1, 0, 2) : candidate;
    }
}
