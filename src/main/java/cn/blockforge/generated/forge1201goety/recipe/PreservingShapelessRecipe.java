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

import cn.blockforge.generated.goetysupreme.GeneratedMod;

/**
 * 无形合成，但「催化剂」不消耗。
 *
 * <p>原版 {@code crafting_shapeless} 会把所有材料一起吃掉；凌翅尖牙的两条合成要求
 * 「瓦解聚晶 / 贤者之石当催化剂，合成后返还」。原版 1.20.1 没有这种配方类型
 * （{@code hasCraftingRemainingItem} 是物品级行为，改了会影响所有用到该物品的配方），
 * 所以这里单独开一个配方类型：解析照抄原版 shapeless，只在 {@link #getRemainingItems}
 * 里把未消耗材料留下。旧配方未声明 {@code consume} 时，仍按旧行为消耗尖牙；新配方可用
 * {@code consume} 指定实际消耗的材料。</p>
 */
public class PreservingShapelessRecipe extends ShapelessRecipe {

    @javax.annotation.Nullable
    private final Ingredient consumedIngredient;

    public PreservingShapelessRecipe(ResourceLocation id, String group,
            CraftingBookCategory category, ItemStack result, NonNullList<Ingredient> ingredients) {
        this(id, group, category, result, ingredients, null);
    }

    public PreservingShapelessRecipe(ResourceLocation id, String group,
            CraftingBookCategory category, ItemStack result, NonNullList<Ingredient> ingredients,
            @javax.annotation.Nullable Ingredient consumedIngredient) {
        super(id, group, category, result, ingredients);
        this.consumedIngredient = consumedIngredient;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> remaining =
                NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            // 未声明 consume 时沿用旧行为：消耗尖牙，其它材料原样返还。
            boolean consumed = this.consumedIngredient == null
                    ? stack.getItem() == GeneratedMod.SOAR_WING_FANG.get()
                    : this.consumedIngredient.test(stack);
            if (consumed) {
                continue;
            }
            // 新式配方只返还一个催化剂，工作台随后会扣除各输入材料的一件。
            // 旧配方保留原有整栈返还语义，确保现有两条尖牙配方行为不变。
            if (this.consumedIngredient == null) {
                remaining.set(i, stack.copy());
            } else {
                remaining.set(i, stack.copyWithCount(1));
            }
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
            Ingredient consumedIngredient = json.has("consume")
                    ? Ingredient.fromJson(json.get("consume")) : null;
            return new PreservingShapelessRecipe(id, base.getGroup(), base.category(),
                    base.getResultItem(RegistryAccess.EMPTY), base.getIngredients(), consumedIngredient);
        }

        @Override
        public PreservingShapelessRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            ShapelessRecipe base = RecipeSerializer.SHAPELESS_RECIPE.fromNetwork(id, buffer);
            Ingredient consumedIngredient = buffer.readBoolean() ? Ingredient.fromNetwork(buffer) : null;
            return new PreservingShapelessRecipe(id, base.getGroup(), base.category(),
                    base.getResultItem(RegistryAccess.EMPTY), base.getIngredients(), consumedIngredient);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, PreservingShapelessRecipe recipe) {
            RecipeSerializer.SHAPELESS_RECIPE.toNetwork(buffer, recipe);
            buffer.writeBoolean(recipe.consumedIngredient != null);
            if (recipe.consumedIngredient != null) {
                recipe.consumedIngredient.toNetwork(buffer);
            }
        }
    }
}
