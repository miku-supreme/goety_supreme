package fuzs.puzzleslib.api.capability.v2.data;

import net.minecraft.server.level.ServerPlayer;

public interface PlayerCapabilityKey<C extends CapabilityComponent> extends CapabilityKey<C> {
    void syncToRemote(ServerPlayer serverPlayer);
}
