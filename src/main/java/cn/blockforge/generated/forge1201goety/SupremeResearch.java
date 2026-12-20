package cn.blockforge.generated.goetysupreme;

import com.Polarice3.Goety.common.research.Research;
import com.Polarice3.Goety.common.research.ResearchList;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.List;

@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public final class SupremeResearch {
    public static final Research SUNKEN=new Research("sunken");
    public static final Research INTERDIMENSIONAL=new Research("interdimensional");
    private static final String[] TOMBS={"bright_grassland","bitter_cold","sand_beach"};
    private static final String[] SECOND={"bitter_cold","bright_grassland","damaged_ruins","sand_beach","unknown_deep","wilderness_woodland"};
    private static final List<String> SCROLLS=List.of("sunken","interdimensional","forbidden","terminus","bygone","buried","haunting","floral","warred","mistral","front","ravaging");
    private SupremeResearch() {}

    static void register() {
        ResearchList.registerResearch(SUNKEN.getId(),SUNKEN);
        ResearchList.registerResearch(INTERDIMENSIONAL.getId(),INTERDIMENSIONAL);
    }

    @SubscribeEvent public static void treasure(LootTableLoadEvent event) {
        if (!event.getName().equals(ResourceLocation.withDefaultNamespace("chests/buried_treasure"))) return;
        LootTable table=event.getTable();
        String name="goety_supreme_sunken_scroll";
        if (table==LootTable.EMPTY || table.getPool(name)!=null) return;
        table.addPool(LootPool.lootPool().name(name).setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(GeneratedMod.SUNKEN_SCROLL.get()).setWeight(10))
                .add(EmptyLootItem.emptyItem().setWeight(10)).build());
    }

    private static boolean done(ServerPlayer player,String id) {
        var advancement=player.server.getAdvancements().getAdvancement(ResourceLocation.parse(id));
        return advancement!=null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    private static boolean any(ServerPlayer player,String... paths) {
        for (String path:paths) if (done(player,"jerotesvillage:"+path)) return true;
        return false;
    }

    private static void unlock(ServerPlayer player,String path,boolean ready) {
        if (!ready) return;
        var advancement=player.server.getAdvancements().getAdvancement(ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,"knowledge/"+path));
        if (advancement!=null && !player.getAdvancements().getOrStartProgress(advancement).isDone())
            player.getAdvancements().award(advancement,"known");
    }

    // 只聚合已完成的原版进度；无需每刻查询群系，旧档可直接补齐组合条件。
    private static void combine(ServerPlayer player) {
        boolean bygone=done(player,"goety:goety/read_bygone_scroll");
        boolean drought=any(player,"drought_fire");
        boolean tomb=any(player,TOMBS);
        boolean second=any(player,SECOND);
        unlock(player,"serpon",bygone && drought);
        unlock(player,"sediment",tomb);
        unlock(player,"sediment_lord",tomb && done(player,"goety_supreme:read_buried_scroll"));
        unlock(player,"second_rounder",second);
        unlock(player,"second_ocean",second || any(player,"endless_ocean"));
        unlock(player,"stowaway",second || any(player,"endless_ocean","virtual_cave"));
        unlock(player,"prismarine_golem",done(player,"goety_supreme:read_sunken_scroll") && done(player,"goety:goety/read_terminus_scroll"));
        unlock(player,"wither_storm",done(player,"goety_supreme:read_interdimensional_scroll") && done(player,"goety:goety/read_forbidden_scroll"));
    }

    private static void restore(ServerPlayer player) {
        var known=SEHelper.getResearch(player);
        for (String id:SCROLLS) {
            Research research=ResearchList.getResearch(id);
            if (research==null || !known.contains(research)) continue;
            String prefix=research==SUNKEN || research==INTERDIMENSIONAL || research==ResearchList.BURIED ? "goety_supreme:" : "goety:goety/";
            var advancement=player.server.getAdvancements().getAdvancement(ResourceLocation.parse(prefix+"read_"+id+"_scroll"));
            if (advancement!=null && !player.getAdvancements().getOrStartProgress(advancement).isDone())
                player.getAdvancements().award(advancement,id+"_scroll");
        }
        combine(player);
    }

    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) restore(player);
    }
    @SubscribeEvent public static void reload(OnDatapackSyncEvent event) {
        if (event.getPlayer()==null) event.getPlayers().forEach(SupremeResearch::restore);
    }
    @SubscribeEvent public static void earned(AdvancementEvent.AdvancementEarnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var id=event.getAdvancement().getId();
        if (id.getNamespace().equals("jerotesvillage") || id.getPath().startsWith("goety/read_")
                || id.getNamespace().equals(GeneratedMod.MOD_ID) && id.getPath().startsWith("read_")) combine(player);
    }
}
