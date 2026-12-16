package cn.blockforge.generated.goetysupreme.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 只扩展基座判断，不把联动仆从变成其他所有 Goety 机制中的 IGolem。 */
@Pseudo
@Mixin(targets = "com.Polarice3.Goety.common.blocks.entities.PlinthHooks", remap = false)
public abstract class GoetyPlinthMixin {
    @Inject(method = "canRest", at = @At("RETURN"), cancellable = true, remap = false)
    private static void supreme$allowGolem(Entity entity, CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValueZ() || entity == null) return;
        var id = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (id == null || !"goety_supreme".equals(id.getNamespace())) return;
        switch (id.getPath()) {
            case "iron_golem_servant", "snow_golem_servant", "icy_golem", "abominable_snow_golem_servant",
                    "mutant_snow_golem_servant", "magma_golem", "furnace_golem", "prison_golem", "coal_golem",
                    "prismarine_golem", "prismarine_soldier", "iron_teeth_servant", "second_rounder_animated_armor_servant"
                    -> result.setReturnValue(true);
        }
    }
}
