package cn.blockforge.generated.goetysupreme.data;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;

/** 沿用窥视者和墓灵的存档格式。名额按召唤者独立持久化，旧档恢复不等于发起新召唤。 */
public abstract class SummonSlots extends SavedData {
    private final Map<UUID, Set<UUID>> summons = new HashMap<>();
    protected abstract int limit();
    protected abstract String childKey();

    public int count(UUID summoner) {
        return summons.getOrDefault(summoner, Set.of()).size();
    }

    public boolean register(UUID summoner, UUID child) {
        Set<UUID> children = summons.computeIfAbsent(summoner, key -> new HashSet<>());
        if (children.contains(child)) return true;
        if (children.size() >= limit()) return false;
        restore(summoner, child);
        return true;
    }

    private void restore(UUID summoner, UUID child) {
        if (summons.computeIfAbsent(summoner, key -> new HashSet<>()).add(child)) setDirty();
    }

    protected void join(EntityJoinLevelEvent event, String key) {
        Entity entity = event.getEntity();
        UUID parent = entity.getPersistentData().getUUID(key);
        if (event.loadedFromDisk()) restore(parent, entity.getUUID());
        else if (!register(parent, entity.getUUID())) event.setCanceled(true);
    }

    public void release(UUID summoner, UUID child) {
        Set<UUID> children = summons.get(summoner);
        if (children != null && children.remove(child)) {
            if (children.isEmpty()) summons.remove(summoner);
            setDirty();
        }
    }

    protected void readSlots(CompoundTag tag) {
        ListTag list = tag.getList("Summons", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (entry.hasUUID("Summoner") && entry.hasUUID(childKey())) {
                summons.computeIfAbsent(entry.getUUID("Summoner"), key -> new HashSet<>())
                        .add(entry.getUUID(childKey()));
            }
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        summons.forEach((summoner, children) -> children.forEach(child -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Summoner", summoner);
            entry.putUUID(childKey(), child);
            list.add(entry);
        }));
        tag.put("Summons", list);
        return tag;
    }
}
