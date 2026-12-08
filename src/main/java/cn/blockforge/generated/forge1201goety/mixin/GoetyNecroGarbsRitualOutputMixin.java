package cn.blockforge.generated.goetysupreme.mixin;

import com.Polarice3.Goety.common.crafting.RitualRecipe;
import com.Polarice3.Goety.common.ritual.Ritual;
import com.Polarice3.Goety.common.ritual.CraftItemRitual;
import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CraftItemRitual.class, remap = false)
public abstract class GoetyNecroGarbsRitualOutputMixin {
    private static final ResourceLocation NECRO_CAPE_RECIPE =
            ResourceLocation.fromNamespaceAndPath("goety_supreme", "ritual_necro_cape");
    private static final ResourceLocation NECRO_CROWN_RECIPE =
            ResourceLocation.fromNamespaceAndPath("goety_supreme", "ritual_necro_crown");

    private boolean goetySupreme$targetRecipe;
    private ItemStack goetySupreme$remainder = ItemStack.EMPTY;
    private Level goetySupreme$world;
    private BlockPos goetySupreme$blockPos;
    private DarkAltarBlockEntity goetySupreme$altar;
    private Player goetySupreme$player;

    @Inject(
            method = "finish(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"),
            remap = false)
    private void goetySupreme$beginFinish(Level world, BlockPos blockPos,
                                           DarkAltarBlockEntity altar, Player player,
                                           ItemStack activationItem, CallbackInfo ci) {
        Ritual ritual = (Ritual) (Object) this;
        RitualRecipe recipe = ritual.getRecipe();
        ResourceLocation recipeId = recipe.getId();
        this.goetySupreme$targetRecipe = NECRO_CAPE_RECIPE.equals(recipeId)
                || NECRO_CROWN_RECIPE.equals(recipeId);
        this.goetySupreme$remainder = ItemStack.EMPTY;
        this.goetySupreme$world = world;
        this.goetySupreme$blockPos = blockPos;
        this.goetySupreme$altar = altar;
        this.goetySupreme$player = player;
    }

    @Redirect(
            method = "finish(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraftforge/items/IItemHandler;insertItem(ILnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/item/ItemStack;",
                    remap = false),
            remap = false)
    private ItemStack goetySupreme$captureRemainder(IItemHandler handler, int slot,
                                                      ItemStack stack, boolean simulate) {
        ItemStack remainder = handler.insertItem(slot, stack, simulate);
        if (this.goetySupreme$targetRecipe && !remainder.isEmpty()) {
            this.goetySupreme$remainder = remainder;
        }
        return remainder;
    }

    @Inject(
            method = "finish(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("RETURN"),
            remap = false)
    private void goetySupreme$dropRemainder(Level world, BlockPos blockPos,
                                             DarkAltarBlockEntity altar, Player player,
                                             ItemStack activationItem, CallbackInfo ci) {
        if (this.goetySupreme$targetRecipe && !this.goetySupreme$remainder.isEmpty()) {
            ItemStack remainder = this.goetySupreme$remainder;
            // 用户口径（2026-12-07）：多余产物不要直接塞玩家背包，要留在祭坛上，
            // 玩家手点祭坛取下时再进背包。祭坛只有 1 个槽（getSlotLimit=64，
            // 但受 maxStackSize 限制），所以这里绕过 ItemStackHandler 的 stack 上限，
            // 直接把同物品的 count 合并进槽位；取走时 removeItem 会一次性 extract 全部。
            boolean placed = false;
            if (altar != null) {
                // 用具体类型 ItemStackHandler：IItemHandler 接口没有 setStackInSlot。
                net.minecraftforge.items.ItemStackHandler handler = altar.itemStackHandler.orElse(null);
                if (handler != null) {
                    ItemStack inSlot = handler.getStackInSlot(0);
                    if (inSlot.isEmpty()) {
                        handler.setStackInSlot(0, remainder.copy());
                        placed = true;
                    } else if (ItemStack.isSameItemSameTags(inSlot, remainder)) {
                        ItemStack merged = inSlot.copy();
                        merged.setCount(inSlot.getCount() + remainder.getCount());
                        handler.setStackInSlot(0, merged);
                        placed = true;
                    }
                }
            }
            if (!placed) {
                // 兜底（槽位被别的物品占了）：仍然留在祭坛上方，不直接进背包。
                Ritual ritual = (Ritual) (Object) this;
                while (!remainder.isEmpty()) {
                    int count = Math.min(remainder.getCount(), remainder.getMaxStackSize());
                    ritual.dropResult(this.goetySupreme$world, this.goetySupreme$blockPos,
                            this.goetySupreme$altar, this.goetySupreme$player,
                            remainder.split(count));
                }
            }
        }
        this.goetySupreme$targetRecipe = false;
        this.goetySupreme$remainder = ItemStack.EMPTY;
        this.goetySupreme$world = null;
        this.goetySupreme$blockPos = null;
        this.goetySupreme$altar = null;
        this.goetySupreme$player = null;
    }
}
