package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.common.entities.projectiles.CorruptedBeam;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;

public class NamelessLaserBeam extends CorruptedBeam {

    public NamelessLaserBeam(EntityType<NamelessLaserBeam> entityType, Level level) {
        super(entityType, level);
        this.noCulling = true;
    }

    @Override
    public LivingEntity getOwner() {
        // 非玩家施法者在客户端按光束同步的实体编号解析，和绿豆共用相同的挂点约定。
        if (level().isClientSide && getOwnerId() >= 0 && level().getEntity(getOwnerId()) instanceof NamelessWither caster
                && (ownerUUID == null || ownerUUID.equals(caster.getUUID()))) {
            owner = caster;
            return caster;
        }
        return super.getOwner();
    }
}
