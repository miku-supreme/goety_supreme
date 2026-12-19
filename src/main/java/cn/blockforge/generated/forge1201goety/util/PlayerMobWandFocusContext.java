package cn.blockforge.generated.goetysupreme.util;

import net.minecraft.world.entity.LivingEntity;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.world.item.ItemStack;

/**
 * 在玩家生物仆从施法调用栈内，让 Goety 读取本次选中的外置聚晶；
 * 聚晶本体继续留在仆从储物栏，不再搬进魔杖物品能力槽。
 */
public final class PlayerMobWandFocusContext {
    private static final ThreadLocal<Deque<Binding>> ACTIVE = ThreadLocal.withInitial(ArrayDeque::new);

    private PlayerMobWandFocusContext() {
    }

    public static ItemStack resolve(ItemStack wand) {
        if (wand == null || wand.isEmpty()) {
            return null;
        }
        Deque<Binding> bindings = ACTIVE.get();
        for (var iterator = bindings.descendingIterator(); iterator.hasNext();) {
            Binding binding = iterator.next();
            if (binding.wand() == wand) {
                return binding.focus();
            }
        }
        if (bindings.isEmpty()) {
            ACTIVE.remove();
        }
        return null;
    }

    // Goety 从施法者重新找杖时可能取到不同的物品栈；优先使用本次施法选定的真实聚晶。
    public static ItemStack forCaster(LivingEntity caster) {
        if (caster == null) return null;
        Deque<Binding> bindings = ACTIVE.get();
        for (var it = bindings.descendingIterator(); it.hasNext();) {
            Binding binding = it.next();
            if (binding.caster() == caster) return binding.focus();
        }
        if (bindings.isEmpty()) ACTIVE.remove();
        return null;
    }

    public static Scope use(ItemStack wand, ItemStack focus) {
        return use(null, wand, focus);
    }

    public static Scope use(LivingEntity caster, ItemStack wand, ItemStack focus) {
        if (wand == null || wand.isEmpty() || focus == null || focus.isEmpty()) {
            return Scope.EMPTY;
        }
        Binding binding = new Binding(caster, wand, focus);
        ACTIVE.get().addLast(binding);
        return new Scope(binding);
    }

    private record Binding(LivingEntity caster, ItemStack wand, ItemStack focus) {
    }

    public static final class Scope implements AutoCloseable {
        private static final Scope EMPTY = new Scope(null);
        private final Binding binding;
        private boolean closed;

        private Scope(Binding binding) {
            this.binding = binding;
        }

        @Override
        public void close() {
            if (this.closed || this.binding == null) {
                return;
            }
            this.closed = true;
            Deque<Binding> bindings = ACTIVE.get();
            bindings.removeLastOccurrence(this.binding);
            if (bindings.isEmpty()) {
                ACTIVE.remove();
            }
        }
    }
}
