package cn.blockforge.generated.goetysupreme.util;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * 追踪弹射物的转向限速：每秒最多 90°。
 * 20 tick/秒 → 每 tick 4.5°。
 */
public final class HomingTurn {

    public static final float DEGREES_PER_TICK = 90.0F / 20.0F;

    private HomingTurn() {
    }

    /**
     * 把 current 方向朝 desired 转，单次最多 degreesPerTick 度；大小沿用 current 的长度。
     */
    public static Vec3 limit(Vec3 current, Vec3 desired, float degreesPerTick) {
        if (current.lengthSqr() < 1.0E-8D || desired.lengthSqr() < 1.0E-8D) {
            return current;
        }
        Vec3 a = current.normalize();
        Vec3 b = desired.normalize();
        double dot = Mth.clamp(a.dot(b), -1.0D, 1.0D);
        double angle = Math.toDegrees(Math.acos(dot));
        if (angle <= degreesPerTick) {
            return b.scale(current.length());
        }
        Vec3 axis = a.cross(b);
        if (axis.lengthSqr() < 1.0E-8D) {
            axis = a.cross(new Vec3(0.0D, 1.0D, 0.0D));
            if (axis.lengthSqr() < 1.0E-8D) {
                axis = a.cross(new Vec3(1.0D, 0.0D, 0.0D));
            }
        }
        Vec3 k = axis.normalize();
        double theta = Math.toRadians(Mth.clamp(degreesPerTick, 0.0F, angle));
        double cos = Math.cos(theta);
        double sin = Math.sin(theta);
        Vec3 rotated = a.scale(cos)
                .add(k.cross(a).scale(sin))
                .add(k.scale(k.dot(a) * (1.0D - cos)));
        if (rotated.lengthSqr() < 1.0E-8D) {
            return current;
        }
        return rotated.normalize().scale(current.length());
    }

    public static Vec3 limit(Vec3 current, Vec3 desired) {
        return limit(current, desired, DEGREES_PER_TICK);
    }

    /**
     * 追踪前必须检查：中间被方块挡住就不要再拐向目标。
     */
    public static boolean hasLineOfSight(net.minecraft.world.entity.Entity from,
            net.minecraft.world.entity.Entity target) {
        if (from == null || target == null) {
            return false;
        }
        if (from.level() != target.level()) {
            return false;
        }
        net.minecraft.world.phys.Vec3 eye = from.getEyePosition();
        net.minecraft.world.phys.Vec3 to = target.getEyePosition();
        net.minecraft.world.phys.BlockHitResult hit = from.level().clip(
                new net.minecraft.world.level.ClipContext(eye, to,
                        net.minecraft.world.level.ClipContext.Block.COLLIDER,
                        net.minecraft.world.level.ClipContext.Fluid.NONE, from));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }
}
