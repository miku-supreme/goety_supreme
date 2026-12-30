package cn.blockforge.generated.goetysupreme.data;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.GraveSoulNecromancerServant;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 沿用窥视者的持久化名额模式：卸载或跨维度不释放，死亡或移除才释放。 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class GraveSoulHauntLedger extends SummonSlots {
    public static final String SUMMONER_TAG = "GoetySupremeGraveSoulHauntSummoner";

    public static GraveSoulHauntLedger get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                GraveSoulHauntLedger::load, GraveSoulHauntLedger::new, "goety_supreme_grave_soul_haunts");
    }

    @Override protected int limit() { return GraveSoulNecromancerServant.maxHaunts(); }
    @Override protected String childKey() { return "Haunt"; }

    public static GraveSoulHauntLedger load(CompoundTag tag) {
        var data = new GraveSoulHauntLedger();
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
