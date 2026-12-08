package cn.blockforge.generated.goetysupreme.spell;

import com.Polarice3.Goety.common.items.magic.MagicFocus;

/**
 * 胄行聚晶的「另一套贴图」版本（旧的 16x16 图）。
 *
 * <p>与 {@link HauntedArmorFocus} 是同一个法术、同一个召唤逻辑，只是物品 ID 和默认贴图不同：
 * <ul>
 *   <li>Goety ≥ 2.5.61.1：{@code haunted_armor_focus} 用新图，本物品用旧图；</li>
 *   <li>Goety &lt; 2.5.61.1：两者在客户端 model 烘焙阶段互换，{@code haunted_armor_focus} 显示旧图、
 *       本物品显示新图。</li>
 * </ul>
 * 两个物品之间用诅咒注入器双向转化（照 Goety 的 {@code unholy_hat_halo} / {@code _reverse} 写法）。
 */
public final class HauntedArmorFocusAlt extends MagicFocus {

    public HauntedArmorFocusAlt() {
        super(new HauntedArmorSummonSpell());
    }
}
