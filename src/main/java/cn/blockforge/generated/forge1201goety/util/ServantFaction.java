package cn.blockforge.generated.goetysupreme.util;

import com.Polarice3.Goety.api.entities.IOwned;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import cn.blockforge.generated.goetysupreme.util.ServantFaction;

public final class ServantFaction {
    private ServantFaction() {
    }

    public static boolean isSameFaction(Entity first, Entity second) {
        if (first == second) {
            return true;
        }
        UUID firstOwner = ownerId(first);
        UUID secondOwner = ownerId(second);
        return firstOwner != null && firstOwner.equals(secondOwner);
    }

    /**
     * 仆从的友军判定。原来 6 个仆从类各抄一份 19 行实现，已经出现分叉；
     * 调用方最后仍应 {@code || super.isAlliedTo(entity)} 兜底。
     */
    public static boolean isAllyOf(LivingEntity self, Entity entity) {
        if (entity == self) {
            return true;
        }
        if (isSameFaction(self, entity)) {
            return true;
        }
        LivingEntity owner = self instanceof IOwned owned ? owned.getTrueOwner() : null;
        if (entity == owner || (owner != null && owner.isAlliedTo(entity))) {
            return true;
        }
        UUID myOwner = self instanceof IOwned owned ? owned.getOwnerId() : null;
        if (entity instanceof IOwned other && myOwner != null && myOwner.equals(other.getOwnerId())) {
            return true;
        }
        if (entity instanceof OwnableEntity ownable && owner != null && ownable.getOwner() == owner) {
            return true;
        }
        return false;
    }

    public static UUID ownerId(Entity entity) {
        if (entity == null) {
            return null;
        }
        Entity current = entity;
        Set<UUID> visited = new HashSet<>();
        for (int i = 0; i < 8 && current != null; i++) {
            UUID currentId = current.getUUID();
            if (!visited.add(currentId)) {
                return currentId;
            }
            if (current instanceof IOwned owned) {
                LivingEntity owner = owned.getTrueOwner();
                if (owner != null && owner != current) {
                    current = owner;
                    continue;
                }
                UUID ownerId = owned.getOwnerId();
                return ownerId == null ? currentId : ownerId;
            }
            if (current instanceof OwnableEntity ownable) {
                LivingEntity owner = ownable.getOwner();
                if (owner != null && owner != current) {
                    current = owner;
                    continue;
                }
            }
            return currentId;
        }
        return current == null ? null : current.getUUID();
    }
}
