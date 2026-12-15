package cn.blockforge.generated.goetysupreme.util;

import net.minecraft.world.entity.EquipmentSlot;
import cn.blockforge.generated.goetysupreme.util.LegacyArmorSkins;

/**
 * 「旧版材质」胄行聚晶召出来的缠魂甲胄所用的旧版盔甲贴图路径。
 *
 * <p>背景：Goety 2.5.61.1 起聚晶模型换版，胄行聚晶因此分成了新（{@code haunted_armor_focus}）
 * 与旧（{@code haunted_armor_focus_alt}）两枚。旧的那枚要连召唤出来的缠魂甲胄一起回到旧外观，
 * 而 Goety 的 {@code CursedKnightArmor}/{@code CursedPaladinArmor} 的
 * {@code getArmorTexture(ItemStack, Entity, EquipmentSlot, String)} 只按物品类返回固定贴图，
 * 没有任何 NBT / 变体开关（2.5.61.0 的字节码里也只有那两个固定路径）。
 *
 * <p>所以这里给出我们自己命名空间下的旧版贴图；由两个客户端 mixin 在
 * 「这一件盔甲带着 {@link HauntedArmorDressing#LEGACY_ARMOR_TAG}」时替换返回。
 * 贴图来源是 Goety 2.5.60.0 的原文件，逐字节一致：
 * <ul>
 *   <li>cursed_knight_armor.png 2047 B / f843c293b72d05fa</li>
 *   <li>cursed_knight_armor_layer.png 948 B / 0eab99dc8b8a722e</li>
 *   <li>cursed_paladin_armor.png 3108 B / 5a91214c891df08a</li>
 *   <li>cursed_paladin_armor_layer.png 873 B / 45eade6dd95dc66e</li>
 * </ul>
 */
public final class LegacyArmorSkins {

    private static final String KNIGHT =
            "goety_supreme:textures/models/armor/cursed_knight_armor_legacy.png";
    private static final String KNIGHT_LAYER =
            "goety_supreme:textures/models/armor/cursed_knight_armor_layer_legacy.png";
    private static final String PALADIN =
            "goety_supreme:textures/models/armor/cursed_paladin_armor_legacy.png";
    private static final String PALADIN_LAYER =
            "goety_supreme:textures/models/armor/cursed_paladin_armor_layer_legacy.png";

    private LegacyArmorSkins() {
    }

    /** 照 Goety 原实现：护腿走 {@code _layer} 那张（内层模型），其余走主图。 */
    public static String knight(EquipmentSlot slot) {
        return slot == EquipmentSlot.LEGS ? KNIGHT_LAYER : KNIGHT;
    }

    public static String paladin(EquipmentSlot slot) {
        return slot == EquipmentSlot.LEGS ? PALADIN_LAYER : PALADIN;
    }
}
