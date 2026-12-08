package cn.blockforge.generated.goetysupreme.event;

import cn.blockforge.generated.goetysupreme.model.HauntSoulBoltModel;
import cn.blockforge.generated.goetysupreme.renderer.HauntSoulBoltRenderer;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = cn.blockforge.generated.goetysupreme.GeneratedMod.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class HauntSoulBoltClientEvents {
    private HauntSoulBoltClientEvents() {
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HauntSoulBoltModel.LAYER, HauntSoulBoltModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.HAUNT_SOUL_BOLT.get(), HauntSoulBoltRenderer::new);
    }
}
