package cn.blockforge.generated.goetysupreme.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import cn.blockforge.generated.goetysupreme.config.MutantEndermanServantConfig;
import cn.blockforge.generated.goetysupreme.GeneratedMod;

@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class MutantEndermanWatchlings extends SummonSlots {
    public static final String SUMMONER_TAG = "GoetySupremeWatchlingSummoner";

    public static MutantEndermanWatchlings get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                MutantEndermanWatchlings::load, MutantEndermanWatchlings::new, "goety_supreme_watchlings");
    }

    @Override protected int limit() { return MutantEndermanServantConfig.WATCHLING_CAP.get(); }
    @Override protected String childKey() { return "Watchling"; }

    public static MutantEndermanWatchlings load(CompoundTag tag) {
        var data = new MutantEndermanWatchlings();
        data.readSlots(tag);
        return data;
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (event.getLevel() instanceof ServerLevel level && entity.getPersistentData().hasUUID(SUMMONER_TAG)) {
            get(level).join(event, SUMMONER_TAG);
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
