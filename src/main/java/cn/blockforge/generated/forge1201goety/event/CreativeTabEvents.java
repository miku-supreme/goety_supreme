package cn.blockforge.generated.goetysupreme.event;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import cn.blockforge.generated.goetysupreme.util.AstralSetDropin;
import cn.blockforge.generated.goetysupreme.event.CreativeTabEvents;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat;
import cn.blockforge.generated.goetysupreme.util.MalignasaurSpells;
import cn.blockforge.generated.goetysupreme.compat.MutantMonstersCompat;

@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CreativeTabEvents {
    private static final ResourceLocation GOETY_FOCUS_TAB =
            ResourceLocation.fromNamespaceAndPath("goety", "goety_focus");

    private static final ResourceLocation GOETY_MAIN_TAB =
            ResourceLocation.fromNamespaceAndPath("goety", "goety");
    private static final ResourceLocation GOETY_BLOCK_TAB =
            ResourceLocation.fromNamespaceAndPath("goety", "goety_block");
    private static final ResourceLocation GOETY_SERVANT_TAB =
            ResourceLocation.fromNamespaceAndPath("goety", "goety_servants");

    public static boolean jerotesVillageLoaded() {
        return JerotesVillageCompat.isJerotesVillageLoaded();
    }

    public static boolean mutantMonstersLoaded() {
        return MutantMonstersCompat.isLoaded();
    }

    private CreativeTabEvents() {
    }

    @SubscribeEvent
    public static void addItems(BuildCreativeModeTabContentsEvent event) {
        // 本模组的物品全部由 SupremeCreativeTab（goety_supreme 自己的创造页）统一收录，
        // 不再塞进 Goety 的 goety / goety_block / goety_focus / goety_servants 标签页。
    }
}
