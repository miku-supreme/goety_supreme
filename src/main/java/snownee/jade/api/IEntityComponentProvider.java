package snownee.jade.api;

import net.minecraft.resources.ResourceLocation;

public interface IEntityComponentProvider {
    default ResourceLocation getUid() {
        return null;
    }

    void appendTooltip(ITooltip tooltip, EntityAccessor accessor, snownee.jade.api.config.IPluginConfig config);
}
