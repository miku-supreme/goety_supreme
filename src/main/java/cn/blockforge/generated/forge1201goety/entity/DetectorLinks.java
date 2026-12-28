package cn.blockforge.generated.goetysupreme.entity;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** 跨区块只记录实际销毁而对方尚未加载的通知。卸载、维度切换不是死亡。 */
final class DetectorLinks extends SavedData {
    private final Map<UUID,Set<UUID>> pending=new HashMap<>();

    static DetectorLinks get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(DetectorLinks::load,
                DetectorLinks::new,"goety_supreme_detector_links");
    }
    void notify(UUID recipient,UUID lost) {
        if (pending.computeIfAbsent(recipient,k->new HashSet<>()).add(lost)) setDirty();
    }
    Set<UUID> take(UUID recipient) {
        var ids=pending.remove(recipient);
        if(ids==null)return Set.of();
        setDirty();return ids;
    }
    private static DetectorLinks load(CompoundTag tag) {
        var result=new DetectorLinks();
        for(Tag t:tag.getList("Links",Tag.TAG_COMPOUND)) {
            CompoundTag row=(CompoundTag)t;
            result.pending.computeIfAbsent(row.getUUID("To"),k->new HashSet<>()).add(row.getUUID("Lost"));
        }
        return result;
    }
    @Override public CompoundTag save(CompoundTag tag) {
        ListTag list=new ListTag();
        pending.forEach((to,ids)->ids.forEach(id->{
            CompoundTag row=new CompoundTag();row.putUUID("To",to);row.putUUID("Lost",id);list.add(row);
        }));
        tag.put("Links",list);return tag;
    }
}
