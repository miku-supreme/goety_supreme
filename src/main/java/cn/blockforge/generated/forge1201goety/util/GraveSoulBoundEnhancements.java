package cn.blockforge.generated.goetysupreme.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/** 墓灵绑定强化共用计算；放在普通工具类中，避免跨类直接调用 Mixin。 */
public final class GraveSoulBoundEnhancements {
    private GraveSoulBoundEnhancements() {
    }

    public static int stages(Entity entity) {
        CompoundTag data = entity.getPersistentData();
        if (!data.getBoolean("GoetySupremeGraveSoulBound")) {
            return 0;
        }
        return Math.max(1, Math.min(3, data.getInt("GoetySupremeGraveSoulLevel") + 1));
    }

    public static double scale(Entity entity, double perStage) {
        int stages = stages(entity);
        return stages == 0 ? 1.0D : 1.0D + perStage * stages;
    }
}
