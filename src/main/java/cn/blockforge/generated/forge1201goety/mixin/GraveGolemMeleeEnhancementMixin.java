package cn.blockforge.generated.goetysupreme.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.Polarice3.Goety.common.entities.ally.undead.GraveGolem$MeleeGoal", remap = false)
public abstract class GraveGolemMeleeEnhancementMixin {
    @Unique
    private Entity goetySupreme$golem;

    @Inject(method = "<init>", at = @At("RETURN"), require = 0)
    private void goetySupreme$rememberGolem(com.Polarice3.Goety.common.entities.ally.undead.GraveGolem golem, CallbackInfo callback) {
        this.goetySupreme$golem = golem;
    }

    @Unique
    private Entity goetySupreme$golem() {
        return this.goetySupreme$golem;
    }

    @ModifyArg(
            method = "tick",
            at = @At(value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/utils/MobUtil;makeAttackRange(DDDIII)Lnet/minecraft/world/phys/AABB;"),
            index = 3,
            require = 0)
    private int goetySupreme$smashXRadius(int vanilla) {
        Entity golem = goetySupreme$golem();
        return golem == null ? vanilla : scale(vanilla, golem);
    }

    @ModifyArg(
            method = "tick",
            at = @At(value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/utils/MobUtil;makeAttackRange(DDDIII)Lnet/minecraft/world/phys/AABB;"),
            index = 4,
            require = 0)
    private int goetySupreme$smashYRadius(int vanilla) {
        Entity golem = goetySupreme$golem();
        return golem == null ? vanilla : scale(vanilla, golem);
    }

    @ModifyArg(
            method = "tick",
            at = @At(value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/utils/MobUtil;makeAttackRange(DDDIII)Lnet/minecraft/world/phys/AABB;"),
            index = 5,
            require = 0)
    private int goetySupreme$smashZRadius(int vanilla) {
        Entity golem = goetySupreme$golem();
        return golem == null ? vanilla : scale(vanilla, golem);
    }

    @ModifyArg(
            method = "tick",
            at = @At(value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/client/particles/SmashParticleOption;<init>(Lcom/Polarice3/Goety/utils/ColorUtil;FI)V"),
            index = 1,
            require = 0)
    private float goetySupreme$smashParticleRadius(float vanilla) {
        Entity golem = goetySupreme$golem();
        return golem == null ? vanilla : (float) (vanilla * cn.blockforge.generated.goetysupreme.util.GraveSoulBoundEnhancements.scale(golem, 0.10D));
    }

    @ModifyArg(
            method = "tick",
            at = @At(value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/client/particles/SphereExplodeParticleOption;<init>(Lcom/Polarice3/Goety/utils/ColorUtil;FI)V"),
            index = 1,
            require = 0)
    private float goetySupreme$shockwaveParticleRadius(float vanilla) {
        Entity golem = goetySupreme$golem();
        return golem == null ? vanilla : (float) (vanilla * cn.blockforge.generated.goetysupreme.util.GraveSoulBoundEnhancements.scale(golem, 0.10D));
    }

    @ModifyArg(
            method = "tick",
            at = @At(value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/utils/ServerParticleUtil;circularParticles(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/particles/ParticleOptions;DDDF)V"),
            index = 5,
            require = 0)
    private float goetySupreme$groundShockwaveRadius(float vanilla) {
        Entity golem = goetySupreme$golem();
        return golem == null ? vanilla : (float) (vanilla * cn.blockforge.generated.goetysupreme.util.GraveSoulBoundEnhancements.scale(golem, 0.10D));
    }

    @Inject(method = "hurtTarget", at = @At("TAIL"), require = 0)
    private void goetySupreme$smashMagicDamage(Entity target, CallbackInfo callback) {
        Entity golem = goetySupreme$golem();
        if (golem instanceof net.minecraft.world.entity.LivingEntity living) {
            cn.blockforge.generated.goetysupreme.event.GraveSoulBindingEvents.applyBoundSmashDamage(living, target);
        }
    }

    @Unique
    private static int scale(int vanilla, Entity golem) {
        return (int) Math.ceil(vanilla * cn.blockforge.generated.goetysupreme.util.GraveSoulBoundEnhancements.scale(golem, 0.10D));
    }
}
