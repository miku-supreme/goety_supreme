package cn.blockforge.generated.goetysupreme.event;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.compat.GoetyCompat;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 胄行聚晶的版本贴图切换（纯客户端，不动物品数据）。
 *
 * <p>资源布局：
 * <ul>
 *   <li>{@code haunted_armor_focus.json} → 新图 {@code haunted_armor_focus_new}</li>
 *   <li>{@code haunted_armor_focus_alt.json} → 旧图 {@code haunted_armor_focus_old}</li>
 * </ul>
 *
 * <p>Goety ≥ 2.5.61.1：{@code haunted_armor_focus_alt} 会正常注册，两个物品各用各的图，这里什么都不做。
 * <br>Goety &lt; 2.5.61.1：{@code _alt} 不注册（见 GeneratedMod），这里把
 * {@code haunted_armor_focus} 的 BakedModel 换成 {@code _alt} 那个（旧图模型），
 * 于是旧版本下主物品直接显示旧图。
 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD)
public final class FocusModelVersionEvents {

    private static final ModelResourceLocation PLAIN = new ModelResourceLocation(
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "haunted_armor_focus"),
            "inventory");
    private static final ModelResourceLocation ALT = new ModelResourceLocation(
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "haunted_armor_focus_alt"),
            "inventory");

    private FocusModelVersionEvents() {
    }

    /** 旧版本：_alt 物品没注册，它的 model 不会被自动烘焙，这里显式登记。 */
    @SubscribeEvent
    public static void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        if (!GoetyCompat.hasNewFocusTexture()) {
            event.register(ALT);
        }
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        if (GoetyCompat.hasNewFocusTexture()) {
            return;
        }
        var models = event.getModels();
        BakedModel altModel = models.get(ALT);
        if (altModel != null) {
            models.put(PLAIN, altModel);
        }
    }
}
