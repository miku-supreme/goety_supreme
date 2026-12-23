package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ExperienceOrb.class, remap = false)
abstract class ExperienceOrbMendingMixin {
    @Inject(method = {"m_8119_", "tick"}, at = @At("TAIL"), require = 1, remap = false)
    private void goetySupreme$repairServantEquipment(CallbackInfo ci) {
        ExperienceOrb orb = (ExperienceOrb) (Object) this;
        if (!(orb.level() instanceof ServerLevel level) || orb.isRemoved()) {
            return;
        }
        for (PlayerMobServant servant : level.getEntitiesOfClass(
                PlayerMobServant.class, orb.getBoundingBox().inflate(1.1D))) {
            servant.tryPickupMendingOrb(orb);
            if (orb.isRemoved()) return;
        }
    }
}
