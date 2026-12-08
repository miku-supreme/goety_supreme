package cn.blockforge.generated.goetysupreme.event;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.item.HellfireSaberItem;
import cn.blockforge.generated.goetysupreme.network.HellfireSaberCounterPacket;
import cn.blockforge.generated.goetysupreme.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT)
public final class HellfireSaberClientEvents {
    private static boolean lastAttackDown;
    private static boolean lastUseDown;
    private static int lastSaberSlot = -1;

    private HellfireSaberClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        // 在原版handleKeybinds清理使用状态前采样；松键不依赖客户端isUsingItem标志。
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.getConnection() == null || client.screen != null || !client.isWindowActive()) {
            lastAttackDown = false;
            lastUseDown = false;
            lastSaberSlot = -1;
            return;
        }
        boolean attackDown = client.options.keyAttack.isDown();
        boolean useDown = client.options.keyUse.isDown();
        boolean saber = client.player.getMainHandItem().getItem() instanceof HellfireSaberItem;
        int slot = client.player.getInventory().selected;
        if (saber && slot == lastSaberSlot) {
            // 同tick既松右键又点左键时，松键优先；服务端仍校验一次性成功格挡窗口。
            if (lastUseDown && !useDown) {
                ModNetwork.CHANNEL.sendToServer(HellfireSaberCounterPacket.RELEASE);
            } else if (attackDown && !lastAttackDown && useDown) {
                ModNetwork.CHANNEL.sendToServer(HellfireSaberCounterPacket.INSTANCE);
            }
        }
        lastSaberSlot = saber ? slot : -1;
        lastAttackDown = attackDown;
        lastUseDown = useDown;
    }
}
