package cn.blockforge.generated.goetysupreme.mixin;

import com.Polarice3.Goety.common.items.armor.CursedPaladinArmor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import cn.blockforge.generated.goetysupreme.util.HauntedArmorDressing;
import cn.blockforge.generated.goetysupreme.util.LegacyArmorSkins;

/**
 * 诅咒圣骑士盔甲的「旧版材质」客户端切换，逻辑与
 * {@link CursedKnightLegacyArmorTextureMixin} 完全一致：
 * 无名套（{@code cursed_paladin_*}）同样是旧贴图胄行聚晶召出来的那一只才换旧图。
 */
@Mixin(value = CursedPaladinArmor.class, remap = false)
public abstract class CursedPaladinLegacyArmorTextureMixin {

    @Inject(method = "getArmorTexture", at = @At("HEAD"), cancellable = true, require = 0)
    private void goetySupreme$legacyPaladinArmorTexture(ItemStack stack, Entity entity,
            EquipmentSlot slot, String layer, CallbackInfoReturnable<String> callback) {
        if (HauntedArmorDressing.isLegacyArmorSkin(stack)) {
            callback.setReturnValue(LegacyArmorSkins.paladin(slot));
        }
    }
}
