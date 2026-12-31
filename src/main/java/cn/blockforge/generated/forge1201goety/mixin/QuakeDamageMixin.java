package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.spell.HammerQuake;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets="com.Polarice3.Goety.common.magic.spells.geomancy.QuakingSpell", remap=false)
abstract class QuakeDamageMixin {
    @Redirect(method="spawnBlocks", at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean supreme$arc(LivingEntity victim, DamageSource source, float amount) {
        return HammerQuake.hit(victim, source, amount);
    }

    @Redirect(method="surroundTremor", at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private static boolean supreme$ring(LivingEntity victim, DamageSource source, float amount) {
        return HammerQuake.hit(victim, source, amount);
    }
}
