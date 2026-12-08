package cn.blockforge.generated.goetysupreme.recipe;

import com.google.gson.JsonObject;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraftforge.common.crafting.IShapedRecipe;
import net.minecraftforge.registries.ForgeRegistries;

import cn.blockforge.generated.goetysupreme.GeneratedMod;

/**
 * 无形合成，但「催化剂」不消耗。
 *
 * <p>原版 {@code crafting_shapeless} 会把所有材料一起吃掉；凌翅尖牙的两条合成要求
 * 「瓦解聚晶 / 贤者之石当催化剂，合成后返还」。原版 1.20.1 没有这种配方类型
 * （{@code hasCraftingRemainingItem} 是物品级行为，改了会影响所有用到该物品的配方），
 * 所以这里单独开一个配方类型：解析照抄原版 shapeless，只在 {@link #getRemainingItems}
 * 里把除尖牙以外的材料原样留下。</p>
 */
public class PreservingShapelessRecipe extends ShapelessRecipe {

    public PreservingShapelessRecipe(ResourceLocation id, String group,
            CraftingBookCategory category, ItemStack result, NonNullList<Ingredient> ingredients) {
        super(id, group, category, result, ingredients);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> remaining =
                NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        ItemStack catalyst = new ItemStack(GeneratedMod.SOAR_WING_FANG.get());
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            // 尖牙是真正被吃掉的那个，其它材料（聚晶 / 贤者之石）返还。
            if (stack.getItem() == catalyst.getItem()) {
                continue;
            }
            remaining.set(i, stack.copy());
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return GeneratedMod.PRESERVING_SHAPELESS.get();
    }

    /** 解析照抄原版 shapeless，构造时换成 {@link PreservingShapelessRecipe}。 */
    public static class Serializer implements RecipeSerializer<PreservingShapelessRecipe> {

        @Override
        public PreservingShapelessRecipe fromJson(ResourceLocation id, JsonObject json) {
            ShapelessRecipe base = RecipeSerializer.SHAPELESS_RECIPE.fromJson(id, json);
            return new PreservingShapelessRecipe(id, base.getGroup(), base.category(),
                    base.getResultItem(RegistryAccess.EMPTY), base.getIngredients());
        }

        @Override
        public PreservingShapelessRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            ShapelessRecipe base = RecipeSerializer.SHAPELESS_RECIPE.fromNetwork(id, buffer);
            return new PreservingShapelessRecipe(id, base.getGroup(), base.category(),
                    base.getResultItem(RegistryAccess.EMPTY), base.getIngredients());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, PreservingShapelessRecipe recipe) {
            RecipeSerializer.SHAPELESS_RECIPE.toNetwork(buffer, recipe);
        }
    }
}
