package cn.blockforge.generated.goetysupreme.util;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.api.magic.SpellType;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting.FocusEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;

/**
 * 玩家生物仆从的「多魔杖军械库」。
 *
 * <p>身上有多把魔杖时，把每把魔杖与它自己的可用聚晶组成候选 (魔杖, 聚晶)，
 * 再按「增幅优先」挑：优先用「魔杖的法术类型包含该聚晶的法术类型」的组合。
 * 功能性聚晶（治疗/弱化/冷却/位移/召唤/铁皮/壁垒等）不参与这套优先级，
 * 否则会因为大多没有专门增幅的魔杖而被弃用。</p>
 *
 * <p>绑定了聚晶包的魔杖只贡献自己绑定的那些聚晶（由
 * {@link PlayerMobWandCasting#catalog(PlayerMobServant, ItemStack)} 负责），
 * 但魔杖之间照样可以切换。</p>
 */
public final class PlayerMobWandArsenal {

    /** 一组候选：某把魔杖 + 它可用的某个聚晶 + 该魔杖是否增幅该聚晶。 */
    public record Candidate(ItemStack wand, FocusEntry entry, boolean amplified) {
    }

    private PlayerMobWandArsenal() {
    }

    /** 身上所有可用魔杖：主手、副手、储物栏顶层（按物品去重）。 */
    public static List<ItemStack> wands(PlayerMobServant mob) {
        List<ItemStack> result = new ArrayList<>();
        addWand(result, mob.getMainHandItem());
        addWand(result, mob.getOffhandItem());
        var storage = mob.getServantStorage();
        for (int i = 0; i < storage.getContainerSize(); i++) {
            addWand(result, storage.getItem(i));
        }
        return result;
    }

    private static void addWand(List<ItemStack> result, ItemStack stack) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof IWand)) {
            return;
        }
        for (ItemStack existing : result) {
            if (ItemStack.isSameItemSameTags(existing, stack)) {
                return;
            }
        }
        result.add(stack);
    }

    /** 这把魔杖是否「增幅」该法术：魔杖的法术类型列表包含聚晶的法术类型。 */
    public static boolean isAmplified(ItemStack wand, ISpell spell) {
        if (wand == null || wand.isEmpty() || spell == null || !(wand.getItem() instanceof IWand iwand)) {
            return false;
        }
        SpellType type = spell.getSpellType();
        return type != null && type != SpellType.NONE && iwand.getSpellTypes().contains(type);
    }

    /** 身上是否有任意一把魔杖能增幅这个法术。 */
    public static boolean hasAnyAmplifier(PlayerMobServant mob, ISpell spell) {
        for (ItemStack wand : wands(mob)) {
            if (isAmplified(wand, spell)) {
                return true;
            }
        }
        return false;
    }

    /** 功能性聚晶：不参与「增幅优先」，照旧正常用。 */
    public static boolean isFunctionalFocus(FocusEntry entry) {
        return entry.isHeal() || entry.isChill() || entry.isWeakening() || entry.isCharge()
                || entry.isDisplacement() || entry.isUtility() || entry.isSelfBuff()
                || entry.isSummon() || entry.isNecroShield();
    }

    /**
     * 收集所有候选并做「增幅优先」过滤：
     * <ul>
     *   <li>功能性聚晶：全部保留；</li>
     *   <li>有增幅的候选：保留；</li>
     *   <li>天生没有任何魔杖能增幅的聚晶：保留（正常用）；</li>
     *   <li>有增幅潜力、但当前魔杖不增幅的候选：剔除。</li>
     * </ul>
     * 过滤后若一个不剩（可用的只剩无增幅的），退回全部候选。
     */
    public static List<Candidate> candidates(PlayerMobServant mob, Predicate<FocusEntry> filter) {
        List<Candidate> all = new ArrayList<>();
        for (ItemStack wand : wands(mob)) {
            for (FocusEntry entry : PlayerMobWandCasting.catalog(mob, wand)) {
                if (filter.test(entry)) {
                    all.add(new Candidate(wand, entry, isAmplified(wand, entry.spell())));
                }
            }
        }
        if (all.isEmpty()) {
            return all;
        }
        List<Candidate> preferred = new ArrayList<>();
        for (Candidate candidate : all) {
            FocusEntry entry = candidate.entry();
            if (isFunctionalFocus(entry) || candidate.amplified()
                    || !hasAnyAmplifier(mob, entry.spell())) {
                preferred.add(candidate);
            }
        }
        return preferred.isEmpty() ? all : preferred;
    }

    /** 身上是否有任意一把魔杖能放出至少一个聚晶。 */
    public static boolean hasAnyFocus(PlayerMobServant mob) {
        for (ItemStack wand : wands(mob)) {
            if (!PlayerMobWandCasting.catalog(mob, wand).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** 同一个聚晶在多把魔杖里时，优先返回「增幅它的那把」，否则返回第一把含它的。 */
    public static ItemStack wandFor(PlayerMobServant mob, FocusEntry entry) {
        if (entry == null) {
            return ItemStack.EMPTY;
        }
        String id = entry.itemId();
        ItemStack fallback = ItemStack.EMPTY;
        for (ItemStack wand : wands(mob)) {
            if (!contains(mob, wand, id)) {
                continue;
            }
            if (fallback.isEmpty()) {
                fallback = wand;
            }
            if (isAmplified(wand, entry.spell())) {
                return wand;
            }
        }
        return fallback;
    }

    private static boolean contains(PlayerMobServant mob, ItemStack wand, String itemId) {
        for (FocusEntry candidate : PlayerMobWandCasting.catalog(mob, wand)) {
            if (candidate.itemId().equals(itemId)) {
                return true;
            }
        }
        return false;
    }

    /** 把指定魔杖换到手上：已在手就不动；否则优先副手，副手是盾时换主手。 */
    public static boolean equipWand(PlayerMobServant mob, ItemStack want) {
        if (want == null || want.isEmpty()) {
            return false;
        }
        if (ItemStack.isSameItemSameTags(mob.getMainHandItem(), want)
                || ItemStack.isSameItemSameTags(mob.getOffhandItem(), want)) {
            return true;
        }
        EquipmentSlot target = mob.getOffhandItem().getItem() instanceof ShieldItem
                ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        return equipWandTo(mob, want, target);
    }

    /** 手上没有魔杖、但储物栏里有时，先把一把换到手上（否则施法链路进不去）。 */
    public static boolean ensureWandInHand(PlayerMobServant mob) {
        if (mob.getMainHandItem().getItem() instanceof IWand
                || mob.getOffhandItem().getItem() instanceof IWand) {
            return true;
        }
        for (ItemStack wand : wands(mob)) {
            // 先试副手（保住主手武器），副手换不了再试主手
            if (equipWandTo(mob, wand, EquipmentSlot.OFFHAND)
                    || equipWandTo(mob, wand, EquipmentSlot.MAINHAND)) {
                return true;
            }
        }
        return false;
    }

    /** 把储物栏里的某把魔杖与指定手位交换。 */
    private static boolean equipWandTo(PlayerMobServant mob, ItemStack want, EquipmentSlot target) {
        var storage = mob.getServantStorage();
        int slot = -1;
        for (int i = 0; i < storage.getContainerSize(); i++) {
            ItemStack stack = storage.getItem(i);
            if (stack != null && !stack.isEmpty() && ItemStack.isSameItemSameTags(stack, want)) {
                slot = i;
                break;
            }
        }
        if (slot < 0) {
            return false;
        }
        ItemStack old = mob.getItemBySlot(target);
        storage.setItem(slot, old);
        mob.setItemSlot(target, want.copy());
        return true;
    }
}
