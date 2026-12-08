package cn.blockforge.generated.goetysupreme.util;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 海晶石工具材质 —— 数值完全照抄原版钻石材质（{@code Tiers.DIAMOND}），
 * 唯一区别是修复材料换成海晶碎片。
 *
 * <p>钻石的精确数值来自 {@code javap Tiers} 的 {@code <clinit>}：
 * {@code level=3, uses=1561, speed=8.0F, attackDamageBonus=3.0F, enchantmentValue=10}。
 * 之所以要单独建这个 Tier，是因为原版 {@code Tier} 的修复材料跟着材质走，
 * 直接借用 {@code Tiers.DIAMOND} 就只能用钻石修。
 */
public final class PrismarineTier implements Tier {

    public static final PrismarineTier INSTANCE = new PrismarineTier();

    private PrismarineTier() {
    }

    @Override
    public int getUses() {
        return 1561;
    }

    @Override
    public float getSpeed() {
        return 8.0F;
    }

    @Override
    public float getAttackDamageBonus() {
        return 3.0F;
    }

    @Override
    public int getLevel() {
        return 3;
    }

    @Override
    public int getEnchantmentValue() {
        return 10;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(Items.PRISMARINE_SHARD);
    }
}
