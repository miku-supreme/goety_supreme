package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.PrismarineArmorSetBonus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 在远古守卫者脉冲筛选阶段排除套装玩家，避免先施加再清除其他来源的疲劳。 */
@Mixin(MobEffectUtil.class)
public abstract class ElderFatigueMixin {
    @Inject(method={"lambda$addEffectToPlayersAround$0","m_267556_"},at=@At("HEAD"),cancellable=true,remap=false)
    private static void supreme$skipFatigue(Entity source, Vec3 center, double range, MobEffect effect,
            MobEffectInstance instance, int threshold, ServerPlayer player, CallbackInfoReturnable<Boolean> result) {
        if (source instanceof ElderGuardian && effect == MobEffects.DIG_SLOWDOWN
                && PrismarineArmorSetBonus.fullSet(player)) result.setReturnValue(false);
    }
}
