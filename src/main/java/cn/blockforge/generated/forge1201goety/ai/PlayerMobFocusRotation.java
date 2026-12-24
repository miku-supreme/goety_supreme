package cn.blockforge.generated.goetysupreme.ai;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** 只影响 AI 选择，不写入玩家或聚晶的真实冷却。按聚晶 ID 跨魔杖轮换。 */
final class PlayerMobFocusRotation {
    private final Map<String, Long> used = new HashMap<>();
    private final Map<String, Integer> retry = new HashMap<>();
    private long sequence;

    void attempted(String id) {
        used.put(id, ++sequence);
    }

    void failed(String id, int until) {
        if (!id.isEmpty()) retry.put(id, until);
    }

    boolean ready(String id, int now) {
        return now >= retry.getOrDefault(id, Integer.MIN_VALUE);
    }

    long order(String id) { return used.getOrDefault(id, 0L); }

    // 在当前可施放集合里先选最久未用的一批，同批仍按原来的战术优先级选择。
    <T> List<T> next(List<T> pool, Function<T, String> id) {
        if (pool.size() < 2) return pool;
        long first = Long.MAX_VALUE;
        for (T entry : pool) first = Math.min(first, order(id.apply(entry)));
        final long oldest = first;
        return pool.stream().filter(e -> order(id.apply(e)) == oldest).toList();
    }
}
