package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.api.FellSpearKnownMovement;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import cn.blockforge.generated.goetysupreme.mixin.ServerGamePacketListenerFellSpearMixin;

@Mixin(value = ServerPlayer.class, remap = false)
public abstract class ServerPlayerFellSpearMixin implements FellSpearKnownMovement {

    @Unique
    private Vec3 goetySupreme$spearMotion = Vec3.ZERO;
    @Unique private int goetySupreme$motionTick;
    @Unique private int goetySupreme$motionRoot;

    @Override
    public Vec3 goetySupreme$spearMotion() {
        ServerPlayer player = (ServerPlayer)(Object)this;
        var vehicle = player.getVehicle();
        var root = player.getRootVehicle();
        if (vehicle != null && vehicle.getControllingPassenger() != player) {
            if (vehicle.isAlive() && vehicle.getControllingPassenger() instanceof ServerPlayer driver
                    && driver instanceof FellSpearKnownMovement known && driver.getVehicle() == vehicle) {
                return known.goetySupreme$spearMotion();
            }
            return vehicle.getDeltaMovement();
        }
        // 包在 tick 前后均可到达。只采信本次骑乘的当刻或上一刻记录；零位移也是有效值。
        if (goetySupreme$motionRoot == root.getId() && player.tickCount - goetySupreme$motionTick <= 1)
            return this.goetySupreme$spearMotion;
        // 服务端自行驱动的特殊坐骑不一定有载具移动包。
        return vehicle == null ? Vec3.ZERO : root.getDeltaMovement();
    }

    @Override
    public void goetySupreme$setSpearMotion(Vec3 movement) {
        ServerPlayer player = (ServerPlayer)(Object)this;
        goetySupreme$motionRoot = player.getRootVehicle().getId();
        goetySupreme$motionTick = player.tickCount;
        this.goetySupreme$spearMotion = movement;
    }
}
