package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.item.FellSpearItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 让我们自己的矛在「举起/蓄力」时：① 不吃原版使用物品的 0.2 减速；② 还能续上疾跑。
 *
 * 注意：本 mixin 是 remap = false 且工程没有 refMap，所以：
 * - 不能用 @Shadow 访问 LocalPlayer 的字段（运行时会按字面名找 SRG 字段，找不到会让 Mixin 直接崩）
 * - 判断“玩家真的在往前走”不用 input.forwardImpulse，改用 getDeltaMovement() 的水平速度，
 *   这样贴墙不动时不会被强行设疾跑（撞墙时水平速度接近 0）。
 */
@Mixin(value = LocalPlayer.class, remap = false)
public class LocalPlayerFellSpearSpeedMixin {

    @ModifyConstant(method = {"m_8107_", "aiStep"}, constant = @Constant(floatValue = 0.2F), require = 0)
    private float goetySupreme$fellSpearNoSlowdown(float original) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        if (self.isUsingItem() && self.getUseItem().getItem() instanceof FellSpearItem) {
            return 1.0F;
        }
        return original;
    }

    @Inject(method = {"m_8107_", "aiStep"}, at = @At("TAIL"), require = 0)
    private void goetySupreme$fellSpearCanSprint(CallbackInfo callback) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        if (!self.isUsingItem() || !(self.getUseItem().getItem() instanceof FellSpearItem)) {
            return;
        }
        if (self.isPassenger() || self.isShiftKeyDown()) {
            return;
        }
        if (!Minecraft.getInstance().options.keySprint.isDown()) {
            return;
        }
        // 贴墙/原地举矛时水平速度接近 0，不强行开疾跑
        if (self.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4D) {
            return;
        }
        self.setSprinting(true);
    }
}
