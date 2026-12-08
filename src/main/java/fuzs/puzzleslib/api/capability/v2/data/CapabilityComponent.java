package fuzs.puzzleslib.api.capability.v2.data;

import net.minecraft.nbt.CompoundTag;

public interface CapabilityComponent {
    default void write(CompoundTag compoundTag) {
        throw new IllegalStateException("Replaced by the Puzzles Lib class at runtime");
    }

    default void read(CompoundTag compoundTag) {
        throw new IllegalStateException("Replaced by the Puzzles Lib class at runtime");
    }

    default CompoundTag toCompoundTag() {
        throw new IllegalStateException("Replaced by the Puzzles Lib class at runtime");
    }
}
