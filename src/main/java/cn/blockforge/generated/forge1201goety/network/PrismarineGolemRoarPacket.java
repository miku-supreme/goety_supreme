package cn.blockforge.generated.goetysupreme.network;

import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** R 键：主骑手让海晶石巨像主动咆哮（用户 2026-12-08）。 */
public final class PrismarineGolemRoarPacket {

    public static final PrismarineGolemRoarPacket INSTANCE = new PrismarineGolemRoarPacket();

    private PrismarineGolemRoarPacket() {
    }

    public static void encode(PrismarineGolemRoarPacket packet, FriendlyByteBuf buf) {
    }

    public static PrismarineGolemRoarPacket decode(FriendlyByteBuf buf) {
        return INSTANCE;
    }

    public static void handle(PrismarineGolemRoarPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context ctx = contextSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender == null || !sender.isPassenger()) {
                return;
            }
            Entity vehicle = sender.getVehicle();
            // 只有主骑手能按（用户口径 ③-A）。
            if (vehicle instanceof PrismarineGolem golem && golem.getControllingPassenger() == sender) {
                golem.performRoar();
            }
        });
        ctx.setPacketHandled(true);
    }
}
