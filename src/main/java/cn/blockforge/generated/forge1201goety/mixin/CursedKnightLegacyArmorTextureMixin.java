package cn.blockforge.generated.goetysupreme.mixin;

import com.Polarice3.Goety.common.items.armor.CursedKnightArmor;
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
 * 诅咒骑士盔甲的「旧版材质」客户端切换。
 *
 * <p>Goety 原实现（{@code CursedKnightArmor#getArmorTexture}，2.5.61.0 字节码里也只有这两条路径）
 * 固定返回 {@code goety:textures/models/armor/cursed_knight_armor(_layer).png}，没有任何 NBT / 变体开关。
 * 这里在该方法入口判断这件盔甲是不是由旧贴图胄行聚晶召出来的那套
 * （{@link HauntedArmorDressing#LEGACY_ARMOR_TAG}），是就换成我们自己命名空间下的旧版贴图。
 *
 * <p>方法形参里带 {@code ItemStack}，所以按「每一件装备」切换是合法的；
 * 别的召唤路径不会写这个标记，外观完全不变。
 */
@Mixin(value = CursedKnightArmor.class, remap = false)
public abstract class CursedKnightLegacyArmorTextureMixin {

    @Inject(method = "getArmorTexture", at = @At("HEAD"), cancellable = true, require = 0)
    private void goetySupreme$legacyKnightArmorTexture(ItemStack stack, Entity entity,
            EquipmentSlot slot, String layer, CallbackInfoReturnable<String> callback) {
        if (HauntedArmorDressing.isLegacyArmorSkin(stack)) {
            callback.setReturnValue(LegacyArmorSkins.knight(slot));
        }
    }
}
