package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.WarlordHellfireSlash;
import cn.blockforge.generated.goetysupreme.util.WitherWarlordHelmetEffects;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 风刃聚晶：凋灵战盔 + 下界魔杖时，改发狱火剑气而非风刃，基础伤害 10、吃 potency 附魔（用户 2026-12-09）。
 */
@Mixin(targets = "com.Polarice3.Goety.common.magic.spells.wind.RazorWindSpell", remap = false)
public abstract class GoetyRazorWindHellfireMixin {

    @Inject(method = "SpellResult", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void goetySupreme$replaceWithHellfireSlash(ServerLevel level, LivingEntity caster, ItemStack staff,
            SpellStat spellStat, CallbackInfo callback) {
        if (!WitherWarlordHelmetEffects.isNetherWand(staff)
                || !WitherWarlordHelmetEffects.wearingHelmInHeadSlot(caster)) {
            return;
        }
        // 基础伤害 10 + potency（照 RazorWindSpell 的 potency 算法：spellStat.potency + 附魔 potency）。
        float damage = 10.0F + spellStat.getPotency();
        if (WandUtil.enchantedFocus(caster)) {
            damage += WandUtil.getPotencyLevel(caster);
        }
        Vec3 dir = caster.getLookAngle();
        Vec3 origin = caster.getEyePosition();
        WarlordHellfireSlash slash = new WarlordHellfireSlash(level, caster);
        slash.setFixedDamage(damage);
        slash.setPos(origin.x, origin.y, origin.z);
        slash.shoot(dir.x, dir.y, dir.z, (float) WarlordHellfireSlash.SPEED, 0.0F);
        level.addFreshEntity(slash);
        callback.cancel();
    }
}
