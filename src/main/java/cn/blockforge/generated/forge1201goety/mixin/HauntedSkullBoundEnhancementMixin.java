package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.GraveSoulBoundEnhancements;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.Polarice3.Goety.common.entities.projectiles.HauntedSkullProjectile", remap = false)
public abstract class HauntedSkullBoundEnhancementMixin {
    @Inject(method = "<init>(Lnet/minecraft/world/entity/LivingEntity;DDDLnet/minecraft/world/level/Level;)V",
            at = @At("RETURN"), require = 1)
    private void goetySupreme$accelerate(LivingEntity shooter, double xPower, double yPower, double zPower,
            Level level, CallbackInfo callback) {
        double scale = GraveSoulBoundEnhancements.scale(shooter, 0.20D);
        if (scale == 1.0D) {
            return;
        }
        // 父构造会归一化方向；必须在其完成后放大真实加速度和初始速度。
        AbstractHurtingProjectile projectile = (AbstractHurtingProjectile) (Object) this;
        projectile.xPower *= scale;
        projectile.yPower *= scale;
        projectile.zPower *= scale;
        projectile.setDeltaMovement(projectile.getDeltaMovement().scale(scale));
    }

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
                : (float) (vanilla * GraveSoulBoundEnhancements.scale(owner, 0.25D));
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
