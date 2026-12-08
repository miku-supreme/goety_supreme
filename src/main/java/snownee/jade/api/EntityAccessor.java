package snownee.jade.api;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

public interface EntityAccessor {
    Entity getEntity();

    CompoundTag getServerData();
}
