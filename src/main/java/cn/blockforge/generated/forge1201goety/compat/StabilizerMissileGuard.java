package cn.blockforge.generated.goetysupreme.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import cn.blockforge.generated.goetysupreme.entity.SedimentSoulStabilizerServant;

@Mod.EventBusSubscriber(modid="goety_supreme")
public final class StabilizerMissileGuard {
    private StabilizerMissileGuard() {}
    @SubscribeEvent public static void onImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity victim)) return;
        var projectile=event.getProjectile();
        if (!"jerotesvillage:sediment_missile".equals(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(projectile.getType())))) return;
        if (projectile.getOwner() instanceof SedimentSoulStabilizerServant unit
                && (victim==unit || victim==unit.getTrueOwner() || unit.isAlliedTo(victim) || !unit.canAttack(victim))) event.setCanceled(true);
    }
}
