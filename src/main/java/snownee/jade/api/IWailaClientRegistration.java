package snownee.jade.api;

import net.minecraft.world.entity.Entity;

public interface IWailaClientRegistration {
    void registerEntityComponent(IEntityComponentProvider provider, Class<? extends Entity> entityClass);
}
