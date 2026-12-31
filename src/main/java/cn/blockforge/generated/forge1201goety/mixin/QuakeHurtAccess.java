package cn.blockforge.generated.goetysupreme.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value=LivingEntity.class, remap=false)
public interface QuakeHurtAccess {
    @Accessor("f_20898_") float supreme$lastHit();
    @Accessor("f_20898_") void supreme$lastHit(float amount);
}
