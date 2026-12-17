package cn.blockforge.generated.goetysupreme.renderer;

import java.util.Random;
import net.minecraft.world.phys.Vec3;

/** 客户端寂灭波：固定采样预算，与服务器配置的范围无关。 */
final class AnnihilationWave {
    // 使用大招现有 160 个烟尘方向的预算，核心沿用 33 版爆裂，余烬沿用尾迹寿命。
    static final int SECTORS = 160;
    static final int TRAVEL = MissilePath.LIMIT, LIFE = TRAVEL + MissilePath.FADE;
    final Vec3 center;
    final long start;
    final double radius, power;
    final Shard[] shards = new Shard[SECTORS];
    record Shard(Vec3 radial, Vec3 tangent, double lift, double length, double offset) {}

    AnnihilationWave(Vec3 center, long start, double radius, double power) {
        this.center = center;
        this.start = start;
        this.radius = radius;
        this.power = power;
        Random rng = new Random(center.hashCode());
        for (int i=0; i<SECTORS; i++) {
            double angle = (i + rng.nextDouble()) * Math.PI * 2 / SECTORS;
            Vec3 radial = new Vec3(Math.cos(angle),0,Math.sin(angle));
            // 沿用原释放烟雾的六格起伏和灵魂粒子的四格纵向范围。
            double lift = 4 * Math.sin(angle * 6) + (rng.nextDouble()-0.5) * 6;
            shards[i] = new Shard(radial, new Vec3(-radial.z,0,radial.x), lift,
                    0.35 + 0.65*rng.nextDouble(), rng.nextDouble());
        }
    }
    double front(float age) {
        double t = Math.min(1, Math.max(0, age / TRAVEL));
        return radius * t * (2-t);
    }
    float alpha(float age) {
        if (age<0 || age>=LIFE) return 0;
        return 0.55F * (1-age/LIFE);
    }
    Vec3 tip(Shard shard, float age) {
        double t = Math.min(1,age/TRAVEL);
        double lift = shard.lift * t - Math.max(0,age-TRAVEL) * shard.length;
        double distance = front(age) * (1 - shard.offset * 0.12 * (1-t));
        return shard.radial.scale(distance).add(0,lift,0);
    }
}
