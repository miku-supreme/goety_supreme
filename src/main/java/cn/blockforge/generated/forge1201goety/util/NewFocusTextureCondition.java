package cn.blockforge.generated.goetysupreme.util;

import com.google.gson.JsonObject;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.compat.GoetyCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

/**
 * 配方条件：只有 Goety ≥ 2.5.61.1（胄行聚晶用新贴图的版本）才加载对应配方。
 *
 * <p>背景：Goety 的 {@code CursedInfuserRecipeSerializer} 遇到未知物品会直接抛
 * {@code IllegalStateException}，而不是跳过配方。旧版本里 {@code haunted_armor_focus_alt}
 * 不注册，如果还用普通配方引用它，整个数据包会加载失败（游戏进安全模式）。
 * 所以双向转化配方必须用 {@code forge:conditional} 包起来，条件就是这个类。
 */
public final class NewFocusTextureCondition implements ICondition {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "new_focus_texture");

    public static final NewFocusTextureCondition INSTANCE = new NewFocusTextureCondition();

    private NewFocusTextureCondition() {
    }

    @Override
    public boolean test(IContext context) {
        return GoetyCompat.hasNewFocusTexture();
    }

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    /** 在 mod 构造期注册（数据包加载早于配方解析）。 */
    public static void register() {
        CraftingHelper.register(new Serializer());
    }

    public static final class Serializer implements IConditionSerializer<NewFocusTextureCondition> {

        @Override
        public void write(JsonObject json, NewFocusTextureCondition value) {
            // 无条件参数
        }

        @Override
        public NewFocusTextureCondition read(JsonObject json) {
            return INSTANCE;
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    }
}
