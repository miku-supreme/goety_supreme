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
    @Inject(method="rest",at=@At("RETURN"),require=0,remap=false)
    private static void supreme$onRest(net.minecraft.world.entity.Mob mob,
            @org.spongepowered.asm.mixin.injection.Coerce Object plate,CallbackInfoReturnable<Boolean> result){
        if(result.getReturnValueZ())cn.blockforge.generated.goetysupreme.compat.PlinthReturnCompat.onRest(mob);
    }
    @Inject(method = "tryBindToPlinth", at = @At("RETURN"), remap = false, require = 0)
    private static void supreme$onBind(net.minecraft.world.item.ItemStack stack,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.LivingEntity entity,
            CallbackInfoReturnable<net.minecraft.world.InteractionResult> result) {
        if (result.getReturnValue() == net.minecraft.world.InteractionResult.SUCCESS
                && entity instanceof net.minecraft.world.entity.Mob mob && !mob.level().isClientSide) {
            cn.blockforge.generated.goetysupreme.compat.PlinthReturnCompat.onBound(mob, player);
        }
    }

    @Inject(method = "canRest", at = @At("RETURN"), cancellable = true, remap = false)
    private static void supreme$allowGolem(Entity entity, CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValueZ() || entity == null) return;
        var id = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (id == null || !"goety_supreme".equals(id.getNamespace())) return;
        if(cn.blockforge.generated.goetysupreme.compat.PlinthReturnCompat.eligible(id.getPath()))result.setReturnValue(true);
    }
}
