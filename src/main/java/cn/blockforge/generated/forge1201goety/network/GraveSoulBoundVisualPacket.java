package cn.blockforge.generated.goetysupreme.network;

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** 只同步绑定外观标记；存档仍使用实体已有的PersistentData。 */
public record GraveSoulBoundVisualPacket(int entityId, UUID entityUuid, boolean bound) {
    public static void encode(GraveSoulBoundVisualPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.entityId());
        buffer.writeUUID(packet.entityUuid());
        buffer.writeBoolean(packet.bound());
    }

    public static GraveSoulBoundVisualPacket decode(FriendlyByteBuf buffer) {
        return new GraveSoulBoundVisualPacket(buffer.readVarInt(), buffer.readUUID(), buffer.readBoolean());
    }

    public static void handle(GraveSoulBoundVisualPacket packet, Supplier<NetworkEvent.Context> supplier) {
        supplier.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> Client.apply(packet)));
        supplier.get().setPacketHandled(true);
    }

    private static final class Client {
        private static void apply(GraveSoulBoundVisualPacket packet) {
            var level = net.minecraft.client.Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            var entity = level.getEntity(packet.entityId());
            if ((entity instanceof com.Polarice3.Goety.common.entities.ally.undead.GraveGolem
                    || cn.blockforge.generated.goetysupreme.event.GraveSoulBindingEvents.colossus(entity))
                    && entity.getUUID().equals(packet.entityUuid())) {
                entity.getPersistentData().putBoolean("GoetySupremeGraveSoulBound", packet.bound());
            }
        }
    }
}
