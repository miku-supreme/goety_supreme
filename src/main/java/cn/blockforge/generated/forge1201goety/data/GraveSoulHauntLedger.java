package cn.blockforge.generated.goetysupreme.data;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.GraveSoulNecromancerServant;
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
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 沿用窥视者的持久化名额模式：卸载或跨维度不释放，死亡或移除才释放。 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class GraveSoulHauntLedger extends SavedData {
    public static final String SUMMONER_TAG = "GoetySupremeGraveSoulHauntSummoner";
    private final Map<UUID, Set<UUID>> summons = new HashMap<>();

    public static GraveSoulHauntLedger get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                GraveSoulHauntLedger::load, GraveSoulHauntLedger::new, "goety_supreme_grave_soul_haunts");
    }

    public int count(UUID summoner) {
        return summons.getOrDefault(summoner, Set.of()).size();
    }

    public boolean register(UUID summoner, UUID haunt) {
        Set<UUID> children = summons.computeIfAbsent(summoner, key -> new HashSet<>());
        if (children.contains(haunt)) return true;
        if (children.size() >= GraveSoulNecromancerServant.maxHaunts()) return false;
        children.add(haunt);
        setDirty();
        return true;
    }

    public void release(UUID summoner, UUID haunt) {
        Set<UUID> children = summons.get(summoner);
        if (children != null && children.remove(haunt)) {
            if (children.isEmpty()) summons.remove(summoner);
            setDirty();
        }
    }

    public static GraveSoulHauntLedger load(CompoundTag tag) {
        GraveSoulHauntLedger ledger = new GraveSoulHauntLedger();
        ListTag entries = tag.getList("Summons", Tag.TAG_COMPOUND);
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entry = entries.getCompound(i);
            if (entry.hasUUID("Summoner") && entry.hasUUID("Haunt")) {
                ledger.summons.computeIfAbsent(entry.getUUID("Summoner"), key -> new HashSet<>())
                        .add(entry.getUUID("Haunt"));
            }
        }
        return ledger;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag entries = new ListTag();
        summons.forEach((summoner, children) -> children.forEach(haunt -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Summoner", summoner);
            entry.putUUID("Haunt", haunt);
            entries.add(entry);
        }));
        tag.put("Summons", entries);
        return tag;
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (event.getLevel() instanceof ServerLevel level && entity.getPersistentData().hasUUID(SUMMONER_TAG)
                && !get(level).register(entity.getPersistentData().getUUID(SUMMONER_TAG), entity.getUUID())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        Entity entity = event.getEntity();
        if (event.getLevel() instanceof ServerLevel level && entity.getPersistentData().hasUUID(SUMMONER_TAG)
                && entity.getRemovalReason() != null && entity.getRemovalReason().shouldDestroy()) {
            get(level).release(entity.getPersistentData().getUUID(SUMMONER_TAG), entity.getUUID());
        }
    }
}
