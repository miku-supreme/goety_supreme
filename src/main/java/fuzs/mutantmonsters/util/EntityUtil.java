package fuzs.mutantmonsters.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class EntityUtil {
    private EntityUtil() {
    }

    public static void sendParticlePacket(Entity entity,
            net.minecraft.core.particles.ParticleOptions options, int radius) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public static void sendPlayerVelocityPacket(Entity entity) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public static void sendMetadataPacket(Entity entity) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public static void disableShield(LivingEntity livingEntity, int ticks) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public static void stunRavager(LivingEntity livingEntity) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public static Entity convertMobWithNBT(LivingEntity source,
            net.minecraft.world.entity.EntityType<?> targetType, boolean copyEquipment) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public static float getHeadAngle(LivingEntity livingEntity, double x, double z) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }
}
