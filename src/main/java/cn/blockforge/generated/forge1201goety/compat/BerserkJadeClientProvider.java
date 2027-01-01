package cn.blockforge.generated.goetysupreme.compat;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import cn.blockforge.generated.goetysupreme.compat.BerserkJadeClientProvider;
import cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat;
import cn.blockforge.generated.goetysupreme.entity.MutantZombieServant;

public enum BerserkJadeClientProvider implements IEntityComponentProvider {
    INSTANCE;

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath("goety_supreme", "berserk_state");

    /** 沉降领主是 J 村条件注册的类，没装 J 村时不能直接 instanceof，只能按类名反射。 */
    private static final String SEDIMENT_LORD_CLASS =
            "cn.blockforge.generated.goetysupreme.entity.SedimentLordServant";

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        Entity entity = accessor.getEntity();
        boolean berserk = MutantMonstersCompat.isLoaded() && MutantHooks.berserk(entity)
                || sedimentLordBerserk(entity);
        if (berserk) {
            tooltip.add(Component.literal("狂暴：on"));
        }
    }

    private static final class MutantHooks {
        static boolean berserk(Entity entity){return entity instanceof MutantZombieServant zombie && zombie.isBerserk();}
    }

    private static boolean sedimentLordBerserk(Entity entity) {
        if (entity == null || !JerotesVillageCompat.isJerotesVillageLoaded()) {
            return false;
        }
        try {
            Class<?> type = Class.forName(SEDIMENT_LORD_CLASS, false,
                    BerserkJadeClientProvider.class.getClassLoader());
            if (!type.isInstance(entity)) {
                return false;
            }
            Object result = type.getMethod("isBerserk").invoke(entity);
            return result instanceof Boolean b && b;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
