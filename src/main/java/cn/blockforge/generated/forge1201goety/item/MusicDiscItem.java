package cn.blockforge.generated.goetysupreme.item;

import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.RecordItem;

/**
 * 唱片。
 *
 * <p><b>零覆写，完全走原版 {@link RecordItem} 逻辑。</b>
 *
 * <p>之前「唱片放进唱片机被吞」的真正原因不是这里，而是我们的唱片没有登记进
 * {@code minecraft:music_discs} 物品标签：
 * {@code JukeboxBlockEntity.setItem} 第一行就检查 {@code stack.is(那个标签)}，
 * 不属于就直接 return 什么都不放；而原版 {@code RecordItem.useOn} 里紧跟着的
 * {@code stack.shrink(1)} 照样执行 —— 于是物品消失、唱片机却是空的。
 * 标签已经补在 {@code data/minecraft/tags/items/music_discs.json}。
 *
 * <p><b>这个类不能删</b>：{@code witherstorm} 源码集（goety_storm）里有引用。
 */
public class MusicDiscItem extends RecordItem {

    /**
     * 掉落物不被爆炸、岩浆等环境伤害摧毁。
     *
     * <p>原版 {@code ItemEntity.hurt} 里有一句 {@code if (!stack.getItem().canBeHurtBy(source)) return false;}
     * —— 这是原版留给物品自己的钩子。下界之星靠 {@code ItemEntity} 里的硬编码特判活下来，
     * 我们自己的物品直接覆写这里即可，不需要 Mixin。
     */
    @Override
    public boolean canBeHurtBy(net.minecraft.world.damagesource.DamageSource source) {
        return false;
    }


    public MusicDiscItem(int comparatorOutput, Supplier<SoundEvent> sound,
            Properties properties, int lengthInTicks) {
        super(comparatorOutput, sound, properties, lengthInTicks);
    }
}
