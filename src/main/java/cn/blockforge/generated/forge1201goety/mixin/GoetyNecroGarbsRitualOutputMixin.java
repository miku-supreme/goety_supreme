package cn.blockforge.generated.goetysupreme.mixin;

import com.Polarice3.Goety.common.crafting.RitualRecipe;
import com.Polarice3.Goety.common.ritual.Ritual;
import com.Polarice3.Goety.common.ritual.CraftItemRitual;
import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 死灵法袍/王冠仪式产出多件时补齐祭坛槽位。
 *
 * <p><b>为什么不拦截 {@code insertItem}</b>：旧实现用 {@code @Redirect} 替换了
 * {@code CraftItemRitual.finish} 里的 {@code IItemHandler.insertItem(int, ItemStack, boolean)}。
 * 这会让注入器看到的参数列表变成 {@code (IItemHandler, int, ItemStack, boolean)}，
 * 于是 RevelationFix 的 {@code CraftRitualMixin}、AssaultExpansion 的
 * {@code CraftItemRitualRobeMixin} / {@code RoyalSummonsRitualMixin} 里那些
 * {@code @ModifyArg(index = 1)}（原本正对 ItemStack）全部指向了 int，启动即崩
 * （用户 2026-12-08 反馈的 {@code Specified index 1 for @ModifyArg is invalid}）。
 *
 * <p>现在改成：不动 {@code insertItem}，只在 {@code finish} 结束后检查祭坛 slot 0，
 * 把配方要求的数量补齐（{@code necro_crown} / {@code necro_cape} 都是 count 2）。
 * 效果与原来一致（产物留在祭坛上、由玩家手点取下），但与其他 mod 的注入完全兼容。
 */
@Mixin(value = CraftItemRitual.class, remap = false)
public abstract class GoetyNecroGarbsRitualOutputMixin {

    private static final ResourceLocation NECRO_CAPE_RECIPE =
            ResourceLocation.fromNamespaceAndPath("goety_supreme", "ritual_necro_cape");
    private static final ResourceLocation NECRO_CROWN_RECIPE =
            ResourceLocation.fromNamespaceAndPath("goety_supreme", "ritual_necro_crown");

    private static final ResourceLocation NECRO_CAPE_ITEM =
            ResourceLocation.fromNamespaceAndPath("goety", "necro_cape");
    private static final ResourceLocation NECRO_CROWN_ITEM =
            ResourceLocation.fromNamespaceAndPath("goety", "necro_crown");

    /** 两个配方都是 count 2。 */
    private static final int WANTED = 2;

    private boolean goetySupreme$targetRecipe;

    @Inject(
            method = "finish(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"),
            remap = false)
    private void goetySupreme$beginFinish(Level world, BlockPos blockPos,
                                           DarkAltarBlockEntity altar, Player player,
                                           ItemStack activationItem, CallbackInfo ci) {
        RitualRecipe recipe = ((Ritual) (Object) this).getRecipe();
        this.goetySupreme$targetRecipe = recipe != null && (
                NECRO_CAPE_RECIPE.equals(recipe.getId())
                        || NECRO_CROWN_RECIPE.equals(recipe.getId()));
    }

    @Inject(
            method = "finish(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("RETURN"),
            remap = false)
    private void goetySupreme$topUpOutput(Level world, BlockPos blockPos,
                                           DarkAltarBlockEntity altar, Player player,
                                           ItemStack activationItem, CallbackInfo ci) {
        if (!this.goetySupreme$targetRecipe) {
            return;
        }
        this.goetySupreme$targetRecipe = false;
        RitualRecipe recipe = ((Ritual) (Object) this).getRecipe();
        if (recipe == null) {
            return;
        }
        ResourceLocation productId = NECRO_CROWN_RECIPE.equals(recipe.getId())
                ? NECRO_CROWN_ITEM : NECRO_CAPE_ITEM;
        Item product = ForgeRegistries.ITEMS.getValue(productId);
        if (product == null || altar == null) {
            return;
        }
        ItemStackHandler handler = altar.itemStackHandler.orElse(null);
        boolean placed = false;
        if (handler != null) {
            ItemStack slot = handler.getStackInSlot(0);
            if (!slot.isEmpty() && slot.is(product)) {
                // 原版 insertItem 只会插进 1 个（受 maxStackSize 限制），这里补到配方数量。
                if (slot.getCount() < WANTED) {
                    ItemStack merged = slot.copy();
                    merged.setCount(WANTED);
                    handler.setStackInSlot(0, merged);
                }
                placed = true;
            }
        }
        if (!placed) {
            // 槽位被别的物品占了：产物留在祭坛上方，不直接进玩家背包。
            Ritual ritual = (Ritual) (Object) this;
            for (int i = 0; i < WANTED; ++i) {
                ritual.dropResult(world, blockPos, altar, player, new ItemStack(product));
            }
        }
    }
}
