package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.common.entities.projectiles.CorruptedBeam;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import cn.blockforge.generated.goetysupreme.entity.AbstractGreenSmith;
import cn.blockforge.generated.goetysupreme.event.CorruptedFocusLaserEvents;
import cn.blockforge.generated.goetysupreme.util.CorruptedLaserParticles;
import cn.blockforge.generated.goetysupreme.entity.GreenSmithLaserBeam;
import cn.blockforge.generated.goetysupreme.renderer.GreenSmithLaserRenderer;

public class GreenSmithLaserBeam extends CorruptedBeam {

    // CAST_FORWARD 第15至70刻，按模型根部、渲染缩放及杖尖晶体中心采样。
    private static final double STAFF_FORWARD = 2.580D;
    private static final double STAFF_LATERAL = -0.1721D;
    private static final double STAFF_HEIGHT = 1.388D;

    @Override public LivingEntity getOwner() {
        // 上游 getOwner 在客户端只按 UUID 找玩家。非玩家光束需先解析同步的实体 ID。
        if(level().isClientSide && getOwnerId()>=0 && level().getEntity(getOwnerId()) instanceof AbstractGreenSmith smith
                && (ownerUUID==null || ownerUUID.equals(smith.getUUID()))) {
            // updatePositionAndRotation 还会直接读取父类字段。
            this.owner=smith;
            return smith;
        }
        return super.getOwner();
    }

    public GreenSmithLaserBeam(EntityType<GreenSmithLaserBeam> entityType, Level level) {
        super(entityType, level);
        this.noCulling = true;
    }

    @Override
    public Vec3 getOffsetVector(LivingEntity owner, float partialTick) {
        if (!(owner instanceof AbstractGreenSmith)) {
            return super.getOffsetVector(owner, partialTick);
        }
        double yaw = Math.toRadians(owner.yBodyRot);
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        double x = -Math.sin(yaw) * STAFF_FORWARD + cos * STAFF_LATERAL;
        double z = Math.cos(yaw) * STAFF_FORWARD + sin * STAFF_LATERAL;
        return new Vec3(x, STAFF_HEIGHT, z).scale(((AbstractGreenSmith)owner).getSoulJarSizeScale());
    }

    @Override
    public void tick() {
        super.tick();
        // 玩家腐化聚晶也能使用这个实体；只有该兼容路径继续使用旧粒子。
        if (level().isClientSide && getOwner() instanceof net.minecraft.world.entity.player.Player) {
            CorruptedLaserParticles.tick(this);
        }
    }
}
