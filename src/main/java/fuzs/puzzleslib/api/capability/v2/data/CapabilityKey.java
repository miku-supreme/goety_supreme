package fuzs.puzzleslib.api.capability.v2.data;

import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

public interface CapabilityKey<C extends CapabilityComponent> {
    ResourceLocation getId();

    Class<C> getComponentClass();

    <V> C get(V provider);

    <V> Optional<C> maybeGet(V provider);
}
