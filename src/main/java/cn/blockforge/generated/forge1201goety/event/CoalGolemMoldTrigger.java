package cn.blockforge.generated.goetysupreme.event;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.magic.construct.CoalGolemMold;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 右键强化高炉 → 检查煤炭傀儡模具 → 生成煤炭傀儡。
 *
 * <p>Goety 的 {@code AnimationCore} 只认 {@code GolemType} 里登记的方块（红石块等），
 * 强化高炉不在那张表里，所以这里自己挂一个右键事件。
 *
 * <p>真正的判定（结构、战争卷轴研究、数量上限）都在 {@link CoalGolemMold#spawnServant} 里，
 * 这里只负责把「右键强化高炉」这个动作接进去。
 *
 * <p>物品判定照本工程 {@code GolemConstructionEvents#onRightClickBlock} 的写法：
 * 先看手上是不是活力核心（{@code goety:animation_core}），不是就直接退出。
 * Goety 的 {@code AnimationCore#useOn} 本身就是物品驱动，不判物品的话黑书之类也能激活并消耗一个。
 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class CoalGolemMoldTrigger {

    private static final CoalGolemMold MOLD = new CoalGolemMold();

    private static final ResourceLocation ANIMATION_CORE_ID =
            ResourceLocation.fromNamespaceAndPath("goety", "animation_core");

    private CoalGolemMoldTrigger() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !isAnimationCore(stack)) {
            return;
        }
        BlockState state = level.getBlockState(event.getPos());
        if (!state.is(GeneratedMod.REINFORCED_BLAST_FURNACE_BLOCK.get())) {
            return;
        }
        if (MOLD.spawnServant(event.getEntity(), stack, level, event.getPos())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static boolean isAnimationCore(ItemStack stack) {
        Item core = BuiltInRegistries.ITEM.get(ANIMATION_CORE_ID);
        return core != null && stack.is(core);
    }
}
