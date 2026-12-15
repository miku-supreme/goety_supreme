package cn.blockforge.generated.goetysupreme.event;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.magic.construct.PrismarineGolemMold;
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
 * 右键海晶核心 → 检查海晶石巨像模具 → 生成海晶石巨像。
 *
 * <p>照 {@code CoalGolemMoldTrigger} 的写法：手上是活力核心（{@code goety:animation_core}）
 * 且右键海晶核心才触发，真正的判定都在 {@link PrismarineGolemMold#spawnServant} 里。
 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class PrismarineGolemMoldTrigger {

    private static final PrismarineGolemMold MOLD = new PrismarineGolemMold();

    private static final ResourceLocation ANIMATION_CORE_ID =
            ResourceLocation.fromNamespaceAndPath("goety", "animation_core");

    private PrismarineGolemMoldTrigger() {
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
        if (!state.is(GeneratedMod.PRISMARINE_CORE_BLOCK.get())) {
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
