package cn.blockforge.generated.goetysupreme.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

/** 本工程用到的上游伤害 tag。 */
public final class DamageTagKeys {

    /** Goety 的闪电类攻击（`goety:shock_attacks`）。 */
    public static final TagKey<DamageType> GOETY_SHOCK_ATTACKS = TagKey.create(
            Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("goety", "shock_attacks"));

    private DamageTagKeys() {
    }
}
