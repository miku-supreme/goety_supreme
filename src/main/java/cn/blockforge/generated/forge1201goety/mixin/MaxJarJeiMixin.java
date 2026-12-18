package cn.blockforge.generated.goetysupreme.mixin;

import com.Polarice3.Goety.common.items.revive.SoulJar;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** 只给 JEI 基座槽构造带类型的样品，不向真实配方的部分 NBT 谓词追加外观条件。 */
@Pseudo
@Mixin(targets="com.Polarice3.Goety.compat.jei.ModRitualCategory",remap=false)
public abstract class MaxJarJeiMixin {
    @ModifyArg(method="setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lcom/Polarice3/Goety/common/crafting/RitualRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V",
            at=@At(value="INVOKE",ordinal=1,target="Lmezz/jei/api/gui/builder/IRecipeSlotBuilder;addIngredients(Lnet/minecraft/world/item/crafting/Ingredient;)Lmezz/jei/api/gui/builder/IIngredientAcceptor;"),
            index=0,require=0,remap=false)
    private Ingredient supreme$jarPreview(Ingredient input) {
        if (!(input instanceof net.minecraftforge.common.crafting.PartialNBTIngredient)) return input;
        var stacks=input.getItems();
        if(stacks.length!=1 || stacks[0].getTag()==null)return input;
        String stored=stacks[0].getTag().getCompound("entity").getString("entity");
        String jar=switch(stored){
            case "goety:drowned_necromancer_servant", "goety:wither_necromancer_servant" -> "goety:soul_jar";
            case "goetyominous:storm_necromancer_servant" -> "goetyominous:storm_soul_jar";
            case "goetyawaken:wraith_necromancer_servant" -> "goetyawaken:wraith_necromancer_soul_jar";
            case "goetyawaken:parched_necromancer_servant" -> "goetyawaken:parched_necromancer_soul_jar";
            case "goety_supreme:reaper_necromancer_servant" -> "goety_supreme:reaper_soul_jar";
            default -> null;
        };
        if(jar==null || !jar.equals(String.valueOf(ForgeRegistries.ITEMS.getKey(stacks[0].getItem()))))return input;
        var type=ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation.tryParse(stored));
        if(type==null)return input;
        var sample=stacks[0].copy();
        if(stored.equals("goety:drowned_necromancer_servant"))SoulJar.setDrowned(sample);
        if(stored.equals("goety:wither_necromancer_servant"))SoulJar.setWither(sample);
        sample.setHoverName(Component.translatable(sample.getDescriptionId()).append(" · ").append(type.getDescription()));
        return Ingredient.of(sample);
    }
}
