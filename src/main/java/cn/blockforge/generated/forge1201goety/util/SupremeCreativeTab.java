package cn.blockforge.generated.goetysupreme.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.SupremeCreativeTab;

public final class SupremeCreativeTab {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GeneratedMod.MOD_ID);

    /** 不放进创造页的纯图标物品（按注册名，小写）。 */
    private static final java.util.Set<String> HIDDEN_ITEMS = java.util.Set.of("supreme_crystal");

    private static final ResourceKey<CreativeModeTab> GOETY_SERVANTS = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("goety", "goety_servants"));

    public static final RegistryObject<CreativeModeTab> SUPREME_TAB = TABS.register("goety_supreme",
            SupremeCreativeTab::buildTab);

    private SupremeCreativeTab() {
    }

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }

    private static CreativeModeTab buildTab() {
        try {
            return CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + GeneratedMod.MOD_ID + ".goety_supreme"))
                    .icon(() -> new ItemStack(GeneratedMod.SUPREME_CRYSTAL.get()))
                    .displayItems((params, output) -> {
                        List<Item> items = new ArrayList<>();
                        params.holders()
                                .lookupOrThrow(Registries.ITEM)
                                .listElements()
                                .filter(holder -> GeneratedMod.MOD_ID
                                        .equals(holder.key().location().getNamespace()))
                                // 至高水晶只是图标载体，玩家拿不到，也就不该占创造页一格。
                                .filter(holder -> !HIDDEN_ITEMS.contains(holder.key().location().getPath()))
                                .forEach(holder -> items.add(holder.value()));
                        // 照 Goety 创造页的分类顺序：方块 → 物品 → 聚晶 → 刷怪蛋。
                        // 每组内部保持注册顺序，不再方块和装备混在一起。
                        items.sort(Comparator.comparingInt(SupremeCreativeTab::category)
                                .thenComparing(SupremeCreativeTab::registryPath));
                        for (Item item : items) {
                            output.accept(new ItemStack(item));
                        }
                    })
                    .build();
        } catch (Throwable t) {
            return CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + GeneratedMod.MOD_ID + ".goety_supreme"))
                    .icon(() -> new ItemStack(GeneratedMod.SUPREME_CRYSTAL.get()))
                    .displayItems((params, output) -> {
                    })
                    .build();
        }
    }

    /** 0 方块 / 1 物品 / 2 聚晶 / 3 刷怪蛋。 */
    private static int category(Item item) {
        if (item instanceof SpawnEggItem) {
            return 3;
        }
        if (registryPath(item).endsWith("_focus")) {
            return 2;
        }
        if (item instanceof BlockItem) {
            return 0;
        }
        return 1;
    }

    private static String registryPath(Item item) {
        ResourceLocation key = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item);
        return key == null ? "" : key.getPath();
    }
}
