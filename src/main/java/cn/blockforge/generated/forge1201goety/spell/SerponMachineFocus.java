package cn.blockforge.generated.goetysupreme.spell;

import com.Polarice3.Goety.common.items.magic.MagicFocus;
import cn.blockforge.generated.goetysupreme.spell.SerponMachineFocus;
import cn.blockforge.generated.goetysupreme.spell.SerponMachineSummonSpell;
import cn.blockforge.generated.goetysupreme.util.SerponMachineSummons;

/**
 * 机器聚晶：蛇龙战车 / 蛇龙弩台。
 *
 * <p>和 {@code SerponFocus} 同一个写法——只是一层 {@link MagicFocus} 壳，真正的逻辑全在
 * {@link SerponMachineSummonSpell}。
 *
 * <p><b>注册注意（不在本类范围内）</b>：这两个聚晶依赖 J 村实体，必须挂在条件注册表
 * {@code GeneratedMod.JEROTES_ITEMS} 上，不能挂无条件的 {@code ITEMS}；否则没装 J 村时
 * 注册到的物品会指向不存在的实体。
 */
public final class SerponMachineFocus extends MagicFocus {

    public SerponMachineFocus(SerponMachineSummons.Kind kind) {
        super(new SerponMachineSummonSpell(kind));
    }

    /** 该聚晶对应的机器种类（通过 {@link MagicFocus#getSpell()} 取，不直接碰字段）。 */
    public SerponMachineSummons.Kind kind() {
        return this.getSpell() instanceof SerponMachineSummonSpell spell
                ? spell.kind()
                : null;
    }
}
