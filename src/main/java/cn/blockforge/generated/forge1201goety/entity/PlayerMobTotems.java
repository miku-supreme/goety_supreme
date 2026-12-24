package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.api.items.magic.ITotem;
import com.Polarice3.Goety.common.events.SoulEnergyEvents;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.ModDamageSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraftforge.common.ForgeHooks;

/** 标签只授权临时手持。真实效果、代价和可用条件由模组原生逻辑或适配器负责。 */
public final class PlayerMobTotems {
    public interface Adapter {
        boolean ready(PlayerMobServant mob, ItemStack item, DamageSource damage);
        boolean protect(PlayerMobServant mob, ItemStack item, InteractionHand hand, DamageSource damage);
    }
    private static final Map<Item, Adapter> ADAPTERS = new ConcurrentHashMap<>();
    public static void register(Item item, Adapter adapter) { ADAPTERS.put(item, adapter); }

    private static TagKey<Item> tag(String id) { return TagKey.create(Registries.ITEM, ResourceLocation.parse(id)); }
    private static final TagKey<Item> EXTRA = tag("goety_supreme:servant_totems");
    private static final TagKey<Item> COMMON = tag("c:totems_of_undying");
    private static final TagKey<Item> FORGE = tag("forge:totems_of_undying");
    private static final Adapter SOUL = new Adapter() {
        public boolean ready(PlayerMobServant mob, ItemStack item, DamageSource damage) {
            return MainConfig.TotemUndying.get() && item.hasTag() && ITotem.currentSouls(item) == ITotem.MAX_SOULS;
        }
        public boolean protect(PlayerMobServant mob, ItemStack item, InteractionHand hand, DamageSource damage) {
            return SoulEnergyEvents.revive(item, mob);
        }
    };
    private static Adapter adapter(ItemStack stack) {
        return ADAPTERS.getOrDefault(stack.getItem(), stack.getItem() instanceof ITotem ? SOUL : null);
    }
    public static boolean recognizes(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.TOTEM_OF_UNDYING) || adapter(stack) != null
                || stack.is(EXTRA) || stack.is(COMMON) || stack.is(FORGE));
    }

    private final PlayerMobServant mob;
    private int slot = -1, depth;
    private ItemStack parked = ItemStack.EMPTY, chosen = ItemStack.EMPTY;
    private boolean external;
    private InteractionHand hand;
    PlayerMobTotems(PlayerMobServant mob) { this.mob = mob; }

    private int priority(ItemStack item, DamageSource damage) {
        if (!recognizes(item)) return 0;
        if (item.is(Items.TOTEM_OF_UNDYING)) return 3;
        Adapter a = adapter(item);
        return a == null ? 1 : a.ready(mob, item, damage) ? 2 : 0;
    }

    public void begin(DamageSource damage) {
        if (++depth != 1 || mob.level().isClientSide || damage.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || damage.is(ModDamageSource.DISMISSED)) return;
        int best = 0;
        for (InteractionHand h : InteractionHand.values()) {
            ItemStack held = mob.getItemInHand(h);
            int rank = priority(held, damage);
            if (rank > best) { best = rank; chosen = held; hand = h; }
        }
        if (best > 0) return;
        int selected = -1;
        for (int i = 0; i < mob.getActiveStorageSize(); i++) {
            ItemStack candidate = mob.getServantStorage().getItem(i);
            int rank = priority(candidate, damage);
            if (rank > best) { best = rank; selected = i; chosen = candidate; }
        }
        if (selected < 0) return;
        slot = selected;
        hand = InteractionHand.OFF_HAND;
        parked = mob.getOffhandItem();
        external = mob.wasExternalEquipment(EquipmentSlot.OFFHAND);
        mob.getServantStorage().setItem(slot, parked);
        mob.setItemSlot(EquipmentSlot.OFFHAND, chosen);
    }

    public boolean finish(DamageSource source, boolean saved) {
        if (depth == 0) return false;
        if (depth > 1) { depth--; return false; }
        try {
            if (saved || chosen.isEmpty() || chosen.is(Items.TOTEM_OF_UNDYING) || mob.getItemInHand(hand) != chosen
                    || mob.getHealth() > 0) return false;
            Adapter a = adapter(chosen);
            return a != null && a.ready(mob, chosen, source) && ForgeHooks.onLivingUseTotem(mob, source, chosen, hand)
                    && mob.getItemInHand(hand) == chosen && a.protect(mob, chosen, hand, source);
        } finally {
            if (slot >= 0 && mob.getServantStorage().getItem(slot) == parked) {
                ItemStack left = mob.getOffhandItem();
                if (left == chosen || left.isEmpty()) {
                    mob.getServantStorage().setItem(slot, left.isEmpty() ? ItemStack.EMPTY : left);
                    mob.setItemSlot(EquipmentSlot.OFFHAND, parked);
                    if (external) mob.markExternalEquipment(EquipmentSlot.OFFHAND);
                }
            }
            depth = 0;
            slot = -1;
            chosen = parked = ItemStack.EMPTY;
            hand = null;
        }
    }
}
