package cn.blockforge.generated.goetysupreme.data;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import cn.blockforge.generated.goetysupreme.data.GraveCubeRoster;

public final class GraveCubeRoster extends SavedData {
    public boolean contains(UUID id){return owners.containsKey(id);}
    private final Map<UUID, UUID> owners = new HashMap<>();
    private final Map<UUID,Integer> counts = new HashMap<>();

    public static GraveCubeRoster get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                GraveCubeRoster::load, GraveCubeRoster::new, "goety_supreme_grave_cubes");
    }

    public static GraveCubeRoster load(CompoundTag tag) {
        GraveCubeRoster roster = new GraveCubeRoster();
        ListTag entries = tag.getList("Servants", 10);
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entry = entries.getCompound(i);
            if (entry.hasUUID("Servant") && entry.hasUUID("Owner")) {
                roster.owners.put(entry.getUUID("Servant"), entry.getUUID("Owner"));
            }
        }
        roster.owners.values().forEach(owner->roster.counts.merge(owner,1,Integer::sum));
        return roster;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag entries = new ListTag();
        owners.forEach((servant, owner) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Servant", servant);
            entry.putUUID("Owner", owner);
            entries.add(entry);
        });
        tag.put("Servants", entries);
        return tag;
    }

    public void track(UUID servant, UUID owner) {
        UUID previous=owners.get(servant);
        if(Objects.equals(previous,owner))return;
        if(previous!=null)counts.computeIfPresent(previous,(key,n)->n<=1?null:n-1);
        if(owner==null)owners.remove(servant);
        else {owners.put(servant,owner);counts.merge(owner,1,Integer::sum);}
        setDirty();
    }

    public void forget(UUID servant) {
        track(servant,null);
    }

    public int count(UUID owner) {
        return counts.getOrDefault(owner,0);
    }
}
