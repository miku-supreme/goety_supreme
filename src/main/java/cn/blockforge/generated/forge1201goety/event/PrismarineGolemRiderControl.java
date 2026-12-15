package cn.blockforge.generated.goetysupreme.event;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 海晶石巨像的骑手控制（用户 2026-12-10）：
 * <ul>
 *   <li><b>左键平A</b>：在 {@link PrismarineGolem#tick()} 里按主骑手挥手的上升沿触发，不在本类；</li>
 *   <li><b>右键充能雷暴</b>：本类接管 {@code RightClickItem/RightClickBlock}，主骑手骑着巨像时
 *       调用 {@link PrismarineGolem#tryRiderThunder()} 并取消原交互。</li>
 * </ul>
 *
 * <p>只认 {@link PrismarineGolem#getControllingPassenger()} 拿到的主骑手，第二位乘客不触发。
 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class PrismarineGolemRiderControl {

    private PrismarineGolemRiderControl() {
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (tryRiderThunder(event.getEntity())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (tryRiderThunder(event.getEntity())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static boolean tryRiderThunder(Player player) {
        if (player.level().isClientSide()) {
            return false;
        }
        // 只在「空手」右键时接管（用户 2026-12-10）：两只手都没拿物品才算空手，
        // 手上有东西就照原版的物品使用/方块交互走，避免骑乘时被雷暴抢掉。
        if (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty()) {
            return false;
        }
        if (!(player.getVehicle() instanceof PrismarineGolem golem)) {
            return false;
        }
        if (golem.getControllingPassenger() != player) {
            return false;
        }
        return golem.tryRiderThunder();
    }
}
