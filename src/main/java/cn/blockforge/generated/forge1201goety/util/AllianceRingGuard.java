package cn.blockforge.generated.goetysupreme.util;

import com.Polarice3.Goety.api.entities.IOwned;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import cn.blockforge.generated.goetysupreme.util.AllianceRingGuard;

public final class AllianceRingGuard {

    private AllianceRingGuard() {
    }

    public static Boolean safeAllianceAnswer(IOwned self, Entity entity) {
        // Goety Owned.isAlliedTo 会把 null 实体原样传给原版 Entity.isAlliedTo，原版直接
        // 调用 getTeam() 导致空指针（五头鲨等 Owned 系召唤物可触发）。null 不可能是盟友。
        if (entity == null) {
            return Boolean.FALSE;
        }
        LivingEntity owner = self.getTrueOwner();
        if (owner == null || owner == (Object) self) {
            return null;
        }
        if (!(owner instanceof IOwned other) || other.getTrueOwner() != (Object) self) {
            return null;
        }
        if (entity == owner || entity == (Object) self) {
            return Boolean.TRUE;
        }
        if (entity instanceof LivingEntity living && self.isAllyWith(living)) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }
}
