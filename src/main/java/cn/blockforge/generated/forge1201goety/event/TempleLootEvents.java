package cn.blockforge.generated.goetysupreme.event;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 丛林神庙战利品保底：
 * 只要加载的是 minecraft:chests/jungle_temple，就往表里追加一个 rolls=1、必出的池子，
 * 里面放缠魂灯笼（召唤大祭司用的材料）。这样即使神庙里的大祭司因为找不到落点没刷出来，
 * 玩家开箱子也能拿到一个保底材料。
 *
 * 用代码注入而不是 GlobalLootModifier，是因为原来那份 jungle_temple_lantern.json 在本环境
 * 解码失败（forge:add_item 序列化器找不到），8% 的概率版从来没生效过。
 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class TempleLootEvents {

    private static final ResourceLocation JUNGLE_TEMPLE =
            ResourceLocation.withDefaultNamespace("chests/jungle_temple");

    private TempleLootEvents() {
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (!JUNGLE_TEMPLE.equals(event.getName())) {
            return;
        }
        LootTable table = event.getTable();
        if (table == LootTable.EMPTY) {
            return;
        }
        // 防止某些加载流程重复调用导致池子叠加
        if (table.getPool("goety_supreme_entwined_lantern") != null) {
            return;
        }
        LootPool pool = LootPool.lootPool()
                .name("goety_supreme_entwined_lantern")
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(GeneratedMod.ENTWINED_LANTERN.get()))
                .build();
        table.addPool(pool);
    }
}
