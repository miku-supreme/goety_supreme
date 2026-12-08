package cn.blockforge.generated.goetysupreme.event;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.item.FellSpearItem;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 让矛在「任意载具」上都能右键起手，而不是只兼容原版马。
 *
 * <p>背景：不少坐骑的 {@code mobInteract} 会在「已经骑着它、手上拿的不是魔杖」时执行
 * 上马/换人并返回 {@code SUCCESS}，右键就被它吃掉了，矛的 {@code use()} 根本没机会跑。
 * 例：Goety 的 {@code AllyTrampler#mobInteract}（骑乘分支 {@code doPlayerRide} + SUCCESS）。
 * 原版马只是恰好因为 {@code AbstractHorse} 在骑乘时返回 {@code PASS} 才没事。</p>
 *
 * <p>做法：右键「自己的根载具」且手持矛时，取消坐骑交互并手动 {@code use()} 起手。
 * 不针对任何具体坐骑类型，不碰载具实现，也不用 mixin。</p>
 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class FellSpearRideInteractEvents {

    private FellSpearRideInteractEvents() {
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof FellSpearItem)) {
            return;
        }
        if (!player.isPassenger()) {
            return;
        }
        Entity root = player.getRootVehicle();
        if (root == null || root != event.getTarget()) {
            return;
        }
        // 跳过坐骑的 mobInteract，直接让矛起手；cancel 后 Player#interactOn 会直接返回，
        // 坐骑的上马/换人逻辑不会执行，物品 use 也不会被重复调用。
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        stack.use(event.getLevel(), player, event.getHand());
    }
}
