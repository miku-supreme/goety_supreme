package cn.blockforge.generated.goetysupreme.util;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.event.ClientModEvents;
import cn.blockforge.generated.goetysupreme.network.ModNetwork;
import cn.blockforge.generated.goetysupreme.network.PrismarineGolemRoarPacket;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** R 键：骑着海晶石巨像时主动咆哮（用户 2026-12-08）。 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PrismarineGolemClientTick {

    private PrismarineGolemClientTick() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) {
            return;
        }
        while (ClientModEvents.PRISMARINE_GOLEM_ROAR.consumeClick()) {
            if (minecraft.player.getVehicle() instanceof cn.blockforge.generated.goetysupreme.entity.PrismarineGolem) {
                ModNetwork.CHANNEL.sendToServer(PrismarineGolemRoarPacket.INSTANCE);
            }
        }
    }
}
