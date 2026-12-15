package cn.blockforge.generated.goetysupreme.event;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.VitalityPumpkinConstructions;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 海晶石士兵的建造触发（用户口径 2026-12-12）。
 *
 * <p>原来靠「放活力南瓜头」自动检测、中间方块是海晶核心；
 * 现在改成：<b>中间放海晶灯，手持海洋之心右键海晶灯</b>激活制作。
 * 海洋之心<b>不消耗</b>，所以这里既不 shrink 也不判断数量。
 *
 * <p>照 {@link PrismarineGolemMoldTrigger} 的写法：事件里只做「手持物 + 点击方块」的粗筛，
 * 真正的结构判定在 {@link VitalityPumpkinConstructions#tryBuildPrismarineSoldier}。
 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class PrismarineSoldierBuildTrigger {

    private PrismarineSoldierBuildTrigger() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !stack.is(Items.HEART_OF_THE_SEA)) {
            return;
        }
        if (!level.getBlockState(event.getPos()).is(Blocks.SEA_LANTERN)) {
            return;
        }
        if (VitalityPumpkinConstructions.tryBuildPrismarineSoldier(level, event.getPos(), event.getEntity())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }
}
