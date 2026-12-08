package cn.blockforge.generated.goetysupreme.util;

import com.Polarice3.Goety.common.entities.ally.undead.GraveGolem;
import com.Polarice3.Goety.common.entities.ally.undead.Haunt;
import com.Polarice3.Goety.common.entities.util.SummonCircle;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/** 巨像的墓灵名额包含已生成墓灵和仍在召唤法阵中排队的墓灵。 */
public final class GraveGolemSummonLimits {
    private GraveGolemSummonLimits() {
    }

    public static int countIncludingPending(GraveGolem golem) {
        if (!(golem.level() instanceof ServerLevel server)) {
            return 0;
        }
        int count = 0;
        for (Entity entity : server.getAllEntities()) {
            if (entity instanceof Haunt haunt && haunt.isAlive()
                    && golem.getUUID().equals(haunt.getOwnerId())) {
                ++count;
            } else if (entity instanceof SummonCircle circle && !circle.isRemoved()
                    && circle.entity instanceof Haunt pending && !pending.isAddedToWorld()
                    && golem.getUUID().equals(circle.getOwnerId())) {
                ++count;
            }
        }
        return count;
    }

    public static int batchBudget(GraveGolem golem, int vanillaBatch) {
        int stages = GraveSoulBoundEnhancements.stages(golem);
        if (stages == 0) {
            return vanillaBatch;
        }
        int remaining = Math.max(0, 6 + 2 * stages - countIncludingPending(golem));
        return Math.min(vanillaBatch + stages, remaining);
    }
}
