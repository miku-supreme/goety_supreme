package cn.blockforge.generated.goetysupreme.event;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

/** 旧存档中墓灵实体及魂罐的注册名迁移。 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class HauntRegistryMigrationEvents {
    private HauntRegistryMigrationEvents() {
    }

    @SubscribeEvent
    public static void onMissingMappings(MissingMappingsEvent event) {
        event.getAllMappings(ForgeRegistries.Keys.ENTITY_TYPES).forEach(mapping -> {
            if (mapping.getKey().toString().equals("goety_supreme:grave_soul_necromancer_servant")) {
                mapping.remap(ModEntityTypes.HAUNT_NECROMANCER_SERVANT.get());
            }
        });
        event.getAllMappings(ForgeRegistries.Keys.ITEMS).forEach(mapping -> {
            if (mapping.getKey().toString().equals("goety_supreme:grave_soul_jar")) {
                mapping.remap(GeneratedMod.MINI_GRAVE_SOUL_JAR.get());
            }
        });
    }
}
