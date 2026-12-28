package cn.blockforge.generated.goetysupreme.util;

import com.Polarice3.Goety.api.items.magic.IWand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.common.ToolActions;

public final class GoetyStaffGuard {

    public static boolean isGoetyStaff(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof IWand;
    }

    /** 右键会依次尝试两只手。副手准备格挡或施法时，两次都跳过手部赠送，护甲照常处理。 */
    public static boolean blocksHandGift(EquipmentSlot slot, ItemStack offhand) {
        if (slot == null || slot.getType() != EquipmentSlot.Type.HAND || offhand.isEmpty()) {
            return false;
        }
        return isGoetyStaff(offhand) || offhand.getItem() instanceof ShieldItem
                || offhand.canPerformAction(ToolActions.SHIELD_BLOCK)
                || offhand.getUseAnimation() == UseAnim.BLOCK;
    }

    private GoetyStaffGuard() {
    }
}
