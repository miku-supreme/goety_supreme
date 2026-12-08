package cn.blockforge.generated.goetysupreme.network;

import cn.blockforge.generated.goetysupreme.item.HellfireSaberItem;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** 使用期间左键与松右键独立上报；服务端权威校验窗口，两个分支只会成功一个。 */
public final class HellfireSaberCounterPacket {
    public static final HellfireSaberCounterPacket INSTANCE = new HellfireSaberCounterPacket(false);
    public static final HellfireSaberCounterPacket RELEASE = new HellfireSaberCounterPacket(true);
    private final boolean releaseUse;

    private HellfireSaberCounterPacket(boolean releaseUse) {
        this.releaseUse = releaseUse;
    }

    public static void encode(HellfireSaberCounterPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.releaseUse);
    }

    public static HellfireSaberCounterPacket decode(FriendlyByteBuf buffer) {
        return buffer.readBoolean() ? RELEASE : INSTANCE;
    }

    public static void handle(HellfireSaberCounterPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null && player.isAlive() && !player.isSpectator()) {
                if (packet.releaseUse) {
                    HellfireSaberItem.counterDash(player, player.getMainHandItem());
                } else {
                    HellfireSaberItem.counterBlaze(player, player.getMainHandItem());
                }
            }
        });
        context.setPacketHandled(true);
    }
}
