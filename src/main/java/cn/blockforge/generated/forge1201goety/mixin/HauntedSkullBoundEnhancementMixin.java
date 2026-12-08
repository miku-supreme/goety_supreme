package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.GraveSoulBoundEnhancements;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 缠魂飞颅的强化爆炸半径（每级 +40%，用户 2026-12-08）。
 *
 * <p>速度与体型已挪到普通子类 {@code SupremeHauntedSkullProjectile} 和渲染层
 * {@code HauntedSkullProjectileRenderScaleMixin}，这里只保留爆炸这一项——
 * 它用 {@code @ModifyArg} 改 {@code lootExplode} 的半径参数，是确定生效的。
 */
@Mixin(targets = "com.Polarice3.Goety.common.entities.projectiles.HauntedSkullProjectile", remap = false)
public abstract class HauntedSkullBoundEnhancementMixin {

    /** 每级爆炸半径 +40%。 */
    private static final double RADIUS_PER_STAGE = 0.40D;

    @ModifyArg(
            method = "explode",
            at = @At(value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/utils/ExplosionUtil;lootExplode(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;DDDFZLnet/minecraft/world/level/Explosion$BlockInteraction;Lcom/Polarice3/Goety/utils/LootingExplosion$Mode;)Lcom/Polarice3/Goety/utils/LootingExplosion;"),
            index = 5,
            require = 1)
    private float goetySupreme$explosionRadius(float vanilla) {
        Entity projectile = (Entity) (Object) this;
        Entity owner = ((Projectile) projectile).getOwner();
        int stages = owner == null ? 0 : GraveSoulBoundEnhancements.stages(owner);
        float radius = owner == null ? vanilla
                : (float) (vanilla * (1.0D + RADIUS_PER_STAGE * stages));
        if (stages > 0 && projectile.level() instanceof ServerLevel server) {
            // 每个位置单独发一粒，球内拒绝采样保证不会落到有效半径外。
            for (int i = 0; i < stages * 2; ++i) {
                Vec3 offset;
                do {
                    offset = new Vec3(server.random.nextDouble() * 2.0D - 1.0D,
                            server.random.nextDouble() * 2.0D - 1.0D,
                            server.random.nextDouble() * 2.0D - 1.0D);
                } while (offset.lengthSqr() > 1.0D);
                offset = offset.scale(radius);
                server.sendParticles(ParticleTypes.EXPLOSION,
                        projectile.getX() + offset.x, projectile.getY() + offset.y, projectile.getZ() + offset.z,
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        return radius;
    }
}
